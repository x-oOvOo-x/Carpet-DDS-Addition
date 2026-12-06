package carpetddsaddition.feature.directblockdrops;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

final class DirectDropRootedDirtContractTest {
    @Test void only26_3VanillaHoeAndRootedDirtJoinTheExistingInteractionScope() throws Exception {
        Path root = Path.of("").toAbsolutePath();
        while (root != null && !Files.exists(root.resolve("settings.json"))) root = root.getParent();
        assertNotNull(root);

        String source = Files.readString(root.resolve(
                "src/main/java/carpetddsaddition/mixin/feature/directblockdrops/DirectDropNativeInteractionMixin.java")).replace("\r\n", "\n");
        assertTrue(source.contains("//#if MC >= 260300\n//$$ import net.minecraft.tags.ItemTags;"));
        assertTrue(source.contains("//#if MC >= 260300\n        //$$ // Scope only vanilla hoe tilling on rooted dirt"));
        assertTrue(source.contains("block == Blocks.ROOTED_DIRT && held.is(ItemTags.HOES)"));
        assertTrue(source.contains("try (DirectDropContext.Scope ignored = DirectDropContext.enter((ServerPlayer) player))"));
        assertTrue(source.contains("return original.call(player, level, stack, hand, hitResult);"));
        assertFalse(source.contains("DataComponents.BLOCK_TRANSFORMER"));
        assertFalse(source.contains("Items.HANGING_ROOTS"));
    }
}
