package carpetddsaddition.feature.enhancednametag;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

final class EnhancedNameTagEntityContractTest {
    private static String read(String path) throws Exception {
        for (Path root = Path.of("").toAbsolutePath(); root != null; root = root.getParent()) {
            if (Files.exists(root.resolve("settings.json")) && Files.isDirectory(root.resolve("src/main"))) {
                return Files.readString(root.resolve(path)).replace("//$$ ", "");
            }
        }
        throw new IllegalStateException("repo root not found");
    }

    @Test void onlyFormatsVanillaNameArgumentWithoutCancellingInteraction() throws Exception {
        String mixin = read("src/main/java/carpetddsaddition/mixin/feature/enhancednametag/NameTagItemMixin.java");
        assertTrue(mixin.contains("//#if MC >= 11904"));
        assertTrue(mixin.contains("@ModifyArg(method = \"interactLivingEntity\", at = @At(value = \"INVOKE\","));
        assertTrue(mixin.contains("Lnet/minecraft/world/entity/LivingEntity;setCustomName(Lnet/minecraft/network/chat/Component;)V"));
        assertTrue(mixin.contains("index = 0, require = 1, allow = 1"));
        assertTrue(mixin.contains("return EnhancedNameTagInteractionCompat.formatEntityName(name);"));
        assertFalse(mixin.contains("@Inject("));
        assertFalse(mixin.contains("cancellable"));
        assertFalse(mixin.contains("setReturnValue("));
    }

    @Test void entityFormattingPreservesDisabledRuleAndDelegatesGameplayToVanilla() throws Exception {
        String compat = read("src/main/java/carpetddsaddition/feature/enhancednametag/compat/EnhancedNameTagInteractionCompat.java");
        assertTrue(compat.contains("public static Component formatEntityName(Component name)"));
        assertTrue(compat.contains("if (!EnhancedNameTag.editingEnabled() || name == null) return name;"));
        assertTrue(compat.contains("return EnhancedNameText.parse(name.getString());"));
        assertFalse(compat.contains("tryUseOnEntity("));
        assertFalse(compat.contains("target.setCustomName("));
        assertFalse(compat.contains("setPersistenceRequired("));
        assertTrue(compat.contains("public static boolean tryUseOnBlock("));
        assertTrue(compat.contains("public static void onBlockDestroyed("));
    }
}
