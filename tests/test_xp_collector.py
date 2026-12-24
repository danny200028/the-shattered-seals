"""Regression checks for the chunk-bound XP Collector feature."""
import json
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MAIN = (ROOT / "src/main/java/com/shatteredseals/ShatteredSeals.java").read_text()
BLOCK = (ROOT / "src/main/java/com/shatteredseals/blocks/XpCollectorBlock.java").read_text()
ENTITY = (ROOT / "src/main/java/com/shatteredseals/blocks/entity/XpCollectorBlockEntity.java").read_text()
GAMETEST = (ROOT / "src/main/java/com/shatteredseals/diagnostics/XpCollectorGameTests.java").read_text()


class XpCollectorTests(unittest.TestCase):
    def test_block_and_block_entity_are_registered(self):
        self.assertIn('BLOCKS.register("xp_collector"', MAIN)
        self.assertIn('BLOCK_ENTITY_TYPES.register("xp_collector"', MAIN)
        self.assertIn('ITEMS.register("xp_collector"', MAIN)
        self.assertIn("BLOCKS.register(modBus)", MAIN)
        self.assertIn("BLOCK_ENTITY_TYPES.register(modBus)", MAIN)

    def test_collection_is_chunk_bounded_and_runs_once_per_second(self):
        self.assertIn("COLLECTION_INTERVAL_TICKS = 20L", ENTITY)
        self.assertIn("level.getMinBuildHeight()", ENTITY)
        self.assertIn("level.getMaxBuildHeight()", ENTITY)
        self.assertIn("isInSameChunk(collectorPos, orb.blockPosition())", ENTITY)
        self.assertIn("collectorPos.getX() >> 4", ENTITY)
        self.assertIn("collectorPos.getZ() >> 4", ENTITY)
        self.assertIn("helper.runAfterDelay(25", GAMETEST)

    def test_storage_is_bounded_persistent_and_withdrawable(self):
        self.assertIn("MAX_STORED_XP = 10_000", ENTITY)
        self.assertIn('tag.putInt(STORED_XP_TAG, storedXp)', ENTITY)
        self.assertIn("tag.getInt(STORED_XP_TAG)", ENTITY)
        self.assertIn("int withdrawAll()", ENTITY)
        self.assertIn("ExperienceOrb.award(serverPlayer.serverLevel(), serverPlayer.position(), withdrawn)", BLOCK)
        self.assertIn("Mending pickup behaviour", BLOCK)

    def test_breaking_block_returns_bank_to_world(self):
        self.assertIn("ExperienceOrb.award(serverLevel, Vec3.atCenterOf(pos), stored)", BLOCK)
        self.assertIn("breakingCollectorReleasesStoredXpAsOrbs", GAMETEST)

    def test_recipe_advancement_and_resources_are_valid(self):
        recipe = json.loads((ROOT / "src/main/resources/data/shatteredseals/recipe/xp_collector.json").read_text())
        loot = json.loads((ROOT / "src/main/resources/data/shatteredseals/loot_table/blocks/xp_collector.json").read_text())
        state = json.loads((ROOT / "src/main/resources/assets/shatteredseals/blockstates/xp_collector.json").read_text())
        advancement = json.loads((ROOT / "src/main/resources/data/shatteredseals/advancement/recipes/misc/xp_collector.json").read_text())
        self.assertEqual(recipe["result"]["id"], "shatteredseals:xp_collector")
        self.assertEqual(loot["pools"][0]["entries"][0]["name"], "shatteredseals:xp_collector")
        self.assertEqual(state["variants"][""]["model"], "shatteredseals:block/xp_collector")
        self.assertEqual(advancement["rewards"]["recipes"], ["shatteredseals:xp_collector"])
        for name in (
            "collectsAcrossItsChunkAndWithdrawsExactXp",
            "respectsChunkBoundaryAndStorageCapacity",
            "storedXpSurvivesBlockEntitySaveAndReload",
            "breakingCollectorReleasesStoredXpAsOrbs",
        ):
            self.assertIn(name, GAMETEST)


if __name__ == "__main__":
    unittest.main()
