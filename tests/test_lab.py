import importlib.util
import json
from pathlib import Path
import sys
import unittest
ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT))
from setup import patched_source, ANCHOR, MARKER
from tools.inspect_ota import table

class LabTest(unittest.TestCase):
    def test_patch_idempotent(self):
        source = "fun example() {\n" + ANCHOR + "\n}"
        result = patched_source(source)
        self.assertIn(MARKER, result)
        self.assertEqual(patched_source(result), result)
    def test_wrong_base(self):
        with self.assertRaises(ValueError): patched_source("different")
        with self.assertRaises(ValueError): patched_source(ANCHOR + "\n" + ANCHOR)
    def test_tables(self):
        data = json.loads((ROOT/"dados-btalk3-plus.json").read_text())["leituras_hex"]
        versions = table(data["FFE0"], 1)
        sizes = table(data["FFF4"])
        self.assertEqual(len(versions), 10)
        self.assertEqual(len(sizes), 9)
        self.assertEqual(sizes[0x2793], 1280 * 1024)
        self.assertEqual(sizes[0x279D], 164 * 1024)
    def test_invalid_table(self):
        with self.assertRaises(ValueError): table("09-01")
    def test_no_flash_or_write_apis(self):
        content = (ROOT/"overlay/VmaxWatchLabDialog.kt").read_text()
        for forbidden in ("newDfuManager(", "setCustomCards(", "deleteCustomCards(", "writeCharacteristic(", ".reset(", ".unbind("):
            self.assertNotIn(forbidden, content)
if __name__ == "__main__": unittest.main()
