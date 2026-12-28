from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "src/main/resources/data/shatteredseals/function"

class SovereignFusionTests(unittest.TestCase):
    def read(self, name):
        return (DATA / "sovereign" / name).read_text(encoding="utf-8")

    def test_fusion_checks_all_six_exact_ascended_identities(self):
        validate = self.read("fuse_validate.mcfunction")
        for weapon in ("emberbound", "kings_fang", "wardens_oath",
                       "starfall", "gravekeeper", "kings_bane"):
            self.assertIn(f'ss_weapon:"{weapon}",ss_tier:"ascended"', validate)

    def test_fusion_requires_essence_and_is_world_guarded(self):
        validate = self.read("fuse_validate.mcfunction")
        fuse = self.read("fuse.mcfunction")
        self.assertIn("ss_sovess", validate)
        self.assertIn("ss_sov_world", fuse)
        self.assertIn("#forged ss_sov_world 1", self.read("fuse_commit.mcfunction"))

    def test_failed_validation_does_not_consume_inputs(self):
        validate = self.read("fuse_validate.mcfunction")
        self.assertIn("run tellraw @s", validate)
        self.assertNotIn("] 1", validate)
        self.assertIn("run clear @s", validate)  # count-only checks use maxCount 0

    def test_result_keeps_both_damage_enchantments_and_inherited_identity(self):
        result = self.read("fuse_commit.mcfunction")
        self.assertIn('"minecraft:sharpness":7', result)
        self.assertIn('"minecraft:smite":7', result)
        self.assertIn('ss_weapon:"shattered_sovereign"', result)

if __name__ == "__main__":
    unittest.main()
