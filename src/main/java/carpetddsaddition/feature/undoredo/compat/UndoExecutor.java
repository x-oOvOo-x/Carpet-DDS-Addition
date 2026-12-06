/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

import carpetddsaddition.feature.undoredo.UndoRedo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

//#if MC >= 12109
//$$     import net.minecraft.network.chat.Component;
//$$     import net.minecraft.server.MinecraftServer;
//$$     import net.minecraft.server.level.ServerPlayer;
//#endif

/**
 * Executes validated undo and redo operations against player history.
 * 根据玩家历史记录执行经校验的撤销与重做。
 */
final class UndoExecutor {
    private static final Logger LOGGER = LogManager.getLogger("dds.undoredo.restore");
    private UndoExecutor() {}

    //#if MC >= 12109
    //$$ static int undo(ServerPlayer player) { return restore(player, false); }
    //$$ static int redo(ServerPlayer player) { return restore(player, true); }
    //$$
    //$$ private static int restore(ServerPlayer player, boolean redo) {
    //$$     if (!canUse(player)) return 0;
    //$$     MinecraftServer server = player.level().getServer();
    //$$     if (!server.isSameThread() || UndoManager.isRestoring() || UndoContext.current() != null)
    //$$         return refuse(player, "当前不在安全恢复边界 | Restore requires an idle server boundary");
    //$$     if (UndoRuntimeState.restoreBlockedReason() != null)
    //$$         return refuse(player, "恢复已被故障保护阻止 | Restore blocked: " + UndoRuntimeState.restoreBlockedReason());
    //$$     UndoActionRecorder.finishPendingContainerAction(player);
    //$$     PlayerUndoHistory history = UndoRuntimeState.history(player);
    //$$     UndoRecord record = redo ? history.peekRedo() : history.peekUndo();
    //$$     String action = redo ? "redo" : "undo";
    //$$     if (record == null) return refuse(player, redo ? "没有可重做的操作 | Nothing to redo" : "没有可撤销的操作 | Nothing to undo");
    //$$     LOGGER.info("[CDA/Undo/Target] action={} record={} cause={} {}", action, record.id(), record.cause(), record.describeBlockTargets());
    //$$     UndoSourceDiagnostics.report(record.id());
    //$$     UndoEventTrace.beginConflictScan();
    //$$     if (UndoEventTrace.enabled()) {
    //$$         UndoEventTrace.action(action + ".begin", record.id(), player.level().getGameTime(), 0);
    //$$     }
    //$$     if (!record.isComplete()) return refuse(player, "记录不完整，未执行恢复 | Incomplete history: " + record.incompleteReason());
    //$$     if (!record.hasAfterSnapshot()) return refuse(player, "缺少完整后像，未执行恢复 | Missing after checkpoint");
    //$$     boolean hasInventory = UndoRuntimeState.hasContainerBefore(record);
    //$$     if (hasInventory && !containerInventoryMatches(record, player, !redo)) {
    //$$         PlayerInventorySnapshot expected = redo ? UndoRuntimeState.containerBefore(record) : UndoRuntimeState.containerAfter(record);
    //$$         UndoEventTrace.conflict("inventory.conflict", "record=" + record.id() + " direction=" + action
    //$$                 + " cause=" + record.cause() + " " + (expected == null ? "missingSnapshot" : expected.describeMismatch(player)));
    //$$         return conflict(player, record, action, 1);
    //$$     }
    //$$     int conflicts = redo ? record.countRedoConflicts(server) : record.countUndoConflicts(server);
    //$$     if (conflicts > 0) return conflict(player, record, action, conflicts);
    //$$
    //$$     final UndoQueueCheckpoint queue;
    //$$     try {
    //$$         queue = redo ? record.queueCheckpoint() : UndoQueueCheckpoint.capture(server, record.id());
    //$$         if (queue == null) return refuse(player, "缺少事件队列后像 | Missing event queue checkpoint");
    //$$         if (redo) {
    //$$             String reason = queue.validateResume(server);
    //$$             if (reason != null) return refuse(player, "事件队列存在冲突，未执行恢复 | Queue conflict: " + reason);
    //$$         } else {
    //$$             conflicts = record.refreshUndoSnapshot(server);
    //$$             if (conflicts > 0) return conflict(player, record, action, conflicts);
    //$$             // Refresh may grow block-entity NBT; account for that growth together with the queue.
    //$$             // 刷新可能增大方块实体 NBT，必须与事件队列合并复核预算。
    //$$             if (record.estimatedBytes() + UndoRuntimeState.auxiliaryEstimatedBytes(record)
    //$$                     + queue.estimatedBytes() > UndoHistoryStack.MAX_HISTORY_BYTES)
    //$$                 return refuse(player, "事件后像超出记录预算，未执行撤销 | Event checkpoint exceeds history budget");
    //$$         }
    //$$     } catch (RuntimeException failure) {
    //$$         LOGGER.warn("Undo/Redo preflight refused record {}", record.id(), failure);
    //$$         return refuse(player, "事件队列当前无法安全恢复 | Queue preflight: " + failure.getMessage());
    //$$     }
    //$$
    //$$     final Runnable rollbackWorld;
    //$$     final PlayerInventorySnapshot rollbackInventory;
    //$$     try {
    //$$         rollbackWorld = record.captureRollback(server);
    //$$         rollbackInventory = hasInventory ? PlayerInventorySnapshot.capture(player) : null;
    //$$         if (rollbackInventory != null && rollbackInventory.estimatedBytes() > UndoHistoryStack.MAX_HISTORY_BYTES)
    //$$             return refuse(player, "现场背包快照超出恢复预算 | Live inventory rollback exceeds history budget");
    //$$     } catch (RuntimeException failure) {
    //$$         LOGGER.warn("Undo/Redo live rollback capture refused record {}", record.id(), failure);
    //$$         return refuse(player, "无法保存恢复前现场状态 | Cannot capture live rollback state: " + failure.getMessage());
    //$$     }
    //$$
    //$$     long started = UndoPerfMetrics.beginRestore();
    //$$     boolean[] worldTouched = {false};
    //$$     boolean[] historyCommitStarted = {false};
    //$$     UndoAsyncFreeze.freeze(record.id());
    //$$     UndoRuntimeState.suppressAsyncOrigin(record.id());
    //$$     try {
    //$$         UndoRestoreTransaction.run(() -> {
    //$$             if (!redo) queue.detach(server);
    //$$             worldTouched[0] = true;
    //$$             restoreWorld(record, player, redo);
    //$$         }, () -> {
    //$$             record.verifyRestored(server, redo);
    //$$             if (hasInventory && !containerInventoryMatches(record, player, redo))
    //$$                 throw new IllegalStateException("Player inventory restore verification failed");
    //$$         }, () -> {
    //$$             if (redo) queue.restore(server);
    //$$         }, () -> {
    //$$             if (worldTouched[0]) restoreRollback(rollbackWorld, rollbackInventory, player);
    //$$             if (!redo && queue.isDetached()) queue.restore(server);
    //$$         }, () -> {
    //$$             historyCommitStarted[0] = true;
    //$$             if (redo) {
    //$$                 history.pollRedo();
    //$$                 UndoRuntimeState.restoreSuppressedAsyncOrigin(record.id());
    //$$                 history.pushUndo(record);
    //$$                 record.queueCheckpoint(null);
    //$$             } else {
    //$$                 UndoRuntimeState.unregisterRecord(record);
    //$$                 record.queueCheckpoint(queue);
    //$$                 history.pollUndo();
    //$$                 history.pushRedo(record);
    //$$             }
    //$$         });
    //$$     } catch (RuntimeException failure) {
    //$$         LOGGER.error("Undo/Redo restore failed for record {}", record.id(), failure);
    //$$         if (historyCommitStarted[0] || failure.getSuppressed().length != 0) {
    //$$             UndoAsyncFreeze.freeze(record.id());
    //$$             UndoRuntimeState.blockRestores("restore recovery failed for record " + record.id());
    //$$             return refuse(player, "恢复回退失败，已阻止继续恢复；请保留日志 | Restore recovery failed; further restores blocked");
    //$$         }
    //$$         if (!redo) {
    //$$             UndoRuntimeState.restoreSuppressedAsyncOrigin(record.id());
    //$$             UndoAsyncFreeze.resume(record.id());
    //$$         }
    //$$         return refuse(player, "恢复失败，原状态已恢复，历史已保留 | Restore failed; original state and history retained");
    //$$     } finally {
    //$$         UndoPerfMetrics.endRestore(started, redo);
    //$$     }
    //$$     UndoEventTrace.action(action + ".complete", record.id(), player.level().getGameTime(), 0);
    //$$     message(player, redo ? "重做完成 | Redo complete" : "撤销完成 | Undo complete");
    //$$     return 1;
    //$$ }
    //$$
    //$$ private static void restoreRollback(Runnable rollbackWorld, PlayerInventorySnapshot inventory, ServerPlayer player) {
    //$$     UndoRuntimeState.withRestoring(() -> {
    //$$         rollbackWorld.run();
    //$$         if (inventory != null) {
    //$$             inventory.restore(player);
    //$$             if (!inventory.matchesCurrent(player)) throw new IllegalStateException("Inventory rollback verification failed");
    //$$         }
    //$$     });
    //$$ }
    //$$
    //$$ // Native queues resume the captured machine phase; raw snapshots must not resimulate neighbors.
    //$$ // 原版队列恢复保存的机器相位；快照写入不得重新模拟邻居更新。
    //$$ private static void restoreWorld(UndoRecord record, ServerPlayer player, boolean after) {
    //$$     UndoRuntimeState.withRestoring(() -> {
    //$$         if (after) record.restoreAfter(player.level().getServer());
    //$$         else record.restoreBefore(player.level().getServer());
    //$$         PlayerInventorySnapshot inventory = after ? UndoRuntimeState.containerAfter(record) : UndoRuntimeState.containerBefore(record);
    //$$         if (inventory != null) inventory.restore(player);
    //$$     });
    //$$ }
    //$$
    //$$ private static boolean containerInventoryMatches(UndoRecord record, ServerPlayer player, boolean after) {
    //$$     PlayerInventorySnapshot snapshot = after ? UndoRuntimeState.containerAfter(record) : UndoRuntimeState.containerBefore(record);
    //$$     return snapshot != null && snapshot.matchesCurrent(player);
    //$$ }
    //$$
    //$$ private static int conflict(ServerPlayer player, UndoRecord record, String action, int conflicts) {
    //$$     UndoEventTrace.action(action + ".refused", record.id(), player.level().getGameTime(), conflicts);
    //$$     return refuse(player, "存在 " + conflicts + " 项冲突，整次操作未恢复，历史已保留 | " + conflicts + " conflict(s); whole operation refused, history retained");
    //$$ }
    //$$
    //$$ private static int refuse(ServerPlayer player, String text) {
    //$$     LOGGER.warn("[CDA/Undo/Result] player={} refusal={}", player.getUUID(), text);
    //$$     message(player, text);
    //$$     return 0;
    //$$ }
    //$$
    //$$ private static boolean canUse(ServerPlayer player) {
    //$$     if (!UndoRedo.enabled()) { message(player, "undoRedo 规则未开启 | Undo/Redo is disabled"); return false; }
    //$$     if (!player.isCreative()) { message(player, "仅创造模式可使用 Undo/Redo | Creative Mode required"); return false; }
    //$$     return true;
    //$$ }
    //$$ private static void message(ServerPlayer player, String text) {
    //#if MC <= 12111
    //$$     player.displayClientMessage(Component.literal(text), true);
    //#else
    //$$     player.sendSystemMessage(Component.literal(text), true);
    //#endif
    //$$ }
    //#endif
}

