/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.network;

import org.spongepowered.asm.mixin.Mixin;
//#if MC >= 12002
//$$ import carpetddsaddition.network.DdsProtocol;
//$$ import carpetddsaddition.network.XtpTransport;
//$$ import net.minecraft.network.FriendlyByteBuf;
//$$ import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
//$$ import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//$$ import net.minecraft.resources.ResourceLocation;
//#else
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
//#endif
//#if MC >= 12002 && MC <= 260300
//$$ import org.spongepowered.asm.mixin.injection.At;
//#endif
//#if MC >= 12002 && MC < 12006
//$$ import org.spongepowered.asm.mixin.Final;
//$$ import org.spongepowered.asm.mixin.Mutable;
//$$ import org.spongepowered.asm.mixin.Shadow;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//$$ import java.util.Collections;
//$$ import java.util.LinkedHashMap;
//$$ import java.util.Map;
//#endif
//#if MC >= 12006 && MC <= 260300
//$$ import org.spongepowered.asm.mixin.injection.ModifyArg;
//$$ import java.util.ArrayList;
//$$ import java.util.Collections;
//$$ import java.util.List;
//#endif
// Registers DDS clientbound decoders without replacing other codecs.
// 注册 DDS 客户端入站解码器，不替换其他协议。

@Mixin(ClientboundCustomPayloadPacket.class)
public abstract class ClientboundCustomPayloadPacketMixin {
    //#if MC >= 12002 && MC < 12006
    //$$ @Mutable @Shadow @Final
    //$$ private static Map<ResourceLocation, FriendlyByteBuf.Reader<? extends CustomPacketPayload>> KNOWN_TYPES;
    //$$
    //$$ @Inject(method = "<clinit>", at = @At("RETURN"))
    //$$ private static void dds$registerClientboundReader(CallbackInfo ci) {
    //$$     Map<ResourceLocation, FriendlyByteBuf.Reader<? extends CustomPacketPayload>> copy = new LinkedHashMap<>(KNOWN_TYPES);
    //$$     copy.put(DdsProtocol.CHANNEL, DdsProtocol.Payload::new);
    //$$     copy.put(XtpTransport.CHANNEL, XtpTransport.Payload::new);
    //$$     KNOWN_TYPES = Collections.unmodifiableMap(copy);
    //$$ }
    //#endif
    //#if MC >= 12006 && MC <= 260300
    //$$ @ModifyArg(
    //$$         method = "<clinit>",
    //$$         at = @At(value = "INVOKE", target =
    //$$                 "Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;codec("
    //$$                 + "Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload$FallbackProvider;"
    //$$                 + "Ljava/util/List;)Lnet/minecraft/network/codec/StreamCodec;")
    //$$ )
    //$$ private static List<?> dds$registerClientboundCodec(List<CustomPacketPayload.TypeAndCodec<?, ?>> codecs) {
    //$$     List<CustomPacketPayload.TypeAndCodec<?, ?>> copy = new ArrayList<>(codecs);
    //$$     copy.add(new CustomPacketPayload.TypeAndCodec<>(DdsProtocol.Payload.TYPE, DdsProtocol.Payload.CODEC));
    //$$     copy.add(new CustomPacketPayload.TypeAndCodec<>(XtpTransport.Payload.TYPE, XtpTransport.Payload.CODEC));
    //$$     return Collections.unmodifiableList(copy);
    //$$ }
    //#endif
}
