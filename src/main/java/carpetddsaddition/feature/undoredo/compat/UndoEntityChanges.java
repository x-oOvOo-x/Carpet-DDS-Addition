/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

//#if MC >= 12109
//$$ import net.minecraft.server.MinecraftServer;
//$$ import net.minecraft.world.entity.Entity;
//$$ import java.util.Iterator;
//$$ import java.util.LinkedHashMap;
//$$ import java.util.Map;
//$$ import java.util.UUID;
//#endif

/**
 * Tracks changed entities for one undoable operation.
 * 记录单次可撤销操作涉及的实体变化。
 */
final class UndoEntityChanges {
    //#if MC >= 12109
    //$$ private final long recordId;
    //$$ private final Map<UUID, EntitySnapshot> before = new LinkedHashMap<>();
    //$$ private Map<UUID, EntitySnapshot> after;
    //$$ private final UndoSnapshotSize beforeSize = new UndoSnapshotSize(64L, 48L);
    //$$ private final UndoSnapshotSize afterSize = new UndoSnapshotSize(64L, 48L);
    //$$
    //$$ UndoEntityChanges(long recordId) { this.recordId = recordId; beforeSize.addContainer(); }
    //$$ boolean isEmpty() { return before.isEmpty(); }
    //$$ boolean hasAfterSnapshot() { return after != null; }
    //$$
    //$$ void recordBefore(Entity entity) {
    //$$     if (!before.containsKey(entity.getUUID())) putBefore(entity.getUUID(), EntitySnapshot.capture(entity));
    //$$ }
    //$$ void recordAfter(Entity entity) {
    //$$     UUID uuid = entity.getUUID();
    //$$     EntitySnapshot previous = before.get(uuid);
    //$$     if (previous == null || previous.matchesEntityState(entity)) return;
    //$$     if (entity instanceof UndoMutationAccess access) access.dds$setUndoMutationId(recordId);
    //$$     if (after != null) putAfter(uuid, EntitySnapshot.capture(entity));
    //$$ }
    //$$ void recordRemoved(UUID uuid) {
    //$$     if (after != null && before.containsKey(uuid)) putAfter(uuid, EntitySnapshot.missing());
    //$$ }
    //$$ void recordSpawned(Entity entity) {
    //$$     if (!before.containsKey(entity.getUUID())) putBefore(entity.getUUID(), EntitySnapshot.missing());
    //$$     recordAfter(entity);
    //$$ }
    //$$ void recordFreshSpawned(Entity entity) {
    //$$     putBefore(entity.getUUID(), EntitySnapshot.missing());
    //$$     recordAfter(entity);
    //$$ }
    //$$ void discardUnchanged(MinecraftServer server) {
    //$$     Iterator<Map.Entry<UUID, EntitySnapshot>> entries = before.entrySet().iterator();
    //$$     while (entries.hasNext()) {
    //$$         Map.Entry<UUID, EntitySnapshot> entry = entries.next();
    //$$         EntitySnapshot snapshot = entry.getValue();
    //$$         if (!snapshot.matchesCurrent(server, entry.getKey())) continue;
    //$$         snapshot.restoreUndoMutationMarker(server, entry.getKey());
    //$$         beforeSize.replace(snapshot.estimatedBytes(), null);
    //$$         entries.remove();
    //$$     }
    //$$ }
    //$$ void captureAfter(MinecraftServer server) {
    //$$     Map<UUID, EntitySnapshot> captured = new LinkedHashMap<>();
    //$$     afterSize.clear();
    //$$     afterSize.addContainer();
    //$$     for (UUID uuid : before.keySet()) {
    //$$         EntitySnapshot snapshot = EntitySnapshot.capture(server, uuid);
    //$$         captured.put(uuid, snapshot);
    //$$         afterSize.replace(null, snapshot.estimatedBytes());
    //$$     }
    //$$     after = captured;
    //$$ }
    //$$ void countConflicts(MinecraftServer server, boolean compareAgainstAfter, UndoConflictCheck check) {
    //$$     for (Map.Entry<UUID, EntitySnapshot> entry : before.entrySet()) {
    //$$         UUID uuid = entry.getKey();
    //$$         EntitySnapshot previous = entry.getValue(), next = after == null ? null : after.get(uuid);
    //$$         // Both source and target dimensions must exist. | 来源和目标维度必须均可用。
    //$$         boolean complete = check.requireSnapshots(previous, next);
    //$$         boolean available = complete && previous.canRestore(server) && next.canRestore(server);
    //$$         EntitySnapshot expected = compareAgainstAfter ? next : previous;
    //$$         boolean conflict = !complete;
    //$$         if (complete) conflict = !check.require(available && expected.matchesCurrentMutationState(server, uuid));
    //$$         if (!conflict && compareAgainstAfter)
    //$$             check.refresh(() -> putAfter(uuid, EntitySnapshot.capture(server, uuid)));
    //$$         if (conflict && UndoEventTrace.canRecordConflict()) UndoEventTrace.conflict("entity.conflict",
    //$$                 "record=" + recordId + " direction=" + (compareAgainstAfter ? "undo" : "redo")
    //$$                         + " uuid=" + uuid + " reason=" + (!complete ? "missingSnapshot"
    //$$                         : !available ? "missingRestoreResource" : expected.describeMutationMismatch(server, uuid)));
    //$$     }
    //$$     if (after != null) for (UUID uuid : after.keySet())
    //$$         if (!before.containsKey(uuid)) check.require(false);
    //$$ }
    //$$ boolean canRecordItemMerge(Entity target, Entity source) {
    //$$     if (!before.containsKey(target.getUUID()) || !before.containsKey(source.getUUID())) return false;
    //$$     if (after == null) return UndoContext.current() != null && UndoContext.current().id() == recordId;
    //$$     EntitySnapshot first = after.get(target.getUUID()), second = after.get(source.getUUID());
    //$$     return first != null && second != null && first.matchesMutationState(target) && second.matchesMutationState(source);
    //$$ }
    //$$ Runnable captureRollback(MinecraftServer server) {
    //$$     return UndoRollbackSnapshot.capture(before.keySet(), uuid -> EntitySnapshot.capture(server, uuid),
    //$$             EntitySnapshot::estimatedBytes, (uuid, snapshot) -> {
    //$$                 snapshot.restore(server, uuid);
    //$$                 snapshot.verifyRestored(server, uuid);
    //$$             },
    //$$             UndoHistoryStack.MAX_HISTORY_BYTES);
    //$$ }
    //$$ void restoreBefore(MinecraftServer server) { restore(server, before); }
    //$$ void restoreAfter(MinecraftServer server) { if (after != null) restore(server, after); }
    //$$ void verifyRestored(MinecraftServer server, boolean restoredAfter) {
    //$$     Map<UUID, EntitySnapshot> targets = restoredAfter ? after : before;
    //$$     if (targets == null) throw new IllegalStateException("Missing entity restore targets");
    //$$     targets.forEach((uuid, snapshot) -> snapshot.verifyRestored(server, uuid));
    //$$ }
    //$$ long estimatedBytes() { return beforeSize.bytes() + afterSize.bytes(); }
    //$$ void clear() {
    //$$     before.clear();
    //$$     after = null;
    //$$     beforeSize.clear();
    //$$     beforeSize.addContainer();
    //$$     afterSize.clear();
    //$$ }
    //$$ private void putBefore(UUID uuid, EntitySnapshot snapshot) { put(before, beforeSize, uuid, snapshot); }
    //$$ private void putAfter(UUID uuid, EntitySnapshot snapshot) { put(after, afterSize, uuid, snapshot); }
    //$$ private static void put(Map<UUID, EntitySnapshot> values, UndoSnapshotSize size, UUID uuid, EntitySnapshot snapshot) {
    //$$     EntitySnapshot previous = values.put(uuid, snapshot);
    //$$     size.replace(previous == null ? null : previous.estimatedBytes(), snapshot.estimatedBytes());
    //$$ }
    //$$ private static void restore(MinecraftServer server, Map<UUID, EntitySnapshot> values) {
    //$$     for (Map.Entry<UUID, EntitySnapshot> entry : values.entrySet()) entry.getValue().restore(server, entry.getKey());
    //$$ }
    //#endif
}

