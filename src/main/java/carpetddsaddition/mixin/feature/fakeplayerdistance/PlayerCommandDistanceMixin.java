/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.fakeplayerdistance;

//#if MC >= 12104
//$$ import carpet.commands.PlayerCommand;
//$$ import carpet.patches.EntityPlayerMPFake;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistance;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceProfile;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceResolver;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceFailSafe;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceMessages;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceCompat;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceSpawnFeedback;
//$$ import carpetddsaddition.generated.DDSRules;
//$$ import com.mojang.brigadier.CommandDispatcher;
//#if MC >= 260400
//$$ import net.minecraft.commands.arguments.IntegerArgument;
//$$ import net.minecraft.commands.arguments.StringArgument;
//#else
//$$ import com.mojang.brigadier.arguments.IntegerArgumentType;
//$$ import com.mojang.brigadier.arguments.StringArgumentType;
//#endif
//$$ import com.mojang.brigadier.builder.LiteralArgumentBuilder;
//$$ import com.mojang.brigadier.context.CommandContext;
//$$ import com.mojang.brigadier.tree.CommandNode;
//$$ import net.minecraft.commands.CommandBuildContext;
//$$ import net.minecraft.commands.CommandSourceStack;
//$$ import net.minecraft.commands.Commands;
//$$ import net.minecraft.server.level.ServerPlayer;
//#if MC >= 12104 && MC <= 260401
//$$ import net.minecraft.world.level.ChunkPos;
//$$ import net.minecraft.server.level.ChunkMap;
//$$ import net.minecraft.server.level.ServerLevel;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerLoadingGraphAccess;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceTrackingAccess;
//#endif
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.Shadow;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#endif

/**
 * CDA-only command retaining Carpet's existing /player permission
 * predicate and cantManipulate target check. Only MC 1.21.11, 26.1.2, 26.2, 26.3, 26.4 and 26.4.1
 * have native runtime-accepted Loading and Simulation contributions.
 * 仅 1.21.11、26.1.2、26.2、26.3、26.4、26.4.1 的原生加载与模拟贡献已完成实机验收。
 */
//#if MC >= 12104
//$$ @Mixin(value = PlayerCommand.class, remap = false)
//$$ public abstract class PlayerCommandDistanceMixin {
//$$     @Shadow private static boolean cantManipulate(CommandContext<CommandSourceStack> context) { throw new AssertionError(); }
//$$     @Shadow private static ServerPlayer getPlayer(CommandContext<CommandSourceStack> context) { throw new AssertionError(); }
//$$ //
//$$     /**
//$$      * Record before the lookup: an already-completed future may run its
//$$      * join callback inline before spawn() returns. Cancel on failure.
//$$      */
//$$     @Inject(method = "spawn", at = @At("HEAD"))
//$$     private static void dds$beginSpawn(CommandContext<CommandSourceStack> context,
//$$                                        CallbackInfoReturnable<Integer> cir) {
//$$         FakePlayerDistanceSpawnFeedback.begin(context.getSource(),
//#if MC >= 260400
//$$                 StringArgument.getString(context, "player"));
//#else
//$$                 StringArgumentType.getString(context, "player"));
//#endif
//$$     }
//$$ //
//$$     @Inject(method = "spawn", at = @At("RETURN"))
//$$     private static void dds$finishSpawn(CommandContext<CommandSourceStack> context,
//$$                                         CallbackInfoReturnable<Integer> cir) {
//$$         if (cir.getReturnValue() != 1)
//$$             FakePlayerDistanceSpawnFeedback.cancel(context.getSource(),
//#if MC >= 260400
//$$                     StringArgument.getString(context, "player"));
//#else
//$$                     StringArgumentType.getString(context, "player"));
//#endif
//$$     }
//$$ //
//$$     @Inject(method = "register", at = @At("TAIL"))
//$$     private static void dds$registerDistance(CommandDispatcher<CommandSourceStack> dispatcher,
//$$                                               CommandBuildContext context, CallbackInfo ci) {
//$$         CommandNode<CommandSourceStack> root = dispatcher.getRoot().getChild("player");
//$$         if (root == null) return;
//$$         CommandNode<CommandSourceStack> target = root.getChild("player");
//$$         if (target == null || target.getChild("distance") != null) return;
//$$         LiteralArgumentBuilder<CommandSourceStack> distance = Commands.literal("distance")
//$$                 .executes(PlayerCommandDistanceMixin::query)
//$$                 .then(Commands.literal("capabilities").executes(PlayerCommandDistanceMixin::capabilities))
//$$                 .then(Commands.literal("loading")
//$$                         .then(Commands.literal("server").executes(c -> update(c, FakePlayerDistanceProfile.INHERIT)))
//#if MC >= 260400
//$$                         .then(Commands.argument("chunks", IntegerArgument.integer(
//$$                                 FakePlayerDistanceProfile.MIN_DISTANCE, FakePlayerDistanceProfile.MAX_DISTANCE))
//$$                                 .executes(c -> update(c, IntegerArgument.getInteger(c, "chunks")))));
//#else
//$$                         .then(Commands.argument("chunks", IntegerArgumentType.integer(
//$$                                 FakePlayerDistanceProfile.MIN_DISTANCE, FakePlayerDistanceProfile.MAX_DISTANCE))
//$$                                 .executes(c -> update(c, IntegerArgumentType.getInteger(c, "chunks")))));
//#endif
//#if MC >= 12104 && MC <= 260401
//$$ distance.then(Commands.literal("simulation")
//$$         .then(Commands.literal("server").executes(c ->
//$$                 updateSimulation(c, FakePlayerDistanceProfile.INHERIT)))
//#if MC >= 260400
//$$         .then(Commands.argument("chunks", IntegerArgument.integer(
//#else
//$$         .then(Commands.argument("chunks", IntegerArgumentType.integer(
//#endif
//$$                 FakePlayerDistanceProfile.MIN_DISTANCE, FakePlayerDistanceProfile.MAX_DISTANCE))
//#if MC >= 260400
//$$                 .executes(c -> updateSimulation(c, IntegerArgument.getInteger(c, "chunks")))));
//#else
//$$                 .executes(c -> updateSimulation(c, IntegerArgumentType.getInteger(c, "chunks")))));
//#endif
//$$         distance.then(Commands.literal("probe")
//#if MC >= 260400
//$$                 .then(Commands.argument("dx", IntegerArgument.integer(-32, 32))
//#else
//$$                 .then(Commands.argument("dx", IntegerArgumentType.integer(-32, 32))
//#endif
//#if MC >= 260400
//$$                         .then(Commands.argument("dz", IntegerArgument.integer(-32, 32))
//#else
//$$                         .then(Commands.argument("dz", IntegerArgumentType.integer(-32, 32))
//#endif
//$$                                 .executes(PlayerCommandDistanceMixin::probe))));
//#if MC >= 12105
//$$         distance.then(Commands.literal("history")
//#if MC >= 260400
//$$                 .then(Commands.argument("dx", IntegerArgument.integer(-32, 32))
//#else
//$$                 .then(Commands.argument("dx", IntegerArgumentType.integer(-32, 32))
//#endif
//#if MC >= 260400
//$$                         .then(Commands.argument("dz", IntegerArgument.integer(-32, 32))
//#else
//$$                         .then(Commands.argument("dz", IntegerArgumentType.integer(-32, 32))
//#endif
//$$                                 .executes(PlayerCommandDistanceMixin::history))));
//#endif
//$$ distance.then(Commands.literal("tickets")
//#if MC >= 260400
//$$         .then(Commands.argument("dx", IntegerArgument.integer(-32, 32))
//#else
//$$         .then(Commands.argument("dx", IntegerArgumentType.integer(-32, 32))
//#endif
//#if MC >= 260400
//$$                 .then(Commands.argument("dz", IntegerArgument.integer(-32, 32))
//#else
//$$                 .then(Commands.argument("dz", IntegerArgumentType.integer(-32, 32))
//#endif
//$$                         .executes(PlayerCommandDistanceMixin::tickets))));
//#endif
//$$         target.addChild(distance.build());
//$$     }
//$$ //
//$$     private static ServerPlayer fake(CommandContext<CommandSourceStack> context) {
//$$         if (cantManipulate(context)) return null;
//$$         ServerPlayer target = getPlayer(context);
//$$         if (target instanceof EntityPlayerMPFake) return target;
//$$         FakePlayerDistanceMessages.send(context.getSource(), "carpetddsaddition.fakeplayerdistance.error.notFake");
//$$         return null;
//$$     }
//$$ //
//$$     private static FakePlayerDistanceResolver.Result resolve(ServerPlayer player) {
//$$         return FakePlayerDistance.resolve(true, player.getUUID(),
//$$                 FakePlayerDistanceCompat.serverOf(player).getPlayerList().getViewDistance(),
//$$                 FakePlayerDistanceCompat.serverOf(player).getPlayerList().getSimulationDistance(), true);
//$$     }
//$$ //
//$$     private static int query(CommandContext<CommandSourceStack> context) {
//$$         ServerPlayer player = fake(context);
//$$         if (player == null) return 0;
//$$         FakePlayerDistanceMessages.sendStatus(context.getSource(), player, false);
//$$         return 1;
//$$     }
//$$ //
//$$     private static int capabilities(CommandContext<CommandSourceStack> context) {
//$$         if (fake(context) == null) return 0;
//$$         FakePlayerDistanceMessages.sendCapabilities(context.getSource());
//$$         return 1;
//$$     }
//$$ //
//$$     private static boolean distanceEditable(CommandContext<CommandSourceStack> context) {
//$$         if (FakePlayerDistanceFailSafe.isFaulted()) {
//$$             FakePlayerDistanceMessages.send(context.getSource(),
//$$                     "carpetddsaddition.fakeplayerdistance.error.fallback");
//$$             return false;
//$$         }
//$$         if (!FakePlayerDistanceCompat.supportedVersion() || !DDSRules.fakePlayerChunkDistanceControl()) {
//$$             FakePlayerDistanceMessages.send(context.getSource(),
//$$                     "carpetddsaddition.fakeplayerdistance.error.disabled");
//$$             return false;
//$$         }
//$$         try { FakePlayerDistance.ensureLoaded(context.getSource().getServer()); }
//$$         catch (RuntimeException error) {
//$$             FakePlayerDistanceFailSafe.onFailure("command-profile-load", error);
//$$             FakePlayerDistanceMessages.send(context.getSource(),
//$$                     "carpetddsaddition.fakeplayerdistance.error.fallback");
//$$             return false;
//$$         }
//$$         return true;
//$$     }
//$$ //
//#if MC >= 12104 && MC <= 260401
//$$     /**
//$$      * Read-only instantaneous ticket evidence. Vanilla tickets are shared
//$$      * by all players and other contributors; do not attribute to this fake.
//$$      */
//$$     private static int probe(CommandContext<CommandSourceStack> context) {
//$$         ServerPlayer player = fake(context);
//$$         if (player == null) return 0;
//#if MC >= 260400
//$$         int dx = IntegerArgument.getInteger(context, "dx");
//#else
//$$         int dx = IntegerArgumentType.getInteger(context, "dx");
//#endif
//#if MC >= 260400
//$$         int dz = IntegerArgument.getInteger(context, "dz");
//#else
//$$         int dz = IntegerArgumentType.getInteger(context, "dz");
//#endif
//$$         ChunkPos center = player.chunkPosition();
//$$         ChunkPos target = new ChunkPos(FakePlayerDistanceCompat.chunkX(center) + dx, FakePlayerDistanceCompat.chunkZ(center) + dz);
//$$         ServerLevel level = FakePlayerDistanceCompat.levelOf(player);
//$$         ChunkMap map = ((ServerChunkCacheAccessor) level.getChunkSource()).dds$getChunkMap();
//$$         FakePlayerLoadingGraphAccess graph = (FakePlayerLoadingGraphAccess) map.getDistanceManager();
//$$         boolean ticket = graph.dds$hasPlayerLoadingTicket(FakePlayerDistanceCompat.chunkKey(target));
//#if MC >= 12105
//$$         FakePlayerDistanceMessages.send(context.getSource(), "carpetddsaddition.fakeplayerdistance.probe",
//$$                 player.getName().getString(), dx, dz, FakePlayerDistanceCompat.chunkX(target), FakePlayerDistanceCompat.chunkZ(target),
//#else
//$$         FakePlayerDistanceMessages.send(context.getSource(), "carpetddsaddition.fakeplayerdistance.probe.legacy",
//$$                 player.getName().getString(), dx, dz, FakePlayerDistanceCompat.chunkX(target), FakePlayerDistanceCompat.chunkZ(target),
//#endif
//$$                 FakePlayerDistanceMessages.format(context.getSource(),
//$$                         ticket ? "carpetddsaddition.fakeplayerdistance.probe.present"
//$$                                : "carpetddsaddition.fakeplayerdistance.probe.absent"));
//$$         FakePlayerDistanceMessages.send(context.getSource(),
//$$                 "carpetddsaddition.fakeplayerdistance.probe.graph",
//$$                 graph.dds$sourceLevel(FakePlayerDistanceCompat.chunkKey(center)),
//$$                 graph.dds$playerGraphLevel(FakePlayerDistanceCompat.chunkKey(target)),
//$$                 graph.dds$playerBaseThreshold(),
//$$                 graph.dds$playerGraphThreshold());
//$$         FakePlayerDistanceMessages.send(context.getSource(),
//$$                 "carpetddsaddition.fakeplayerdistance.probe.queue",
//$$                 graph.dds$playerQueueLevel(FakePlayerDistanceCompat.chunkKey(target)),
//$$                 Boolean.toString(graph.dds$playerPendingLevelUpdate(FakePlayerDistanceCompat.chunkKey(target))));
//#if MC == 12111 || MC == 260102
//$$         // Read the two native graphs independently; ticking eligibility is not execution.
//$$         // 分别读取原生双图；模拟资格不等于实际执行。
//$$         long targetKey = FakePlayerDistanceCompat.chunkKey(target);
//$$         var manager = map.getDistanceManager();
//$$         FakePlayerDistanceMessages.send(context.getSource(), "carpetddsaddition.fakeplayerdistance.probe.nativeGraphs",
//$$                 manager.getChunkLevel(targetKey, false), manager.getChunkLevel(targetKey, true),
//$$                 FakePlayerDistanceMessages.yesNo(context.getSource(), manager.inBlockTickingRange(targetKey)),
//$$                 FakePlayerDistanceMessages.yesNo(context.getSource(), manager.inEntityTickingRange(targetKey)));
//#endif
//#if MC >= 12104 && MC < 12105
//$$         long targetKey = FakePlayerDistanceCompat.chunkKey(target);
//$$         FakePlayerDistanceMessages.send(context.getSource(), "carpetddsaddition.fakeplayerdistance.probe.simulation",
//$$                 FakePlayerDistanceMessages.yesNo(context.getSource(), map.getDistanceManager().inBlockTickingRange(targetKey)),
//$$                 FakePlayerDistanceMessages.yesNo(context.getSource(), map.getDistanceManager().inEntityTickingRange(targetKey)));
//#endif
//#if MC >= 12105
//$$         FakePlayerDistanceMessages.send(context.getSource(),
//$$                 "carpetddsaddition.fakeplayerdistance.probe.mutation",
//$$                 graph.dds$lastPlayerTicketMutation(FakePlayerDistanceCompat.chunkKey(target)));
//$$         FakePlayerDistanceMessages.send(context.getSource(),
//$$                 "carpetddsaddition.fakeplayerdistance.probe.views",
//$$                 FakePlayerDistanceCompat.serverOf(player).getPlayerList().getViewDistance(),
//$$                 ((FakePlayerDistanceTrackingAccess) map).dds$nativeServerViewDistance(),
//$$                 FakePlayerDistanceCompat.serverOf(player).getPlayerList().getSimulationDistance());
//#endif
//$$         return 1;
//$$     }
//$$ //
//#endif
//#if MC >= 12104 && MC <= 260401
//$$     /** Bounded native mutation history, read-only and not per-player attribution. */
//$$     private static int history(CommandContext<CommandSourceStack> context) {
//$$         ServerPlayer player = fake(context);
//$$         if (player == null) return 0;
//#if MC >= 260400
//$$         int dx = IntegerArgument.getInteger(context, "dx");
//#else
//$$         int dx = IntegerArgumentType.getInteger(context, "dx");
//#endif
//#if MC >= 260400
//$$         int dz = IntegerArgument.getInteger(context, "dz");
//#else
//$$         int dz = IntegerArgumentType.getInteger(context, "dz");
//#endif
//$$         ChunkPos center = player.chunkPosition();
//$$         ChunkPos target = new ChunkPos(FakePlayerDistanceCompat.chunkX(center) + dx, FakePlayerDistanceCompat.chunkZ(center) + dz);
//$$         ServerLevel level = FakePlayerDistanceCompat.levelOf(player);
//$$         ChunkMap map = ((ServerChunkCacheAccessor) level.getChunkSource()).dds$getChunkMap();
//$$         FakePlayerLoadingGraphAccess graph = (FakePlayerLoadingGraphAccess) map.getDistanceManager();
//$$         FakePlayerDistanceMessages.send(context.getSource(),
//$$                 "carpetddsaddition.fakeplayerdistance.probe.history",
//$$                 player.getName().getString(), dx, dz, FakePlayerDistanceCompat.chunkX(target), FakePlayerDistanceCompat.chunkZ(target),
//$$                 graph.dds$playerTicketMutationHistory(FakePlayerDistanceCompat.chunkKey(target)));
//$$         return 1;
//$$     }
//$$ //
//#endif
//#if MC >= 12104 && MC <= 260401
//$$ /** Read the native TicketStorage in one target Chunk; no mutation or watch. */
//$$ private static int tickets(CommandContext<CommandSourceStack> context) {
//$$     ServerPlayer player = fake(context);
//$$     if (player == null) return 0;
//#if MC >= 260400
//$$     int dx = IntegerArgument.getInteger(context, "dx");
//#else
//$$     int dx = IntegerArgumentType.getInteger(context, "dx");
//#endif
//#if MC >= 260400
//$$     int dz = IntegerArgument.getInteger(context, "dz");
//#else
//$$     int dz = IntegerArgumentType.getInteger(context, "dz");
//#endif
//$$     ChunkPos center = player.chunkPosition();
//$$     ChunkPos target = new ChunkPos(FakePlayerDistanceCompat.chunkX(center) + dx, FakePlayerDistanceCompat.chunkZ(center) + dz);
//$$     ServerLevel level = FakePlayerDistanceCompat.levelOf(player);
//$$     ChunkMap map = ((ServerChunkCacheAccessor) level.getChunkSource()).dds$getChunkMap();
//$$     String snapshot = ((FakePlayerLoadingGraphAccess) map.getDistanceManager())
//$$             .dds$nativeTicketSnapshot(FakePlayerDistanceCompat.chunkKey(target));
//$$     if (snapshot.isEmpty()) snapshot = FakePlayerDistanceMessages.format(context.getSource(),
//$$             "carpetddsaddition.fakeplayerdistance.probe.tickets.none");
//$$     FakePlayerDistanceMessages.send(context.getSource(),
//$$             "carpetddsaddition.fakeplayerdistance.probe.tickets",
//$$             player.getName().getString(), dx, dz, FakePlayerDistanceCompat.chunkX(target), FakePlayerDistanceCompat.chunkZ(target), snapshot);
//$$     return 1;
//$$ }
//$$ //
//#endif
//#if MC >= 12104 && MC <= 260401
//$$ /** Server-authoritative simulation setting; other modern ports remain experimental. */
//$$ private static int updateSimulation(CommandContext<CommandSourceStack> context, int requested) {
//$$     ServerPlayer player = fake(context);
//$$     if (player == null) return 0;
//$$     if (!distanceEditable(context)) return 0;
//$$     FakePlayerDistanceProfile next = FakePlayerDistance.profile(player.getUUID())
//$$             .withSimulationDistance(requested);
//$$     FakePlayerDistance.update(context.getSource().getServer(), player.getUUID(),
//$$             next, player.getName().getString());
//$$     if (FakePlayerDistanceFailSafe.isFaulted()) {
//$$         FakePlayerDistanceMessages.send(context.getSource(),
//$$                 "carpetddsaddition.fakeplayerdistance.error.fallback");
//$$         return 0;
//$$     }
//$$     int limit = FakePlayerDistanceCompat.serverOf(player).getPlayerList().getSimulationDistance();
//$$     String configured = requested == FakePlayerDistanceProfile.INHERIT
//$$             ? FakePlayerDistanceMessages.format(context.getSource(),
//$$                     "carpetddsaddition.fakeplayerdistance.label.server")
//$$             : Integer.toString(requested);
//#if MC >= 12111 && MC <= 260401
//$$     FakePlayerDistanceMessages.send(context.getSource(),
//$$             "carpetddsaddition.fakeplayerdistance.changed.simulation.verified",
//#else
//$$     FakePlayerDistanceMessages.send(context.getSource(),
//$$             "carpetddsaddition.fakeplayerdistance.changed.simulation.experimental",
//#endif
//$$             player.getName().getString(), configured,
//$$             requested == FakePlayerDistanceProfile.INHERIT ? limit : Math.min(requested, limit), limit);
//$$     return 1;
//$$ }
//#endif
//$$     private static int update(CommandContext<CommandSourceStack> context, int requested) {
//$$         ServerPlayer player = fake(context);
//$$         if (player == null) return 0;
//$$         if (!distanceEditable(context)) return 0;
//$$         FakePlayerDistanceProfile next = FakePlayerDistance.profile(player.getUUID()).withLoadingDistance(requested);
//$$         FakePlayerDistance.update(context.getSource().getServer(), player.getUUID(), next, player.getName().getString());
//$$         if (FakePlayerDistanceFailSafe.isFaulted()) {
//$$             FakePlayerDistanceMessages.send(context.getSource(),
//$$                     "carpetddsaddition.fakeplayerdistance.error.fallback");
//$$             return 0;
//$$         }
//$$         FakePlayerDistanceResolver.Result result = resolve(player);
//$$         String configured = requested == FakePlayerDistanceProfile.INHERIT
//$$                 ? FakePlayerDistanceMessages.format(context.getSource(), "carpetddsaddition.fakeplayerdistance.label.server")
//$$                 : Integer.toString(requested);
//#if MC >= 12111 && MC <= 260401
//$$         FakePlayerDistanceMessages.send(context.getSource(), "carpetddsaddition.fakeplayerdistance.changed.loading.verified",
//#elseif MC >= 12105
//$$         FakePlayerDistanceMessages.send(context.getSource(), "carpetddsaddition.fakeplayerdistance.changed.loading.experimental",
//#else
//$$         FakePlayerDistanceMessages.send(context.getSource(), "carpetddsaddition.fakeplayerdistance.changed.loading.legacy",
//#endif
//$$                 player.getName().getString(), configured, result.loadingEffective(),
//$$                 FakePlayerDistanceCompat.serverOf(player).getPlayerList().getViewDistance());
//$$         return 1;
//$$     }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.FakePlayerDistanceCarpetPlayerCommand")
public abstract class PlayerCommandDistanceMixin {}
//#endif
