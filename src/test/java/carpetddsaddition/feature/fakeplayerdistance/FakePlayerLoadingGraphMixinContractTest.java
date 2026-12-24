package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerLoadingGraphMixinContractTest {
    private static String source(String name) throws Exception {
        Path root = Path.of("").toAbsolutePath();
        while (root != null && !Files.exists(root.resolve("settings.json"))) root = root.getParent();
        assertNotNull(root);
        return Files.readString(root.resolve(name));
    }

    @Test void nativePlayerLoadingHooksAreLimitedToAuditedVersionAndVanillaGraph() throws Exception {
        String prefix = "src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/";
        String manager = source(prefix + "DistanceManagerLoadingMixin.java");
        String tracker = source(prefix + "PlayerTicketTrackerLoadingMixin.java");
        String fixed = source(prefix + "FixedPlayerDistanceChunkTrackerLoadingMixin.java");
        String config = source("src/main/resources/carpet-dds-addition.mixins.json");

        for (String code : new String[]{manager, tracker, fixed}) {
            assertTrue(code.contains("//#if MC >= 12105 && MC <= 260401"));
            assertTrue(code.contains("@Pseudo"));
            for (String line : code.split("\\R")) {
                assertFalse(line.trim().startsWith("//$") && !line.trim().startsWith("//$$"),
                        "Invalid preprocessor marker: " + line);
            }
        }
        assertTrue(manager.contains("@Mixin(DistanceManager.class)"));
        assertTrue(manager.contains("playersPerChunk"));
        assertTrue(manager.contains("dds$refreshSource(FakePlayerDistanceCompat.chunkKey(position.chunk()))"));
        assertTrue(manager.contains("dds$refreshAllSources()"));
        assertTrue(tracker.contains("@Inject(method = \"updateViewDistance(I)V\", at = @At(\"TAIL\"))"));
        assertTrue(manager.contains("offsetForNativeTicketGraph(graphThreshold, requested)"));
        assertTrue(manager.contains("expandedGraphThreshold("));
        assertTrue(manager.contains("int requested = baseline;"));
        assertTrue(manager.contains("if (player instanceof EntityPlayerMPFake)"));
        assertTrue(manager.contains("dds$refreshOccupiedSources()"));
        assertTrue(manager.contains("dds$vanillaSourceLevel(long sourceChunk)"));
        assertTrue(manager.contains("offsetForNativeTicketGraph(graphThreshold, baseline)"));
        assertTrue(fixed.contains("if (!FakePlayerDistanceFailSafe.controlEnabled()) return graph.dds$vanillaSourceLevel(chunk);"));
        assertTrue(fixed.contains("&& !FakePlayerDistanceFailSafe.isFaulted()) return original;"));
        assertTrue(fixed.contains("dds$loadingGraph().dds$vanillaSourceLevel(chunk)"));
        assertTrue(fixed.contains("//#if MC >= 12105 && MC <= 12111"));
        assertTrue(fixed.contains("//#else"));
        assertTrue(fixed.contains("//#endif"));

        int sourceCatchStart = manager.indexOf("catch (RuntimeException error)", manager.indexOf("public int dds$sourceLevel"));
        int sourceCatchEnd = manager.indexOf("//$$         }", sourceCatchStart);
        assertTrue(sourceCatchStart >= 0 && sourceCatchEnd > sourceCatchStart);
        String sourceCatch = manager.substring(sourceCatchStart, sourceCatchEnd);
        assertTrue(sourceCatch.contains("FakePlayerDistanceFailSafe.onFailure(\"loading-source\", error);"));
        assertTrue(sourceCatch.contains("throw error;"),
                "A failed source calculation must propagate so the outer hook can use the baseline-preserving fallback while the graph remains expanded");
        assertFalse(sourceCatch.contains("return 0;"),
                "A failed calculation must not widen the player source to level zero while the graph is expanded");
        assertTrue(tracker.contains("dds$baseViewDistance = threshold;"));
        assertTrue(tracker.contains("@Shadow @Final private Long2IntMap queueLevels;"));
        assertTrue(tracker.contains("@Shadow @Final private LongSet toUpdate;"));
        assertTrue(tracker.contains("return queueLevels.get(chunk);"));
        assertTrue(tracker.contains("return toUpdate.contains(chunk);"));
        assertTrue(tracker.contains("@Shadow @Final private Long2IntMap toUpdateFromLevel;"));
        assertTrue(tracker.contains("return toUpdateFromLevel.containsKey(chunk);"));
        assertTrue(manager.contains("if (!FakePlayerDistanceCompat.supportedVersion()) return;"));
        assertTrue(tracker.contains("if (dds$internalUpdate) return;"));
        assertTrue(tracker.contains("finally { dds$internalUpdate = false; }"));
        assertTrue(tracker.contains("@Shadow public abstract void updateViewDistance(int distance);"));
        assertFalse(manager.contains("serverRadius - radius"));
        assertTrue(tracker.contains("DistanceManager$PlayerTicketTracker"));
        assertTrue(tracker.contains("((ChunkTracker) (Object) this).update(chunk, sourceLevel, false)"));
        assertTrue(fixed.contains("DistanceManager$FixedPlayerDistanceChunkTracker"));
        assertTrue(fixed.contains("this instanceof FakePlayerLoadingTrackerAccess"));
        assertTrue(fixed.contains("getLevelFromSource(J)I"));
        assertTrue(config.contains("feature.fakeplayerdistance.DistanceManagerLoadingMixin"));
        assertTrue(config.contains("feature.fakeplayerdistance.PlayerTicketTrackerLoadingMixin"));
        assertTrue(config.contains("feature.fakeplayerdistance.FixedPlayerDistanceChunkTrackerLoadingMixin"));
        assertTrue(config.contains("feature.fakeplayerdistance.TicketStoragePlayerLoadingTraceMixin"));
    }

    @Test void syntheticOuterOwnerMustNotBeClearedByMixinConstructorInitializer() throws Exception {
        // MC 26.2 real integrated-server startup reported an NPE at the
        // PlayerTicketTracker constructor tail when this$0 was null.
        String prefix = "src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/";
        for (String mixin : new String[]{
                "PlayerTicketTrackerLoadingMixin.java",
                "FixedPlayerDistanceChunkTrackerLoadingMixin.java"}) {
            String code = source(prefix + mixin);
            assertTrue(code.contains("//#if MC >= 12105 && MC <= 12111"));
            assertTrue(code.contains("@Shadow(remap = false) @Final private DistanceManager this$0;"),
                    "Retain the existing 26.2 verified owner path");
            assertTrue(code.contains("@Unique private DistanceManager dds$owner;"),
                    "1.21.10/11 must not shadow the missing synthetic owner");
            assertTrue(code.contains("dds$owner = owner;"),
                    "Capture the 1.21.11 constructor owner");
            assertFalse(code.contains("this$0 = null"),
                    mixin + " must never emit a null initializer for Vanilla's captured outer instance");
        }
    }

    @Test void ticketProbeAcrossReviewedModernTargetsIsReadOnlyAndHonestAboutSharedTickets() throws Exception {
        String prefix = "src/main/java/carpetddsaddition/";
        String command = source(prefix + "mixin/feature/fakeplayerdistance/PlayerCommandDistanceMixin.java");
        String manager = source(prefix + "mixin/feature/fakeplayerdistance/DistanceManagerLoadingMixin.java");
        String tracker = source(prefix + "mixin/feature/fakeplayerdistance/PlayerTicketTrackerLoadingMixin.java");
        String fixed = source(prefix + "mixin/feature/fakeplayerdistance/FixedPlayerDistanceChunkTrackerLoadingMixin.java");
        String access = source(prefix + "feature/fakeplayerdistance/compat/FakePlayerLoadingGraphAccess.java");
        assertTrue(command.contains("Commands.literal(\"probe\")"));
        assertTrue(command.contains("IntegerArgumentType.integer(-32, 32)"));
        assertTrue(command.contains("private static int probe("));
        assertTrue(command.contains("net.minecraft.world.level.ChunkPos"));
        assertTrue(command.contains("dds$hasPlayerLoadingTicket(FakePlayerDistanceCompat.chunkKey(target))"));
        assertTrue(command.contains("new ChunkPos(FakePlayerDistanceCompat.chunkX(center) + dx, FakePlayerDistanceCompat.chunkZ(center) + dz)"));
        assertTrue(command.contains("FakePlayerDistanceCompat.chunkX(target), FakePlayerDistanceCompat.chunkZ(target)"));
        assertFalse(command.contains("center.x + dx"));
        assertFalse(command.contains("center.z + dz"));
        assertFalse(command.contains("target.x, target.z"));
        assertTrue(command.contains("snapshot") || command.contains("all players and other contributors"));
        assertTrue(manager.contains("ticketStorage.getTickets(chunk).stream()"));
        assertTrue(command.contains("dds$sourceLevel(FakePlayerDistanceCompat.chunkKey(center))"));
        assertTrue(command.contains("dds$playerGraphLevel(FakePlayerDistanceCompat.chunkKey(target))"));
        assertTrue(command.contains("dds$playerGraphThreshold()"));
        assertTrue(command.contains("dds$playerBaseThreshold()"));
        assertTrue(command.contains("dds$playerQueueLevel(FakePlayerDistanceCompat.chunkKey(target))"));
        assertTrue(command.contains("dds$playerPendingLevelUpdate(FakePlayerDistanceCompat.chunkKey(target))"));
        assertTrue(command.contains("dds$lastPlayerTicketMutation(FakePlayerDistanceCompat.chunkKey(target))"));
        assertTrue(manager.contains("((FakePlayerTicketMutationAccess) ticketStorage).dds$lastPlayerTicketMutation(chunk)"));
        assertTrue(access.contains("String dds$lastPlayerTicketMutation(long chunk);"));
        String ticketTrace = source(prefix + "mixin/feature/fakeplayerdistance/TicketStoragePlayerLoadingTraceMixin.java");
        assertTrue(ticketTrace.contains("//#if MC >= 12105 && MC <= 260401"));
        assertTrue(ticketTrace.contains("@Mixin(TicketStorage.class)"));
        assertTrue(ticketTrace.contains("addTicket(JLnet/minecraft/server/level/Ticket;)Z"));
        assertTrue(ticketTrace.contains("removeTicket(JLnet/minecraft/server/level/Ticket;)Z"));
        assertTrue(ticketTrace.contains("if (ticket.getType() != TicketType.PLAYER_LOADING) return;"));
        assertTrue(ticketTrace.contains("FakePlayerTicketMutationJournal"));
        assertTrue(ticketTrace.contains("dds$watch.last(chunk)"));
        assertTrue(ticketTrace.contains("dds$watch.history(chunk)"));
        assertTrue(ticketTrace.contains("dds$watch.record(chunk, action + \" #\" + sequence)"));
        assertFalse(ticketTrace.contains("dds$watchedMutations"));
        assertFalse(ticketTrace.contains("ticketStorage.addTicket("));
        assertFalse(ticketTrace.contains("ticketStorage.removeTicket("));
        assertTrue(command.contains("carpetddsaddition.fakeplayerdistance.probe.mutation"));
        assertTrue(command.contains("Commands.literal(\"history\")"));
        assertTrue(command.contains("Commands.literal(\"tickets\")"));
        assertTrue(command.contains("private static int tickets("));
        assertTrue(command.contains("dds$nativeTicketSnapshot(FakePlayerDistanceCompat.chunkKey(target))"));
        assertTrue(manager.contains("ticketStorage.getTickets(chunk)"));
        assertTrue(manager.contains("Math.min(12, tickets.size())"));
        assertTrue(manager.contains("snapshot.append(tickets.get(i))"));
        assertTrue(access.contains("String dds$nativeTicketSnapshot(long chunk);"));
        assertTrue(command.contains("private static int history("));
        assertTrue(command.contains("dds$playerTicketMutationHistory(FakePlayerDistanceCompat.chunkKey(target))"));
        assertTrue(manager.contains("((FakePlayerTicketMutationAccess) ticketStorage).dds$playerTicketMutationHistory(chunk)"));
        assertTrue(access.contains("String dds$playerTicketMutationHistory(long chunk);"));
        assertTrue(command.contains("dds$nativeServerViewDistance()"));
        assertTrue(command.contains("carpetddsaddition.fakeplayerdistance.probe.views"));
        String chunkMap = source(prefix + "mixin/feature/fakeplayerdistance/ChunkMapMixin.java");
        String trackingAccess = source(prefix + "feature/fakeplayerdistance/compat/FakePlayerDistanceTrackingAccess.java");
        assertTrue(chunkMap.contains("int dds$nativeServerViewDistance() { return serverViewDistance; }"));
        assertTrue(trackingAccess.contains("int dds$nativeServerViewDistance();"));
        // The view update is per-world and may not update the native ticket
        // baseline; the expanded graph must still reconcile immediately.
        assertTrue(chunkMap.contains("//#if MC >= 12105 && MC <= 260401"));
        assertTrue(chunkMap.contains("@Inject(method = \"setServerViewDistance(I)V\", at = @At(\"TAIL\"))"));
        assertTrue(chunkMap.contains("getDistanceManager()).dds$refreshAllSources()"));
        assertFalse(chunkMap.contains("ticketStorage.addTicket("));
        assertFalse(chunkMap.contains("ticketStorage.removeTicket("));
        assertTrue(manager.contains("dds$loadingTracker.dds$viewThreshold()"));
        assertTrue(manager.contains("dds$loadingTracker.dds$baseViewThreshold()"));
        assertTrue(manager.contains("dds$loadingTracker.dds$queueLevel(chunk)"));
        assertTrue(manager.contains("dds$loadingTracker.dds$hasPendingUpdate(chunk)"));
        assertTrue(manager.contains("int graphThreshold = dds$playerGraphThreshold();"));
        assertTrue(tracker.contains("dds$refreshAllSources();"));
        assertTrue(manager.contains("FakePlayerLoadingGraphLevels"));
        assertTrue(tracker.contains("@Shadow private int viewDistance;"));
        assertTrue(fixed.contains("@Shadow @Final protected Long2ByteMap chunks;"));
        assertTrue(fixed.contains("return chunks.get(chunk) & 0xff;"));
        String graphLevels = source("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerLoadingGraphLevels.java");
        assertTrue(graphLevels.contains("int dds$graphLevel(long chunk);"));
        assertTrue(manager.contains("ticket.getType() == TicketType.PLAYER_LOADING"));
        assertTrue(access.contains("boolean dds$hasPlayerLoadingTicket(long chunk);"));
        assertFalse(manager.contains("ticketStorage.addTicket("));
        assertFalse(manager.contains("ticketStorage.removeTicket("));
        for (String language : new String[]{"en_us", "zh_cn"}) {
            String json = source("src/main/resources/assets/carpet-dds-addition/lang/" + language + ".json");
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.probe.present"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.probe.absent"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.probe.graph"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.probe.queue"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.probe.mutation"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.probe.history"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.probe.tickets"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.probe.tickets.none"));
            assertTrue(json.contains("carpetddsaddition.fakeplayerdistance.probe.views"));
        }
    }

    @Test void sourceGraphChangesNeitherNativeSimulationNorAddsTickets() throws Exception {
        String prefix = "src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/";
        for (String name : new String[]{"DistanceManagerLoadingMixin.java",
                "PlayerTicketTrackerLoadingMixin.java",
                "FixedPlayerDistanceChunkTrackerLoadingMixin.java"}) {
            String code = source(prefix + name);
            assertFalse(code.contains("addTicket("));
            assertFalse(code.contains("removeTicket("));
            assertFalse(code.contains("PLAYER_SIMULATION"));
        }
        // Native acceptance and optional DT transport are both required.
        FakePlayerDistanceCapabilities caps = FakePlayerDistanceCapabilities.forMinecraft(260200);
        assertTrue(caps.clientProtocolImplemented());
        assertTrue(caps.editorAvailable());
        assertTrue(FakePlayerDistanceCapabilities.forMinecraft(12111).editorAvailable());
        assertTrue(FakePlayerDistanceCapabilities.forMinecraft(260102).editorAvailable());
        assertTrue(caps.loadingContributionImplemented());
        assertTrue(caps.simulationContributionImplemented());
    }
}
