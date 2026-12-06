/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.undoredo;

//#if MC >= 12109
//$$ import carpetddsaddition.feature.undoredo.compat.UndoOriginAccess;
//$$ import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.Unique;
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#endif

//#if MC >= 12109
//$$ // Stores the originating undo record on moving piston block entities.
//$$ // 在移动活塞方块实体中保存撤销来源。
//$$ @Mixin(PistonMovingBlockEntity.class)
//$$ public abstract class PistonMovingBlockEntityMixin implements UndoOriginAccess {
//$$     @Unique private long dds$undoOriginId;
//$$     @Override public long dds$getUndoOriginId() { return dds$undoOriginId; }
//$$     @Override public void dds$setUndoOriginId(long recordId) { dds$undoOriginId = recordId; }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.UndoRedoPistonMovingBlockEntityTarget")
public abstract class PistonMovingBlockEntityMixin {}
//#endif
