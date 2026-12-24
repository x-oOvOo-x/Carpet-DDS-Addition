/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.fakeplayerdistance;

//#if MC >= 12111 && MC <= 260401
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceMessages;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceSpawnFeedback;
//$$ import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//$$ import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//$$ import net.minecraft.network.Connection;
//$$ import net.minecraft.network.chat.Component;
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import net.minecraft.server.network.CommonListenerCookie;
//$$ import net.minecraft.server.players.PlayerList;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.injection.At;
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#endif

/** Decorates only the join broadcast, with the original joining player argument.
 * 仅扩展加入游戏广播，直接使用方法的玩家参数。
 */
//#if MC >= 12111 && MC <= 260401
//$$ @Mixin(PlayerList.class)
//$$ public abstract class PlayerListJoinMessageMixin {
//$$     @WrapOperation(method = "placeNewPlayer",
//$$             at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemMessage(Lnet/minecraft/network/chat/Component;Z)V"),
//$$             require = 0)
//$$     private void dds$decorateJoin(PlayerList list, Component message, boolean overlay,
//$$                                   Operation<Void> original, Connection connection,
//$$                                   ServerPlayer player, CommonListenerCookie cookie) {
//$$         Component decorated = FakePlayerDistanceMessages.decorateJoin(message, player, list.getServer());
//$$         original.call(list, decorated, overlay);
//$$         if (decorated != message) FakePlayerDistanceSpawnFeedback.markJoinDecorated(list.getServer(), player);
//$$     }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.FakePlayerDistanceJoinMessage")
public abstract class PlayerListJoinMessageMixin {}
//#endif
