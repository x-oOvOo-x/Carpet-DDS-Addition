/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.beaconchunkrange;

import carpetddsaddition.generated.DDSRules;
import net.minecraft.world.phys.AABB;

public final class BeaconChunkRange {
    private static final int CHUNK_SIZE = 16;
    private static final int EXTRA_BLOCKS = 8;

    private BeaconChunkRange() {}

    /**
     * Replaces only the effect-area expansion; other vanilla beacon behavior is untouched.
     * 仅替换效果范围扩展，原版信标的其他行为保持不变。
     */
    public static AABB effectBox(AABB vanillaInflatedBox, double expandX, double expandY, double expandZ) {
        if (!DDSRules.beaconChunkRange()) {
            return vanillaInflatedBox.expandTowards(expandX, expandY, expandZ);
        }
        return chunkAlignedEffectBox(vanillaInflatedBox, expandY);
    }

    static AABB chunkAlignedEffectBox(AABB vanillaInflatedBox, double expandY) {
        int level = beaconLevel(vanillaInflatedBox);
        int blockX = (int) Math.floor((vanillaInflatedBox.minX + vanillaInflatedBox.maxX) * 0.5D);
        int blockZ = (int) Math.floor((vanillaInflatedBox.minZ + vanillaInflatedBox.maxZ) * 0.5D);
        int chunkX = Math.floorDiv(blockX, CHUNK_SIZE);
        int chunkZ = Math.floorDiv(blockZ, CHUNK_SIZE);
        int chunkRadius = level - 1;

        double minX = (chunkX - chunkRadius) * (double) CHUNK_SIZE - EXTRA_BLOCKS;
        double maxX = (chunkX + chunkRadius + 1) * (double) CHUNK_SIZE + EXTRA_BLOCKS;
        double minZ = (chunkZ - chunkRadius) * (double) CHUNK_SIZE - EXTRA_BLOCKS;
        double maxZ = (chunkZ + chunkRadius + 1) * (double) CHUNK_SIZE + EXTRA_BLOCKS;
        double verticalSpan = Math.abs(expandY);

        return new AABB(
                minX, vanillaInflatedBox.minY - verticalSpan, minZ,
                maxX, vanillaInflatedBox.maxY + verticalSpan, maxZ
        );
    }

    static int beaconLevel(AABB vanillaInflatedBox) {
        // Vanilla inflates a one-block-wide box by (level * 10 + 10) blocks.
        // 原版将宽度为一格的方框向外扩展 (等级 * 10 + 10) 格。
        double vanillaRange = (vanillaInflatedBox.maxX - vanillaInflatedBox.minX - 1.0D) * 0.5D;
        int level = (int) Math.round((vanillaRange - 10.0D) / 10.0D);
        return Math.max(1, Math.min(4, level));
    }
}
