package com.trialbyhammer.forge;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import org.jetbrains.annotations.Nullable;

/**
 * 加热炉：给附近铁砧上的工件加热。
 *
 * <p>右键点燃。点燃后，周围 4 格内的锻造台会被持续加热到目标温度。
 * 潜行右键熄灭。</p>
 */
public class HeatingForgeBlock extends BaseEntityBlock {

    public static final MapCodec<HeatingForgeBlock> CODEC = simpleCodec(HeatingForgeBlock::new);

    /** 加热到的目标温度（°C）。 */
    private static final float TARGET_C = 1000.0F;

    /** 加热半径（格）。 */
    private static final int RADIUS = 4;

    public HeatingForgeBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HeatingForgeBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(
            Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        return createTickerHelper(type, com.trialbyhammer.registry.ModBlockEntities.HEATING_FORGE.get(),
                HeatingForgeBlockEntity::tick);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof HeatingForgeBlockEntity forge)) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            forge.setLit(false);
            return InteractionResult.CONSUME;
        }
        forge.setLit(true);
        return InteractionResult.CONSUME;
    }

    /**
     * 手持工件右键：把工件加热到目标温度。
     *
     * <p>这是"把工件拿到炉子边"的动作。加热直接改物品里的温度，
     * 不需要把工件放进方块。</p>
     */
    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(
            net.minecraft.world.item.ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hitResult) {
        if (!(stack.getItem() instanceof com.trialbyhammer.item.BladeItem)) {
            return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!(level.getBlockEntity(pos) instanceof HeatingForgeBlockEntity forge)) {
            return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        forge.setLit(true);

        if (!level.isClientSide()) {
            var data = stack.get(com.trialbyhammer.registry.ModComponents.BLADE_DATA.get());
            if (data != null) {
                float heated = Math.min(TARGET_C, data.temperature() + 250.0F);
                stack.set(com.trialbyhammer.registry.ModComponents.BLADE_DATA.get(),
                        new com.trialbyhammer.item.BladeData(
                                data.positions(), heated, data.material()));
            }
        }
        return net.minecraft.world.ItemInteractionResult.SUCCESS;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        // 点燃时冒烟。纯视觉，不参与物理。
        if (level.getBlockEntity(pos) instanceof HeatingForgeBlockEntity forge && forge.isLit()) {
            level.addParticle(ParticleTypes.SMOKE,
                    pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                    0.0, 0.02, 0.0);
        }
    }
}
