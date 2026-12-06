/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.integration.gca.fakeplayer;

//#if MC >= 11904 && MC <= 260300
//$$ import net.fabricmc.loader.api.FabricLoader;
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import net.minecraft.world.item.Items;
//$$ import java.lang.reflect.Field;
//$$
//$$ /**
//$$  * Reads optional GCA rules without authorizing unsupported menu fallbacks.
//$$  * 读取可选 GCA 规则，不放宽菜单回退授权。
//$$  */
//$$ public final class DdsGcaFakePlayerBridge {
//$$     private static final boolean GCA_LOADED = FabricLoader.getInstance().isModLoaded("gca");
//$$     private static final boolean SAFE_DIRECT_INVENTORY = hasSafeDirectInventoryModel();
//$$     private static final Field OPEN_INVENTORY_RULE_FIELD = resolveRuleField("openFakePlayerInventory");
//$$     private static final Field OPEN_ENDER_CHEST_RULE_FIELD = resolveRuleField("openFakePlayerEnderChest");
//$$     private DdsGcaFakePlayerBridge() {}
//$$
//$$     /** Mirrors GCA's openFakePlayerEnderChest rule semantics at interaction time. */
//$$     public static boolean shouldOpenGcaEnderChest(ServerPlayer viewer) {
//$$         return SAFE_DIRECT_INVENTORY && gcaEnderChestRuleAllows(viewer);
//$$     }
//$$
//$$     /**
//$$      * Suppresses only the known GCA inventory-controller fallback after an Ender intent is denied.
//$$      * 末影箱操作被拒绝时，仅阻止对应 GCA 控制器回退。
//$$      */
//$$     public static boolean shouldSuppressSneakControllerFallback(ServerPlayer viewer) {
//$$         return SAFE_DIRECT_INVENTORY
//$$                 && OPEN_ENDER_CHEST_RULE_FIELD != null
//$$                 && isGcaInventoryRuleEnabled()
//$$                 && !gcaEnderChestRuleAllows(viewer);
//$$     }
//$$
//$$     private static boolean gcaEnderChestRuleAllows(ServerPlayer viewer) {
//$$         String value = readStringRule(OPEN_ENDER_CHEST_RULE_FIELD);
//$$         if ("true".equals(value)) return true;
//$$         if (!"ender_chest".equals(value)) return false;
//$$         return viewer != null && (viewer.getMainHandItem().is(Items.ENDER_CHEST) || viewer.getOffhandItem().is(Items.ENDER_CHEST));
//$$     }
//$$
//$$     public static boolean isGcaInventoryRuleEnabled() {
//$$         Field field = OPEN_INVENTORY_RULE_FIELD;
//$$         if (field == null) return false;
//$$         try { return field.getBoolean(null); }
//$$         catch (IllegalAccessException | IllegalArgumentException ignored) { return false; }
//$$     }
//$$     public static boolean isGcaEnderChestRuleEnabled() {
//$$         String value = readStringRule(OPEN_ENDER_CHEST_RULE_FIELD);
//$$         return "true".equals(value) || "ender_chest".equals(value);
//$$     }
//$$
//$$     private static String readStringRule(Field field) {
//$$         if (field == null) return null;
//$$         try { Object value = field.get(null); return value instanceof String ? (String) value : null; }
//$$         catch (IllegalAccessException | IllegalArgumentException ignored) { return null; }
//$$     }
//$$
//$$     private static boolean hasSafeDirectInventoryModel() {
//$$         if (!GCA_LOADED) return false;
//$$         try {
//$$             ClassLoader loader = DdsGcaFakePlayerBridge.class.getClassLoader();
//$$             try { Class.forName("dev.dubhe.gugle.carpet.tools.FakePlayer", false, loader); return false; }
//$$             catch (ClassNotFoundException ignored) {}
//$$             Class<?> gcaPlayer = Class.forName("dev.dubhe.gugle.carpet.tools.player.IGcaPlayer", false, loader);
//$$             Class<?> inventoryContainer = Class.forName("dev.dubhe.gugle.carpet.tools.player.PlayerInventoryContainer", false, loader);
//$$             return gcaPlayer.getMethod("getInventoryContainer").getReturnType() == inventoryContainer;
//$$         } catch (ReflectiveOperationException | LinkageError ignored) { return false; }
//$$     }
//$$
//$$     private static Field resolveRuleField(String fieldName) {
//$$         if (!GCA_LOADED) return null;
//$$         try { return Class.forName("dev.dubhe.gugle.carpet.GcaSetting").getField(fieldName); }
//$$         catch (ReflectiveOperationException | LinkageError ignored) { return null; }
//$$     }
//$$ }
//#else
public final class DdsGcaFakePlayerBridge { private DdsGcaFakePlayerBridge() {} }
//#endif
