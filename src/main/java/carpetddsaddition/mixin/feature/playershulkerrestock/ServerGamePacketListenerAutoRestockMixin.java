/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.playershulkerrestock;

//#if MC >= 11404 && MC <= 260401
import carpetddsaddition.feature.playershulkerrestock.PlayerShulkerRestock;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
//#if MC >= 11700 && MC < 260102
//$$ import net.minecraft.world.phys.Vec3;
//$$ import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//$$ import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//#else
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#endif

// Restock around server-side entity interaction callbacks only.
// 仅在服务端实体交互回调前后执行自动补货。
// Attack actions are deliberately excluded.
// 明确排除攻击操作。
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerAutoRestockMixin {
    @Shadow public ServerPlayer player;
//
//#if MC >= 260102
//$$     @Unique private PlayerShulkerRestock.Snapshot dds$pendingEntityInteraction;
//$$ //
//$$     @Inject(method = "handleInteract", at = @At("HEAD"))
//$$     private void dds$beforeEntityInteraction(ServerboundInteractPacket packet, CallbackInfo ci) {
//$$         dds$pendingEntityInteraction = PlayerShulkerRestock.capture(player, packet.hand());
//$$     }
//$$ //
//$$     @Inject(method = "handleInteract", at = @At("RETURN"))
//$$     private void dds$afterEntityInteraction(ServerboundInteractPacket packet, CallbackInfo ci) {
//$$         PlayerShulkerRestock.completeImmediate(dds$pendingEntityInteraction);
//$$         dds$pendingEntityInteraction = null;
//$$     }
//#elseif MC >= 11700
//$$     @WrapOperation(
//$$             method = "handleInteract",
//$$             at = @At(
//$$                     value = "INVOKE",
//$$                     target = "Lnet/minecraft/network/protocol/game/ServerboundInteractPacket;dispatch(Lnet/minecraft/network/protocol/game/ServerboundInteractPacket$Handler;)V"
//$$             )
//$$     )
//$$     private void dds$restockAfterEntityInteraction(ServerboundInteractPacket packet,
//$$                                                    ServerboundInteractPacket.Handler handler,
//$$                                                    Operation<Void> original) {
//$$         original.call(packet, new ServerboundInteractPacket.Handler() {
//$$             @Override
//$$             public void onInteraction(InteractionHand hand) {
//$$                 PlayerShulkerRestock.Snapshot before = PlayerShulkerRestock.capture(player, hand);
//$$                 handler.onInteraction(hand);
//$$                 PlayerShulkerRestock.completeImmediate(before);
//$$             }
//$$ //
//$$             @Override
//$$             public void onInteraction(InteractionHand hand, Vec3 location) {
//$$                 PlayerShulkerRestock.Snapshot before = PlayerShulkerRestock.capture(player, hand);
//$$                 handler.onInteraction(hand, location);
//$$                 PlayerShulkerRestock.completeImmediate(before);
//$$             }
//$$ //
//$$             @Override
//$$             public void onAttack() {
//$$                 handler.onAttack();
//$$             }
//$$         });
//$$     }
//#else
    @Unique private PlayerShulkerRestock.Snapshot dds$pendingEntityInteraction;
//
    @Inject(method = "handleInteract", at = @At("HEAD"))
    private void dds$beforeEntityInteraction(ServerboundInteractPacket packet, CallbackInfo ci) {
        if (packet.getAction() == ServerboundInteractPacket.Action.ATTACK) {
            dds$pendingEntityInteraction = null;
            return;
        }
        dds$pendingEntityInteraction = PlayerShulkerRestock.capture(player, packet.getHand());
    }
//
    @Inject(method = "handleInteract", at = @At("RETURN"))
    private void dds$afterEntityInteraction(ServerboundInteractPacket packet, CallbackInfo ci) {
        PlayerShulkerRestock.completeImmediate(dds$pendingEntityInteraction);
        dds$pendingEntityInteraction = null;
    }
//#endif
}
//#else
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.Pseudo;
//$$
//$$ @Pseudo
//$$ @Mixin(targets = "carpetddsaddition.disabled.PlayerShulkerRestockEntityInteractionTarget")
//$$ public abstract class ServerGamePacketListenerAutoRestockMixin {}
//#endif
