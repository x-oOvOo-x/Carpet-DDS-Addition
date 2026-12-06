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
//$$ import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
//$$ import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//$$ import net.minecraft.resources.ResourceLocation;
//#else
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
//#endif
//#if MC >= 12002 && MC <= 260300
//$$ import org.spongepowered.asm.mixin.injection.At;
//#endif
//#if MC <= 11605
import carpetddsaddition.network.ServerboundCustomPayloadPacketAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.gen.Accessor;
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
// Registers DDS serverbound decoders across packet codec versions.
// 跨版本注册 DDS 客户端到服务端消息解码器。

@Mixin(ServerboundCustomPayloadPacket.class)
public abstract class ServerboundCustomPayloadPacketMixin
//#if MC <= 11605
        implements ServerboundCustomPayloadPacketAccess
//#endif
{
    //#if MC <= 11605
    @Override @Accessor("identifier") public abstract ResourceLocation dds$getIdentifier();
    @Override @Accessor("data") public abstract FriendlyByteBuf dds$getData();
    //#endif
    //#if MC >= 12002 && MC < 12006
    //$$ @Mutable @Shadow @Final
    //$$ private static Map<ResourceLocation, FriendlyByteBuf.Reader<? extends CustomPacketPayload>> KNOWN_TYPES;
    //$$
    //$$ @Inject(method = "<clinit>", at = @At("RETURN"))
    //$$ private static void dds$registerServerboundReader(CallbackInfo ci) {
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
    //$$ private static List<?> dds$registerServerboundCodec(List<CustomPacketPayload.TypeAndCodec<?, ?>> codecs) {
    //$$     List<CustomPacketPayload.TypeAndCodec<?, ?>> copy = new ArrayList<>(codecs);
    //$$     copy.add(new CustomPacketPayload.TypeAndCodec<>(DdsProtocol.Payload.TYPE, DdsProtocol.Payload.CODEC));
    //$$     copy.add(new CustomPacketPayload.TypeAndCodec<>(XtpTransport.Payload.TYPE, XtpTransport.Payload.CODEC));
    //$$     return Collections.unmodifiableList(copy);
    //$$ }
    //#endif
}
