package com.trialbyhammer.item;

import com.trialbyhammer.mpm.MpmBlade;

/**
 * 工件物品：把粒子云从一个方块搬到另一个方块。
 *
 * <p>它本身不做任何模拟。所有数据都在 {@link BladeData} 里。</p>
 */
public class BladeItem extends net.minecraft.world.item.Item {

    public BladeItem(Properties properties) {
        super(properties);
    }

    /** 从方块实体里打包一份数据。 */
    public static BladeData extract(MpmBlade blade) {
        byte[] positions = new byte[MpmBlade.COUNT * BladeData.BYTES_PER_PARTICLE];

        double sumTemp = 0.0;
        for (int i = 0; i < MpmBlade.COUNT; i++) {
            putShort(positions, i * 6, blade.x(i));
            putShort(positions, i * 6 + 2, blade.y(i));
            putShort(positions, i * 6 + 4, blade.z(i));
            sumTemp += blade.temperature(i);
        }

        float avgTemp = (float) (sumTemp / MpmBlade.COUNT);
        int material = blade.material(0);

        return new BladeData(positions, avgTemp, material);
    }

    /** 把数据写回方块实体的粒子云。 */
    public static void apply(BladeData data, MpmBlade blade) {
        if (data.isEmpty()) {
            return;
        }
        int count = Math.min(MpmBlade.COUNT, data.particleCount());
        byte[] pos = data.positions();

        for (int i = 0; i < count; i++) {
            blade.setPosition(i,
                    unpackShort(pos, i * 6),
                    unpackShort(pos, i * 6 + 2),
                    unpackShort(pos, i * 6 + 4));
            blade.setTemperature(i, data.temperature());
        }
    }

    // 和 MpmBlade 用同一套量化范围
    private static final float SAVE_MIN = -0.5F;
    private static final float SAVE_RANGE = 2.0F;

    private static void putShort(byte[] out, int offset, float v) {
        float t = (v - SAVE_MIN) / SAVE_RANGE;
        int q = Math.max(0, Math.min(65535, Math.round(t * 65535.0F)));
        out[offset] = (byte) (q >> 8);
        out[offset + 1] = (byte) q;
    }

    private static float unpackShort(byte[] in, int offset) {
        int q = ((in[offset] & 0xFF) << 8) | (in[offset + 1] & 0xFF);
        return SAVE_MIN + (q / 65535.0F) * SAVE_RANGE;
    }
}
