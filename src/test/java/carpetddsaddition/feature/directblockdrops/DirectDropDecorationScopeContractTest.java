package carpetddsaddition.feature.directblockdrops;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

final class DirectDropDecorationScopeContractTest {
    private static String read(String path) throws Exception {
        Path root = Path.of("").toAbsolutePath();
        while (root != null && !Files.exists(root.resolve("settings.json"))) root = root.getParent();
        assertNotNull(root);
        return Files.readString(root.resolve(path)).replace("\r\n", "\n");
    }

    @Test void onlyDirectPlayerDamageCanOpenAnAttributionScope() throws Exception {
        String policy = read("src/main/java/carpetddsaddition/feature/directblockdrops/DirectDropEntityDamage.java");
        assertTrue(policy.contains("source.getDirectEntity()"));
        assertTrue(policy.contains("source.getEntity() == direct"));
        assertTrue(policy.contains("direct instanceof ServerPlayer"));
        assertTrue(policy.contains("DirectDropContext.enter(player)"));
        assertFalse(policy.contains("getNearestPlayer"));
    }

    @Test void decorationMixinsAreNarrowAndVersionGated() throws Exception {
        String prefix = "src/main/java/carpetddsaddition/mixin/feature/directblockdrops/";
        String painting = read(prefix + "DirectDropHangingEntityMixin.java");
        String frame = read(prefix + "DirectDropItemFrameMixin.java");
        String cushion = read(prefix + "DirectDropCushionMixin.java");
        String config = read("src/main/resources/carpet-dds-addition.mixins.json");

        for (String mixin : new String[]{"DirectDropHangingEntityMixin",
                "DirectDropItemFrameMixin", "DirectDropCushionMixin"}) {
            assertTrue(config.contains("feature.directblockdrops." + mixin));
        }
        assertTrue(painting.contains("this instanceof Painting"));
        assertTrue(painting.contains("@Mixin(BlockAttachedEntity.class)"));
        assertTrue(painting.contains("@Mixin(HangingEntity.class)"));
        assertTrue(frame.contains("@Mixin(ItemFrame.class)"));
        assertTrue(frame.contains("@WrapMethod(method = \"hurtServer\")"));
        assertTrue(frame.contains("@WrapMethod(method = \"hurt\")"));
        assertTrue(cushion.contains("//#if MC >= 260300"));
        assertTrue(cushion.contains("@Mixin(Cushion.class)"));
        assertTrue(cushion.contains("carpetddsaddition.disabled.DirectDropCushionTarget"));
        for (String code : new String[]{painting, frame, cushion}) {
            assertTrue(code.contains("DirectDropEntityDamage.enter(source)"));
            assertTrue(code.contains("original.call("));
        }
    }
}
