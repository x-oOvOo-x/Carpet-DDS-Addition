package carpetddsaddition.network;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class CarpetRuleMetadataSyncTest {
    private static String readCanonicalSource() throws java.io.IOException {
        for(java.nio.file.Path root=java.nio.file.Path.of("").toAbsolutePath();
                root!=null;root=root.getParent()){
            if(java.nio.file.Files.isRegularFile(root.resolve("settings.json")))
                return java.nio.file.Files.readString(root.resolve(
                        "src/main/java/carpetddsaddition/network/CarpetRuleMetadataSync.java"));
        }
        throw new java.io.IOException("CDA repository root not found");
    }
    public static final class RuleWithChoices {
        public List<String> suggestions(){return List.of("off","mainhand","all");}
    }
    public static final class TooManyChoices {
        public List<String> suggestions(){return Collections.nCopies(17,"x");}
    }
    public static final class InvalidChoices {
        public List<String> suggestions(){return List.of("good","bad"+(char)10+"value");}
    }

    public interface AccessibleRule {
        String name();
        Boolean value();
        List<String> suggestions();
    }

    private static final class HiddenRule implements AccessibleRule {
        public String name(){return "ddsNetworkProtocol";}
        public Boolean value(){return Boolean.TRUE;}
        public List<String> suggestions(){return List.of("true","false");}
    }

    @Test void persistencePathUsesMappedApisAcrossMinecraftVersions() throws Exception {
        String source=readCanonicalSource();
        assertTrue(source.contains("//$$ import net.minecraft.world.level.storage.LevelResource;"));
        assertTrue(source.contains("//$$ world=server.getWorldPath(LevelResource.ROOT);"));
        assertTrue(source.contains(
                "world=server.getStorageSource().getBaseDir().resolve(server.getLevelIdName());"));
        assertFalse(source.contains("Class.forName(\"net.minecraft.world.level.storage.LevelResource\")"));
        assertFalse(source.contains("getMethod(\"getWorldPath\""));
    }

    @Test void persistencePermissionUsesMappedGamemasterChecks() throws Exception {
        String source=readCanonicalSource();
        assertTrue(source.contains("//$$ import net.minecraft.commands.Commands;"));
        assertTrue(source.contains(
                "//$$ return Commands.LEVEL_GAMEMASTERS.check(player.permissions());"));
        assertTrue(source.contains("return player.hasPermissions(2);"));
        assertFalse(source.contains("getMethod(\"permissions\""));
        assertFalse(source.contains("getMethod(\"hasPermissions\""));
    }

    @Test void readsRulesFromNonPublicCarpetImplementations() throws Exception {
        HiddenRule rule=new HiddenRule();
        assertEquals("ddsNetworkProtocol",CarpetRuleMetadataSync.invoke(rule,"name","getName"));
        assertEquals(Boolean.TRUE,CarpetRuleMetadataSync.invoke(rule,"value","getAsString"));
        assertEquals(List.of("true","false"),CarpetRuleMetadataSync.readSuggestions(rule));
    }

    @Test void readsBoundedServerDefinedRuleOptions(){
        assertEquals(List.of("off","mainhand","all"),
                CarpetRuleMetadataSync.readSuggestions(new RuleWithChoices()));
        assertTrue(CarpetRuleMetadataSync.readSuggestions(new TooManyChoices()).isEmpty());
        assertTrue(CarpetRuleMetadataSync.readSuggestions(new InvalidChoices()).isEmpty());
    }

    public interface CategorizedRule {
        List<String> categories();
    }
    private static final class HiddenCategorizedRule implements CategorizedRule {
        public List<String> categories(){return List.of("feature","survival");}
    }
    @Test void readsCategoriesThroughPublicInterfaces(){
        assertEquals(List.of("feature","survival"),
                CarpetRuleMetadataSync.readCategories(new HiddenCategorizedRule()));
    }

    @Test void combinationMetadataIsExplicitAndRestrictedToVerifiedDdsRules(){
        assertEquals("none",CarpetRuleMetadataSync.combinationEmpty("carpet-dds-addition",
                "explosionNoBlockDamage","carpet-dds-addition"));
        assertEquals("none",CarpetRuleMetadataSync.combinationEmpty("carpet-dds-addition",
                "naturalPassiveSpawning","carpet-dds-addition"));
        assertEquals("false",CarpetRuleMetadataSync.combinationEmpty("carpet-dds-addition",
                "easyMining","carpet-dds-addition"));
        assertNull(CarpetRuleMetadataSync.combinationEmpty("carpet-dds-addition",
                "autoRestock","carpet-dds-addition"));
        assertNull(CarpetRuleMetadataSync.combinationEmpty("carpet",
                "explosionNoBlockDamage","carpet-dds-addition"));
        assertNull(CarpetRuleMetadataSync.combinationEmpty("carpet-dds-addition",
                "explosionNoBlockDamage",null));
    }

    @Test void avoidsSentinelsThatDtWouldRejectForTwoChoiceRules(){
        CarpetRuleMetadataSync.Record shortChoices=new CarpetRuleMetadataSync.Record(
                "carpet-dds-addition","explosionNoBlockDamage","none","none",
                "carpet-dds-addition","Carpet DDS Addition",0,
                List.of("none","all"),List.of("feature"),"none");
        CompoundTag packet=new CompoundTag();
        shortChoices.write(packet,0);
        assertTrue(packet.contains("q0"));
        assertFalse(packet.contains("e0"));
        assertFalse(packet.contains("a0"));
    }

    @Test void sendsOptionalOptionsWithoutChangingExistingMetadataFields(){
        CarpetRuleMetadataSync.Record record=new CarpetRuleMetadataSync.Record("carpet","autoRestock",
                "mainhand","off","carpet",0,List.of("off","mainhand","all"));
        CompoundTag data=new CompoundTag();
        record.write(data,0);
        assertTrue(data.contains("m0"));
        assertTrue(data.contains("p0"));
        assertTrue(data.contains("q0"));
        assertTrue(data.contains("s0_0"));
        assertTrue(data.contains("s0_2"));
        CarpetRuleMetadataSync.Record named=new CarpetRuleMetadataSync.Record(
                "carpet-dds-addition","ddsNetworkProtocol","true","true",
                "carpet-dds-addition","Carpet DDS Addition",0,List.of("true","false"));
        named.write(data,1);
        assertTrue(data.contains("o1"));
        assertTrue(data.contains("l1"));
        CarpetRuleMetadataSync.Record categorized=new CarpetRuleMetadataSync.Record(
                "carpet-dds-addition","quickContainerAccess","true","false",
                "carpet-dds-addition","Carpet DDS Addition",0,List.of("true","false"),
                List.of("feature","survival"));
        categorized.write(data,2);
        assertTrue(data.contains("t2"));
        assertTrue(data.contains("c2_0"));
        assertTrue(data.contains("c2_1"));
        CarpetRuleMetadataSync.Record multi=new CarpetRuleMetadataSync.Record(
                "carpet-dds-addition","explosionNoBlockDamage","none","none",
                "carpet-dds-addition","Carpet DDS Addition",0,
                List.of("none","all","creeper","tnt"),
                List.of("feature","survival"),"none");
        multi.write(data,3);
        assertTrue(data.contains("e3"));
        assertTrue(data.contains("a3"));
        assertFalse(data.contains("e2"));
    }
}
