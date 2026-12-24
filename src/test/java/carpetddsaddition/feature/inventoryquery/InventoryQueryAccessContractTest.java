package carpetddsaddition.feature.inventoryquery;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class InventoryQueryAccessContractTest {
    private static Path root() {
        for (Path path = Path.of("").toAbsolutePath(); path != null; path = path.getParent()) {
            if (Files.isRegularFile(path.resolve("src/main/rules/rules.json"))) return path;
        }
        throw new IllegalStateException("Unable to locate repository root");
    }

    private static String read(String relative) throws Exception {
        return Files.readString(root().resolve(relative));
    }

    @Test void queryRemainsOperatorOnlyAndDisabledByDefault() throws Exception {
        var rules = com.google.gson.JsonParser.parseString(read("src/main/rules/rules.json"))
                .getAsJsonObject().getAsJsonArray("rules");
        var definition = java.util.stream.StreamSupport.stream(rules.spliterator(), false)
                .map(com.google.gson.JsonElement::getAsJsonObject)
                .filter(rule -> "schematicInventoryQuery".equals(rule.get("name").getAsString()))
                .findFirst().orElseThrow();
        assertFalse(definition.get("default").getAsBoolean());
        assertTrue(definition.getAsJsonObject("description").get("zh_cn").getAsString().contains("允许管理员"));
        String network = read("src/main/java/carpetddsaddition/feature/inventoryquery/network/InventoryQueryNetwork.java");
        assertTrue(network.contains("&& DDSRules.schematicInventoryQuery()"));
        assertTrue(network.contains("Commands.LEVEL_GAMEMASTERS.check(player.permissions())"));
        assertTrue(network.contains("CommandPermissionLevels.LEVEL_GAMEMASTERS.check(player.permissions())"));
        assertTrue(network.contains("request.nearby && locate != 1"));
        assertTrue(network.contains("MaterialSupplyWorldScan.discoverNearby("));
        assertTrue(network.contains("InventoryQueryStorage.read(player, level, source, request.nearby)"));
        assertTrue(network.contains("MAX_NEARBY_CONTAINERS = 512"));
        assertTrue(network.contains("NEARBY_TIMEOUT = 60_000_000_000L"));
        assertTrue(network.contains("job.request.nearby ? NEARBY_TIMEOUT : TIMEOUT"));
        assertTrue(network.contains("if (request.nearby) return;"));
        String scan = read("src/main/java/carpetddsaddition/feature/materialsupply/compat/MaterialSupplyWorldScan.java");
        assertTrue(scan.contains("getChunkSource().getChunkNow(chunkX,chunkZ)"));
        assertTrue(scan.contains("NEARBY_RADIUS*NEARBY_RADIUS"));
        assertTrue(scan.contains("getBlockEntitiesPos()"));
        assertFalse(scan.contains("getChunk(chunkX,chunkZ"));
        assertTrue(scan.contains("isOrdinaryStorage(entity)"));
        assertTrue(scan.contains("isLocationContainer(entity)"));
        assertTrue(scan.contains("return isOrdinaryStorage(entity);"));
        assertTrue(scan.contains("chunks.sort(Comparator.comparingDouble"));
        assertTrue(scan.contains("MAX_NEARBY_CHUNKS_PER_STEP = 4"));
        assertTrue(scan.contains("NEARBY_STEP_BUDGET_NANOS = 5_000_000L"));
        assertTrue(scan.contains("MAX_NEARBY_POSITIONS_PER_CHUNK = 512"));
        int nearby = scan.indexOf("public static Result discoverNearby(");
        int radius = scan.indexOf("if(dx*dx+dy*dy+dz*dz>NEARBY_RADIUS*NEARBY_RADIUS)continue;", nearby);
        int cap = scan.indexOf("if(candidates>=MAX_NEARBY_POSITIONS_PER_CHUNK)", nearby);
        assertTrue(nearby >= 0 && radius > nearby && cap > radius);
        assertFalse(scan.contains("if(positions.size()>MAX_NEARBY_POSITIONS_PER_CHUNK)"));
        assertTrue(scan.contains("if(System.nanoTime()-started>=NEARBY_STEP_BUDGET_NANOS){incomplete=true;break;}"));
    }

    @Test void storageReadsRespectVanillaAccessQcaLeasesAndNeverMutate() throws Exception {
        String storage = read("src/main/java/carpetddsaddition/feature/inventoryquery/compat/InventoryQueryStorage.java");
        int permission = storage.indexOf("MaterialSupplyContainerAccess.canWithdraw(player, storage)");
        int read = storage.indexOf("storage.getItem(slot)");
        int lease = storage.indexOf("QuickContainerAccessLease.isHeldByAnyone(stack)");
        int copy = storage.indexOf("stacks.add(stack.copy())");
        assertTrue(permission >= 0 && permission < read);
        assertTrue(lease >= 0 && lease < copy);
        assertFalse(storage.contains(".setItem("));
        assertFalse(storage.contains(".removeItem("));
        assertFalse(storage.contains(".clearContent("));
        String normalizedStorage = storage.replaceAll("\\s+", " ");
        assertTrue(normalizedStorage.contains("nearbyLocation ? MaterialSupplyContainerAccess.canReadInventory(player, storage) : MaterialSupplyContainerAccess.canWithdraw(player, storage)"));

        String access = read("src/main/java/carpetddsaddition/feature/materialsupply/compat/MaterialSupplyContainerAccess.java");
        assertTrue(access.contains("BaseContainerBlockEntity"));
        assertTrue(access.contains("canOpen(player)"));
        assertTrue(access.contains("canReadInventory"));
        assertTrue(access.contains("ordinaryStorageOnly"));
        assertTrue(access.contains("MaterialSupplyWorldScan.isOrdinaryStorage"));
        assertTrue(access.contains("dds$hasPendingLootTable()"));
        assertTrue(access.contains("return false"));
    }

    @Test void queryCounterUsesQcaLeaseAndAmsCapacityAndFailsClosed() throws Exception {
        String counter = read("src/main/java/carpetddsaddition/feature/inventoryquery/compat/InventoryQueryMaterialCounts.java");
        assertTrue(counter.contains("QuickContainerAccessLease.isHeldByAnyone(stack)"));
        assertTrue(counter.contains("QuickContainerAccessLease.shulkerCapacity()"));
        assertTrue(counter.contains("capacity != 27 && capacity != 54"));
        int shulker = counter.indexOf("QuickContainerAccessItems.isShulker(stack)");
        int rejectNested = counter.indexOf("if (!outer) return false;", shulker);
        int skipEmpty = counter.indexOf("if (child.isEmpty()) continue;", rejectNested);
        int rejectFilledStack = counter.indexOf("if (stack.getCount() != 1 || (capacity != 27 && capacity != 54)", skipEmpty);
        assertTrue(shulker >= 0 && rejectNested > shulker && skipEmpty > rejectNested
                && rejectFilledStack > skipEmpty);
        assertTrue(counter.contains("catch (ArithmeticException error)"));
        assertTrue(counter.contains("hasUnresolvedLoot(stack)"));
    }
}
