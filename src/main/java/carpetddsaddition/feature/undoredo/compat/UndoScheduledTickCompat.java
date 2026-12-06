/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

//#if MC >= 12109
//$$ import carpetddsaddition.feature.undoredo.UndoRedo;
//$$ import carpetddsaddition.platform.minecraft.tick.DdsExecutingScheduledTick;
//$$ import net.minecraft.world.ticks.ScheduledTick;
//#endif

/**
 * Scheduled-tick integration for Undo/Redo.
 *
 * Minecraft and optimization-mod Mixins should only report a successfully
 * scheduled tick here. Origin ownership and asynchronous pause state are
 * maintained centrally by this compatibility layer.
 * 将计划刻变更接入撤销重做记录。
 */
public final class UndoScheduledTickCompat {

    private UndoScheduledTickCompat() {
    }

    //#if MC >= 12109
    //$$
    //$$ public static void traceRequest(ScheduledTick<?> tick, Object scheduler) {
    //$$     if (!UndoSourceDiagnostics.near(tick.pos().getX(), tick.pos().getY(), tick.pos().getZ())) return;
    //$$     Object parent = DdsExecutingScheduledTick.current();
    //$$     long parentId = parent instanceof UndoOriginAccess access ? access.dds$getUndoOriginId() : 0L;
    //$$     UndoSourceDiagnostics.record("request tick=" + System.identityHashCode(tick)
    //$$             + " scheduler=" + System.identityHashCode(scheduler) + " pos=" + tick.pos()
    //$$             + " type=" + tick.type() + " due=" + tick.triggerTick()
    //$$             + " context=" + (UndoContext.current() == null ? 0L : UndoContext.current().id())
    //$$             + " parentRecord=" + parentId + " restoring=" + UndoManager.isRestoring());
    //$$ }
    //$$
    //$$ public static void attachOrigin(
    //$$         ScheduledTick<?> tick,
    //$$         Object scheduler
    //$$ ) {
    //$$     UndoOriginAccess originAccess =
    //$$             (UndoOriginAccess) (Object) tick;
    //$$
    //$$     if (UndoSourceDiagnostics.near(tick.pos().getX(), tick.pos().getY(), tick.pos().getZ()))
    //$$         UndoSourceDiagnostics.record("origin-hook tick=" + System.identityHashCode(tick)
    //$$                 + " scheduler=" + System.identityHashCode(scheduler) + " pos=" + tick.pos()
    //$$                 + " type=" + tick.type() + " existing=" + originAccess.dds$getUndoOriginId()
    //$$                 + " context=" + (UndoContext.current() == null ? 0L : UndoContext.current().id()));
    //$$
    //$$     /*
    //$$      * The same tick may pass through more than one compatibility
    //$$      * hook. Origin assignment must therefore be idempotent.
    //$$      */
    //$$     if (originAccess.dds$getUndoOriginId() != 0L
    //$$             || !UndoRedo.enabled()) {
    //$$         return;
    //$$     }
    //$$
    //$$     long recordId =
    //$$             UndoAsyncFreeze.forcedOriginId();
    //$$
    //$$     if (recordId == 0L) {
    //$$         recordId =
    //$$                 UndoAsyncOrigin.captureOriginId();
    //$$     }
    //$$
    //$$     if (recordId == 0L) {
    //$$         if (UndoSourceDiagnostics.near(tick.pos().getX(), tick.pos().getY(), tick.pos().getZ()))
    //$$             UndoSourceDiagnostics.record("unowned tick=" + System.identityHashCode(tick)
    //$$                     + " reason=" + (UndoManager.isRestoring() ? "restoring" : "no-active-context"));
    //$$         return;
    //$$     }
    //$$
    //$$     // Keep a compact source token; repeated nodes do not terminate attribution.
    //$$     // 保留紧凑来源标记；重复节点不代表因果结束。
    //$$     UndoScheduledTickCausality.Trace parentTrace = null;
    //$$     Object current = DdsExecutingScheduledTick.current();
    //$$     if (current instanceof UndoScheduledTickAccess parentAccess
    //$$             && ((UndoOriginAccess) current).dds$getUndoOriginId() == recordId) {
    //$$         parentTrace = parentAccess.dds$getUndoCausalTrace();
    //$$     }
    //$$     UndoScheduledTickCausality.Trace trace = UndoScheduledTickCausality.extend(
    //$$             parentTrace, scheduler, tick.type(), tick.pos().asLong());
    //$$
    //$$     originAccess.dds$setUndoOriginId(recordId);
    //$$     if (UndoEventTrace.canRecord()) UndoEventTrace.record("tick.origin.candidate",
    //$$             "record=" + recordId + " pos=" + tick.pos() + " type=" + tick.type()
    //$$                     + " due=" + tick.triggerTick() + " scheduler=" + System.identityHashCode(scheduler)
    //$$                     + " tickIdentity=" + System.identityHashCode(tick));
    //$$     ((UndoScheduledTickAccess) (Object) tick).dds$setUndoCausalTrace(trace);
    //$$
    //$$     ((UndoScheduledTickAccess) (Object) tick)
    //$$             .dds$setUndoPauseBaseline(
    //$$                     UndoAsyncFreeze.pauseTicks(
    //$$                             recordId
    //$$                     )
    //$$             );
    //$$ }
    //$$
    //#endif
}
