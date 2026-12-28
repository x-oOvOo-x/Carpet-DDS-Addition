"""Offline release recovery tests; no credentials or network."""
import json
import os
import sys
import unittest
from pathlib import Path
from unittest.mock import Mock, patch

sys.path.insert(0, str(Path(__file__).resolve().parent))
import release_draft as draft


class ReleaseTests(unittest.TestCase):
    def setUp(self):
        self.items = [{"minecraft": v, "filename": v + ".jar", "sha256": v}
                      for v in ("26.4", "26.3", "26.2")]
        self.state = {"files": [], "pending": None}
        self.save = Mock()

    def transfer(self, upload, decision=""):
        draft.transfer(self.items, self.state, self.save, upload, decision)

    def test_named_series_and_stale_inventory(self):
        types = [{"id": 50, "name": "Minecraft 26.4"}, {"id": 51, "name": "Other"}]
        rows = [{"name": "26.4.1", "gameVersionTypeID": i} for i in (1, 615, 50, 51, 53)]
        rows.append({"name": "26.5", "gameVersionTypeID": 60})
        self.assertEqual(draft.filter_categories(rows, types, ["26.4.1", "26.5"]),
                         [rows[2], rows[-1]])
        with self.assertRaises(ValueError):
            draft.filter_categories(rows + [rows[-1]], types, ["26.5"])

    def test_interruption_and_verified_recovery(self):
        first = Mock(side_effect=[101, TimeoutError()])
        with self.assertRaises(TimeoutError):
            self.transfer(first)
        self.assertEqual(first.call_count, 2)
        self.assertEqual(self.state["pending"], self.items[1])
        rest = Mock(return_value=103)
        for decision in ("", "26.4=RETRY", "26.3=101"):
            with self.assertRaises(ValueError):
                self.transfer(rest, decision)
        rest.assert_not_called()
        self.transfer(rest, "26.3=102")
        rest.assert_called_once_with(self.items[2])
        self.transfer(rest)
        self.assertEqual(rest.call_count, 1)
        self.assertEqual(len(self.state["files"]), 3)

    def test_only_retry_pending_after_review(self):
        self.state["pending"] = self.items[0]
        upload = Mock(side_effect=[101, 102, 103])
        self.transfer(upload, "26.4=RETRY")
        self.assertEqual(upload.call_count, 3)
        self.assertIsNone(self.state["pending"])

    def test_corrupted_receipts_never_upload(self):
        upload = Mock()
        for changes in ({"sha256": "bad"}, {"filename": "other.jar"},
                        {"curseforge_file_id": True}, {"curseforge_file_id": 0}):
            self.state["files"] = [{**self.items[0], "curseforge_file_id": 1, **changes}]
            with self.assertRaises(ValueError):
                self.transfer(upload)
        upload.assert_not_called()

    def test_failure_to_persist_pending_prevents_post(self):
        upload = Mock()
        self.save.side_effect = OSError()
        with self.assertRaises(OSError):
            self.transfer(upload)
        upload.assert_not_called()

    @patch.dict(os.environ, GITHUB_REPOSITORY="owner/repo")
    def test_asset_identity_and_draft_required(self):
        path = Path(__file__)
        asset = {"name": path.name, "size": path.stat().st_size,
                 "digest": "sha256:" + draft.digest(path)}
        data = {"tag_name": "v1.0.0", "draft": True, "prerelease": False, "assets": [asset]}
        with patch.object(draft, "gh", side_effect=["1", json.dumps(data)]):
            draft.verify_assets("v1.0.0", [path])
        for change in ({"draft": False}, {"tag_name": "v2.0.0"},
                       {"assets": [{**asset, "digest": "wrong"}]}, {"assets": [asset, asset]}):
            with patch.object(draft, "gh", side_effect=["1", json.dumps({**data, **change})]):
                with self.assertRaises(ValueError):
                    draft.verify_assets("v1.0.0", [path])

    def test_mapping_must_cover_exact_targets(self):
        draft.validate_mapping({"26.4": ["26.4"]}, ["26.4"])
        for cfg in ({}, {"26.4": ["26.3"]}, {"26.4": ["26.4"], "26.3": ["26.3"]}):
            with self.assertRaises(ValueError):
                draft.validate_mapping(cfg, ["26.4"])

    def test_draft_survives_lost_response_and_resumes_without_reposting(self):
        import tempfile
        from contextlib import ExitStack
        tag = "v1.2.3"
        sha = "a" * 40
        remote = {}
        published = []
        sent = []

        def gh(*args):
            cmd = args[:2]
            if cmd == ("api", "--paginate"):
                return ""
            if args[0] == "api":
                if "/commits/" in args[1]:
                    return sha
                assets = [{"name": k, "size": len(v), "digest": "sha256:" +
                           draft.hashlib.sha256(v).hexdigest()} for k, v in remote.items()]
                return json.dumps(dict(tag_name=tag, draft=True, prerelease=False, assets=assets))
            if cmd == ("release", "view"):
                return "true" if args[-1] == ".isDraft" else "42"
            if cmd == ("release", "upload"):
                for name in args[3:]:
                    if name != "--clobber":
                        remote[Path(name).name] = Path(name).read_bytes()
            elif cmd == ("release", "download"):
                import fnmatch
                dest = Path(args[args.index("--dir") + 1])
                dest.mkdir(exist_ok=True)
                for name, data in remote.items():
                    if fnmatch.fnmatch(name, args[args.index("--pattern") + 1]):
                        (dest / name).write_bytes(data)
            elif cmd == ("release", "edit"):
                published.append(args[2])
            else:
                self.assertEqual(cmd, ("release", "create"))

        def upload(item):
            sent.append(item["minecraft"])
            if len(sent) == 2:
                raise TimeoutError()
            return 100 + len(sent)

        with ExitStack() as stack:
            tmp = stack.enter_context(tempfile.TemporaryDirectory())
            stack.callback(os.chdir, os.getcwd())
            stack.enter_context(patch.dict(os.environ, GITHUB_EVENT_NAME="push", RELEASE_TAG=tag,
                                           GITHUB_REPOSITORY="owner/repo", RECONCILE=""))
            stack.enter_context(patch.object(draft, "gh", gh))
            stack.enter_context(patch.object(draft.subprocess, "check_output", return_value=sha))
            os.chdir(tmp)
            jars = Path("build/releases")
            jars.mkdir(parents=True)
            for item in self.items:
                path = jars / item["filename"]
                path.write_bytes(item["minecraft"].encode())
                item["sha256"] = draft.digest(path)
            manifest = dict(mod_version="1.2.3", source_sha=sha, artifacts=self.items)
            stack.enter_context(patch.object(draft, "prepare", return_value=(manifest, 1, lambda: upload)))
            for root in (Path("."), Path("next/tag-source")):
                notes = root / "docs/release-notes/v1.2.3.md"
                notes.parent.mkdir(parents=True)
                notes.write_text("Changes")
            with self.assertRaises(TimeoutError):
                draft.run()
            self.assertEqual(published, [])
            os.chdir("next")
            os.environ.update(GITHUB_EVENT_NAME="workflow_dispatch", RECONCILE="26.3=102")
            draft.run()
            self.assertEqual(sent, ["26.4", "26.3", "26.2"])
            self.assertEqual(published, [tag])
            self.assertEqual(len(json.loads(remote["curseforge-receipt.json"])["files"]), 3)
