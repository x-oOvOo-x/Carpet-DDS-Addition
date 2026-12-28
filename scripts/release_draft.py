"""Run only from the public release workflow. Never retry an uncertain POST."""
import hashlib
import json
import os
import re
import subprocess
from pathlib import Path


def gh(*args):
    return subprocess.check_output(["gh", *args], encoding="utf-8").strip()


def digest(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def write_json(path, data):
    tmp = path.with_suffix(".tmp")
    tmp.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
    tmp.replace(path)


def filter_categories(rows, types, names):
    """Prefer a named Minecraft series; tolerate lag only for a single unknown type."""
    if not isinstance(types, list) or not types or not isinstance(rows, list):
        raise ValueError("Invalid CurseForge inventory")
    categories = {row["id"]: row["name"] for row in types}
    if len(categories) != len(types):
        raise ValueError("Duplicate CurseForge type ID")
    result = []
    for name in names:
        series = "Minecraft " + ".".join(name.split(".")[:2])
        candidates = [r for r in rows if r.get("name") == name
                      and type(r.get("gameVersionTypeID")) is int
                      and r["gameVersionTypeID"] > 0 and r["gameVersionTypeID"] not in (1, 615)]
        if series in categories.values():
            candidates = [r for r in candidates if categories.get(r["gameVersionTypeID"]) == series]
        else:
            candidates = [r for r in candidates if r["gameVersionTypeID"] not in categories]
            if len(candidates) != 1:
                raise ValueError(f"Unverified Minecraft category for {name}")
            print(f"Type list lacks {series}; using unique unclassified candidate for {name}")
        result.extend(candidates)
    return result + [r for r in rows if r.get("name") in ("Fabric", "Client", "Server")]


def transfer(items, state, save, upload, decision=""):
    """Require an exact prefix of this manifest, never a free-form skip list."""
    records = state["files"]
    if not isinstance(records, list) or len(records) > len(items):
        raise ValueError("Invalid receipt length")
    used = set()

    def accept(item, file_id):
        if type(file_id) is not int or file_id <= 0 or file_id in used:
            raise ValueError("Invalid or reused CurseForge file ID")
        used.add(file_id)
        return {**item, "curseforge_file_id": file_id}

    for item, record in zip(items, records):
        if record != accept(item, record["curseforge_file_id"]):
            raise ValueError("Receipt does not match the tagged file")
    pending = state["pending"]
    if pending is not None:
        if len(records) == len(items) or pending != items[len(records)]:
            raise ValueError("Invalid pending upload")
        target = pending["minecraft"]
        name, _, value = decision.partition("=")
        if name != target or not re.fullmatch(r"RETRY|[1-9][0-9]*", value):
            raise ValueError(f"Check CurseForge for {target} before entering {target}=FILE_ID or {target}=RETRY")
        if value != "RETRY":
            records.append(accept(pending, int(value)))
            state["pending"] = None
            save()
    elif decision:
        raise ValueError("No pending upload to reconcile")
    for item in items[len(records):]:
        state["pending"] = item
        save()
        file_id = upload(item)
        records.append(accept(item, file_id))
        state["pending"] = None
        save()
        print(f"Accepted {item['minecraft']} as {file_id}", flush=True)


def verify_assets(tag, paths):
    release_id = gh("release", "view", tag, "--json", "databaseId", "--jq", ".databaseId")
    release = json.loads(gh("api", f"repos/{os.environ['GITHUB_REPOSITORY']}/releases/{int(release_id)}"))
    if release["tag_name"] != tag or not release["draft"] or release["prerelease"]:
        raise ValueError("Expected a matching unpublished draft")
    expected = {p.name: (p.stat().st_size, "sha256:" + digest(p)) for p in paths}
    assets = release["assets"]
    if len(assets) != len(expected) or any(
        expected.get(a["name"]) != (a["size"], a.get("digest")) for a in assets
    ) or len({a["name"] for a in assets}) != len(expected):
        raise ValueError("Draft asset inventory or SHA-256 mismatch")


def run():
    resume = os.environ["GITHUB_EVENT_NAME"] == "workflow_dispatch"
    tag = os.environ["RELEASE_TAG"]
    if not re.fullmatch(r"v[0-9]+\.[0-9]+\.[0-9]+", tag):
        raise ValueError("Expected vX.Y.Z")
    root = Path("tag-source" if resume else ".")
    sha = subprocess.check_output(["git", "-C", str(root), "rev-parse", "HEAD"], text=True).strip()
    endpoint = f"repos/{os.environ['GITHUB_REPOSITORY']}/commits/{tag}"
    if gh("api", endpoint, "--jq", ".sha") != sha:
        raise ValueError("Tag moved or source mismatch")
    notes = root / "docs/release-notes" / (tag + ".md")
    changelog = notes.read_text(encoding="utf-8").strip()
    if not changelog:
        raise ValueError("Empty release notes")
    work = Path("build/release-state")
    work.mkdir(parents=True, exist_ok=False)
    directory = work / "assets" if resume else Path("build/releases")
    manifest_path = work / "public-release-manifest.json"
    receipt = work / "curseforge-receipt.json"
    if resume:
        if gh("release", "view", tag, "--json", "isDraft", "--jq", ".isDraft") != "true":
            raise ValueError("Only a draft may be resumed")
        gh("release", "download", tag, "--dir", str(directory), "--pattern", "*.jar")
        for path in (manifest_path, receipt):
            gh("release", "download", tag, "--pattern", path.name, "--dir", str(work))
    manifest, project, preflight = prepare(root, directory, sha, tag[1:], changelog)
    items = manifest["artifacts"]
    if not items or manifest["mod_version"] != tag[1:] or manifest["source_sha"] != sha:
        raise ValueError("Source, tag or inventory mismatch")
    jars = [directory / item["filename"] for item in items]
    if len(set(jars)) != len(items) or set(jars) != set(directory.glob("*.jar")):
        raise ValueError("Incomplete JAR inventory")
    paths = [*jars, manifest_path, receipt]
    identity = {"schema": 2, "project_id": project, "version": tag[1:], "source_sha": sha}
    if resume:
        verify_assets(tag, paths)
        if json.loads(manifest_path.read_text(encoding="utf-8")) != manifest:
            raise ValueError("Manifest changed")
        state = json.loads(receipt.read_text(encoding="utf-8"))
        if any(state[k] != v for k, v in identity.items()) or state["manifest_sha256"] != digest(manifest_path):
            raise ValueError("Receipt belongs to another release")
    else:
        existing = gh("api", "--paginate", f"repos/{os.environ['GITHUB_REPOSITORY']}/releases",
                      "--jq", ".[].tag_name")
        if tag in existing.splitlines():
            raise ValueError("Release exists; resume its draft instead of rebuilding")
        write_json(manifest_path, manifest)
        state = {**identity, "manifest_sha256": digest(manifest_path), "files": [], "pending": None}
        write_json(receipt, state)
        gh("release", "create", tag, "--verify-tag", "--draft", "--title", TITLE + " " + tag[1:],
           "--notes-file", str(notes))
        gh("release", "upload", tag, *map(str, paths))
        verify_assets(tag, paths)

    def checked_upload(item):
        if digest(directory / item["filename"]) != item["sha256"]:
            raise ValueError("Local JAR changed before upload")
        return upload(item)

    def save():
        write_json(receipt, state)
        gh("release", "upload", tag, str(receipt), "--clobber")

    upload = preflight() if len(state["files"]) < len(items) else None
    transfer(items, state, save, checked_upload, os.environ.get("RECONCILE", ""))
    verify_assets(tag, paths)
    if gh("api", endpoint, "--jq", ".sha") != sha:
        raise ValueError("Tag moved during publication")
    gh("release", "edit", tag, "--draft=false")


TITLE = "Carpet DDS Addition"


def validate_mapping(config, targets):
    if set(config) != set(targets) or any(config[t] != [t] for t in targets):
        raise ValueError("Minecraft mapping must match every active target exactly once")


def prepare(root, directory, sha, version, changelog):
    import runpy
    cf = runpy.run_path(str(Path(__file__).with_name("publish-curseforge.py")))
    cf["audit_release"](root, directory, production=True, version=version)
    settings = json.loads((root / "settings.json").read_text(encoding="utf-8"))
    targets = settings.get("activeVersions", settings.get("versions"))
    config = json.loads((root / "scripts/modrinth-versions.json").read_text(encoding="utf-8"))
    validate_mapping(config, targets)
    project = int(os.environ["CURSEFORGE_PROJECT_ID"])
    token = os.environ["CURSEFORGE_TOKEN"]
    if project <= 0 or not token:
        raise ValueError("Missing CurseForge credentials")

    items = []
    for target in targets:
        jar = directory / f"carpet-dds-addition-v{version}-mc{target}.jar"
        items.append({"minecraft": target, "filename": jar.name, "sha256": digest(jar),
                      "bytes": jar.stat().st_size})
    manifest = {"kind": "production", "source_sha": sha, "mod_version": version,
                "active_versions": targets, "artifacts": items}

    def preflight():
        ids = cf["game_version_ids"](token, [*targets, "Fabric", "Server"])

        def upload(item):
            target = item["minecraft"]
            result = cf["publish"](project, token, version, target, directory / item["filename"],
                                   changelog, [ids[target], ids["Fabric"], ids["Server"]])
            return result["file_id"]

        return upload

    return manifest, project, preflight


if __name__ == "__main__":
    run()
