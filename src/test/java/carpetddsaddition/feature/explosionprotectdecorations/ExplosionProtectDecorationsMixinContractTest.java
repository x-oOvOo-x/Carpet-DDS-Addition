package carpetddsaddition.feature.explosionprotectdecorations;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

final class ExplosionProtectDecorationsMixinContractTest {
    private static String read(String path) throws Exception {
        Path root = Path.of("").toAbsolutePath();
        while (root != null && !Files.exists(root.resolve("settings.json"))) root = root.getParent();
        assertNotNull(root);
        return Files.readString(root.resolve(path)).replace("\r\n", "\n");
    }

    @Test void modernBlockAttachedDecorationsSkipTheFullExplosionPass() throws Exception {
        String mixin = read("src/main/java/carpetddsaddition/mixin/feature/explosionprotectdecorations/HangingEntityMixin.java");
        String policy = read("src/main/java/carpetddsaddition/feature/explosionprotectdecorations/ExplosionProtectDecorations.java");
        int gate = mixin.lastIndexOf("//#if MC >= 12102", mixin.indexOf("@Inject(method = \"ignoreExplosion\""));
        int hook = mixin.indexOf("@Inject(method = \"ignoreExplosion\"");
        int end = mixin.indexOf("//#endif", hook);

        assertTrue(gate >= 0 && hook > gate && end > hook);
        assertFalse(mixin.substring(gate, hook).contains("//#if MC >= 260300"));
        assertTrue(mixin.contains("//#if MC >= 12102\n//$$ import net.minecraft.world.level.Explosion;"));
        assertTrue(mixin.contains("//#if MC >= 12100\n//$$ @Mixin(BlockAttachedEntity.class)"));
        assertTrue(mixin.substring(hook, end).contains("shouldIgnoreExplosion((Entity) (Object) this)"));
        assertTrue(mixin.substring(hook, end).contains("cir.setReturnValue(true)"));
        assertTrue(mixin.contains("@Mixin(BlockAttachedEntity.class)"));
        assertTrue(policy.contains("DDSRules.explosionProtectDecorations()"));
        assertTrue(policy.contains("entity instanceof ItemFrame"));
        assertTrue(policy.contains("entity instanceof Painting"));
        assertTrue(policy.contains("entity instanceof ArmorStand"));
        assertTrue(policy.contains("CushionCompat.isCushion(entity)"));
    }

    @Test void armorStandUsesItsOwnExplosionBypassSince12102() throws Exception {
        String mixin = read("src/main/java/carpetddsaddition/mixin/feature/explosionprotectdecorations/ArmorStandMixin.java");
        int gate = mixin.indexOf("//#if MC >= 12102");
        int hook = mixin.indexOf("@Inject(method = \"ignoreExplosion\"");
        int end = mixin.indexOf("//#endif", hook);

        assertTrue(gate >= 0 && hook > gate && end > hook);
        assertTrue(mixin.substring(hook, end).contains("shouldIgnoreExplosion((Entity) (Object) this)"));
        assertTrue(mixin.substring(hook, end).contains("cir.setReturnValue(true)"));
        assertTrue(mixin.contains("@Mixin(ArmorStand.class)"));
        assertTrue(mixin.contains("@Inject(method = \"hurtServer\""));
        assertFalse(mixin.contains("//" + "$" + " import"));
    }

    @Test void everyDecorationMixinRetainsDamageFallbacksAndRegistration() throws Exception {
        String config = read("src/main/resources/carpet-dds-addition.mixins.json");
        for (String type : new String[]{"HangingEntity", "ItemFrame", "ArmorStand"}) {
            String name = type + "Mixin";
            String mixin = read("src/main/java/carpetddsaddition/mixin/feature/explosionprotectdecorations/" + name + ".java");
            assertTrue(config.contains("feature.explosionprotectdecorations." + name), name);
            assertTrue(mixin.contains("@Inject(method = \"hurtServer\""), name);
            assertTrue(mixin.contains("@Inject(method = \"hurt\""), name);
            assertTrue(mixin.contains("shouldIgnoreDamage((Entity) (Object) this, source)"), name);
        }
        assertTrue(read("src/main/rules/rules.json").contains("\"name\": \"explosionProtectDecorations\""));
    }

    @Test void damageProtectionRemainsExplosionOnlyAndCushionIsVersionGated() throws Exception {
        String policy = read("src/main/java/carpetddsaddition/feature/explosionprotectdecorations/ExplosionProtectDecorations.java");
        String compat = read("src/main/java/carpetddsaddition/feature/explosionprotectdecorations/compat/CushionCompat.java");
        assertTrue(policy.contains("shouldIgnoreExplosion(entity) && ExplosionDamageCompat.isExplosion(source)"));
        assertTrue(compat.contains("//#if MC >= 260300"));
        assertTrue(compat.contains("return entity instanceof Cushion;"));
        assertTrue(compat.contains("return false;"));
    }
}
