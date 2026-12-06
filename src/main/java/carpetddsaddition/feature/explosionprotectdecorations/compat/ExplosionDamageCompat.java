/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.explosionprotectdecorations.compat;

//#if MC >= 11904
//$$ import net.minecraft.tags.DamageTypeTags;
//#endif
import net.minecraft.world.damagesource.DamageSource;

public final class ExplosionDamageCompat {
    private ExplosionDamageCompat() {}

    public static boolean isExplosion(DamageSource source) {
        //#if MC >= 11904
        //$$ return source.is(DamageTypeTags.IS_EXPLOSION);
        //#else
        return source.isExplosion();
        //#endif
    }
}
