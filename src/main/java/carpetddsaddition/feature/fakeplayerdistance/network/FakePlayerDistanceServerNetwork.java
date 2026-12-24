/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance.network;

//#if MC >= 12111 && MC <= 260401
//$$ import carpet.patches.EntityPlayerMPFake;
//#if MC >= 260400
//$$ import carpet.fakes.CommandsInterface;
//#endif
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistance;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceFailSafe;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceProfile;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceServerState;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceCompat;
//$$ import carpetddsaddition.generated.DDSRules;
//$$ import carpetddsaddition.network.DdsPacketRegistry;
//$$ import carpetddsaddition.network.DdsServerNetwork;
//$$ import com.mojang.brigadier.tree.CommandNode;
//$$ import net.minecraft.commands.CommandSourceStack;
//$$ import net.minecraft.nbt.CompoundTag;
//$$ import net.minecraft.server.MinecraftServer;
//$$ import net.minecraft.server.level.ServerLevel;
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import net.minecraft.server.network.ServerGamePacketListenerImpl;
//$$ import java.util.UUID;
//$$ import java.util.WeakHashMap;
//#endif

/**
 * Optional feature protocol; the server remains authoritative.
 * 可选双端协议；服务端负责权限、目标身份及配置校验。
 */
public final class FakePlayerDistanceServerNetwork {
    public static final String REQUEST_C2S = "fake_player_distance_request_c2s";
    public static final String STATE_S2C = "fake_player_distance_state_s2c";
    public static final String PREVIEW_C2S = "fake_player_distance_preview_c2s";
    public static final String PREVIEW_S2C = "fake_player_distance_preview_s2c";
    public static final String DIRECTORY_S2C = "fake_player_distance_directory_s2c";
    public static final int SCHEMA = 1;
    private FakePlayerDistanceServerNetwork() {}

    public static void registerPackets() {
        //#if MC >= 12111 && MC <= 260401
        //$$ DdsPacketRegistry.registerC2S(REQUEST_C2S, FakePlayerDistanceServerNetwork::receive,
        //$$         true, false, false, FakePlayerDistanceServerNetwork::available);
        //$$ DdsPacketRegistry.registerS2C(STATE_S2C, false);
        //$$ DdsPacketRegistry.registerC2S(PREVIEW_C2S, FakePlayerDistanceServerNetwork::preview,
        //$$         true, false, false, FakePlayerDistanceServerNetwork::previewAvailable);
        //$$ DdsPacketRegistry.registerS2C(PREVIEW_S2C, false);
        //$$ DdsPacketRegistry.registerS2C(DIRECTORY_S2C, false);
        //#endif
    }

    public static void reset() {
        //#if MC >= 12111 && MC <= 260401
        //$$ SESSIONS.clear();
        //$$ PREVIEW_REQUESTS.clear();
        //$$ DIRECTORY_REQUESTS.clear();
        //$$ EDIT_REQUESTS.clear();
        //#endif
    }

    //#if MC >= 12111 && MC <= 260401
    //$$ private static final long EXPIRE_NANOS = 20_000_000_000L;
    //$$ private static final long MIN_EDIT_NANOS = 80_000_000L;
    //$$ private static final WeakHashMap<ServerGamePacketListenerImpl, Long> EDIT_REQUESTS = new WeakHashMap<>();
    //$$ private static final WeakHashMap<ServerGamePacketListenerImpl, Session> SESSIONS = new WeakHashMap<>();
    //$$
    //$$ private static final WeakHashMap<ServerGamePacketListenerImpl, Long> PREVIEW_REQUESTS = new WeakHashMap<>();
    //$$
    //$$ private static boolean previewAvailable(ServerPlayer viewer) {
    //$$     return viewer != null && !(viewer instanceof EntityPlayerMPFake)
    //$$             && DDSRules.fakePlayerChunkDistanceControl() && !FakePlayerDistanceFailSafe.isFaulted()
    //$$             && FakePlayerDistanceCompat.capabilities().editorAvailable();
    //$$ }
    //$$
    //$$ /** Read-only, independently negotiated snapshots; never create an editor session or write a profile. */
    //$$ private static void preview(ServerPlayer viewer, CompoundTag data) {
    //$$     if (!previewAvailable(viewer) || viewer.connection == null
    //$$             || !DdsServerNetwork.doesClientSupport(viewer, PREVIEW_C2S)
    //$$             || !DdsServerNetwork.doesClientSupportS2C(viewer, PREVIEW_S2C)) return;
    //$$     int request = data.getIntOr("request_id", 0), entityId = data.getIntOr("entity_id", -1);
    //$$     String uuid = data.getStringOr("uuid", "");
    //$$     if (data.size() != 4 || data.getIntOr("schema", 0) != SCHEMA || request <= 0
    //$$             || entityId < 0 || uuid.length() != 36) return;
    //$$     long now = System.nanoTime();
    //$$     Long last = PREVIEW_REQUESTS.get(viewer.connection);
    //$$     if (last != null && now - last < 100_000_000L) return;
    //$$     PREVIEW_REQUESTS.put(viewer.connection, now);
    //$$     UUID id;
    //$$     try { id = UUID.fromString(uuid); }
    //$$     catch (IllegalArgumentException ignored) { return; }
    //$$     MinecraftServer server = FakePlayerDistanceCompat.serverOf(viewer);
    //$$     ServerPlayer target = server.getPlayerList().getPlayer(id);
    //$$     CompoundTag response = new CompoundTag();
    //$$     response.putInt("schema", SCHEMA);
    //$$     response.putInt("request_id", request);
    //$$     response.putInt("entity_id", entityId);
    //$$     response.putString("uuid", uuid);
    //$$     if (!(target instanceof EntityPlayerMPFake) || target.getId() != entityId
    //$$             || FakePlayerDistanceCompat.levelOf(target) != FakePlayerDistanceCompat.levelOf(viewer)) {
    //$$         response.putString("status", "target_invalid");
    //$$     } else {
    //$$         try {
    //$$             FakePlayerDistance.ensureLoaded(server);
    //$$             FakePlayerDistanceServerState state = snapshot(server, target);
    //$$             if (!state.serverEditable()) response.putString("status", "unavailable");
    //$$             else {
    //$$                 response.putString("status", "ok");
    //$$                 response.putInt("loading_effective", state.resolved().loadingEffective());
    //$$                 response.putInt("loading_preview", state.loadingPreview());
    //$$                 response.putInt("simulation_effective", state.resolved().simulationEffective());
    //$$             }
    //$$         } catch (RuntimeException error) {
    //$$             FakePlayerDistanceFailSafe.onFailure("distance-preview", error);
    //$$             response.putString("status", "unavailable");
    //$$         }
    //$$     }
    //$$     DdsServerNetwork.send(viewer, PREVIEW_S2C, response);
    //$$ }
    //$$
    //$$ private static final WeakHashMap<ServerGamePacketListenerImpl, Long> DIRECTORY_REQUESTS = new WeakHashMap<>();
    //$$ private static final int DIRECTORY_PAGE_SIZE = 32, DIRECTORY_MAX = 4096;
    //$$
    //$$ /** Only authorized editors receive online fake-player locations. No chunk access is required. */
    //$$ private static void sendDirectory(ServerPlayer viewer, MinecraftServer server, int request) {
    //$$     if (!DdsServerNetwork.doesClientSupportS2C(viewer, DIRECTORY_S2C)) return;
    //$$     long now = System.nanoTime();
    //$$     Long last = DIRECTORY_REQUESTS.get(viewer.connection);
    //$$     if (last != null && now - last < 2_000_000_000L) return;
    //$$     DIRECTORY_REQUESTS.put(viewer.connection, now);
    //$$     var players = new java.util.ArrayList<ServerPlayer>();
    //$$     for (ServerPlayer player : server.getPlayerList().getPlayers())
    //$$         if (player instanceof EntityPlayerMPFake) players.add(player);
    //$$     players.sort(java.util.Comparator.comparing(p -> p.getName().getString(), String.CASE_INSENSITIVE_ORDER));
    //$$     int total = players.size();
    //$$     int limit = Math.min(total, DIRECTORY_MAX);
    //$$     int pages = Math.max(1, (limit + DIRECTORY_PAGE_SIZE - 1) / DIRECTORY_PAGE_SIZE);
    //$$     for (int page = 0; page < pages; page++) {
    //$$         CompoundTag data = new CompoundTag();
    //$$         int from = page * DIRECTORY_PAGE_SIZE, count = Math.min(DIRECTORY_PAGE_SIZE, limit - from);
    //$$         data.putInt("schema", SCHEMA);
    //$$         data.putInt("request_id", request);
    //$$         data.putInt("page", page);
    //$$         data.putInt("pages", pages);
    //$$         data.putInt("total", total);
    //$$         data.putInt("count", count);
    //$$         for (int i = 0; i < count; i++) {
    //$$             ServerPlayer target = players.get(from + i);
    //$$             var pos = target.blockPosition();
    //$$             data.putString("uuid" + i, target.getUUID().toString());
    //$$             data.putInt("id" + i, target.getId());
    //$$             data.putString("name" + i, target.getName().getString());
    //$$             data.putString("dim" + i, FakePlayerDistanceCompat.levelOf(target).dimension().identifier().toString());
    //$$             data.putInt("x" + i, pos.getX());
    //$$             data.putInt("y" + i, pos.getY());
    //$$             data.putInt("z" + i, pos.getZ());
    //$$         }
    //$$         if (!DdsServerNetwork.send(viewer, DIRECTORY_S2C, data)) break;
    //$$     }
    //$$ }
    //$$
    //$$ private static final class Session {
    //$$     final ServerPlayer target;
    //$$     final ServerLevel level, viewerLevel;
    //$$     final String token = UUID.randomUUID().toString();
    //$$     int lastRequest;
    //$$     long lastActivity = System.nanoTime();
    //$$     Session(ServerPlayer viewer, ServerPlayer target, int request) {
    //$$         this.target = target;
    //$$         this.level = FakePlayerDistanceCompat.levelOf(target);
    //$$         this.viewerLevel = FakePlayerDistanceCompat.levelOf(viewer);
    //$$         this.lastRequest = request;
    //$$     }
    //$$ }
    //$$
    //$$ private static boolean available(ServerPlayer viewer) {
    //$$     if (viewer == null || viewer instanceof EntityPlayerMPFake || !DDSRules.fakePlayerChunkDistanceControl()
    //$$             || FakePlayerDistanceFailSafe.isFaulted()
    //$$             || !FakePlayerDistanceCompat.capabilities().editorAvailable()) return false;
    //$$     MinecraftServer server = FakePlayerDistanceCompat.serverOf(viewer);
    //$$     // Reuse the registered Carpet /player root permission predicate.
    //$$     // 复用 Carpet 命令树权限，不通过客户端声明授予权限。
    //#if MC >= 260400
    //$$     CommandNode<CommandSourceStack> root = ((CommandsInterface) server.getCommands()).carpet$getDispatcher().getRoot().getChild("player");
    //#else
    //$$     CommandNode<CommandSourceStack> root = server.getCommands().getDispatcher().getRoot().getChild("player");
    //#endif
    //$$     return root != null && root.canUse(viewer.createCommandSourceStack());
    //$$ }
    //$$
    //$$ private static void receive(ServerPlayer viewer, CompoundTag data) {
    //$$     if (viewer == null || viewer.connection == null || !available(viewer)
    //$$             || !DdsServerNetwork.doesClientSupport(viewer, REQUEST_C2S)
    //$$             || !DdsServerNetwork.doesClientSupportS2C(viewer, STATE_S2C)) return;
    //$$     int request = data.getIntOr("request_id", 0);
    //$$     if (data.size() > 7 || data.getIntOr("schema", 0) != SCHEMA || request <= 0) return;
    //$$     String action = data.getStringOr("action", "");
    //$$     String uuid = data.getStringOr("uuid", "");
    //$$     int entityId = data.getIntOr("entity_id", -1);
    //$$     if (uuid.length() != 36 || entityId < 0 || action.length() > 12) return;
    //$$     UUID id;
    //$$     try { id = UUID.fromString(uuid); }
    //$$     catch (IllegalArgumentException ignored) { return; }
    //$$     MinecraftServer server = FakePlayerDistanceCompat.serverOf(viewer);
    //$$     ServerPlayer target = server.getPlayerList().getPlayer(id);
    //$$     if (!(target instanceof EntityPlayerMPFake) || target.getId() != entityId
    //$$             || FakePlayerDistanceCompat.levelOf(target) != FakePlayerDistanceCompat.levelOf(viewer)
    //$$                 && !DdsServerNetwork.doesClientSupportS2C(viewer, DIRECTORY_S2C)) {
    //$$         SESSIONS.remove(viewer.connection);
    //$$         reply(viewer, request, uuid, entityId, "", "target_invalid", null);
    //$$         return;
    //$$     }
    //$$     try {
    //$$         FakePlayerDistance.ensureLoaded(server);
    //$$         FakePlayerDistanceServerState state = snapshot(server, target);
    //$$         if ("open".equals(action)) {
    //$$             SESSIONS.remove(viewer.connection);
    //$$             if (!state.serverEditable()) {
    //$$                 reply(viewer, request, uuid, entityId, "", "native_unverified", state);
    //$$                 return;
    //$$             }
    //$$             Session session = new Session(viewer, target, request);
    //$$             SESSIONS.put(viewer.connection, session);
    //$$             sendDirectory(viewer, server, request);
    //$$             reply(viewer, request, uuid, entityId, session.token, "ok", state);
    //$$             return;
    //$$         }
    //$$         Session session = SESSIONS.get(viewer.connection);
    //$$         String token = data.getStringOr("session", "");
    //$$         long now = System.nanoTime();
    //$$         if (session == null || session.target != target || session.level != FakePlayerDistanceCompat.levelOf(target)
    //$$                 || session.viewerLevel != FakePlayerDistanceCompat.levelOf(viewer)
    //$$                 || !session.token.equals(token) || now - session.lastActivity > EXPIRE_NANOS
    //$$                 || request <= session.lastRequest || !state.serverEditable()) {
    //$$             reply(viewer, request, uuid, entityId, "", "stale_session", null);
    //$$             return;
    //$$         }
    //$$         session.lastRequest = request;
    //$$         session.lastActivity = now;
    //$$         if ("close".equals(action)) {
    //$$             SESSIONS.remove(viewer.connection);
    //$$             return;
    //$$         }
    //$$         if ("poll".equals(action)) {
    //$$             sendDirectory(viewer, server, request);
    //$$             reply(viewer, request, uuid, entityId, session.token, "ok", state);
    //$$             return;
    //$$         }
    //$$         FakePlayerDistanceProfile current = FakePlayerDistance.profile(id), desired;
    //$$         int value = data.getIntOr("value", Integer.MIN_VALUE);
    //$$         try {
    //$$             switch (action) {
    //$$                 case "loading": desired = current.withLoadingDistance(value); break;
    //$$                 case "simulation": desired = current.withSimulationDistance(value); break;
    //$$                 case "reset": desired = current.reset(); break;
    //$$                 default: throw new IllegalArgumentException("unknown action");
    //$$             }
    //$$         } catch (IllegalArgumentException ignored) {
    //$$             reply(viewer, request, uuid, entityId, session.token, "bad_value", state);
    //$$             return;
    //$$         }
    //$$         Long lastEdit = EDIT_REQUESTS.get(viewer.connection);
    //$$         if (lastEdit != null && now - lastEdit < MIN_EDIT_NANOS) {
    //$$             reply(viewer, request, uuid, entityId, session.token, "rate_limited", state);
    //$$             return;
    //$$         }
    //$$         EDIT_REQUESTS.put(viewer.connection, now);
    //$$         if (!desired.equals(current)) FakePlayerDistance.update(server, id, desired, target.getName().getString());
    //$$         if (FakePlayerDistanceFailSafe.isFaulted()) {
    //$$             SESSIONS.remove(viewer.connection);
    //$$             reply(viewer, request, uuid, entityId, "", "fault", null);
    //$$             return;
    //$$         }
    //$$         reply(viewer, request, uuid, entityId, session.token, "ok", snapshot(server, target));
    //$$     } catch (RuntimeException error) {
    //$$         SESSIONS.remove(viewer.connection);
    //$$         FakePlayerDistanceFailSafe.onFailure("distance-protocol", error);
    //$$         reply(viewer, request, uuid, entityId, "", "fault", null);
    //$$     }
    //$$ }
    //$$
    //$$ private static FakePlayerDistanceServerState snapshot(MinecraftServer server, ServerPlayer target) {
    //$$     return FakePlayerDistanceServerState.snapshot(target.getUUID(), FakePlayerDistance.profile(target.getUUID()),
    //$$             FakePlayerDistanceCompat.capabilities(), DDSRules.fakePlayerChunkDistanceControl(), true,
    //$$             server.getPlayerList().getViewDistance(), server.getPlayerList().getSimulationDistance(),
    //$$             FakePlayerDistanceCompat.nativeLoadingBaseline(target));
    //$$ }
    //$$
    //$$ private static void reply(ServerPlayer viewer, int request, String uuid, int entityId, String token,
    //$$                           String status, FakePlayerDistanceServerState state) {
    //$$     CompoundTag data = new CompoundTag();
    //$$     data.putInt("schema", SCHEMA);
    //$$     data.putInt("request_id", request);
    //$$     data.putString("uuid", uuid);
    //$$     data.putInt("entity_id", entityId);
    //$$     data.putString("session", token);
    //$$     data.putString("status", status);
    //$$     data.putInt("editable", state != null && state.serverEditable() ? 1 : 0);
    //$$     if (state != null) {
    //$$         data.putInt("loading_configured", state.resolved().loadingConfigured());
    //$$         data.putInt("loading_effective", state.resolved().loadingEffective());
    //$$         data.putInt("loading_preview", state.loadingPreview());
    //$$         data.putInt("loading_server", state.serverLoading());
    //$$         data.putInt("simulation_configured", state.resolved().simulationConfigured());
    //$$         data.putInt("simulation_effective", state.resolved().simulationEffective());
    //$$         data.putInt("simulation_server", state.serverSimulation());
    //$$         data.putInt("min", state.capabilities().distanceMin());
    //$$         data.putInt("max", state.capabilities().distanceMax());
    //$$     }
    //$$     DdsServerNetwork.send(viewer, STATE_S2C, data);
    //$$ }
    //#endif
}
