/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

//#if MC >= 12109
//$$ import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
//$$ import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
//$$ import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
//$$ import net.minecraft.core.BlockPos;
//$$ import net.minecraft.resources.ResourceKey;
//$$ import net.minecraft.server.MinecraftServer;
//$$ import net.minecraft.server.level.ServerLevel;
//$$ import net.minecraft.world.level.Level;
//$$ import net.minecraft.world.level.block.Blocks;
//$$ import java.util.LinkedHashMap;
//$$ import java.util.Map;
//#endif

/**
 * Block mutations owned by one Undo record. Raw restore stays separate from neighbour post-processing.
 * 记录方块变化，并区分原始恢复与后续邻块更新。
 */
final class UndoBlockChanges {
    //#if MC >= 12109
    //$$ private final long recordId;
    //$$ private final Map<ResourceKey<Level>, Long2ObjectOpenHashMap<BlockSnapshot>> before = new LinkedHashMap<>();
    //$$ private final Map<ResourceKey<Level>, LongOpenHashSet> tentative = new LinkedHashMap<>();
    //$$ private final Map<ResourceKey<Level>, LongOpenHashSet> occlusion = new LinkedHashMap<>();
    //$$ private Map<ResourceKey<Level>, Long2ObjectOpenHashMap<BlockSnapshot>> after;
    //$$ private final UndoSnapshotSize beforeSize = new UndoSnapshotSize(64L, 16L);
    //$$ private final UndoSnapshotSize afterSize = new UndoSnapshotSize(64L, 16L);
    //$$ private final UndoSnapshotSize occlusionSize = new UndoSnapshotSize(32L, 8L);
    //$$
    //$$ UndoBlockChanges(long recordId) { this.recordId = recordId; }
    //$$ boolean isEmpty() {
    //$$     for (Long2ObjectOpenHashMap<BlockSnapshot> values : before.values()) if (!values.isEmpty()) return false;
    //$$     return true;
    //$$ }
    //$$ boolean hasAfterSnapshot() { return after != null; }
    //$$
    //$$ void recordCandidate(ServerLevel level, BlockPos pos) {
    //$$     ResourceKey<Level> dimension = level.dimension();
    //$$     Long2ObjectOpenHashMap<BlockSnapshot> blocks = before.get(dimension);
    //$$     long key = pos.asLong();
    //$$     if (blocks != null && blocks.containsKey(key)) return;
    //$$     putSnapshot(before, beforeSize, dimension, key, BlockSnapshot.capture(level, pos));
    //$$     tentative.computeIfAbsent(dimension, ignored -> new LongOpenHashSet()).add(key);
    //$$ }
    //$$ void recordOcclusionCandidate(ServerLevel level, BlockPos pos) {
    //$$     recordCandidate(level, pos);
    //$$     LongOpenHashSet values = occlusion.get(level.dimension());
    //$$     if (values == null) {
    //$$         values = new LongOpenHashSet();
    //$$         occlusion.put(level.dimension(), values);
    //$$         occlusionSize.addContainer();
    //$$     }
    //$$     if (values.add(pos.asLong())) occlusionSize.replace(null, 0L);
    //$$ }
    //$$ void recordBefore(ServerLevel level, BlockPos pos) {
    //$$     ResourceKey<Level> dimension = level.dimension();
    //$$     Long2ObjectOpenHashMap<BlockSnapshot> blocks = before.get(dimension);
    //$$     long key = pos.asLong();
    //$$     if (blocks == null || !blocks.containsKey(key))
    //$$         putSnapshot(before, beforeSize, dimension, key, BlockSnapshot.capture(level, pos));
    //$$     removeTentative(dimension, key);
    //$$ }
    //$$ void recordAfter(ServerLevel level, BlockPos pos) {
    //$$     if (after == null) return;
    //$$     ResourceKey<Level> dimension = level.dimension();
    //$$     Long2ObjectOpenHashMap<BlockSnapshot> existing = before.get(dimension);
    //$$     long key = pos.asLong();
    //$$     if (existing == null || !existing.containsKey(key)) return;
    //$$     putSnapshot(after, afterSize, dimension, key, BlockSnapshot.capture(level, pos));
    //$$ }
    //$$
    //$$ boolean confirmBlockEntityChange(ServerLevel level, BlockPos pos) {
    //$$     ResourceKey<Level> dimension = level.dimension();
    //$$     Long2ObjectOpenHashMap<BlockSnapshot> blocks = before.get(dimension);
    //$$     long key = pos.asLong();
    //$$     if (blocks == null || !blocks.containsKey(key)) return false;
    //$$     removeTentative(dimension, key);
    //$$     return true;
    //$$ }
    //$$ void discardTentative() {
    //$$     for (Map.Entry<ResourceKey<Level>, LongOpenHashSet> entry : tentative.entrySet()) {
    //$$         ResourceKey<Level> dimension = entry.getKey();
    //$$         Long2ObjectOpenHashMap<BlockSnapshot> blocks = before.get(dimension);
    //$$         if (blocks == null) continue;
    //$$         LongOpenHashSet occlusionValues = occlusion.get(dimension);
    //$$         for (long key : entry.getValue()) {
    //$$             boolean keepOcclusion = occlusionValues != null && occlusionValues.contains(key)
    //$$                     && blocks.containsKey(BlockPos.of(key).above().asLong());
    //$$             if (keepOcclusion) continue;
    //$$             removeSnapshot(blocks, beforeSize, key);
    //$$             if (occlusionValues != null && occlusionValues.remove(key)) occlusionSize.replace(0L, null);
    //$$             if (after != null) {
    //$$                 Long2ObjectOpenHashMap<BlockSnapshot> afterValues = after.get(dimension);
    //$$                 if (afterValues != null) removeSnapshot(afterValues, afterSize, key);
    //$$             }
    //$$         }
    //$$     }
    //$$     tentative.clear();
    //$$     removeEmptyBeforeDimensions();
    //$$     removeEmptyOcclusionDimensions();
    //$$     removeEmptyAfterDimensions();
    //$$ }
    //$$ void discardUnchanged(MinecraftServer server) {
    //$$     for (Map.Entry<ResourceKey<Level>, Long2ObjectOpenHashMap<BlockSnapshot>> dimensionEntry : before.entrySet()) {
    //$$         ServerLevel level = server.getLevel(dimensionEntry.getKey());
    //$$         if (level == null) continue;
    //$$         LongOpenHashSet occlusionValues = occlusion.get(dimensionEntry.getKey());
    //$$         dimensionEntry.getValue().long2ObjectEntrySet().removeIf(entry -> {
    //$$             boolean unchanged = (occlusionValues == null || !occlusionValues.contains(entry.getLongKey()))
    //$$                     && entry.getValue().matchesCurrent(level, BlockPos.of(entry.getLongKey()));
    //$$             if (unchanged) beforeSize.replace(entry.getValue().estimatedBytes(), null);
    //$$             return unchanged;
    //$$         });
    //$$     }
    //$$     removeEmptyBeforeDimensions();
    //$$ }
    //$$
    //$$ void captureAfter(MinecraftServer server) {
    //$$     Map<ResourceKey<Level>, Long2ObjectOpenHashMap<BlockSnapshot>> captured = new LinkedHashMap<>();
    //$$     afterSize.clear();
    //$$     for (Map.Entry<ResourceKey<Level>, Long2ObjectOpenHashMap<BlockSnapshot>> dimensionEntry : before.entrySet()) {
    //$$         ServerLevel level = server.getLevel(dimensionEntry.getKey());
    //$$         if (level == null) continue;
    //$$         for (Long2ObjectMap.Entry<BlockSnapshot> entry : dimensionEntry.getValue().long2ObjectEntrySet()) {
    //$$             BlockPos pos = BlockPos.of(entry.getLongKey());
    //$$             if (!level.hasChunkAt(pos)) continue;
    //$$             putSnapshot(captured, afterSize, dimensionEntry.getKey(), entry.getLongKey(), BlockSnapshot.capture(level, pos));
    //$$         }
    //$$     }
    //$$     after = captured;
    //$$ }
    //$$
    //$$ void countConflicts(MinecraftServer server, boolean compareAgainstAfter, UndoConflictCheck check) {
    //$$     for (Map.Entry<ResourceKey<Level>, Long2ObjectOpenHashMap<BlockSnapshot>> dimensionEntry : before.entrySet()) {
    //$$         ResourceKey<Level> dimension = dimensionEntry.getKey();
    //$$         ServerLevel level = server.getLevel(dimension);
    //$$         Long2ObjectOpenHashMap<BlockSnapshot> beforeValues = dimensionEntry.getValue();
    //$$         Long2ObjectOpenHashMap<BlockSnapshot> afterValues = after == null ? null : after.get(dimension);
    //$$         LongOpenHashSet occlusionValues = occlusion.get(dimension);
    //$$         for (Long2ObjectMap.Entry<BlockSnapshot> entry : beforeValues.long2ObjectEntrySet()) {
    //$$             long key = entry.getLongKey();
    //$$             BlockPos pos = BlockPos.of(key);
    //$$             BlockSnapshot previous = entry.getValue();
    //$$             BlockSnapshot next = afterValues == null ? null : afterValues.get(key);
    //$$             // Check completeness before allowing causal refresh. | 因果刷新不能补齐缺失快照。
    //$$             boolean complete = check.requireSnapshots(previous, next);
    //$$             // Refuse unloaded chunks before any snapshot/origin lookup. | 读取快照和来源前拒绝未加载区块。
    //$$             boolean available = level != null && level.hasChunkAt(pos);
    //$$             if (!available && complete) check.require(false);
    //$$             BlockSnapshot expected = compareAgainstAfter ? next : previous;
    //$$             boolean conflict = !complete || !available;
    //$$             if (!conflict) {
    //$$                 boolean matches = expected.matchesForRestore(level, pos);
    //$$                 boolean degraded = false;
    //$$                 if (!matches && compareAgainstAfter && occlusionValues != null && occlusionValues.contains(key)
    //$$                         && previous.isOcclusionDegradedToCurrent(level, pos)) {
    //$$                     BlockPos above = pos.above();
    //$$                     BlockSnapshot causalAbove = afterValues.get(above.asLong());
    //$$                     degraded = level.hasChunkAt(above) && causalAbove != null && beforeValues.get(above.asLong()) != null
    //$$                             && causalAbove.matchesCurrent(level, above);
    //$$                 }
    //$$                 conflict = !check.require(matches || degraded);
    //$$                 if (!conflict && compareAgainstAfter && (degraded || expected.hasNaturalClock()))
    //$$                     check.refresh(() -> putSnapshot(after, afterSize, dimension, key, BlockSnapshot.capture(level, pos)));
    //$$             }
    //$$             if (conflict && UndoEventTrace.canRecordConflict()) UndoEventTrace.conflict("block.conflict",
    //$$                     "record=" + recordId + " direction=" + (compareAgainstAfter ? "undo" : "redo")
    //$$                             + " dim=" + dimension + " pos=" + pos
    //$$                             + " reason=" + (level == null ? "missingDimension" : !available ? "unloadedChunk"
    //$$                             : !complete ? "missingSnapshot" : "snapshotMismatch")
    //$$                             + (!available || expected == null ? "" : " " + expected.describeMismatch(level, pos)));
    //$$         }
    //$$     }
    //$$     // Extra restore targets also invalidate the whole record. | 多余恢复目标同样使整条记录失效。
    //$$     if (after != null) for (Map.Entry<ResourceKey<Level>, Long2ObjectOpenHashMap<BlockSnapshot>> dimensionEntry : after.entrySet()) {
    //$$         Long2ObjectOpenHashMap<BlockSnapshot> beforeValues = before.get(dimensionEntry.getKey());
    //$$         for (long key : dimensionEntry.getValue().keySet())
    //$$             if (beforeValues == null || !beforeValues.containsKey(key)) check.require(false);
    //$$     }
    //$$ }
    //$$
    //$$ // Capture every target before restoring; rollback does not reuse historical state. | 恢复前保存全部目标，回滚使用现场状态。
    //$$ Runnable captureRollback(MinecraftServer server) {
    //$$     Map<ResourceKey<Level>, Long2ObjectOpenHashMap<BlockSnapshot>> captured = new LinkedHashMap<>();
    //$$     long bytes = 64L;
    //$$     for (Map.Entry<ResourceKey<Level>, Long2ObjectOpenHashMap<BlockSnapshot>> dimensionEntry : before.entrySet()) {
    //$$         Long2ObjectOpenHashMap<BlockSnapshot> values = new Long2ObjectOpenHashMap<>();
    //$$         for (long key : dimensionEntry.getValue().keySet()) {
    //$$             BlockPos pos = BlockPos.of(key);
    //$$             ServerLevel level = requireLoaded(server, dimensionEntry.getKey(), pos);
    //$$             BlockSnapshot snapshot = BlockSnapshot.capture(level, pos);
    //$$             bytes = Math.addExact(bytes, Math.addExact(32L, snapshot.estimatedBytes()));
    //$$             if (bytes > UndoHistoryStack.MAX_HISTORY_BYTES)
    //$$                 throw new IllegalStateException("Block rollback checkpoint exceeds history budget");
    //$$             values.put(key, snapshot);
    //$$         }
    //$$         captured.put(dimensionEntry.getKey(), values);
    //$$     }
    //$$     return () -> {
    //$$         for (Map.Entry<ResourceKey<Level>, Long2ObjectOpenHashMap<BlockSnapshot>> dimensionEntry : captured.entrySet())
    //$$             for (long key : dimensionEntry.getValue().keySet())
    //$$                 requireLoaded(server, dimensionEntry.getKey(), BlockPos.of(key));
    //$$         restoreRaw(server, captured);
    //$$         verifyTargets(server, captured);
    //$$     };
    //$$ }
    //$$ private static ServerLevel requireLoaded(MinecraftServer server, ResourceKey<Level> dimension, BlockPos pos) {
    //$$     ServerLevel level = server.getLevel(dimension);
    //$$     if (level == null || !level.hasChunkAt(pos))
    //$$         throw new IllegalStateException("Undo target is unavailable: " + dimension + " " + pos);
    //$$     return level;
    //$$ }
    //$$
    //$$ void restoreBeforeRaw(MinecraftServer server) { restoreRaw(server, before); }
    //$$ void restoreAfterRaw(MinecraftServer server) { if (after != null) restoreRaw(server, after); }
    //$$ void verifyRestored(MinecraftServer server, boolean restoredAfter) {
    //$$     Map<ResourceKey<Level>, Long2ObjectOpenHashMap<BlockSnapshot>> targets = restoredAfter ? after : before;
    //$$     if (targets == null) throw new IllegalStateException("Missing restore targets");
    //$$     verifyTargets(server, targets);
    //$$ }
    //$$ private static void verifyTargets(MinecraftServer server,
    //$$                                   Map<ResourceKey<Level>, Long2ObjectOpenHashMap<BlockSnapshot>> targets) {
    //$$     for (var dimension : targets.entrySet()) {
    //$$         for (var entry : dimension.getValue().long2ObjectEntrySet()) {
    //$$             BlockPos pos = BlockPos.of(entry.getLongKey());
    //$$             ServerLevel level = requireLoaded(server, dimension.getKey(), pos);
    //$$             if (!entry.getValue().matchesCurrent(level, pos))
    //$$                 throw new IllegalStateException("Restore verification failed: " + dimension.getKey() + " " + pos
    //$$                         + " " + entry.getValue().describeMismatch(level, pos));
    //$$         }
    //$$     }
    //$$ }
    //$$ String describeTargets() {
    //$$     StringBuilder detail = new StringBuilder();
    //$$     int count = 0;
    //$$     for (var dimension : before.entrySet()) {
    //$$         for (long key : dimension.getValue().keySet()) {
    //$$             if (count++ < 16) detail.append(" ").append(dimension.getKey()).append(":").append(BlockPos.of(key));
    //$$         }
    //$$     }
    //$$     return "blockTargets=" + count + " firstTargets=" + detail;
    //$$ }
    //$$ void postProcessBefore(MinecraftServer server) { postProcess(server, before); }
    //$$ void postProcessAfter(MinecraftServer server) { if (after != null) postProcess(server, after); }
    //$$ private static void restoreRaw(MinecraftServer server,
    //$$                                Map<ResourceKey<Level>, Long2ObjectOpenHashMap<BlockSnapshot>> valuesByLevel) {
    //$$     for (Map.Entry<ResourceKey<Level>, Long2ObjectOpenHashMap<BlockSnapshot>> dimensionEntry : valuesByLevel.entrySet()) {
    //$$         ServerLevel level = server.getLevel(dimensionEntry.getKey());
    //$$         if (level == null) continue;
    //$$         for (Long2ObjectMap.Entry<BlockSnapshot> entry : dimensionEntry.getValue().long2ObjectEntrySet())
    //$$             entry.getValue().restore(level, BlockPos.of(entry.getLongKey()));
    //$$     }
    //$$ }
    //$$ private static void postProcess(MinecraftServer server,
    //$$                                 Map<ResourceKey<Level>, Long2ObjectOpenHashMap<BlockSnapshot>> valuesByLevel) {
    //$$     for (Map.Entry<ResourceKey<Level>, Long2ObjectOpenHashMap<BlockSnapshot>> dimensionEntry : valuesByLevel.entrySet()) {
    //$$         ServerLevel level = server.getLevel(dimensionEntry.getKey());
    //$$         if (level == null) continue;
    //$$         boolean guardEnabled = UndoRestoreTntGuard.enabled();
    //$$         LongOpenHashSet protectedTnt = new LongOpenHashSet();
    //$$         int snapshotTntCount = 0;
    //$$         if (guardEnabled || UndoEventTrace.enabled()) {
    //$$             for (Long2ObjectMap.Entry<BlockSnapshot> snapshot : dimensionEntry.getValue().long2ObjectEntrySet()) {
    //$$                 if (!snapshot.getValue().isTnt()) continue;
    //$$                 snapshotTntCount++;
    //$$                 long key = snapshot.getLongKey();
    //$$                 if (guardEnabled && level.getBlockState(BlockPos.of(key)).is(Blocks.TNT))
    //$$                     protectedTnt.add(key);
    //$$             }
    //$$         }
    //$$         if (UndoEventTrace.enabled()) UndoEventTrace.tntRestore("tnt.restore.guard.state",
    //$$                 "enabled=" + guardEnabled + " restoring=" + UndoManager.isRestoring()
    //$$                         + " dim=" + level.dimension()
    //$$                         + " targetBlocks=" + dimensionEntry.getValue().size()
    //$$                         + " snapshotTnt=" + snapshotTntCount
    //$$                         + " protectedTnt=" + protectedTnt.size());
    //$$         UndoRestoreTntGuard.duringPostProcess(level, protectedTnt, () -> {
    //$$             for (long key : dimensionEntry.getValue().keySet()) {
    //$$                 BlockPos pos = BlockPos.of(key);
    //$$                 if (UndoEventTrace.canRecord()) UndoEventTrace.record("restore.neighbor",
    //$$                         "dim=" + level.dimension() + " pos=" + pos
    //$$                                 + " block=" + level.getBlockState(pos).getBlock());
    //$$                 if (UndoEventTrace.enabled()) {
    //$$                     UndoEventTrace.neighborSource(pos);
    //$$                     try {
    //$$                         level.updateNeighborsAt(pos, level.getBlockState(pos).getBlock());
    //$$                     } finally {
    //$$                         UndoEventTrace.clearNeighborSource();
    //$$                     }
    //$$                 } else {
    //$$                     level.updateNeighborsAt(pos, level.getBlockState(pos).getBlock());
    //$$                 }
    //$$             }
    //$$         });
    //$$     }
    //$$ }
    //$$
    //$$ // Cached totals avoid revisiting all retained NBT during history trimming. | 裁剪历史不再重复遍历保留的 NBT。
    //$$ long estimatedBytes() { return beforeSize.bytes() + afterSize.bytes() + occlusionSize.bytes(); }
    //$$ void clear() {
    //$$     before.clear();
    //$$     tentative.clear();
    //$$     occlusion.clear();
    //$$     after = null;
    //$$     beforeSize.clear();
    //$$     afterSize.clear();
    //$$     occlusionSize.clear();
    //$$ }
    //$$ private static void putSnapshot(Map<ResourceKey<Level>, Long2ObjectOpenHashMap<BlockSnapshot>> valuesByLevel,
    //$$                                 UndoSnapshotSize size, ResourceKey<Level> dimension, long key, BlockSnapshot snapshot) {
    //$$     Long2ObjectOpenHashMap<BlockSnapshot> values = valuesByLevel.get(dimension);
    //$$     if (values == null) {
    //$$         values = new Long2ObjectOpenHashMap<>();
    //$$         valuesByLevel.put(dimension, values);
    //$$         size.addContainer();
    //$$     }
    //$$     BlockSnapshot previous = values.put(key, snapshot);
    //$$     size.replace(previous == null ? null : previous.estimatedBytes(), snapshot.estimatedBytes());
    //$$ }
    //$$ private static void removeSnapshot(Long2ObjectOpenHashMap<BlockSnapshot> values, UndoSnapshotSize size, long key) {
    //$$     BlockSnapshot removed = values.remove(key);
    //$$     if (removed != null) size.replace(removed.estimatedBytes(), null);
    //$$ }
    //$$
    //$$ private void removeTentative(ResourceKey<Level> dimension, long key) {
    //$$     LongOpenHashSet values = tentative.get(dimension);
    //$$     if (values == null) return;
    //$$     values.remove(key);
    //$$     if (values.isEmpty()) tentative.remove(dimension);
    //$$ }
    //$$ private void removeEmptyBeforeDimensions() {
    //$$     before.entrySet().removeIf(entry -> {
    //$$         if (!entry.getValue().isEmpty()) return false;
    //$$         beforeSize.removeContainer();
    //$$         return true;
    //$$     });
    //$$ }
    //$$ private void removeEmptyOcclusionDimensions() {
    //$$     occlusion.entrySet().removeIf(entry -> {
    //$$         if (!entry.getValue().isEmpty()) return false;
    //$$         occlusionSize.removeContainer();
    //$$         return true;
    //$$     });
    //$$ }
    //$$ private void removeEmptyAfterDimensions() {
    //$$     if (after != null) after.entrySet().removeIf(entry -> {
    //$$         if (!entry.getValue().isEmpty()) return false;
    //$$         afterSize.removeContainer();
    //$$         return true;
    //$$     });
    //$$ }
    //#endif
}

