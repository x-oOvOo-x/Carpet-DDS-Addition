/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 */
package carpetddsaddition.network;

//#if MC >= 11601 && MC <= 260401
//$$ import carpetddsaddition.feature.commandcamera.compat.CommandCameraCompat;
//$$ import net.minecraft.server.MinecraftServer;
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import net.minecraft.server.network.ServerGamePacketListenerImpl;
//#if MC >= 12002
//$$ import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
//#else
//$$ import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
//$$ import io.netty.buffer.Unpooled;
//$$ import net.minecraft.network.FriendlyByteBuf;
//#endif
//$$ import java.nio.ByteBuffer;
//$$ import java.util.LinkedHashMap;
//$$ import java.util.Map;
//$$ import java.util.UUID;
//#endif

/**
 * NORMAL or Camera teleport after ordinary backend login (trusted Velocity v2).
 * The proxy must intercept client attempts to send the reserved channel.
 * 后端必须只允许可信 Velocity 连接；客户端不可直连后端或伪造代理消息。
 * Camera mode reuses the normal /c tp flow and grants no server admission permissions.
 * Camera 传送复用 /c tp，不授予额外服务器准入权限。
 */
public final class XtpServerNetwork {
    private XtpServerNetwork() {}

    //#if MC >= 11601 && MC <= 260401
    //$$ private static final int LENGTH = 58;
    //$$ private static final long MAX_AGE_MILLIS = 10_000L;
    //$$ private static final Map<UUID, Long> RECENT = new LinkedHashMap<>();
    //$$
    //$$ public static void handle(ServerGamePacketListenerImpl listener, byte[] bytes) {
    //#if MC >= 260400
    //$$     MinecraftServer server = listener.player.level().getServer();
    //#elseif MC >= 12001
    //$$     MinecraftServer server = listener.player.serverLevel().getServer();
    //#else
    //$$     MinecraftServer server = listener.player.level.getServer();
    //#endif
    //$$     server.execute(() -> dispatch(server, listener, bytes));
    //$$ }
    //$$
    //$$ private static void dispatch(MinecraftServer server, ServerGamePacketListenerImpl listener, byte[] bytes) {
    //$$     if (bytes == null || bytes.length != LENGTH || bytes[0] != 2
    //$$             || (bytes[1] != 1 && bytes[1] != 7)) return;
    //$$     boolean camera = bytes[1] == 7;
    //$$     byte replyType = (byte) (camera ? 8 : 2);
    //$$     ByteBuffer message = ByteBuffer.wrap(bytes);
    //$$     message.get(); message.get();
    //$$     UUID request = readUuid(message), actor = readUuid(message), targetId = readUuid(message);
    //$$     long issuedAt = message.getLong();
    //$$     ServerPlayer player = listener.player;
    //$$     if (!actor.equals(player.getUUID()) || server.getPlayerList().getPlayer(actor) != player) return;
    //$$     long now = System.currentTimeMillis();
    //$$     if (issuedAt < now - MAX_AGE_MILLIS || issuedAt > now + 2_000L) {
    //$$         reply(listener, request, (byte) 2, replyType);
    //$$         return;
    //$$     }
    //$$     RECENT.entrySet().removeIf(e -> now - e.getValue() > MAX_AGE_MILLIS);
    //$$     if (RECENT.containsKey(request) || RECENT.size() >= 512) {
    //$$         reply(listener, request, (byte) 2, replyType);
    //$$         return;
    //$$     }
    //$$     RECENT.put(request, now);
    //$$     ServerPlayer target = server.getPlayerList().getPlayer(targetId);
    //$$     if (target == null || target == player || !target.isAlive()) {
    //$$         reply(listener, request, (byte) 1, replyType);
    //$$         return;
    //$$     }
    //$$     if (camera && !CommandCameraCompat.isEnabled()) {
    //$$         reply(listener, request, (byte) 2, replyType);
    //$$         return;
    //$$     }
    //$$     boolean moved;
    //$$     try {
    //$$         moved = camera
    //$$                 ? CommandCameraCompat.tp(player, target) == 1
    //$$                 : CommandCameraCompat.teleportNormalByProxy(player, target);
    //$$     }
    //$$     catch (RuntimeException error) {
    //$$         System.err.println("[Carpet DDS Addition] XTP teleport failed: " + error.getClass().getSimpleName());
    //$$         moved = false;
    //$$     }
    //$$     reply(listener, request, (byte) (moved ? 0 : 3), replyType);
    //$$ }
    //$$
    //$$ private static UUID readUuid(ByteBuffer bytes) {
    //$$     return new UUID(bytes.getLong(), bytes.getLong());
    //$$ }
    //$$ private static void reply(ServerGamePacketListenerImpl listener, UUID request, byte code, byte type) {
    //$$     byte[] raw = new byte[19];
    //$$     ByteBuffer buffer = ByteBuffer.wrap(raw);
    //$$     buffer.put((byte) 2).put(type)
    //$$             .putLong(request.getMostSignificantBits()).putLong(request.getLeastSignificantBits()).put(code);
    //#if MC >= 12002
    //$$     listener.send(new ClientboundCustomPayloadPacket(new XtpTransport.Payload(raw)));
    //#else
    //$$     FriendlyByteBuf data = new FriendlyByteBuf(Unpooled.buffer());
    //$$     new XtpTransport.Payload(raw).write(data);
    //$$     listener.send(new ClientboundCustomPayloadPacket(XtpTransport.CHANNEL, data));
    //#endif
    //$$ }
    //#endif
}
