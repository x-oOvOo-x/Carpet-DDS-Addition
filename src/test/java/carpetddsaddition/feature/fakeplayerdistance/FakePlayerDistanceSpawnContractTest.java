package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerDistanceSpawnContractTest {
    private static String read(String path) throws Exception {
        Path root = Path.of("").toAbsolutePath();
        while (root != null && !Files.exists(root.resolve("settings.json"))) root = root.getParent();
        assertNotNull(root);
        return Files.readString(root.resolve(path));
    }

    private static void assertJoinGuard(String source, String declaration) {
        int declarationIndex = source.indexOf(declaration);
        assertTrue(declarationIndex >= 0, declaration);
        int guardIndex = source.lastIndexOf("//#", declarationIndex);
        assertTrue(guardIndex >= 0, declaration);
        assertEquals("//#if MC >= 12111 && MC <= 260401",
                source.substring(guardIndex, declarationIndex).lines().findFirst().orElse("").trim(),
                declaration);
    }

    @Test void commandOnlyQueuesAfterAcceptedSpawnAndActualJoinConfirms() throws Exception {
        String command = read("src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/PlayerCommandDistanceMixin.java");
        String tracker = read("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceSpawnFeedback.java");
        String carpet = read("src/main/java/carpetddsaddition/CarpetDDSAddition.java");
        assertTrue(command.contains("@Inject(method = \"spawn\""));
        assertTrue(command.contains("@Inject(method = \"spawn\", at = @At(\"HEAD\"))"));
        assertTrue(command.contains("@Inject(method = \"spawn\", at = @At(\"RETURN\"))"));
        assertTrue(command.contains("if (cir.getReturnValue() != 1)"));
        assertTrue(command.contains("FakePlayerDistanceSpawnFeedback.cancel("));
        assertTrue(command.contains("FakePlayerDistanceSpawnFeedback.begin("));
        assertFalse(command.contains("FakePlayerDistanceMessages.sendStatus(context.getSource(), player, true)"));
        assertTrue(carpet.contains("FakePlayerDistanceSpawnFeedback.onPlayerJoined(player)"));
        assertTrue(tracker.contains("player instanceof EntityPlayerMPFake"));
        assertTrue(tracker.contains("((EntityPlayerMPFake) player).isAShadow"));
        assertTrue(tracker.contains("PENDING.remove("));
        assertTrue(tracker.contains("MAX_PENDING = 128"));
        assertTrue(tracker.contains("EXPIRY_NANOS"));
        assertTrue(tracker.contains("onServerClosed(MinecraftServer server)"));
        assertTrue(tracker.contains("FakePlayerDistanceMessages.sendStatus(request.source, player, true)"));
    }

    @Test void spawnDistanceStatusIsRuleGatedAndDoesNotDuplicateVanillaJoinMessage() throws Exception {
        String tracker = read("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceSpawnFeedback.java");
        String messages = read("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceMessages.java");
        assertTrue(tracker.contains("if (!DDSRules.fakePlayerChunkDistanceControl()) return;"));
        assertTrue(tracker.indexOf("if (!DDSRules.fakePlayerChunkDistanceControl()) return;")
                < tracker.indexOf("PENDING.put("));
        assertTrue(tracker.lastIndexOf("if (!DDSRules.fakePlayerChunkDistanceControl()) return;")
                > tracker.indexOf("PENDING.remove(player.getName()"));
        assertFalse(messages.contains("if (spawned) send(source, \"carpetddsaddition.fakeplayerdistance.spawn.confirmed\""));
    }

    @Test void joinDecorationKeepsOriginalBroadcastAndFallback() throws Exception {
        String mixin = read("src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/PlayerListJoinMessageMixin.java");
        String tracker = read("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceSpawnFeedback.java");
        String messages = read("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceMessages.java");
        assertJoinGuard(mixin, "import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;");
        assertJoinGuard(mixin, "@Mixin(PlayerList.class)");
        assertJoinGuard(tracker, "if (server != boundServer) return null;");
        assertJoinGuard(tracker, "if (server != boundServer) return;");
        assertJoinGuard(messages, "import net.minecraft.network.chat.HoverEvent;");
        assertJoinGuard(messages, "public static Component decorateJoin(");
        assertFalse(mixin.contains("//#if MC >= 12111 && MC <= 260300"));
        assertFalse(tracker.contains("//#if MC >= 12111 && MC <= 260300"));
        assertFalse(messages.contains("//#if MC >= 12111 && MC <= 260300"));
        assertTrue(messages.contains("Component.literal(\"[i]\")"));
        assertTrue(mixin.contains("ServerPlayer player, CommonListenerCookie cookie"));
        assertTrue(mixin.contains("require = 0"));
        assertTrue(mixin.contains("original.call(list, decorated, overlay)"));
        assertTrue(mixin.indexOf("original.call(list, decorated, overlay)") < mixin.indexOf("markJoinDecorated("));
        assertTrue(tracker.contains("request.decoratedPlayer == player"));
        assertTrue(tracker.contains("sender != null && request.decoratedPlayer"));
        assertTrue(messages.contains("original.copy().append("));
        assertTrue(messages.contains("fake.isAShadow"));
        assertTrue(messages.contains("FakePlayerDistanceSpawnFeedback.sourceForJoin(server, player)"));
        assertTrue(messages.contains("new HoverEvent.ShowText(hover)"));
        assertTrue(messages.contains("DISTANCE + \"status.joinHint\""));
        assertTrue(messages.contains("FakePlayerDistanceCompat.capabilities().nativeRuntimeVerified() ? \".verified\" : \".experimental\""));
        assertTrue(messages.contains("DISTANCE + \"status.loading\" + acceptance"));
        assertTrue(messages.contains("DISTANCE + \"status.simulation\" + acceptance"));
        assertFalse(messages.contains("假人加载目标 / Fake player distance target"));
    }

    @Test void automaticJoinUsesCarpetLanguageWithoutChangingPlayerPreference() throws Exception {
        String messages = read("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceMessages.java");
        assertTrue(messages.contains("source != null && source.getPlayer() != null"));
        assertTrue(messages.contains("? source.getPlayer().clientInformation().language()"));
        assertTrue(messages.contains(": CarpetSettings.language;"));
        assertTrue(messages.contains("return normalizeLocale(language);"));
        assertEquals("zh_cn", carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceMessages.normalizeLocale("zh_cn"));
        assertEquals("zh_cn", carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceMessages.normalizeLocale("ZH_TW"));
        assertEquals("en_us", carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceMessages.normalizeLocale("en_us"));
        assertEquals("en_us", carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceMessages.normalizeLocale("fr_fr"));
        assertEquals("en_us", carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceMessages.normalizeLocale(null));
    }

    @Test void simulationStateDoesNotClaimUnimplementedTickContribution() throws Exception {
        String messages = read("src/main/java/carpetddsaddition/feature/fakeplayerdistance/compat/FakePlayerDistanceMessages.java");
        // Only the six scoped nodes may report verified native simulation. The 1.21.4+
        // source adapters report experimental values until their own runtime acceptance;
        // earlier versions report pending.
        int start = messages.indexOf("String simulationConfigured");
        int verifiedGuard = messages.indexOf("//#if MC >= 12111 && MC <= 260401", start);
        int verified = messages.indexOf("status.simulation.verified", verifiedGuard);
        int verifiedEffective = messages.indexOf("result.simulationEffective()", verified);
        int experimentalGuard = messages.indexOf("//#elseif MC >= 12104", verified);
        int experimental = messages.indexOf("status.simulation.experimental", experimentalGuard);
        int experimentalEffective = messages.indexOf("result.simulationEffective()", experimental);
        int alternative = messages.indexOf("//#else", experimentalEffective);
        int pending = messages.indexOf("status.simulation.pending", alternative);
        int endGuard = messages.indexOf("//#endif", pending);

        assertTrue(start >= 0 && verifiedGuard > start);
        assertTrue(verified > verifiedGuard && verifiedEffective > verified && verifiedEffective < experimentalGuard);
        assertTrue(experimentalGuard > verified && experimental > experimentalGuard);
        assertTrue(experimentalEffective > experimental && experimentalEffective < alternative);
        assertTrue(alternative > experimental && pending > alternative && endGuard > pending);
        assertTrue(messages.contains("FakePlayerDistance.resolve("));
    }
}
