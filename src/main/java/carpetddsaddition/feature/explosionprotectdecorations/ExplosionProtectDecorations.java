/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.explosionprotectdecorations;

import carpetddsaddition.feature.explosionprotectdecorations.compat.CushionCompat;
import carpetddsaddition.feature.explosionprotectdecorations.compat.ExplosionDamageCompat;
import carpetddsaddition.generated.DDSRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.Painting;

public final class ExplosionProtectDecorations {
    private ExplosionProtectDecorations() {}

    /** Skip the entire direct explosion interaction for supported decorations. */
    public static boolean shouldIgnoreExplosion(Entity entity) {
        return DDSRules.explosionProtectDecorations()
                && (entity instanceof ItemFrame || entity instanceof Painting
                || entity instanceof ArmorStand || CushionCompat.isCushion(entity));
    }

    public static boolean shouldIgnoreDamage(Entity entity, DamageSource source) {
        return shouldIgnoreExplosion(entity) && ExplosionDamageCompat.isExplosion(source);
    }
}
