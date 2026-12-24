/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Source-level checks for access semantics on every Minecraft build node.
 * Runtime lock/claim tests remain mandatory before shipping remote withdrawal.
 */
final class MaterialSupplyContainerAccessContractTest {
    private static String source(String file) throws Exception {
        Path root=Path.of("").toAbsolutePath();
        while(root!=null&&!Files.isRegularFile(root.resolve("src/main/rules/rules.json")))
            root=root.getParent();
        if(root==null)throw new IllegalStateException("Missing source tree");
        return Files.readString(root.resolve(
                "src/main/java/carpetddsaddition/feature/materialsupply/compat/"+file));
    }

    @Test void regionGeometryDoesNotGrantVanillaChestAccess() throws Exception {
        String access=source("MaterialSupplyContainerAccess.java");
        assertTrue(access.contains("BaseContainerBlockEntity"));
        assertTrue(access.contains("MaterialSupplyWorldScan.isOrdinaryStorage((BaseContainerBlockEntity)storage)"));
        String discovery=source("MaterialSupplyWorldScan.java");
        assertTrue(discovery.contains("entity instanceof ChestBlockEntity||entity instanceof BarrelBlockEntity||entity instanceof ShulkerBoxBlockEntity"));
        assertTrue(access.contains("canOpen(player)"));
        assertTrue(access.contains("player instanceof EntityPlayerMPFake"));
        assertTrue(access.contains("catch(RuntimeException error)"));
        assertTrue(access.contains("return false;"));
    }

    @Test void directAndShulkerTransactionsBothCheckAccessBeforeReadingAndCommitting()
            throws Exception {
        String transfer=source("MaterialSupplyInventoryTransfer.java");
        String guard="MaterialSupplyContainerAccess.canWithdraw(player,storage)";
        assertEquals(3,transfer.split("MaterialSupplyContainerAccess\\.canWithdraw\\(player,storage\\)",-1).length-1);
        assertTrue(transfer.indexOf(guard)<transfer.indexOf("storage.getContainerSize()"));
        int directPlan=transfer.indexOf("candidate.getCount()");
        int nestedPlan=transfer.indexOf("MaterialSupplyShulkerContentsCompat.prepare(");
        int directCheck=transfer.indexOf(guard,directPlan);
        int nestedCheck=transfer.indexOf(guard,nestedPlan);
        String commitCall="commit(player,target,targetSlot,storage,slot,";
        int directCommit=transfer.indexOf(commitCall,directPlan);
        int nestedCommit=transfer.indexOf(commitCall,nestedPlan);
        assertTrue(directPlan>=0&&directPlan<directCheck&&directCheck<directCommit&&directCommit<nestedPlan);
        assertTrue(nestedPlan<nestedCheck&&nestedCheck<nestedCommit);
    }

    @Test void aLockedSourceDoesNotPreventProbingLaterAuthorizedContainers() throws Exception {
        String transfer=source("MaterialSupplyInventoryTransfer.java");
        String remote=source("MaterialSupplyRemoteRestock.java");

        // Player/session revocation and target changes are terminal; a single
        // locked chest is not authority to abort the rest of the warehouse.
        assertTrue(transfer.contains("DENIED,SOURCE_BLOCKED,STALE_SOURCE"));
        // Four source-level gates are mandatory; failed source-write rollback
        // adds another SOURCE_BLOCKED path without weakening any of them.
        assertTrue(transfer.split(java.util.regex.Pattern.quote(
                "return refused(Status.SOURCE_BLOCKED)"),-1).length-1>=4);
        assertTrue(transfer.contains("if(size<=0||size>128)return refused(Status.SOURCE_BLOCKED)"));
        assertTrue(transfer.contains("if(!authorized.getAsBoolean())return refused(Status.DENIED)"));
        assertEquals(2,transfer.split(java.util.regex.Pattern.quote("if(!player.isAlive()||player.containerMenu==null||!authorized.getAsBoolean()"),-1).length-1);
        assertTrue(transfer.contains("if(!MaterialSupplyContainerAccess.canWithdraw(player,storage))return refused(Status.SOURCE_BLOCKED)"));
        assertTrue(remote.contains("if(result.status==MaterialSupplyInventoryTransfer.Status.DENIED"));
        assertTrue(remote.contains("||result.status==MaterialSupplyInventoryTransfer.Status.INVALID_TARGET"));
        assertTrue(remote.replaceAll("\\s+", "").contains("if(result.status==MaterialSupplyInventoryTransfer.Status.SOURCE_BLOCKED)continue;"));
    }

    @Test void pendingLootTablesAreNeverMaterialSources() throws Exception {
        String access=source("MaterialSupplyContainerAccess.java");
        assertTrue(access.contains("storage instanceof RandomizableContainerBlockEntity"));
        assertTrue(access.contains("storage instanceof MaterialSupplyLootTableState"));
        assertTrue(access.contains("dds$hasPendingLootTable()"));
        assertTrue(access.indexOf("dds$hasPendingLootTable()")
                <access.indexOf("canOpen(player)"));
        String mixinPath="src/main/java/carpetddsaddition/mixin/feature/materialsupply/RandomizableContainerBlockEntityMixin.java";
        Path root=Path.of("").toAbsolutePath();
        while(root!=null&&!Files.isRegularFile(root.resolve("src/main/rules/rules.json")))
            root=root.getParent();
        assertNotNull(root);
        String mixin=Files.readString(root.resolve(mixinPath));
        assertTrue(mixin.contains("MC >= 12005"));
        assertTrue(mixin.contains("@Shadow protected ResourceLocation lootTable"));
        assertTrue(mixin.contains("@Shadow protected ResourceKey<LootTable> lootTable"));
        assertTrue(mixin.contains("return lootTable!=null"));
        String config=Files.readString(root.resolve("src/main/resources/carpet-dds-addition.mixins.json"));
        assertTrue(config.contains("feature.materialsupply.RandomizableContainerBlockEntityMixin"));
    }

    @Test void userSelectedSourceGroupsCannotBypassTheServerAccessGate() throws Exception {
        String fallback=source("MaterialSupplyRemoteRestock.java");
        assertTrue(fallback.contains("MaterialSupplyProfileNetwork.activeRemoteSelection(player)"));
        assertTrue(fallback.contains("MaterialSupplyInventoryTransfer.move("));
        assertFalse(fallback.contains("storage.setItem("));
    }
}
