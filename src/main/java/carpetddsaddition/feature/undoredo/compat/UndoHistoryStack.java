/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

//#if MC >= 12109
//$$ import java.util.ArrayDeque;
//$$ import java.util.Deque;
//#endif

/**
 * Maintains the ordered Undo/Redo history for a player.
 * 维护玩家有序的撤销重做历史。
 */
final class UndoHistoryStack {

    //#if MC >= 12109
    //$$
    //$$ static final long MAX_HISTORY_BYTES = 32L * 1024L * 1024L;
    //$$
    //$$ private final Deque<UndoRecord> undo = new ArrayDeque<>();
    //$$ private final Deque<UndoRecord> redo = new ArrayDeque<>();
    //$$ private long lastAsyncTrimTick = Long.MIN_VALUE;
    //$$
    //$$ void commit(UndoRecord record) {
    //$$     clearRedo();
    //$$     undo.addLast(record);
    //$$     trim();
    //$$ }
    //$$
    //$$ UndoRecord peekUndo() { return undo.peekLast(); }
    //$$ UndoRecord peekRedo() { return redo.peekLast(); }
    //$$
    //$$ UndoRecord pollUndo() {
    //$$     return undo.pollLast();
    //$$ }
    //$$
    //$$ UndoRecord pollRedo() {
    //$$     UndoRecord record = redo.pollLast();
    //$$     return record;
    //$$ }
    //$$
    //$$ void pushUndo(UndoRecord record) {
    //$$     UndoRuntimeState.registerRecord(record);
    //$$     UndoAsyncFreeze.resume(record.id());
    //$$     undo.addLast(record);
    //$$     trim();
    //$$ }
    //$$
    //$$ void pushRedo(UndoRecord record) {
    //$$     UndoAsyncFreeze.freeze(record.id());
    //$$     redo.addLast(record);
    //$$     trim();
    //$$ }
    //$$
    //$$ void clear() {
    //$$     disposeAll(undo);
    //$$     disposeAll(redo);
    //$$     undo.clear();
    //$$     redo.clear();
    //$$     lastAsyncTrimTick = Long.MIN_VALUE;
    //$$ }
    //$$
    //$$ private void clearRedo() {
    //$$     while (!redo.isEmpty()) disposeHistoricalRecord(redo.removeFirst());
    //$$ }
    //$$
    //$$ private static void disposeAll(Deque<UndoRecord> records) {
    //$$     for (UndoRecord record : records) disposeHistoricalRecord(record);
    //$$ }
    //$$
    //$$ private static void disposeHistoricalRecord(UndoRecord record) {
    //$$     UndoRuntimeState.disposeRecord(record);
    //$$ }
    //$$
    //$$ void trimAfterAsync() {
    //$$     long tick = UndoAsyncFreeze.currentServerTick();
    //$$     if (lastAsyncTrimTick == tick) return;
    //$$     lastAsyncTrimTick = tick;
    //$$     trim();
    //$$ }
    //$$
    //$$ void trim() {
    //$$     long trimStarted = UndoPerfMetrics.beginHistoryTrim();
    //$$     try {
    //$$         long estimateStarted = UndoPerfMetrics.beginHistoryEstimate();
    //$$         long bytes = estimatedBytes();
    //$$         UndoPerfMetrics.endHistoryEstimate(estimateStarted, undo.size() + redo.size(), bytes);
    //$$         while (bytes > MAX_HISTORY_BYTES) {
    //$$             UndoRecord active = null;
    //$$             for (UndoRecord candidate : undo) {
    //$$                 if (candidate.isComplete() && UndoRuntimeState.hasAsyncOrigin(candidate.id())) { active = candidate; break; }
    //$$             }
    //$$             if (active != null) {
    //$$                 long previous = estimatedRecordBytes(active);
    //$$                 active.invalidate("history budget exceeded");
    //$$                 bytes -= previous - estimatedRecordBytes(active);
    //$$                 continue;
    //$$             }
    //$$             UndoRecord removed = removeOldest();
    //$$             if (removed == null) break;
    //$$             long removedBytes = estimatedRecordBytes(removed);
    //$$             disposeHistoricalRecord(removed);
    //$$             bytes -= removedBytes;
    //$$         }
    //$$     } finally {
    //$$         UndoPerfMetrics.endHistoryTrim(trimStarted);
    //$$     }
    //$$ }
    //$$
    //$$ private UndoRecord removeOldest() {
    //$$     if (!undo.isEmpty()) return undo.removeFirst();
    //$$     if (!redo.isEmpty()) return redo.removeFirst();
    //$$     return null;
    //$$ }
    //$$
    //$$ private long estimatedBytes() {
    //$$     long result = 0L;
    //$$     for (UndoRecord record : undo) result += estimatedRecordBytes(record);
    //$$     for (UndoRecord record : redo) result += estimatedRecordBytes(record);
    //$$     return result;
    //$$ }
    //$$
    //$$ private static long estimatedRecordBytes(UndoRecord record) {
    //$$     return record.estimatedBytes()
    //$$             + UndoRuntimeState.auxiliaryEstimatedBytes(record);
    //$$ }
    //$$
    //$$
    //#endif
}
