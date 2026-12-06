/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.beaconchunkrange;

import carpetddsaddition.feature.beaconchunkrange.BeaconChunkRange;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BeaconBlockEntity.class)
public abstract class BeaconBlockEntityMixin {
    @Redirect(
            method = "applyEffects",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/phys/AABB;expandTowards(DDD)Lnet/minecraft/world/phys/AABB;"
            )
    )
    //#if MC >= 11700
    //$$ private static AABB carpetDDSAddition$beaconChunkRange(AABB box, double x, double y, double z) {
    //#else
    private AABB carpetDDSAddition$beaconChunkRange(AABB box, double x, double y, double z) {
    //#endif
        return BeaconChunkRange.effectBox(box, x, y, z);
    }
}
