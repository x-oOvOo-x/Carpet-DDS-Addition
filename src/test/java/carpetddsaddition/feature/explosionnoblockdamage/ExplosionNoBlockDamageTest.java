/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 */
package carpetddsaddition.feature.explosionnoblockdamage;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

final class ExplosionNoBlockDamageTest {
    @Test
    void newExplosionSourcesHaveDistinctFlagsAndAppearInAll() {
        int bed = ExplosionNoBlockDamage.parse("bed");
        int anchor = ExplosionNoBlockDamage.parse("respawn_anchor");
        int sulfur = ExplosionNoBlockDamage.parse("sulfur_cube");

        assertNotEquals(0, bed);
        assertNotEquals(0, anchor);
        assertNotEquals(0, sulfur);
        assertEquals(bed | anchor | sulfur, ExplosionNoBlockDamage.parse("bed,respawn_anchor,sulfur_cube"));
        assertEquals(1023, ExplosionNoBlockDamage.parse("all"));
    }

    @Test
    void invalidCombinationsFailClosed() {
        assertEquals(0, ExplosionNoBlockDamage.parse("none"));
        assertEquals(0, ExplosionNoBlockDamage.parse("bed,"));
        assertEquals(0, ExplosionNoBlockDamage.parse("bed,unknown"));
    }
}
