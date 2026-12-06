/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.explosionnoblockdamage.compat;

import net.minecraft.world.entity.Entity;
//#if MC >= 260200
//$$ import net.minecraft.world.entity.monster.cubemob.SulfurCube;
//#endif

/** Version-specific check for the 26.2+ sulfur cube explosion source.
 *  隔离 26.2 及以上硫磺史莱姆的实体类型。 */
public final class SulfurCubeSource {
    private SulfurCubeSource() {}

    public static boolean matches(Entity entity) {
        //#if MC >= 260200
        //$$ return entity instanceof SulfurCube;
        //#else
        return false;
        //#endif
    }
}
