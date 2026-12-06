/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

import carpetddsaddition.feature.undoredo.UndoCause;

//#if MC >= 12109
//$$ import net.minecraft.core.BlockPos;
//$$ import net.minecraft.server.MinecraftServer;
//$$ import net.minecraft.server.level.ServerLevel;
//$$ import net.minecraft.world.entity.Entity;
//$$ import java.util.UUID;
//#endif

/**
 * Represents a recorded change that can be replayed or reversed.
 * 表示可重做或撤销的历史变更记录。
 */
public final class UndoRecord {
    //#if MC >= 12109
    //$$ private final long id;
    //$$ private final UUID owner;
    //$$ private final UndoCause cause;
    //$$ private final UndoBlockChanges blocks;
    //$$ private final UndoEntityChanges entities;
    //$$ private final UndoRecordingBudget budget = new UndoRecordingBudget(UndoHistoryStack.MAX_HISTORY_BYTES);
    //$$ private UndoQueueCheckpoint queueCheckpoint;
    //$$
    //$$ public UndoRecord(long id, UUID owner, UndoCause cause) {
    //$$     this.id = id;
    //$$     this.owner = owner;
    //$$     this.cause = cause;
    //$$     blocks = new UndoBlockChanges(id);
    //$$     entities = new UndoEntityChanges(id);
    //$$ }
    //$$
    //$$ public long id() { return id; }
    //$$ public UUID owner() { return owner; }
    //$$ public UndoCause cause() { return cause; }
    //$$ public boolean isEmpty() { return isComplete() && blocks.isEmpty() && entities.isEmpty(); }
    //$$ public void recordBlockCandidate(ServerLevel level, BlockPos pos) {
    //$$     if (!isComplete()) return;
    //$$     blocks.recordCandidate(level, pos);
    //$$     enforceBudget();
    //$$ }
    //$$ public void recordOcclusionCandidate(ServerLevel level, BlockPos pos) {
    //$$     if (!isComplete()) return;
    //$$     blocks.recordOcclusionCandidate(level, pos);
    //$$     enforceBudget();
    //$$ }
    //$$ public void recordBlockBefore(ServerLevel level, BlockPos pos) {
    //$$     if (!isComplete()) return;
    //$$     blocks.recordBefore(level, pos);
    //$$     enforceBudget();
    //$$ }
    //$$ public void recordBlockAfter(ServerLevel level, BlockPos pos) {
    //$$     if (!isComplete()) return;
    //$$     blocks.recordAfter(level, pos);
    //$$     enforceBudget();
    //$$ }
    //$$ public boolean confirmBlockEntityChange(ServerLevel level, BlockPos pos) { return isComplete() && blocks.confirmBlockEntityChange(level, pos); }
    //$$ public void recordEntityBefore(Entity entity) {
    //$$     if (!isComplete()) return;
    //$$     entities.recordBefore(entity);
    //$$     enforceBudget();
    //$$ }
    //$$ public void recordEntityAfter(Entity entity) {
    //$$     if (!isComplete()) return;
    //$$     entities.recordAfter(entity);
    //$$     enforceBudget();
    //$$ }
    //$$ public void recordEntityRemoved(UUID uuid) {
    //$$     if (!isComplete()) return;
    //$$     entities.recordRemoved(uuid);
    //$$     enforceBudget();
    //$$ }
    //$$ public void recordEntitySpawned(Entity entity) {
    //$$     if (!isComplete()) return;
    //$$     entities.recordSpawned(entity);
    //$$     enforceBudget();
    //$$ }
    //$$ public void recordFreshEntitySpawned(Entity entity) {
    //$$     if (!isComplete()) return;
    //$$     entities.recordFreshSpawned(entity);
    //$$     enforceBudget();
    //$$ }
    //$$ public void discardTentativeBlocks() { blocks.discardTentative(); }
    //$$ public void discardUnchangedBlocks(MinecraftServer server) { blocks.discardUnchanged(server); }
    //$$ public void discardUnchangedEntities(MinecraftServer server) { entities.discardUnchanged(server); }
    //$$ public void captureAfter(MinecraftServer server) {
    //$$     if (!isComplete()) return;
    //$$     blocks.captureAfter(server);
    //$$     entities.captureAfter(server);
    //$$     enforceBudget();
    //$$ }
    //$$ public boolean hasAfterSnapshot() { return blocks.hasAfterSnapshot() && entities.hasAfterSnapshot(); }
    //$$ boolean canRecordItemMerge(Entity target, Entity source) { return entities.canRecordItemMerge(target, source); }
    //$$ public int countUndoConflicts(MinecraftServer server) { return checkConflicts(server, true).conflicts(); }
    //$$ public int countRedoConflicts(MinecraftServer server) { return checkConflicts(server, false).conflicts(); }
    //$$ // Commit refreshes only after every block/entity passed. | 全部方块与实体校验成功后才刷新。
    //$$ public int refreshUndoSnapshot(MinecraftServer server) {
    //$$     UndoConflictCheck check = checkConflicts(server, true);
    //$$     check.commitRefreshes();
    //$$     enforceBudget();
    //$$     return isComplete() ? check.conflicts() : Math.max(1, check.conflicts());
    //$$ }
    //$$ private UndoConflictCheck checkConflicts(MinecraftServer server, boolean compareAgainstAfter) {
    //$$     UndoConflictCheck check = new UndoConflictCheck();
    //$$     if (!isComplete() || !hasAfterSnapshot()) check.require(false);
    //$$     blocks.countConflicts(server, compareAgainstAfter, check);
    //$$     entities.countConflicts(server, compareAgainstAfter, check);
    //$$     return check;
    //$$ }
    //$$ // Restore recorded state without inventing gameplay neighbor updates.
    //$$ // 恢复已记录状态，不人为制造新的游戏邻居更新。
    //$$ public void restoreBefore(MinecraftServer server) {
    //$$     blocks.restoreBeforeRaw(server);
    //$$     entities.restoreBefore(server);
    //$$ }
    //$$ public void restoreAfter(MinecraftServer server) {
    //$$     if (!hasAfterSnapshot()) return;
    //$$     blocks.restoreAfterRaw(server);
    //$$     entities.restoreAfter(server);
    //$$ }
    //$$ void verifyRestored(MinecraftServer server, boolean after) {
    //$$     blocks.verifyRestored(server, after);
    //$$     entities.verifyRestored(server, after);
    //$$ }
    //$$ String describeBlockTargets() { return blocks.describeTargets(); }
    //$$ public Runnable captureRollback(MinecraftServer server) {
    //$$     Runnable blockRollback = blocks.captureRollback(server);
    //$$     Runnable entityRollback = entities.captureRollback(server);
    //$$     return () -> { blockRollback.run(); entityRollback.run(); };
    //$$ }
    //$$ public boolean isComplete() { return budget.isComplete(); }
    //$$ public String incompleteReason() { return budget.reason(); }
    //$$ public UndoQueueCheckpoint queueCheckpoint() { return queueCheckpoint; }
    //$$ public void queueCheckpoint(UndoQueueCheckpoint checkpoint) { queueCheckpoint = checkpoint; }
    //$$ public void invalidate(String reason) {
    //$$     budget.invalidate(reason);
    //$$     blocks.clear();
    //$$     entities.clear();
    //$$     queueCheckpoint = null;
    //$$     UndoRuntimeState.clearContainerSnapshots(this);
    //$$ }
    //$$ private void enforceBudget() {
    //$$     if (!budget.observe(estimatedBytes() + UndoRuntimeState.auxiliaryEstimatedBytes(this)))
    //$$         invalidate(budget.reason());
    //$$ }
    //$$ public long estimatedBytes() { return 160L + blocks.estimatedBytes() + entities.estimatedBytes()
    //$$         + (queueCheckpoint == null ? 0L : queueCheckpoint.estimatedBytes()); }
    //#else
    private UndoRecord() {}
    //#endif
}

