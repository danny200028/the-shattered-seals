package com.shatteredseals.blocks;

import com.mojang.serialization.MapCodec;
import com.shatteredseals.ShatteredSeals;
import com.shatteredseals.blocks.entity.XpCollectorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A chunk-bound XP bank. Empty-hand right-click releases the stored XP as
 * normal orbs so vanilla pickup and Mending behaviour are preserved.
 */
public final class XpCollectorBlock extends BaseEntityBlock {
    public static final MapCodec<XpCollectorBlock> CODEC = simpleCodec(XpCollectorBlock::new);

    public XpCollectorBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new XpCollectorBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return createTickerHelper(type, ShatteredSeals.XP_COLLECTOR_BLOCK_ENTITY.get(),
            XpCollectorBlockEntity::tick);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (!(player instanceof ServerPlayer serverPlayer)
                || !(level.getBlockEntity(pos) instanceof XpCollectorBlockEntity collector)) {
            return InteractionResult.PASS;
        }

        int withdrawn = collector.withdrawAll();
        if (withdrawn <= 0) {
            serverPlayer.displayClientMessage(
                Component.translatable("message.shatteredseals.xp_collector.empty"), true);
        } else {
            // Spawn ordinary XP orbs at the player instead of directly adding
            // points. This keeps vanilla Mending pickup behaviour intact.
            ExperienceOrb.award(serverPlayer.serverLevel(), serverPlayer.position(), withdrawn);
            serverPlayer.displayClientMessage(
                Component.translatable("message.shatteredseals.xp_collector.withdrawn", withdrawn), true);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(
            BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel serverLevel
                && level.getBlockEntity(pos) instanceof XpCollectorBlockEntity collector) {
            int stored = collector.withdrawAll();
            if (stored > 0) {
                ExperienceOrb.award(serverLevel, Vec3.atCenterOf(pos), stored);
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}
