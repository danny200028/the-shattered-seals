package com.shatteredseals.diagnostics;

import com.shatteredseals.ShatteredSeals;
import com.shatteredseals.blocks.entity.XpCollectorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Real server tests for chunk boundaries, storage, persistence and recovery. */
@GameTestHolder(ShatteredSeals.MOD_ID)
@PrefixGameTestTemplate(false)
public final class XpCollectorGameTests {
    private static XpCollectorBlockEntity placeCollector(GameTestHelper helper, BlockPos pos) {
        helper.getLevel().setBlock(pos, ShatteredSeals.XP_COLLECTOR.get().defaultBlockState(), 3);
        BlockEntity entity = helper.getLevel().getBlockEntity(pos);
        return entity instanceof XpCollectorBlockEntity collector ? collector : null;
    }

    @GameTest(template = "smugglers_den", timeoutTicks = 120)
    public static void collectsAcrossItsChunkAndWithdrawsExactXp(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        XpCollectorBlockEntity collector = placeCollector(helper, pos);
        if (collector == null) {
            helper.fail("XP Collector block entity was not created");
            return;
        }

        int minX = (pos.getX() >> 4) << 4;
        int minZ = (pos.getZ() >> 4) << 4;
        ExperienceOrb orb = new ExperienceOrb(helper.getLevel(),
            minX + 15.5D, pos.getY() + 20.0D, minZ + 15.5D, 37);
        helper.getLevel().addFreshEntity(orb);

        // Wait for the real block-entity ticker, rather than calling its
        // collection helper directly. This verifies the placed block works.
        helper.runAfterDelay(45, () -> {
            if (collector.getStoredXp() != 37 || orb.isAlive()) {
                helper.fail("The live collector ticker did not absorb the far-corner orb in its chunk");
                return;
            }

            int withdrawn = collector.withdrawAll();
            if (withdrawn != 37 || collector.getStoredXp() != 0) {
                helper.fail("Withdrawing did not return the exact stored XP points");
                return;
            }
            helper.succeed();
        });
    }

    @GameTest(template = "smugglers_den", timeoutTicks = 80)
    public static void respectsChunkBoundaryAndStorageCapacity(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        XpCollectorBlockEntity collector = placeCollector(helper, pos);
        if (collector == null) {
            helper.fail("XP Collector block entity was not created");
            return;
        }

        BlockPos nextChunk = new BlockPos(pos.getX() + 16, pos.getY(), pos.getZ());
        if (XpCollectorBlockEntity.isInSameChunk(pos, nextChunk)
                || !XpCollectorBlockEntity.isInSameChunk(pos, new BlockPos(pos.getX(), pos.getY() + 100, pos.getZ()))) {
            helper.fail("Chunk membership must include every Y level but exclude the next horizontal chunk");
            return;
        }

        if (!collector.tryStoreXp(XpCollectorBlockEntity.MAX_STORED_XP - 20)) {
            helper.fail("The collector rejected valid XP below its capacity");
            return;
        }
        ExperienceOrb oversized = new ExperienceOrb(helper.getLevel(),
            pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 21);
        helper.getLevel().addFreshEntity(oversized);
        XpCollectorBlockEntity.collectNearbyOrbs(helper.getLevel(), pos, collector);

        if (collector.getStoredXp() != XpCollectorBlockEntity.MAX_STORED_XP - 20 || !oversized.isAlive()) {
            helper.fail("An orb that exceeded remaining capacity must stay in the world");
            return;
        }
        if (collector.tryStoreXp(21) || collector.getStoredXp() != XpCollectorBlockEntity.MAX_STORED_XP - 20) {
            helper.fail("The collector allowed storage beyond its 10,000 XP point cap");
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "smugglers_den", timeoutTicks = 80)
    public static void storedXpSurvivesBlockEntitySaveAndReload(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        XpCollectorBlockEntity collector = placeCollector(helper, pos);
        if (collector == null || !collector.tryStoreXp(456)) {
            helper.fail("Could not prepare XP Collector persistence test");
            return;
        }

        CompoundTag saved = collector.saveWithFullMetadata(helper.getLevel().registryAccess());
        BlockEntity restored = BlockEntity.loadStatic(
            pos, helper.getLevel().getBlockState(pos), saved, helper.getLevel().registryAccess());
        if (!(restored instanceof XpCollectorBlockEntity restoredCollector)
                || restoredCollector.getStoredXp() != 456) {
            helper.fail("Stored XP did not persist through block entity serialization");
            return;
        }
        helper.succeed();
    }

    @GameTest(template = "smugglers_den", timeoutTicks = 80)
    public static void breakingCollectorReleasesStoredXpAsOrbs(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        XpCollectorBlockEntity collector = placeCollector(helper, pos);
        if (collector == null || !collector.tryStoreXp(321)) {
            helper.fail("Could not prepare XP Collector break recovery test");
            return;
        }

        helper.getLevel().setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        AABB nearby = new AABB(
            pos.getX() - 2, pos.getY() - 2, pos.getZ() - 2,
            pos.getX() + 3, pos.getY() + 3, pos.getZ() + 3);
        int released = helper.getLevel().getEntitiesOfClass(ExperienceOrb.class, nearby)
            .stream().mapToInt(ExperienceOrb::getValue).sum();
        if (released != 321) {
            helper.fail("Breaking the collector did not return all banked XP to the world");
            return;
        }
        helper.succeed();
    }
}
