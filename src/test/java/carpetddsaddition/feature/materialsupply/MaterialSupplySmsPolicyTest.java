package carpetddsaddition.feature.materialsupply;

import org.junit.jupiter.api.Test;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;

final class MaterialSupplySmsPolicyTest {
    @Test void singleRequestsOnlyAllowValidBlockItemsAndStackableMaterialsByDefault() {
        assertTrue(MaterialSupplySmsPolicy.allows("minecraft:stone", true, false, 64,
                false, false, "all", Collections.emptyList()));
        assertFalse(MaterialSupplySmsPolicy.allows("minecraft:stone", false, false, 64,
                false, false, "all", Collections.emptyList()));
        assertFalse(MaterialSupplySmsPolicy.allows("minecraft:stone", true, true, 64,
                false, false, "all", Collections.emptyList()));
        assertFalse(MaterialSupplySmsPolicy.allows("minecraft:stone", true, false, 1,
                false, false, "all", Collections.emptyList()));
    }

    @Test void explicitAllowFlagsAndFiltersAreApplied() {
        assertTrue(MaterialSupplySmsPolicy.allows("minecraft:stone", true, true, 64,
                true, false, "all", Collections.emptyList()));
        assertTrue(MaterialSupplySmsPolicy.allows("minecraft:armor_stand", true, false, 16,
                false, true, "whitelist", Collections.singletonList("minecraft:armor_stand")));
        assertFalse(MaterialSupplySmsPolicy.allows("minecraft:stone", true, false, 64,
                false, false, "whitelist", Collections.singletonList("minecraft:dirt")));
        assertFalse(MaterialSupplySmsPolicy.allows("minecraft:stone", true, false, 64,
                false, false, "blacklist", Collections.singletonList("minecraft:stone")));
    }

    @Test void malformedOrOversizedPreferenceListsAreRejected() {
        assertFalse(MaterialSupplySmsPolicy.validIds(Arrays.asList("minecraft:stone", "minecraft:stone")));
        assertFalse(MaterialSupplySmsPolicy.validIds(Collections.singletonList("bad id")));
        assertFalse(MaterialSupplySmsPolicy.allows("minecraft:stone", true, false, 64,
                false, false, "all", Collections.singletonList("minecraft:dirt")));
        assertFalse(MaterialSupplySmsPolicy.allows("minecraft:stone", true, false, 128,
                false, false, "all", Collections.emptyList()));
    }
    @Test void profileEditsKeepReplayProtectionAndPacingAcrossSourceChanges() throws Exception {
        Path root=Path.of("").toAbsolutePath();
        while(root!=null&&!Files.isRegularFile(root.resolve(
                "src/main/java/carpetddsaddition/feature/materialsupply/MaterialSupplyProfileNetwork.java")))
            root=root.getParent();
        assertNotNull(root);
        Path source=root.resolve("src/main/java/carpetddsaddition/feature/materialsupply");
        String profile=Files.readString(source.resolve("MaterialSupplyProfileNetwork.java"));
        String sms=Files.readString(source.resolve("network/MaterialSupplySmsNetwork.java"));
        assertEquals(3,profile.split(java.util.regex.Pattern.quote("MaterialSupplySmsNetwork.clearSources(connection);"),-1).length-1);
        assertFalse(profile.contains("MaterialSupplySmsNetwork.reset(connection)"));
        int start=sms.indexOf("public static void clearSources(");
        int end=sms.indexOf("private static void receive(",start);
        assertTrue(start>=0&&start<end);
        String clear=sms.substring(start,end);
        assertTrue(clear.contains("PROGRESS.remove(connection)"));
        assertFalse(clear.contains("REQUESTS"));
        assertTrue(sms.contains("REQUESTS.clear();"));
        int replay=sms.indexOf("requestId == previous.requestId");
        int stale=sms.indexOf("requestId < previous.requestId",replay);
        int pace=sms.indexOf("now - previous.processedAt < minInterval",stale);
        int process=sms.indexOf("result = process(",pace);
        assertTrue(replay>=0&&replay<stale&&stale<pace&&pace<process);
    }

    @Test void batchProtocolIsBoundedCapabilityGatedAndKeepsV1() throws Exception {
        Path root=Path.of("").toAbsolutePath();
        while(root!=null&&!Files.isRegularFile(root.resolve(
                "src/main/java/carpetddsaddition/feature/materialsupply/network/MaterialSupplySmsNetwork.java")))
            root=root.getParent();
        assertNotNull(root);
        String code=Files.readString(root.resolve(
                "src/main/java/carpetddsaddition/feature/materialsupply/network/MaterialSupplySmsNetwork.java"));
        assertTrue(code.contains("MAX_BATCH_COUNT = 64"));
        assertTrue(code.contains("BATCH_REQUEST_C2S"));
        assertTrue(code.contains("BATCH_RESULT_S2C"));
        assertTrue(code.contains("data.size() != (batch ? 9 : 8)"));
        assertTrue(code.contains("MaterialSupplyProfileNbtCompat.hasInt(data, \"count\")"));
        assertTrue(code.contains("MaterialSupplyProfileNbtCompat.hasLong(data, \"target_pos\")"));
        assertTrue(code.contains("MaterialSupplyProfileNbtCompat.hasString(data, \"filter_ids\")"));
        assertTrue(code.contains("requested < 1 || requested > MAX_BATCH_COUNT"));
        assertTrue(code.contains("expected, requested,"));
        assertTrue(code.contains("MaterialSupplySourceWorlds.forSelection"));
        assertTrue(code.contains("batch && requested > 1"));
        String transfer = Files.readString(root.resolve(
                "src/main/java/carpetddsaddition/feature/materialsupply/compat/MaterialSupplyInventoryTransfer.java"));
        assertTrue(transfer.contains("MaterialSupplyInventorySlotPolicy.findStableBatchSlot"));
        assertFalse(code.contains("new Response(\"inventory_changed\", 0)"));
        assertEquals(2,code.split(java.util.regex.Pattern.quote(
                "transfer.status == MaterialSupplyInventoryTransfer.Status.INVALID_TARGET"),-1).length-1);
        assertTrue(code.contains("player, sourceLevel, source, targetSlot"));
        assertFalse(code.contains("targetWithinReach("));
        assertTrue(code.contains("previous.fingerprint.equals(fingerprint)"));
        assertTrue(code.contains("sendResult(player, resultChannel"));
        assertTrue(code.contains("requestChannel"));
        assertTrue(code.contains("DdsPacketRegistry.registerC2S(REQUEST_C2S"));
    }


    @Test void personalTransferReportsOnlyTheQuantityActuallyCommitted() {
        java.util.concurrent.atomic.AtomicInteger applied = new java.util.concurrent.atomic.AtomicInteger();
        assertEquals(0, carpetddsaddition.feature.playershulkerrestock.AutoRestockTransfer.commitChecked(
                1, 64, () -> false, amount -> { applied.addAndGet(amount); return true; }));
        assertEquals(0, applied.get());
        assertEquals(0, carpetddsaddition.feature.playershulkerrestock.AutoRestockTransfer.commitChecked(
                64, 7, () -> true, amount -> false));
        assertEquals(1, carpetddsaddition.feature.playershulkerrestock.AutoRestockTransfer.commitChecked(
                1, 64, () -> true, amount -> { applied.addAndGet(amount); return true; }));
        assertEquals(7, carpetddsaddition.feature.playershulkerrestock.AutoRestockTransfer.commitChecked(
                64, 7, () -> true, amount -> { applied.addAndGet(amount); return true; }));
        assertEquals(8, applied.get());
    }

    @Test void smsChecksPersonalStockBeforeAnyRegionalScanEvenForAnEmptySelection() throws Exception {
        Path root=Path.of("").toAbsolutePath();
        while(root!=null&&!Files.isRegularFile(root.resolve("src/main/rules/rules.json")))root=root.getParent();
        assertNotNull(root);
        String base="src/main/java/carpetddsaddition/feature/";
        String sms=Files.readString(root.resolve(base+"materialsupply/network/MaterialSupplySmsNetwork.java"));
        String personal=Files.readString(root.resolve(base+"playershulkerrestock/compat/PlayerShulkerRestockStorage.java"));
        String transfer=Files.readString(root.resolve(base+"materialsupply/compat/MaterialSupplyInventoryTransfer.java"));
        int auth=sms.indexOf("if (selection == null || !DdsServerNetwork.doesClientSupport(player, requestChannel))");
        int target=sms.indexOf("if (targetSlot < 0) return new Response",auth);
        int withdrawal=sms.indexOf("PlayerShulkerRestockStorage.withdrawForSms(",target);
        int empty=sms.indexOf("if (selection.activeDimensions().isEmpty())",withdrawal);
        int warehouse=sms.indexOf("return scanAndTransfer(",empty);
        assertTrue(auth>=0&&auth<target&&target<withdrawal&&withdrawal<empty&&empty<warehouse);
        assertTrue(sms.substring(withdrawal,empty).contains("new Response(\"moved\", personalMoved)"));
        int begin=personal.indexOf("public static int withdrawForSms(");
        int end=personal.indexOf("private static int fromLoose(",begin);
        assertTrue(begin>=0&&end>begin);
        String method=personal.substring(begin,end);
        assertTrue(method.contains("Math.min(requested, expected.getMaxStackSize() - observedCount)"));
        assertTrue(method.contains("fromPersonal("));
        int restock = personal.indexOf("public static boolean restock(");
        int shared = personal.indexOf("private static int fromPersonal(");
        assertTrue(restock >= 0 && restock < shared && shared < begin);
        assertTrue(personal.substring(restock, shared).contains("fromLoose(player, inv, inv,"));
        assertFalse(personal.substring(shared, end).contains("fromLoose(player, inv, inv,"));
        assertTrue(personal.substring(shared, begin).contains("fromLoose(player, inv, ender,"));
        assertFalse(method.contains("MaterialSupplyRemoteRestock.restock("));
        assertTrue(personal.contains("MaterialSupplyInventoryTransfer.commitPersonal("));
        assertTrue(personal.contains("if (!committed) contents.set(itemSlot, source)"));
        assertTrue(personal.contains("if (!committed) contents.set(itemSlot, bundle)"));
        assertTrue(transfer.contains("storage!=target&&storage!=player.getEnderChestInventory()"));
        assertTrue(transfer.contains("commit(player,target,targetSlot,storage,sourceSlot,sourceAfter,targetAfter,moved).status==Status.MOVED"));
    }
}