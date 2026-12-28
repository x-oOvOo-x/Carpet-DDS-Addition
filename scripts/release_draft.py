"""Run only from the public release workflow. Never retry an uncertain POST."""
import hashlib
import json
import os
import re
import subprocess
import sys
import urllib.request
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
    """Only use reviewed series IDs when the type inventory lags behind."""
    if not isinstance(types, list) or not types or not isinstance(rows, list):
        raise ValueError("Invalid CurseForge inventory")
    categories = {row["id"]: row["name"] for row in types}
    if len(categories) != len(types):
        raise ValueError("Duplicate CurseForge type ID")
    reviewed = {"26.2": 86297, "26.3": 88556, "26.4": 90730}
    result = []
    for name in names:
        series = "Minecraft " + ".".join(name.split(".")[:2])
        candidates = [r for r in rows if r.get("name") == name
                      and type(r.get("gameVersionTypeID")) is int
                      and r["gameVersionTypeID"] > 0 and r["gameVersionTypeID"] not in (1, 615)]
        if series in categories.values():
            candidates = [r for r in candidates if categories.get(r["gameVersionTypeID"]) == series]
        else:
            approved = reviewed.get(series.split()[1])
            if not approved or approved in categories:
                raise ValueError(f"No reviewed category for {series}; verify the type inventory")
            candidates = [r for r in candidates if r["gameVersionTypeID"] == approved]
            if len(candidates) != 1:
                raise ValueError(f"Unverified Minecraft category for {name}")
        result.extend(candidates)
    return result + [r for r in rows if r.get("name") in ("Fabric", "Client", "Server")]


def reconcile_file(state, item, value, directory):
    actor = os.environ["GITHUB_ACTOR"]
    run_id = os.environ["GITHUB_RUN_ID"]
    key = os.environ.get("CURSEFORGE_CORE_API_KEY")
    file_id = None
    method = "manual"
    if value != "RETRY":
        number, _, checksum = value.partition("@")
        if not re.fullmatch(r"[1-9][0-9]*", number):
            raise ValueError("Expected a positive CurseForge file ID")
        file_id = int(number)
        jar = directory / item["filename"]
        if digest(jar) != item["sha256"]:
            raise ValueError("Pending JAR mismatch")
        if key:
            project = state["project_id"]
            request = urllib.request.Request(
                f"https://api.curseforge.com/v1/mods/{project}/files/{file_id}",
                headers={"x-api-key": key, "Accept": "application/json"})
            with urllib.request.urlopen(request, timeout=30) as response:
                data = json.load(response)["data"]
            sha1 = hashlib.sha1(jar.read_bytes(), usedforsecurity=False).hexdigest()
            if (data["id"] != file_id or data["modId"] != project
                    or data["fileName"] != jar.name or data["fileLength"] != jar.stat().st_size
                    or item["minecraft"] not in data["gameVersions"]
                    or not any(h["algo"] == 1 and h["value"].lower() == sha1 for h in data["hashes"])):
                raise ValueError("CurseForge file does not match the pending artifact")
            method = "core-api"
        elif checksum != item["sha256"]:
            raise ValueError("Without Core API access, verify the remote JAR and enter target=FILE_ID@SHA256")
    state.setdefault("reviews", []).append({
        "actor": actor, "run_id": run_id, "method": method, "file_id": file_id,
        "minecraft": item["minecraft"], "sha256": item["sha256"],
        "action": "retry" if file_id is None else "accept",
    })
    return file_id


def transfer(items, state, save, upload, decision="", directory=None):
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
        if name != target or not value:
            raise ValueError(f"Check CurseForge for {target} before entering {target}=FILE_ID or {target}=RETRY")
        file_id = reconcile_file(state, pending, value, directory)
        if file_id is not None:
            records.append(accept(pending, file_id))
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
    release_id = gh("release", "view", tag, "--json", "apiUrl", "--jq", ".apiUrl").rsplit("/", 1)[-1]
    release = json.loads(gh("api", f"repos/{os.environ['GITHUB_REPOSITORY']}/releases/{int(release_id)}"))
    if release["tag_name"] != tag or not release["draft"] or release["prerelease"]:
        raise ValueError("Expected a matching unpublished draft")
    expected = {p.name: (p.stat().st_size, "sha256:" + digest(p)) for p in paths}
    assets = release["assets"]
    if len(assets) != len(expected) or any(
        expected.get(a["name"]) != (a["size"], a.get("digest")) for a in assets
    ) or len({a["name"] for a in assets}) != len(expected):
        raise ValueError("Draft asset inventory or SHA-256 mismatch")


def check_cli():
    for command, flags in (("api", ["--paginate", "--jq"]), ("release view", ["--json", "--jq"]),
                           ("release create", ["--verify-tag", "--draft"]),
                           ("release download", ["--pattern"]), ("release upload", ["--clobber"]),
                           ("release edit", ["--draft"])):
        help_text = gh(*command.split(), "--help")
        if any(flag not in help_text for flag in flags):
            raise RuntimeError(f"Upgrade GitHub CLI: missing required options for gh {command}")


def restore_receipts(tag, paths):
    names = set(json.loads(gh("release", "view", tag, "--json", "assets", "--jq", "[.assets[].name]")))
    for path in paths:
        if path.name in names:
            gh("release", "download", tag, "--pattern", path.name, "--dir", str(path.parent))
    available = [path for path in paths if path.is_file()]
    if not available:
        raise ValueError("Both receipts missing; inspect the release-state archive before proceeding")
    return available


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
    backup = work / "curseforge-standby.json"
    receipts = [receipt, backup]
    if resume:
        if gh("release", "view", tag, "--json", "isDraft", "--jq", ".isDraft") != "true":
            raise ValueError("Only a draft may be resumed")
        gh("release", "download", tag, "--dir", str(directory), "--pattern", "*.jar")
        gh("release", "download", tag, "--pattern", manifest_path.name, "--dir", str(work))
        receipts = restore_receipts(tag, receipts)
    manifest, project, preflight = prepare(root, directory, sha, tag[1:], changelog)
    items = manifest["artifacts"]
    if not items or manifest["mod_version"] != tag[1:] or manifest["source_sha"] != sha:
        raise ValueError("Source, tag or inventory mismatch")
    jars = [directory / item["filename"] for item in items]
    if len(set(jars)) != len(items) or set(jars) != set(directory.glob("*.jar")):
        raise ValueError("Incomplete JAR inventory")
    paths = [*jars, manifest_path, *receipts]
    identity = {"schema": 2, "project_id": project, "version": tag[1:], "source_sha": sha}
    state_source = receipt
    if resume:
        verify_assets(tag, paths)
        if json.loads(manifest_path.read_text(encoding="utf-8")) != manifest:
            raise ValueError("Manifest changed")
        states = [json.loads(path.read_text(encoding="utf-8")) for path in receipts]
        for snapshot in states:
            if (any(snapshot[k] != v for k, v in identity.items())
                    or snapshot["manifest_sha256"] != digest(manifest_path)):
                raise ValueError("Receipt belongs to another release")
        state = max(states, key=lambda row: (len(row["files"]), row["pending"] is not None))
        state_source = receipts[states.index(state)]
        if any(row["files"] != state["files"][:len(row["files"])] for row in states):
            raise ValueError("Conflicting upload receipts")
    else:
        existing = gh("api", "--paginate", f"repos/{os.environ['GITHUB_REPOSITORY']}/releases",
                      "--jq", ".[].tag_name")
        if tag in existing.splitlines():
            raise ValueError("Release exists; resume its draft instead of rebuilding")
        write_json(manifest_path, manifest)
        state = {**identity, "manifest_sha256": digest(manifest_path), "files": [], "pending": None}
        for path in receipts:
            write_json(path, state)
        gh("release", "create", tag, "--verify-tag", "--draft", "--title", TITLE + " " + tag[1:],
           "--notes-file", str(notes))
        gh("release", "upload", tag, *map(str, paths))
        verify_assets(tag, paths)

    def checked_upload(item):
        if digest(directory / item["filename"]) != item["sha256"]:
            raise ValueError("Local JAR changed before upload")
        return upload(item)

    def checkpoint(path):
        write_json(path, state)
        gh("release", "upload", tag, str(path), "--clobber")

    def save():
        nonlocal state_source
        # Never replace the last pending record while a POST may be in flight.
        if state["pending"] is not None:
            if not backup.exists() or json.loads(backup.read_text(encoding="utf-8")) != state:
                # Preserve the sole current checkpoint before retrying after a primary write failure.
                if state_source == backup:
                    checkpoint(receipt)
                checkpoint(backup)
        checkpoint(receipt)
        state_source = receipt

    upload = preflight() if len(state["files"]) < len(items) else None
    transfer(items, state, save, checked_upload, os.environ.get("RECONCILE", ""), directory)
    for path in (receipt, backup):
        if not path.exists() or json.loads(path.read_text(encoding="utf-8")) != state:
            checkpoint(path)
    verify_assets(tag, [*jars, manifest_path, receipt, backup])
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


def check_legacy():
    tag = os.environ["RELEASE_TAG"]
    release = json.loads(gh("release", "view", tag, "--json", "isDraft,assets,tagName"))
    names = {item["name"] for item in release["assets"]}
    if (release["isDraft"] or release["tagName"] != tag
            or Path("build/release-source/scripts/release_draft.py").exists()
            or names.intersection({"public-release-manifest.json", "curseforge-receipt.json",
                                   "curseforge-standby.json"})):
        raise ValueError("Legacy republishing requires a published pre-receipt release")


if __name__ == "__main__":
    if sys.argv[1:] == ["--check-cli"]:
        check_cli()
    elif sys.argv[1:] == ["--check-legacy"]:
        check_legacy()
    elif len(sys.argv) == 1:
        run()
    else:
        raise SystemExit("Unexpected release arguments")
