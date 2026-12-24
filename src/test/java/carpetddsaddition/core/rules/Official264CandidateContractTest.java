package carpetddsaddition.core.rules;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class Official264CandidateContractTest {
    private static Path root() {
        for (Path p=Path.of("").toAbsolutePath();p!=null;p=p.getParent())
            if (Files.exists(p.resolve("settings.json")) && Files.isDirectory(p.resolve("src/main"))) return p;
        throw new IllegalStateException("repo root not found");
    }

    private static String read(String name) throws Exception {
        return Files.readString(root().resolve("src/main/java/carpetddsaddition/"+name+".java"));
    }

    @Test void commandTreeRefreshAndPlayerRequirementAreExplicit() throws Exception {
        String commands=read("platform/carpet/DdsRuleCommandCompat");
        assertTrue(commands.contains("commands.carpet$getDispatcher()"));
        assertTrue(commands.contains("commands.carpet$refreshCommandTrees()"));
        assertTrue(commands.contains("server.getCommands().sendCommands(player)"));
        assertTrue(commands.contains("register(server.getCommands().getDispatcher())"));
        for (String name:new String[]{"hat","undoredo","commandcamera"})
            assertTrue(read("mixin/feature/"+name+"/CommandsMixin").contains("method = \"registerVanillaCommands\""),name);
        assertTrue(read("network/CarpetRuleMetadataSync").contains("CommandPermissionLevels.LEVEL_GAMEMASTERS.check(player.permissions())"));
    }

    @Test void candidateCoreNetworkRetainsNativeFakePlayerGate() throws Exception {
        for(String name:new String[]{"network/DdsProtocol","network/DdsServerNetwork","network/DdsFakePlayerIdentitySync",
                "network/XtpTransport","network/XtpServerNetwork","mixin/network/ClientboundCustomPayloadPacketMixin",
                "mixin/network/ServerboundCustomPayloadPacketMixin","mixin/network/ServerCustomPayloadMixin"})
            assertTrue(read(name).contains("MC <= 260401"),name);
        String nativeGate=read("feature/fakeplayerdistance/FakePlayerDistanceCapabilities");
        assertTrue(nativeGate.contains("mc == 260400"));
        assertTrue(nativeGate.contains("mc == 260400 || mc == 260401"));
        assertTrue(nativeGate.contains("nativeRuntimeVerified() && serverControlAvailable() && clientProtocolImplemented()"));
        assertTrue(carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceCapabilities.forMinecraft(260401).nativeRuntimeVerified());
        String harvest=read("feature/rightclickharvest/compat/RightClickHarvestCompat");
        assertTrue(harvest.contains("state.getSounds(level)"));
        assertTrue(harvest.contains("sounds.placeSound() : sounds.breakSound()).ifPresent"));
        assertTrue(harvest.contains("state.getSoundType()"));
    }
}
