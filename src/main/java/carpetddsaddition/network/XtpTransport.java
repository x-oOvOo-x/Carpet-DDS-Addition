/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 */
package carpetddsaddition.network;

//#if MC >= 11601 && MC <= 260300
//$$ import carpetddsaddition.CarpetDDSAddition;
//$$ import net.minecraft.network.FriendlyByteBuf;
//#if MC >= 12002
//$$ import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//#endif
//#if MC >= 12006
//$$ import net.minecraft.network.codec.StreamCodec;
//#endif
//#if MC >= 12111
//$$ import net.minecraft.resources.Identifier;
//#else
//$$ import net.minecraft.resources.ResourceLocation;
//#endif
//#endif

/** Fixed-size binary proxy-to-CDA channel; not part of the client DDS protocol. */
public final class XtpTransport {
    private XtpTransport() {}
    //#if MC >= 11601 && MC <= 260300
    //#if MC >= 12111
    //$$ public static final Identifier CHANNEL = Identifier.fromNamespaceAndPath("ddsmanager", "xtp");
    //#elseif MC >= 12101
    //$$ public static final ResourceLocation CHANNEL = ResourceLocation.fromNamespaceAndPath("ddsmanager", "xtp");
    //#else
    //$$ public static final ResourceLocation CHANNEL = new ResourceLocation("ddsmanager", "xtp");
    //#endif
    //$$
    //#if MC >= 12002
    //$$ public static final class Payload implements CustomPacketPayload {
    //#else
    //$$ public static final class Payload {
    //#endif
        //#if MC >= 12006
        //$$ public static final Type<Payload> TYPE = new Type<>(CHANNEL);
        //$$ public static final StreamCodec<FriendlyByteBuf, Payload> CODEC = CustomPacketPayload.codec(Payload::write, Payload::new);
        //#endif
    //$$     private final byte[] bytes;
    //$$     public Payload(byte[] bytes) {
    //$$         if (bytes == null || bytes.length > 128) throw new IllegalArgumentException("Invalid XTP packet length");
    //$$         this.bytes = bytes.clone();
    //$$     }
    //$$     public Payload(FriendlyByteBuf buf) {
    //$$         int size = buf.readableBytes();
    //$$         if (size > 128) throw new IllegalArgumentException("Oversized XTP packet");
    //$$         bytes = new byte[size];
    //$$         buf.readBytes(bytes);
    //$$     }
    //$$     public byte[] bytes() { return bytes.clone(); }
        //#if MC >= 12006
        //$$ private void write(FriendlyByteBuf buf) { buf.writeBytes(bytes); }
        //$$ @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        //#elseif MC >= 12002
        //$$ @Override public void write(FriendlyByteBuf buf) { buf.writeBytes(bytes); }
        //$$ @Override public ResourceLocation id() { return CHANNEL; }
        //#else
        //$$ public void write(FriendlyByteBuf buf) { buf.writeBytes(bytes); }
        //#endif
    //$$ }
    //#endif
}
