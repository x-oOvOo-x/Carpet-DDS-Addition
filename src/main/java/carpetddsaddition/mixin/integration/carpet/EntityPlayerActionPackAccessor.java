/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.integration.carpet;

//#if MC >= 11902 && MC <= 260300
//$$ import carpet.helpers.EntityPlayerActionPack;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.gen.Accessor;
//$$ import java.util.Map;
//$$
//$$ // Exposes Carpet action entries for targeted fake-player controls.
//$$ // 暴露 Carpet 动作条目，供假人操作精确控制。
//$$ @Mixin(value = EntityPlayerActionPack.class, remap = false)
//$$ public interface EntityPlayerActionPackAccessor {
//$$     @Accessor("actions")
//$$     Map<EntityPlayerActionPack.ActionType, EntityPlayerActionPack.Action> dds$getActions();
//$$ }
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.EntityPlayerActionPackTarget")
public interface EntityPlayerActionPackAccessor {}
//#endif
