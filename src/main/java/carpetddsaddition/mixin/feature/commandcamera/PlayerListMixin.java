/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.commandcamera;

//#if MC >= 11601 && MC <= 260300
//$$ import carpetddsaddition.feature.commandcamera.compat.CommandCameraCompat;
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import net.minecraft.server.players.PlayerList;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#endif

//#if MC >= 11601 && MC <= 260300
//$$ // Preserves camera session state across player disconnects.
//$$ // 玩家断线时保留相机会话状态。
//$$ @Mixin(PlayerList.class)
//$$ public abstract class PlayerListMixin {
//$$     @Inject(method = "remove", at = @At("HEAD"))
//$$     private void carpetDDSAddition$retainCameraOnDisconnect(ServerPlayer player, CallbackInfo ci) {
//$$         CommandCameraCompat.onPlayerDisconnect(player);
//$$     }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.CommandCameraPlayerListTarget")
public abstract class PlayerListMixin {}
//#endif
