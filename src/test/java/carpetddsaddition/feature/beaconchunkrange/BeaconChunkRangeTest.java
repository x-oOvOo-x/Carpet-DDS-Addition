/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.beaconchunkrange;

import net.minecraft.world.phys.AABB;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class BeaconChunkRangeTest {
    @Test
    void beaconLevelsMapToExpectedWidths() {
        for (int level = 1; level <= 4; level++) {
            AABB vanilla = vanillaInflatedBox(1, 64, 1, level);
            AABB box = BeaconChunkRange.chunkAlignedEffectBox(vanilla, 384.0D);
            assertEquals(level, BeaconChunkRange.beaconLevel(vanilla));
            assertEquals(level * 32.0D, box.maxX - box.minX, 0.0D);
            assertEquals(level * 32.0D, box.maxZ - box.minZ, 0.0D);
        }
    }

    @Test
    void rangeUsesContainingChunkAndHandlesNegativeCoordinates() {
        AABB positive = BeaconChunkRange.chunkAlignedEffectBox(vanillaInflatedBox(31, 64, 0, 2), 384.0D);
        assertEquals(-8.0D, positive.minX, 0.0D);
        assertEquals(56.0D, positive.maxX, 0.0D);
        assertEquals(-24.0D, positive.minZ, 0.0D);
        assertEquals(40.0D, positive.maxZ, 0.0D);

        AABB negative = BeaconChunkRange.chunkAlignedEffectBox(vanillaInflatedBox(-1, 64, -17, 1), 384.0D);
        assertEquals(-24.0D, negative.minX, 0.0D);
        assertEquals(8.0D, negative.maxX, 0.0D);
        assertEquals(-40.0D, negative.minZ, 0.0D);
        assertEquals(-8.0D, negative.maxZ, 0.0D);
    }

    @Test
    void movingBeaconWithinOneChunkPreservesAreaButCrossingBorderMovesIt() {
        AABB first = BeaconChunkRange.chunkAlignedEffectBox(vanillaInflatedBox(0, 64, 15, 3), 384.0D);
        AABB last = BeaconChunkRange.chunkAlignedEffectBox(vanillaInflatedBox(15, 64, 0, 3), 384.0D);
        AABB next = BeaconChunkRange.chunkAlignedEffectBox(vanillaInflatedBox(16, 64, 0, 3), 384.0D);
        assertEquals(first.minX, last.minX, 0.0D);
        assertEquals(first.maxZ, last.maxZ, 0.0D);
        assertEquals(last.minX + 16.0D, next.minX, 0.0D);
        assertEquals(last.maxX + 16.0D, next.maxX, 0.0D);

        AABB previous = BeaconChunkRange.chunkAlignedEffectBox(vanillaInflatedBox(-1, 64, 0, 3), 384.0D);
        assertEquals(last.minX - 16.0D, previous.minX, 0.0D);
    }

    @Test
    void rangeCoversWholeWorldHeightAtBothBuildLimits() {
        for (int[] limits : new int[][] {{-64, 320}, {0, 256}}) {
            double span = limits[1] - limits[0];
            for (int y : new int[] {limits[0], limits[1] - 1}) {
                AABB box = BeaconChunkRange.chunkAlignedEffectBox(vanillaInflatedBox(0, y, 0, 4), span);
                assertTrue(box.minY <= limits[0]);
                assertTrue(box.maxY >= limits[1]);
            }
        }
    }

    private static AABB vanillaInflatedBox(int x, int y, int z, int level) {
        double range = level * 10.0D + 10.0D;
        return new AABB(
                x - range, y - range, z - range,
                x + 1.0D + range, y + 1.0D + range, z + 1.0D + range
        );
    }
}
