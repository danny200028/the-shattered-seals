package com.shatteredseals.blocks.entity;

import com.shatteredseals.ShatteredSeals;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Stores XP points collected from orbs in the 16x16 column of its own chunk. */
public final class XpCollectorBlockEntity extends BlockEntity {
    public static final int MAX_STORED_XP = 10_000;
    private static final long COLLECTION_INTERVAL_TICKS = 20L;
    private static final String STORED_XP_TAG = "StoredXp";
    private int storedXp;

    public XpCollectorBlockEntity(BlockPos pos, BlockState state) {
        super(ShatteredSeals.XP_COLLECTOR_BLOCK_ENTITY.get(), pos, state);
    }

    public int getStoredXp() {
        return storedXp;
    }

    public boolean isFull() {
        return storedXp >= MAX_STORED_XP;
    }

    /** Stores a positive amount only when the entire orb fits in the remaining capacity. */
    public boolean tryStoreXp(int amount) {
        if (amount <= 0 || amount > MAX_STORED_XP - storedXp) return false;
        storedXp += amount;
        setChanged();
        return true;
    }

    /** Transfers the complete balance to the caller and clears the saved bank. */
    public int withdrawAll() {
        int amount = storedXp;
        if (amount > 0) {
            storedXp = 0;
            setChanged();
        }
        return amount;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, XpCollectorBlockEntity collector) {
        if (level.isClientSide || level.getGameTime() % COLLECTION_INTERVAL_TICKS != 0L || collector.isFull()) {
            return;
        }
        collectNearbyOrbs(level, pos, collector);
    }

    /**
     * Scans only the collector's own 16x16 chunk footprint, from minimum to
     * maximum build height. Orbs that do not fit remain in the world.
     *
     * @return the number of XP points moved into the collector
     */
    public static int collectNearbyOrbs(Level level, BlockPos collectorPos, XpCollectorBlockEntity collector) {
        if (level.isClientSide || collector.isFull()) return 0;

        int minX = (collectorPos.getX() >> 4) << 4;
        int minZ = (collectorPos.getZ() >> 4) << 4;
        AABB chunkBounds = new AABB(
            minX, level.getMinBuildHeight(), minZ,
            minX + 16, level.getMaxBuildHeight(), minZ + 16);

        List<ExperienceOrb> orbs = level.getEntitiesOfClass(ExperienceOrb.class, chunkBounds);
        int collected = 0;
        for (ExperienceOrb orb : orbs) {
            if (!orb.isAlive() || !isInSameChunk(collectorPos, orb.blockPosition())) continue;
            int value = orb.getValue();
            if (value <= 0 || value > MAX_STORED_XP - collector.storedXp) continue;

            collector.storedXp += value;
            collected += value;
            orb.discard();
            if (collector.isFull()) break;
        }

        if (collected > 0) collector.setChanged();
        return collected;
    }

    /** Chunk membership is horizontal; all Y levels in the chunk are included. */
    public static boolean isInSameChunk(BlockPos collectorPos, BlockPos otherPos) {
        return (collectorPos.getX() >> 4) == (otherPos.getX() >> 4)
            && (collectorPos.getZ() >> 4) == (otherPos.getZ() >> 4);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt(STORED_XP_TAG, storedXp);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        storedXp = Math.max(0, Math.min(MAX_STORED_XP, tag.getInt(STORED_XP_TAG)));
    }
}
