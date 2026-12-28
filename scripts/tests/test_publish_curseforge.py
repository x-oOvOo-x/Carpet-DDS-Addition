import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import io
import runpy
import urllib.error
from unittest.mock import patch

publisher = runpy.run_path(str(Path(__file__).resolve().parents[1] / "publish-curseforge.py"))
resolve_game_version_ids = publisher["resolve_game_version_ids"]


class HttpTests(unittest.TestCase):
    @patch("urllib.request.urlopen")
    def test_http_error(self, request):
        url = "https://example.invalid"
        request.side_effect = urllib.error.HTTPError(
            url, 403, "Forbidden", {}, io.BytesIO(b"secret" + b"x" * 900)
        )
        status, data, detail = publisher["request_json"](url, "secret")
        self.assertEqual(request.call_args.args[0].get_header("Accept"), "application/json")
        self.assertEqual(status, 403)
        self.assertIsNone(data)
        self.assertNotIn("secret", detail)
        self.assertLessEqual(len(detail), 400)


class CurseForgeVersionResolutionTests(unittest.TestCase):
    def setUp(self):
        self.versions = [
            {"id": 7499, "name": "Fabric", "gameVersionTypeID": 68441},
            {"id": 9639, "name": "Server", "gameVersionTypeID": 70001},
            {"id": 17534, "name": "26.4", "gameVersionTypeID": 1},
            {"id": 18001, "name": "26.4", "gameVersionTypeID": 90001},
            {"id": 18002, "name": "26.3", "gameVersionTypeID": 90001},
            {"id": 18003, "name": "26.3", "gameVersionTypeID": 615},
        ]

    def test_ignores_non_minecraft_categories(self):
        self.assertEqual(
            resolve_game_version_ids(self.versions, ["26.4", "26.3", "Fabric", "Server"]),
            {"26.4": 18001, "26.3": 18002, "Fabric": 7499, "Server": 9639},
        )

    def test_result_does_not_depend_on_api_order(self):
        expected = resolve_game_version_ids(self.versions, ["26.4", "26.3", "Fabric", "Server"])
        self.assertEqual(
            resolve_game_version_ids(list(reversed(self.versions)), ["26.4", "26.3", "Fabric", "Server"]),
            expected,
        )

    def test_missing_minecraft_version_fails_closed(self):
        with self.assertRaisesRegex(RuntimeError, "expected exactly one valid ID"):
            resolve_game_version_ids(self.versions, ["26.5", "26.4", "Fabric", "Server"])

    def test_ambiguous_valid_minecraft_version_fails_closed(self):
        duplicate = self.versions + [
            {"id": 18004, "name": "26.4", "gameVersionTypeID": 90001}
        ]
        with self.assertRaisesRegex(RuntimeError, "expected exactly one valid ID"):
            resolve_game_version_ids(duplicate, ["26.4", "26.3"])

    def test_missing_type_metadata_fails_closed(self):
        malformed = self.versions + [{"id": 18005, "name": "26.5"}]
        with self.assertRaisesRegex(RuntimeError, "expected exactly one valid ID"):
            resolve_game_version_ids(malformed, ["26.5", "26.4"])

    def test_minecraft_series_have_distinct_types(self):
        rows = [
            {"id": 17534, "name": "26.4", "gameVersionTypeID": 615},
            {"id": 17552, "name": "26.4", "gameVersionTypeID": 90730},
            {"id": 17557, "name": "26.4", "gameVersionTypeID": 1},
            {"id": 17045, "name": "26.3", "gameVersionTypeID": 88556},
        ]
        self.assertEqual(resolve_game_version_ids(rows, ["26.4", "26.3"]),
                         {"26.4": 17552, "26.3": 17045})
        with self.assertRaisesRegex(RuntimeError, "expected exactly one valid ID"):
            resolve_game_version_ids(rows[:1], ["26.4"])

    def test_non_list_response_fails_closed(self):
        with self.assertRaisesRegex(RuntimeError, "unexpected game-version inventory"):
            resolve_game_version_ids({"versions": self.versions}, ["26.4", "26.3"])


if __name__ == "__main__":
    unittest.main()
