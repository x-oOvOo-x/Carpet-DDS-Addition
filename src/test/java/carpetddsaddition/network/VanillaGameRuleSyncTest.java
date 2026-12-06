package carpetddsaddition.network;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

final class VanillaGameRuleSyncTest {
    @Test void validatesRuleIdentifiersAndActualValues() {
        assertTrue(VanillaGameRuleSync.validId("keepInventory"));
        assertTrue(VanillaGameRuleSync.validId("minecraft:keep_inventory"));
        assertFalse(VanillaGameRuleSync.validId("../world"));
        assertFalse(VanillaGameRuleSync.validId("broken\nname"));
        assertFalse(VanillaGameRuleSync.validId(""));
        assertTrue(VanillaGameRuleSync.validValue("false"));
        assertTrue(VanillaGameRuleSync.validValue("-1"));
        assertFalse(VanillaGameRuleSync.validValue("not_a_number"));
        assertFalse(VanillaGameRuleSync.validValue("1\n/gamerule"));
    }

    @Test void snapshotContainsOnlySafeReadOnlyFacts() {
        VanillaGameRuleSync.Record row=new VanillaGameRuleSync.Record(
                "minecraft:keep_inventory","true","false",true,
                "player","gamerule.keep_inventory");
        CompoundTag data=new CompoundTag();
        row.write(data,0);
        assertEquals("minecraft:keep_inventory",data.getStringOr("i0",""));
        assertEquals("true",data.getStringOr("v0",""));
        assertEquals("false",data.getStringOr("d0",""));
        assertEquals(1,data.getIntOr("b0",-1));
        assertEquals("player",data.getStringOr("c0",""));
        assertEquals("gamerule.keep_inventory",data.getStringOr("t0",""));
        assertFalse(data.contains("command"));
        assertFalse(data.contains("permission"));
    }

    private static String canonicalSource(String relativePath) throws Exception {
        for(Path root=Path.of("").toAbsolutePath();root!=null;root=root.getParent()){
            if(Files.isRegularFile(root.resolve("settings.json")))
                return Files.readString(root.resolve(relativePath)).replace("\r\n","\n");
        }
        throw new java.io.IOException("CDA repository root not found");
    }

    @Test void packetRequiresServerPermissionsAndClientCapability() throws Exception {
        String source=canonicalSource(
                "src/main/java/carpetddsaddition/network/VanillaGameRuleSync.java");
        assertTrue(source.contains("VanillaGameRuleSync::mayRead"));
        assertTrue(source.contains("DdsServerNetwork.doesClientSupportS2C(player,PAGE_S2C)"));
        assertTrue(source.contains("Commands.LEVEL_GAMEMASTERS.check(player.permissions())"));
        assertTrue(source.contains("player.hasPermissions(2)"));
        assertTrue(source.contains("MIN_REQUEST_INTERVAL_MS"));
        assertTrue(source.contains("PAGE_SIZE=20,MAX_RULES=512,MAX_PAGES=26"));
        assertFalse(source.contains("setGameRule"));
        assertFalse(source.contains("sendCommand"));
        String bootstrap=canonicalSource(
                "src/main/java/carpetddsaddition/core/bootstrap/DdsNetworkBootstrap.java");
        assertTrue(bootstrap.contains("VanillaGameRuleSync.registerPackets();"));
        assertFalse(bootstrap.contains("//#if"),
                "The business bootstrap must remain version-macro-free");
        assertTrue(source.contains("//#if MC < 260000"),
                "Only the network compatibility adapter may gate legacy registration");
    }
}
