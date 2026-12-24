/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.enhancednametag;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

//#if MC >= 11904
//$$ import carpetddsaddition.feature.enhancednametag.compat.EnhancedNameTagInteractionCompat;
//$$ import net.minecraft.network.chat.Component;
//$$ import net.minecraft.world.item.NameTagItem;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.ModifyArg;
//#endif

//#if MC >= 11904
//$$ // Format only the vanilla name argument; preserve validation, persistence and consumption.
//$$ // 仅格式化原版名称参数，保留目标校验、实体持久化和物品消耗。
//$$ @Mixin(NameTagItem.class)
//#else
@Pseudo
@Mixin(targets = "net.minecraft.world.entity.Display")
//#endif
public abstract class NameTagItemMixin {
    //#if MC >= 11904
    //$$ @ModifyArg(method = "interactLivingEntity", at = @At(value = "INVOKE",
    //$$         target = "Lnet/minecraft/world/entity/LivingEntity;setCustomName(Lnet/minecraft/network/chat/Component;)V"),
    //$$         index = 0, require = 1, allow = 1)
    //$$ private Component carpetDDSAddition$formatEntityName(Component name) {
    //$$     return EnhancedNameTagInteractionCompat.formatEntityName(name);
    //$$ }
    //#endif
}
