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
 * Structural regression checks for the multi-version NBT/component adapter.
 * These do NOT replace live chest/QCA transaction and rollback verification.
 */
final class MaterialSupplyShulkerSourceContractTest {
    private static String source(String relative) throws Exception {
        Path dir=Path.of("").toAbsolutePath();
        while(dir!=null&&!Files.isRegularFile(dir.resolve("src/main/rules/rules.json")))
            dir=dir.getParent();
        if(dir==null)throw new IllegalStateException("Missing source root");
        return Files.readString(dir.resolve("src/main/java/carpetddsaddition/feature/materialsupply/compat/"+relative));
    }

    @Test void shulkerContentsUseBothVanillaFormatsWithoutMutatingOriginal() throws Exception {
        String code=source("MaterialSupplyShulkerContentsCompat.java");
        assertTrue(code.contains("MC >= 12005"));
        assertTrue(code.contains("ItemContainerContents.fromItems(contents)"));
        assertTrue(code.contains("ContainerHelper.loadAllItems(tag,contents)"));
        assertTrue(code.contains("ContainerHelper.saveAllItems(updated,contents)"));
        assertTrue(code.contains("ItemStack nextBox=box.copy()"));
        assertTrue(code.contains("nextBox.set(DataComponents.CONTAINER"));
        assertFalse(code.contains("box.set(DataComponents.CONTAINER"));
        assertTrue(code.contains("nextBox.getOrCreateTagElement"));
    }

    @Test void nestedSourcesAreBoundedAndRespectQcaCapacity() throws Exception {
        String code=source("MaterialSupplyShulkerContentsCompat.java");
        assertTrue(code.contains("MAX_BOXES_PER_SOURCE=8"));
        assertTrue(code.contains("QuickContainerAccessLease.shulkerCapacity()"));
        assertTrue(code.contains("capacity!=27&&capacity!=54"));
        assertTrue(code.contains("QuickContainerAccessLease.isHeldByAnyone(box)"));
        assertTrue(code.contains("QuickContainerAccessItems.isShulker(candidate)"));
        assertTrue(code.contains("for(int i=capacity;i<contents.size();i++)"));
        assertTrue(code.contains("QuickContainerAccessItems.sameItemAndData(candidate,expected)"));
    }

    @Test void serverWithdrawalsVerifySourceBeforeCreditingInventory() throws Exception {
        String code=source("MaterialSupplyInventoryTransfer.java");
        int commit=code.indexOf("static Result commitSlots(");
        int sourceWrite=code.indexOf("storage.setItem(sourceSlot,sourceAfter.copy());",commit);
        int sourceReadback=code.indexOf("if(!sameStackState(storage.getItem(sourceSlot),sourceAfter))",sourceWrite);
        int targetWrite=code.indexOf("target.setItem(targetSlot,targetAfter.copy());",sourceReadback);
        int finalCheck=code.indexOf("!sameStackState(target.getItem(targetSlot),targetAfter)",targetWrite);
        assertTrue(commit>=0&&sourceWrite>commit&&sourceReadback>sourceWrite
                &&targetWrite>sourceReadback&&finalCheck>targetWrite);
        assertTrue(code.contains("targetAfter.getCount()-targetBefore.getCount()!=moved"));
        assertTrue(code.contains("sameStackState(sourceBefore,sourceAfter)"));
        assertTrue(code.contains("storage.setItem(sourceSlot,sourceBefore.copy())"));
        assertTrue(code.contains("target.setItem(targetSlot,targetBefore.copy())"));
        assertTrue(code.contains("Material transfer rollback did not persist"));
        assertTrue(code.contains("return refused(Status.SOURCE_BLOCKED)"));
        assertTrue(code.contains("return new Result(Status.MOVED,moved)"));
        assertTrue(code.contains("if(expected.isEmpty())return actual.isEmpty()"));
        assertTrue(code.contains("actual.getCount()==expected.getCount()"));
        assertTrue(code.contains("QuickContainerAccessItems.sameItemAndData(actual,expected)"));
    }

    @Test void rollbackRechecksNotificationsAndCommittedTransferSurvivesMenuSyncFailure() throws Exception {
        String code=source("MaterialSupplyInventoryTransfer.java");
        int rollback=code.indexOf("storage.setItem(sourceSlot,sourceBefore.copy())");
        int notify=code.indexOf("target.setChanged();",rollback);
        int verify=code.indexOf("!sameStackState(target.getItem(targetSlot),targetBefore)",notify);
        int rollbackCatch=code.indexOf("catch(RuntimeException rollback)",verify);
        assertTrue(rollback>=0&&rollback<notify&&notify<verify&&verify<rollbackCatch);
        int guard=code.indexOf("if(result.status!=Status.MOVED)return result;",rollbackCatch);
        int broadcast=code.indexOf("player.inventoryMenu.broadcastChanges()",guard);
        assertTrue(rollbackCatch<guard&&guard<broadcast);
        int caught=code.indexOf("catch(RuntimeException error)",broadcast);
        int moved=code.indexOf("return result;",caught);
        assertTrue(rollbackCatch<broadcast&&broadcast<caught&&caught<moved);
        assertTrue(code.substring(caught,moved).contains("Material transfer committed but menu synchronization failed"));
    }

    @Test void physicalTransferCommitsOnlyAfterSourceRevalidation() throws Exception {
        String code=source("MaterialSupplyInventoryTransfer.java");
        assertTrue(code.indexOf("fromStoredShulkers(")>code.indexOf("candidate.getCount()"));
        assertTrue(code.contains("MAX_BOXES_PER_SOURCE"));
        assertTrue(code.contains("MaterialSupplyShulkerWindow.scan("));
        assertTrue(code.contains("Status.MORE_SHULKERS"));
        assertTrue(code.contains("new Result(result.status,result.moved,slot,false)"));
        assertTrue(code.contains("storage instanceof ShulkerBoxBlockEntity||QuickContainerAccessItems.isShulker(expected)"));
        assertTrue(code.contains("source.resolve(level)!=storage"));
        assertTrue(code.contains("QuickContainerAccessItems.sameItemAndData(box,before)"));
        assertTrue(code.contains("if(!player.isAlive()||player.containerMenu==null||!authorized.getAsBoolean()"));
        assertEquals(3,code.split(java.util.regex.Pattern.quote("MaterialSupplyContainerAccess.canWithdraw(player,storage)"),-1).length-1);
        assertTrue(code.contains("storage.setItem(sourceSlot,sourceAfter.copy())"));
        assertTrue(code.contains("storage.setItem(sourceSlot,sourceBefore.copy())"));
        assertTrue(code.contains("target.setItem(targetSlot,targetBefore.copy())"));
    }
}
