import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from publish_curseforge import resolve_game_version_ids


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
            resolve_game_version_ids(self.versions, ["26.4", "26.3", "Fabric", "Server"], 90001),
            {"26.4": 18001, "26.3": 18002, "Fabric": 7499, "Server": 9639},
        )

    def test_result_does_not_depend_on_api_order(self):
        expected = resolve_game_version_ids(self.versions, ["26.4", "Fabric", "Server"], 90001)
        self.assertEqual(
            resolve_game_version_ids(list(reversed(self.versions)), ["26.4", "Fabric", "Server"], 90001),
            expected,
        )

    def test_missing_minecraft_version_fails_closed(self):
        with self.assertRaisesRegex(RuntimeError, "26.5"):
            resolve_game_version_ids(self.versions, ["26.5", "Fabric", "Server"], 90001)

    def test_ambiguous_valid_minecraft_version_fails_closed(self):
        duplicate = self.versions + [
            {"id": 18004, "name": "26.4", "gameVersionTypeID": 90001}
        ]
        with self.assertRaisesRegex(RuntimeError, "expected exactly one valid ID"):
            resolve_game_version_ids(duplicate, ["26.4"], 90001)

    def test_missing_type_metadata_fails_closed(self):
        malformed = self.versions + [{"id": 18005, "name": "26.5"}]
        with self.assertRaisesRegex(RuntimeError, "26.5"):
            resolve_game_version_ids(malformed, ["26.5"], 90001)

    def test_non_list_response_fails_closed(self):
        with self.assertRaisesRegex(RuntimeError, "unexpected game-version inventory"):
            resolve_game_version_ids({"versions": self.versions}, ["26.4"], 90001)


if __name__ == "__main__":
    unittest.main()
