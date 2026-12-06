"""Static regression coverage for the sniffer egg allow-list across pack layouts."""
import json
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
TAG = "sniffer_egg_hatchable.json"


class SnifferEggTagsTest(unittest.TestCase):
    def test_legacy_and_modern_pack_tags_match(self):
        legacy = ROOT / "src/main/resources/data/carpetddsaddition/tags/blocks" / TAG
        modern = ROOT / "src/main/resources/data/carpetddsaddition/tags/block" / TAG
        self.assertEqual(json.loads(legacy.read_text()), json.loads(modern.read_text()))

    def test_optional_pale_moss(self):
        path = ROOT / "src/main/resources/data/carpetddsaddition/tags/block" / TAG
        values = json.loads(path.read_text())["values"]
        self.assertIn("minecraft:moss_block", values)
        self.assertIn({"id": "minecraft:pale_moss_block", "required": False}, values)


if __name__ == "__main__":
    unittest.main()
