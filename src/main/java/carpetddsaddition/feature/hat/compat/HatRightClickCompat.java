/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.hat.compat;

import carpet.patches.EntityPlayerMPFake;
import carpetddsaddition.feature.hat.Hat;
import carpetddsaddition.feature.quickcontaineraccess.QuickContainerAccess;
import carpetddsaddition.feature.quickcontaineraccess.compat.QuickContainerAccessItems;
import carpetddsaddition.generated.DDSRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
//#if MC >= 12005
//$$ import net.minecraft.core.component.DataComponents;
//#endif

/**
 * Conservative air-use fallback; successful or special vanilla interactions keep priority.
 * 保守的空气使用兜底；原版有效交互及特殊物品优先。
 */
public final class HatRightClickCompat {
    private HatRightClickCompat() {}

    public static boolean eligible(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (!DDSRules.hat()
                || player instanceof EntityPlayerMPFake || player.isSpectator() || !player.isAlive()
                || player.containerMenu != player.inventoryMenu || player.isUsingItem()
                || !player.getOffhandItem().isEmpty()
                || !Hat.canWear(stack)) return false;
        if (QuickContainerAccess.enabled() && QuickContainerAccessItems.kindOf(stack) != null) return false;

        // Vanilla PASS means no item action took priority. Keep food use untouched even when it cannot be eaten.
        // 原版返回 PASS 表示物品使用未取得优先权；即使当前不能进食，也保留食物原有行为。
        //#if MC >= 12102
        //$$ boolean onCooldown = player.getCooldowns().isOnCooldown(stack);
        //#else
        boolean onCooldown = player.getCooldowns().isOnCooldown(stack.getItem());
        //#endif
        //#if MC >= 12005
        //$$ if (stack.has(DataComponents.FOOD) || onCooldown) return false;
        //#else
        if (stack.isEdible() || onCooldown) return false;
        //#endif
        ItemStack worn = player.getItemBySlot(EquipmentSlot.HEAD);
        return worn.isEmpty() || (!QuickContainerAccessItems.sameItemAndData(stack, worn)
                && (player.isCreative() || !HatItemCompat.hasBindingCurse(worn)));
    }

    public static boolean targetsAir(ServerPlayer player, Level level) {
        // Use the server view, rejecting uncertain or nearby interactable hits.
        // 使用服务端视线，保守排除可能的方块和实体交互。
        //#if MC >= 12005
        //$$ double range = Math.max(player.blockInteractionRange(), player.entityInteractionRange()) + 0.25D;
        //#else
        double range = 6.0D;
        //#endif
        if (!Double.isFinite(range) || range <= 0.0D || range > 16.0D) return false;
        if (player.pick(range, 1.0F, true).getType() != HitResult.Type.MISS) return false;
        Vec3 from = player.getEyePosition(1.0F);
        Vec3 to = from.add(player.getViewVector(1.0F).scale(range));
        for (Entity entity : level.getEntities(player, new AABB(from, to).inflate(1.0D),
                e -> e.isPickable())) {
            AABB bounds = entity.getBoundingBox().inflate(0.3D);
            if (bounds.contains(from) || bounds.clip(from, to).isPresent()) return false;
        }
        return true;
    }
}
