/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

//#if MC >= 12109
//$$ import net.minecraft.nbt.CompoundTag;
//$$ import java.util.Objects;
//#endif

/** Compare gameplay data without treating the hopper's ticking clock as an external edit.
 *  比较游戏数据，避免把漏斗冷却计时的自然变化当作外部修改。 */
final class UndoBlockEntityData {
    private UndoBlockEntityData() {}

    //#if MC >= 12109
    //$$ static boolean matches(boolean hopper, CompoundTag expected, CompoundTag actual) {
    //$$     if (Objects.equals(expected, actual)) return true;
    //$$     if (!hopper || expected == null || actual == null) return false;
    //$$     CompoundTag left = expected.copy(), right = actual.copy();
    //$$     left.remove("TransferCooldown");
    //$$     right.remove("TransferCooldown");
    //$$     return left.equals(right);
    //$$ }
    //#endif
}
