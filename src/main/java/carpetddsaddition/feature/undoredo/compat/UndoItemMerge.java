/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

//#if MC >= 12109
//$$ import carpetddsaddition.feature.undoredo.UndoRedo;
//$$ import net.minecraft.server.level.ServerLevel;
//$$ import net.minecraft.world.entity.item.ItemEntity;
//#endif

/** Record both endpoints of a same-source merge without adopting unrelated drops.
 *  记录同源掉落物合并的两端，不接管无关物品。 */
public final class UndoItemMerge {
    private UndoItemMerge() {}

    static boolean sameSource(long first, long second, long context) {
        return first != 0L && first == second && (context == 0L || context == first);
    }

    //#if MC >= 12109
    //$$ public static void run(ItemEntity target, ItemEntity source, Runnable merge) {
    //$$     if (!UndoRedo.enabled() || UndoManager.isRestoring() || !(target.level() instanceof ServerLevel)) {
    //$$         merge.run();
    //$$         return;
    //$$     }
    //$$     long targetOrigin = ((UndoOriginAccess) target).dds$getUndoOriginId();
    //$$     long sourceOrigin = ((UndoOriginAccess) source).dds$getUndoOriginId();
    //$$     UndoRecord context = UndoContext.current();
    //$$     UndoRecord record = UndoRuntimeState.record(targetOrigin);
    //$$     if (!sameSource(targetOrigin, sourceOrigin, context == null ? 0L : context.id())
    //$$             || record == null || !record.isComplete() || !record.canRecordItemMerge(target, source)) {
    //$$         // A foreign merge inside a recording scope must not silently acquire that scope's owner.
    //$$         // 录制作用域内发生跨来源合并时，不允许无关物品被静默收编。
    //$$         if (context != null) context.invalidate("item merge contains unrelated or externally changed items");
    //$$         merge.run();
    //$$         return;
    //$$     }
    //$$     try (UndoScope scope = UndoAsyncOrigin.enterRecord(record.id())) {
    //$$         if (!scope.isActive()) { merge.run(); return; }
    //$$         UndoMutationRecorder.recordEntityBefore(target);
    //$$         UndoMutationRecorder.recordEntityBefore(source);
    //$$         merge.run();
    //$$         if (target.isRemoved()) UndoMutationRecorder.recordEntityRemoved(target);
    //$$         else UndoMutationRecorder.recordEntityAfter(target);
    //$$         if (source.isRemoved()) UndoMutationRecorder.recordEntityRemoved(source);
    //$$         else UndoMutationRecorder.recordEntityAfter(source);
    //$$     }
    //$$ }
    //#endif
}
