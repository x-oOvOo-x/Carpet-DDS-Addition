/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.network;

import carpetddsaddition.CarpetDDSAddition;
import carpetddsaddition.network.DdsFakePlayerIdentitySync;
import carpetddsaddition.generated.DDSRules;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

//#if MC >= 11404 && MC <= 260401
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
//#if MC >= 12002
//$$ import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
//#else
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
//#endif
//#endif

/**
 * Server-side DDS protocol dispatcher.
 * 管理服务端协议协商、能力与会话状态。
 */
public final class DdsServerNetwork {
    //#if MC >= 11404 && MC <= 260401
    private static final Map<ServerGamePacketListenerImpl, ClientState> CLIENTS = new WeakHashMap<>();
    private static WeakReference<MinecraftServer> boundServer = new WeakReference<>(null);
    private static boolean observedProtocolEnabled;
    //#endif

    private DdsServerNetwork() {}

    //#if MC >= 11404 && MC <= 260401
    public static boolean doesClientSupport(ServerPlayer player, String packetId) {
        if (!DDSRules.ddsNetworkProtocol() || player == null || player.connection == null) return false;
        ClientState state = CLIENTS.get(player.connection);
        return state != null && DdsServerRoutePolicy.isProtocolCompatible(state.protocolVersion) && state.supportedC2S.contains(packetId);
    }

    public static boolean doesClientSupportS2C(ServerPlayer player, String packetId) {
        if (!DDSRules.ddsNetworkProtocol() || player == null || player.connection == null || !DdsPacketRegistry.hasS2C(packetId)) return false;
        ClientState state = CLIENTS.get(player.connection);
        return state != null && DdsServerRoutePolicy.isProtocolCompatible(state.protocolVersion) && state.supportedS2C.contains(packetId);
    }

    public static boolean send(ServerPlayer player, String packetId, CompoundTag data) {
        if (!doesClientSupportS2C(player, packetId)) return false;
        sendPayload(player.connection, packetId, data);
        return true;
    }

    public static void syncProtocolRuleState(MinecraftServer server) {
        if (server == null) return;
        bindServer(server);
        boolean enabled = DDSRules.ddsNetworkProtocol(), wasEnabled = observedProtocolEnabled;
        if (enabled == wasEnabled) return;
        observedProtocolEnabled = enabled;
        // Copy weak keys before sending so stale-key expunging cannot perturb iteration.
        // 发送前复制弱引用键，避免过期键清理干扰遍历。
        for (ServerGamePacketListenerImpl listener : new ArrayList<>(CLIENTS.keySet())) {
            updateDisabledGrace(listener, wasEnabled, enabled);
            if (listener != null) {
                sendHello(listener, enabled);
            }
            //#if MC >= 11404 && MC <= 260401
            if (listener != null && enabled && !wasEnabled) DdsFakePlayerIdentitySync.sendSnapshot(listener.player, server);
            //#endif
        }
    }

    private static void updateDisabledGrace(ServerGamePacketListenerImpl listener, boolean wasEnabled, boolean enabled) {
        if (listener == null) return;
        ClientState state = CLIENTS.get(listener);
        if (state == null) return;
        if (wasEnabled && !enabled) state.armDisabledGrace();
        else if (enabled) state.clearDisabledGrace();
    }

    public static void resetRuntimeState() {
        CLIENTS.clear();
        boundServer = new WeakReference<>(null);
        observedProtocolEnabled = false;
    }

    public static void handlePayload(ServerGamePacketListenerImpl listener, DdsProtocol.Payload payload) {
        MinecraftServer server =
    //#if MC >= 260400
    //$$         listener.player.level()
    //#elseif MC >= 12001
    //$$         listener.player.serverLevel()
    //#else
                listener.player.level
    //#endif
                        .getServer();
        server.execute(() -> {
            bindServer(server);
            dispatchEnabledOnServerThread(listener, payload);
        });
    }

    public static void handlePayloadWhileDisabled(ServerGamePacketListenerImpl listener, DdsProtocol.Payload payload) {
        MinecraftServer server =
    //#if MC >= 260400
    //$$         listener.player.level()
    //#elseif MC >= 12001
    //$$         listener.player.serverLevel()
    //#else
                listener.player.level
    //#endif
                        .getServer();
        server.execute(() -> {
            bindServer(server);
            dispatchDisabledOnServerThread(listener, payload);
        });
    }

    private static void bindServer(MinecraftServer server) {
        if (boundServer.get() == server) return;
        // Integrated servers may be replaced in the same JVM; never carry session state across worlds.
        // 同一 JVM 可替换集成服务端，会话状态不得跨世界复用。
        boundServer = new WeakReference<>(server);
        CLIENTS.clear();
        observedProtocolEnabled = DDSRules.ddsNetworkProtocol();
    }

    private static void dispatchEnabledOnServerThread(ServerGamePacketListenerImpl listener, DdsProtocol.Payload payload) {
        String packetId = payload.packetId();
        if (DdsProtocol.HELLO_C2S.equals(packetId)) {
            ClientState controlState = clientState(listener);
            if (!controlState.allowControlTraffic()) return;
            handleHello(listener, payload.data(), true, controlState);
            return;
        }
        ClientState state = CLIENTS.get(listener);
        if (state == null || !DdsServerRoutePolicy.isProtocolCompatible(state.protocolVersion) || !state.allowRequest()) return;
        DdsPacketRegistry.C2SPacket packet = DdsPacketRegistry.getC2S(packetId);
        if (packet == null || !packet.available(listener.player)
                || !DdsServerRoutePolicy.canDispatchEnabled(packet, state.supportedC2S)) return;
        packet.handle(listener.player, payload.data());
    }

    private static void dispatchDisabledOnServerThread(ServerGamePacketListenerImpl listener, DdsProtocol.Payload payload) {
        String packetId = payload.packetId();
        if (DdsProtocol.HELLO_C2S.equals(packetId)) {
            ClientState controlState = clientState(listener);
            if (!controlState.allowControlTraffic()) return;
            handleHello(listener, payload.data(), false, controlState);
            return;
        }
        ClientState previous = CLIENTS.get(listener);
        DdsPacketRegistry.C2SPacket packet = DdsPacketRegistry.getC2S(packetId);
        // One eligible packet may complete an in-flight interaction after true -> false; the grace is consumed once.
        // 规则关闭后允许一次在途请求完成，宽限机会仅消费一次。
        if (previous != null && packet != null && packet.available(listener.player)
                && DdsServerRoutePolicy.isProtocolCompatible(previous.protocolVersion)
                && DdsServerRoutePolicy.canDispatchDisabledGrace(packet, previous.supportedC2S)
                && previous.allowRequest() && previous.consumeDisabledGrace())
            packet.handle(listener.player, payload.data());
        // Preserve fail-closed HELLO feedback, but bound client-triggered control traffic.
        // 保留默认拒绝的 HELLO 反馈，同时限制客户端触发的控制流量。
        ClientState controlState = previous != null ? previous : clientState(listener);
        if (controlState.allowControlTraffic()) sendHello(listener, false);
    }

    /** Returns connection-scoped state. Re-handshake updates capabilities without resetting either limiter. */
    private static ClientState clientState(ServerGamePacketListenerImpl listener) {
        ClientState state = CLIENTS.get(listener);
        if (state == null) {
            state = new ClientState();
            CLIENTS.put(listener, state);
        }
        return state;
    }

    private static void handleHello(ServerGamePacketListenerImpl listener, CompoundTag data, boolean enabled, ClientState state) {
    //#if MC >= 12105
    //$$ int protocol = data.getIntOr("protocol", 0);
    //$$ String supportedS2CEncoded = data.getStringOr("supported_s2c", "");
    //$$ String supportedC2SEncoded = data.getStringOr("supported_c2s", "");
    //#else
        int protocol = data.getInt("protocol");
        String supportedS2CEncoded = data.getString("supported_s2c");
        String supportedC2SEncoded = data.contains("supported_c2s") ? data.getString("supported_c2s") : "";
    //#endif
        Set<String> supportedS2C = DdsProtocol.decodeKnownIds(supportedS2CEncoded, DdsPacketRegistry.localS2CPackets());
        Set<String> supportedC2S = DdsProtocol.decodeKnownIds(supportedC2SEncoded, DdsPacketRegistry.localC2SPackets());
        boolean identityAlreadySupported = state.supportedS2C.contains(DdsFakePlayerIdentitySync.SNAPSHOT_S2C);
        state.updateHandshake(protocol, supportedS2C, supportedC2S);
        sendHello(listener, enabled);
        //#if MC >= 11404 && MC <= 260401
        if (enabled && !identityAlreadySupported && state.supportedS2C.contains(DdsFakePlayerIdentitySync.SNAPSHOT_S2C))
            DdsFakePlayerIdentitySync.sendSnapshot(listener.player, carpet.CarpetServer.minecraft_server);
        //#endif
    }

    public static void refreshCapabilities(MinecraftServer server) {
        if (server == null) return;
        bindServer(server);
        boolean enabled = DDSRules.ddsNetworkProtocol();
        for (ServerGamePacketListenerImpl listener : new ArrayList<>(CLIENTS.keySet())) {
            ClientState state = listener == null ? null : CLIENTS.get(listener);
            if (state != null && DdsServerRoutePolicy.isProtocolCompatible(state.protocolVersion))
                sendHello(listener, enabled);
        }
    }

    private static void sendHello(ServerGamePacketListenerImpl listener, boolean enabled) {
        CompoundTag reply = new CompoundTag();
        reply.putInt("protocol", DdsProtocol.VERSION);
        reply.putInt("protocol_enabled", enabled ? 1 : 0);
        reply.putInt("c2s_availability_schema", 1);
        reply.putString("mod_version", CarpetDDSAddition.getVersion());
        reply.putString("supported_c2s", enabled
                ? DdsProtocol.encodeIds(DdsPacketRegistry.availableC2SPackets(listener.player))
                : "");
        sendPayload(listener, DdsProtocol.HELLO_S2C, reply);
    }

    private static void sendPayload(ServerGamePacketListenerImpl listener, String packetId, CompoundTag data) {
    //#if MC >= 12002
    //$$ listener.send(new ClientboundCustomPayloadPacket(new DdsProtocol.Payload(packetId, data)));
    //#else
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        new DdsProtocol.Payload(packetId, data).write(buf);
        listener.send(new ClientboundCustomPayloadPacket(DdsProtocol.CHANNEL, buf));
    //#endif
    }

    private static final class ClientState {
        private static final int MAX_REQUESTS_PER_SECOND = 160, MAX_CONTROL_REQUESTS_PER_SECOND = 8;
        private int protocolVersion;
        private Set<String> supportedS2C = Collections.emptySet();
        private Set<String> supportedC2S = Collections.emptySet();
        private boolean disabledGraceAvailable;
        private final FixedWindowLimiter requestLimiter = new FixedWindowLimiter(MAX_REQUESTS_PER_SECOND);
        private final FixedWindowLimiter controlLimiter = new FixedWindowLimiter(MAX_CONTROL_REQUESTS_PER_SECOND);

        private void updateHandshake(int protocolVersion, Set<String> supportedS2C, Set<String> supportedC2S) {
            this.protocolVersion = protocolVersion;
            this.supportedS2C = immutableCopy(supportedS2C);
            this.supportedC2S = immutableCopy(supportedC2S);
        }
        private static Set<String> immutableCopy(Set<String> values) {
            return values == null || values.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(new LinkedHashSet<>(values));
        }
        private void armDisabledGrace() { disabledGraceAvailable = true; }
        private void clearDisabledGrace() { disabledGraceAvailable = false; }
        private boolean consumeDisabledGrace() { if (!disabledGraceAvailable) return false; disabledGraceAvailable = false; return true; }
        private boolean allowRequest() { return requestLimiter.allow(); }
        private boolean allowControlTraffic() { return controlLimiter.allow(); }
    }

    /** Small connection-local fixed-window limiter; all access occurs on the server thread. */
    private static final class FixedWindowLimiter {
        private static final long WINDOW_NANOS = 1_000_000_000L;
        private final int maxRequests;
        private long windowStartNanos = System.nanoTime();
        private int requestsInWindow;

        private FixedWindowLimiter(int maxRequests) {
            if (maxRequests <= 0) throw new IllegalArgumentException("maxRequests must be positive");
            this.maxRequests = maxRequests;
        }
        private boolean allow() {
            long now = System.nanoTime();
            if (now - windowStartNanos >= WINDOW_NANOS) {
                windowStartNanos = now;
                requestsInWindow = 0;
            }
            return ++requestsInWindow <= maxRequests;
        }
    }
    //#endif
}
