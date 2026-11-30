package com.trialbyhammer.registry;

import com.trialbyhammer.TrialByHammer;
import com.trialbyhammer.item.BladeData;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * 数据组件注册表。
 *
 * <p>1.21 起物品自定义数据走 DataComponents，不再直接写 NBT。
 * 好处是有类型、有 Codec、能自动同步。</p>
 */
public final class ModComponents {

    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, TrialByHammer.MOD_ID);

    /** 工件数据：位置、温度、材料。 */
    public static final Supplier<DataComponentType<BladeData>> BLADE_DATA =
            COMPONENTS.registerComponentType("blade_data", builder -> builder
                    .persistent(BladeData.CODEC)
                    .networkSynchronized(BladeData.STREAM_CODEC));

    private ModComponents() {
    }
}
