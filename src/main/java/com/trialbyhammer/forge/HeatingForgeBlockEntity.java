package com.trialbyhammer.forge;

import com.trialbyhammer.probe.ForgeProbeBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 加热炉的方块实体。
 *
 * <p>点燃后每隔几 tick 扫描周围的锻造台，把它们的工件温度推向目标值。
 * 这是"温度从哪来"的唯一入口。</p>
 */
public class HeatingForgeBlockEntity extends BlockEntity {

    /** 目标温度（°C）。 */
    private static final float TARGET_C = 1000.0F;

    /** 扫描半径（格）。 */
    private static final int RADIUS = 4;

    /** 每 tick 升温比例。温度按指数逼近目标，不会瞬间到顶。 */
    private static final float RATE = 0.02F;

    /** 是否点燃。 */
    private boolean lit = false;

    public HeatingForgeBlockEntity(BlockPos pos, BlockState state) {
        super(com.trialbyhammer.registry.ModBlockEntities.HEATING_FORGE.get(), pos, state);
    }

    public boolean isLit() {
        return lit;
    }

    public void setLit(boolean value) {
        lit = value;
        setChanged();
    }

    /**
     * 每 tick 调用。点燃时加热附近的锻造台。
     */
    public static void tick(Level level, BlockPos pos, BlockState state, HeatingForgeBlockEntity forge) {
        if (!forge.lit || level.isClientSide()) {
            return;
        }

        for (BlockPos p : BlockPos.betweenClosed(
                pos.offset(-RADIUS, -RADIUS, -RADIUS),
                pos.offset(RADIUS, RADIUS, RADIUS))) {
            if (!(level.getBlockEntity(p) instanceof ForgeProbeBlockEntity probe)) {
                continue;
            }
            if (probe.isHot()) {
                continue;
            }
            probe.heatToward(TARGET_C, RATE);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("lit", lit);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lit = tag.getBoolean("lit");
    }
}
