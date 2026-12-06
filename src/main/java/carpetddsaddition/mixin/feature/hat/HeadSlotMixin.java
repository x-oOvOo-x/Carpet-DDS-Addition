/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.hat;

import carpetddsaddition.feature.hat.Hat;
import carpetddsaddition.feature.hat.compat.HatSlotCompat;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//#if MC >= 12100
//$$ import net.minecraft.world.entity.LivingEntity;
//$$ import org.spongepowered.asm.mixin.Final;
//$$ import org.spongepowered.asm.mixin.Shadow;
//#else
import net.minecraft.world.entity.player.Inventory;
//#endif

/**
 * Alters only the vanilla armor slot's insertion predicate, not its transfers.
 * 仅修改原版装备槽的放入判定，不接管物品转移。
 */
//#if MC >= 12100
//$$ @Mixin(targets = "net.minecraft.world.inventory.ArmorSlot")
//#else
@Mixin(targets = "net.minecraft.world.inventory.InventoryMenu$1")
//#endif
public abstract class HeadSlotMixin {
    //#if MC >= 12100
    //$$ @Shadow @Final private LivingEntity owner;
    //#endif

    @Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
    private void dds$allowHat(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        Slot slot = (Slot) (Object) this;
        //#if MC >= 12100
        //$$ if (!HatSlotCompat.applies(owner, slot)) return;
        //#else
        if (!(slot.container instanceof Inventory)) return;
        if (!HatSlotCompat.applies(((Inventory) slot.container).player, slot)) return;
        //#endif
        cir.setReturnValue(Hat.canWear(stack));
    }
}
