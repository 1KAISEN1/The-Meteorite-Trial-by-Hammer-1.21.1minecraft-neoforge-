package com.trialbyhammer.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * 工件的可搬运数据：粒子位置 + 温度 + 材料。
 *
 * <p>工件必须能拿在手里，才能在加热炉和铁砧之间移动。
 * 这里只存"搬得动"的最小集合：</p>
 * <ul>
 *   <li>位置：量化成 byte[]，和方块存档用同一套格式</li>
 *   <li>温度：平均值，不是每粒子（搬运时够用）</li>
 *   <li>材料：主体材料 ID</li>
 * </ul>
 *
 * <p>形变矩阵不搬运。放上铁砧时重置为单位阵——
 * 位置已经包含了塑性变形的结果，不需要额外历史。</p>
 */
public record BladeData(
        byte[] positions,
        float temperature,
        int material
) {

    /** 每种粒子的字节数（3 个 16 位坐标）。 */
    public static final int BYTES_PER_PARTICLE = 6;

    /** byte[] 的 codec：1.21 没有现成的，用 ByteBuffer 转一道。 */
    public static final Codec<byte[]> BYTE_ARRAY_CODEC = Codec.BYTE_BUFFER.xmap(
            buffer -> {
                byte[] out = new byte[buffer.remaining()];
                buffer.get(out);
                return out;
            },
            bytes -> java.nio.ByteBuffer.wrap(bytes));

    public static final Codec<BladeData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BYTE_ARRAY_CODEC.fieldOf("pos").forGetter(BladeData::positions),
            Codec.FLOAT.fieldOf("temp").forGetter(BladeData::temperature),
            Codec.INT.fieldOf("mat").forGetter(BladeData::material)
    ).apply(instance, BladeData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, BladeData> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BYTE_ARRAY, BladeData::positions,
                    ByteBufCodecs.FLOAT, BladeData::temperature,
                    ByteBufCodecs.VAR_INT, BladeData::material,
                    BladeData::new);

    /** 空工件：没有数据，放上铁砧时生成默认形状。 */
    public static BladeData empty() {
        return new BladeData(new byte[0], 20.0F, 2);
    }

    public boolean isEmpty() {
        return positions.length == 0;
    }

    /** 粒子数，用于校验。 */
    public int particleCount() {
        return positions.length / BYTES_PER_PARTICLE;
    }
}
