#!/usr/bin/env python3

import argparse
import hashlib
import json
import mimetypes
import os
import sys
import urllib.error
import urllib.request
import uuid
from pathlib import Path

from audit_release_artifacts import audit_release

API_BASE = "https://minecraft.curseforge.com"
USER_AGENT = "x-oOvOo-x/Carpet-DDS-Addition GitHub-Actions"
CARPET_PROJECT_ID = 349239


def request_json(url, token, method="GET", data=None, headers=None):
    req_headers = {"Accept": "application/json", "User-Agent": USER_AGENT, "X-Api-Token": token}
    if headers:
        req_headers.update(headers)
    req = urllib.request.Request(url, data=data, headers=req_headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=120) as response:
            raw = response.read().decode("utf-8", errors="replace")
            return response.status, json.loads(raw) if raw else None, raw.replace(token, "[REDACTED]")[:400]
    except urllib.error.HTTPError as exc:
        raw = exc.read().decode("utf-8", errors="replace")
        try:
            response_data = json.loads(raw)
        except json.JSONDecodeError:
            response_data = None
        return exc.code, response_data, raw.replace(token, "[REDACTED]")[:400]


def multipart_body(metadata, jar_path):
    boundary = "----CarpetDDSAddition" + uuid.uuid4().hex
    nl = b"\r\n"
    chunks = [
        f"--{boundary}".encode(), b'Content-Disposition: form-data; name="metadata"', b"Content-Type: application/json", b"",
        json.dumps(metadata, separators=(",", ":")).encode("utf-8"),
        f"--{boundary}".encode(), b'Content-Disposition: form-data; name="file"; filename="' + jar_path.name.encode("utf-8") + b'"',
        f"Content-Type: {mimetypes.guess_type(jar_path.name)[0] or 'application/java-archive'}".encode(), b"", jar_path.read_bytes(),
        f"--{boundary}--".encode(), b"",
    ]
    return nl.join(chunks), f"multipart/form-data; boundary={boundary}"


def find_jar(release_dir, mod_version, target):
    pattern = f"*-v{mod_version}-mc{target}.jar"
    matches = [p for p in release_dir.glob(pattern) if "-sources" not in p.name and "-dev" not in p.name]
    if not matches:
        return None
    if len(matches) != 1:
        raise RuntimeError(f"Expected at most one release jar for {target} ({pattern}), found: {', '.join(p.name for p in matches)}")
    return matches[0]


def resolve_game_version_ids(data, names):
    """Resolve exact IDs using the unique shared type of requested Minecraft versions."""
    if not isinstance(data, list):
        raise RuntimeError("CurseForge returned an unexpected game-version inventory")
    unique_names = list(dict.fromkeys(names))
    minecraft_names = [name for name in unique_names if name not in ("Fabric", "Server")]
    candidates = {name: [item for item in data if isinstance(item, dict) and item.get("name") == name and type(item.get("id")) is int and item["id"] > 0] for name in unique_names}
    shared_types = None
    for name in minecraft_names:
        types = {item.get("gameVersionTypeID") for item in candidates[name] if type(item.get("gameVersionTypeID")) is int}
        shared_types = types if shared_types is None else shared_types & types
    if not minecraft_names or not shared_types or len(shared_types) != 1:
        raise RuntimeError(f"Could not determine one consistent Minecraft version type: {sorted(shared_types or [])}")
    minecraft_type_id = next(iter(shared_types))
    resolved = {}
    for name in unique_names:
        matches = [item for item in candidates[name] if item.get("gameVersionTypeID") == minecraft_type_id] if name in minecraft_names else candidates[name]
        if len(matches) != 1:
            details = ", ".join("id={} type={}".format(item["id"], item.get("gameVersionTypeID")) for item in candidates[name]) or "none"
            raise RuntimeError(f"CurseForge version {name!r}: expected exactly one valid ID, found {len(matches)}; candidates: {details}")
        resolved[name] = matches[0]["id"]
    return resolved

def game_version_ids(token, names):
    status, data, raw = request_json(f"{API_BASE}/api/game/versions", token)
    if status != 200:
        raise RuntimeError(f"Could not read CurseForge game versions: HTTP {status}: {raw}")
    return resolve_game_version_ids(data, names)

def file_sha256(path):
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def append_receipt(path, receipt):
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("a", encoding="utf-8") as stream:
        stream.write(json.dumps(receipt, sort_keys=True) + "\n")
        stream.flush()
        os.fsync(stream.fileno())


def duplicate_response(status, raw):
    text = raw.lower()
    return status in (400, 409) and any(term in text for term in ("already exists", "duplicate", "same file"))


def publish(project, token, mod_version, target, jar_path, changelog, tag_ids):
    metadata = {
        "displayName": f"Carpet DDS Addition {mod_version} - Minecraft {target}", "changelog": changelog,
        "changelogType": "markdown", "gameVersions": tag_ids, "releaseType": "release", "isMarkedForManualRelease": False,
        "relations": {"projects": [{"slug": "carpet", "projectID": CARPET_PROJECT_ID, "type": "requiredDependency"}]},
    }
    body, content_type = multipart_body(metadata, jar_path)
    status, data, raw = request_json(f"{API_BASE}/api/projects/{project}/upload-file", token, "POST", body, {"Content-Type": content_type})
    if 200 <= status < 300:
        if not isinstance(data, dict) or type(data.get("id")) is not int or data["id"] <= 0:
            raise RuntimeError(f"CurseForge returned HTTP {status} without a valid file ID for {target}: {raw}")
        receipt = {
            "target": target,
            "file_name": jar_path.name,
            "file_id": data["id"],
            "sha256": file_sha256(jar_path),
            "status": "published",
        }
        print(f"[published] {target}: {jar_path.name} -> {data['id']}")
        return receipt
    if duplicate_response(status, raw):
        raise RuntimeError(f"Unverified duplicate for {target}, check CurseForge before resuming")
    raise RuntimeError(f"Failed to publish {target}: HTTP {status}: {raw}")


def main():
    parser = argparse.ArgumentParser(description="Publish Carpet DDS Addition release jars to CurseForge.")
    parser.add_argument("--project", required=True, help="CurseForge numeric project ID")
    parser.add_argument("--version", required=True, help="DDS mod version, e.g. 1.6.0")
    parser.add_argument("--release-dir", required=True, type=Path)
    parser.add_argument("--config", required=True, type=Path, help="Target -> Minecraft version-name mapping JSON")
    parser.add_argument("--changelog-file", type=Path)
    parser.add_argument("--receipt-file", type=Path, default=Path("build/curseforge-upload-receipts.jsonl"))
    parser.add_argument("--source-root", type=Path, default=Path(__file__).resolve().parents[1],
                        help="source of this exact release tag (for historical republishing)")
    args = parser.parse_args()
    audit_release(args.source_root, args.release_dir, production=True, version=args.version)
    token = os.environ.get("CURSEFORGE_TOKEN")
    if not token:
        raise RuntimeError("CURSEFORGE_TOKEN is not set")
    if not args.project.isdigit():
        raise RuntimeError("--project must be a numeric CurseForge project ID")
    if not args.release_dir.is_dir():
        raise RuntimeError(f"Release directory does not exist: {args.release_dir}")
    config = json.loads(args.config.read_text(encoding="utf-8"))
    changelog = args.changelog_file.read_text(encoding="utf-8").strip() if args.changelog_file and args.changelog_file.exists() else ""
    if not changelog:
        changelog = f"Carpet DDS Addition {args.version}"

    targets = []
    for target, versions in config.items():
        jar = find_jar(args.release_dir, args.version, target)
        if jar is None:
            print(f"[skip] {target}: no active release jar")
            continue
        targets.append((target, versions, jar))
    if not targets:
        raise RuntimeError("No release JARs found; refusing to publish an empty release")

    # Resolve and validate every ID for every target before the first upload.
    all_names = list(dict.fromkeys(
        [name for _, versions, _ in targets for name in versions] + ["Fabric", "Server"]
    ))
    ids = game_version_ids(token, all_names)
    prepared = []
    for target, versions, jar in targets:
        names = list(dict.fromkeys(list(versions) + ["Fabric", "Server"]))
        prepared.append((target, jar, [ids[name] for name in names], names))

    for target, jar, _, names in prepared:
        print(f"[prepare] {target}: {jar.name} -> {', '.join(names)}")
    skip = set(os.environ.get("CURSEFORGE_SKIP_TARGETS", "").split())
    unknown = skip.difference(target for target, *_ in prepared)
    if unknown or len(skip) == len(prepared):
        raise RuntimeError(f"Invalid or exhaustive skip list: {sorted(skip)}")
    failures = []
    for target, jar, tag_ids, _ in prepared:
        if target in skip:
            print(f"[skip] {target}: already published")
            continue
        try:
            receipt = publish(args.project, token, args.version, target, jar, changelog, tag_ids)
            if receipt is not None:
                append_receipt(args.receipt_file, receipt)
        except Exception as exc:
            failures.append(f"{target}: {exc}")
            print(f"[failed] {target}: {exc}", file=sys.stderr)
            break

    if failures:
        raise RuntimeError(
            f"{len(failures)} CurseForge upload(s) failed: " + "; ".join(failures)
        )


if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        sys.exit(1)
