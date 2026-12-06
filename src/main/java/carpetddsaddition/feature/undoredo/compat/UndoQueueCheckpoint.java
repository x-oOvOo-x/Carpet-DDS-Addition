/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

//#if MC >= 12109
//$$
//$$ import carpetddsaddition.feature.directblockdrops.DirectDropScheduledTickOwner;
//$$ import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
//$$ import net.minecraft.server.MinecraftServer;
//$$ import net.minecraft.server.level.ServerLevel;
//$$ import net.minecraft.world.level.BlockEventData;
//$$ import net.minecraft.world.ticks.LevelChunkTicks;
//$$ import net.minecraft.world.ticks.LevelTicks;
//$$ import net.minecraft.world.ticks.ScheduledTick;
//$$ import java.util.ArrayList;
//$$ import java.util.Collections;
//$$ import java.util.IdentityHashMap;
//$$ import java.util.List;
//$$ import java.util.Set;
//$$
//$$ /** A command-boundary snapshot of the still-pending native work owned by one record.
//$$  *  单条记录在命令边界处仍待执行的原生任务快照。 */
//$$ public final class UndoQueueCheckpoint {
//$$     private final MinecraftServer server;
//$$     private final long recordId;
//$$     private final List<TickBatch<?>> ticks = new ArrayList<>();
//$$     private final List<EventBatch> events = new ArrayList<>();
//$$     private boolean detached;
//$$     private long estimatedBytes = -1L;
//$$
//$$     private UndoQueueCheckpoint(MinecraftServer server, long recordId) {
//$$         this.server = server;
//$$         this.recordId = recordId;
//$$     }
//$$
//$$     /** Read only: no native queue is changed until detach succeeds.
//$$      *  只读捕获；仅 detach 成功时才移除原生任务。 */
//$$     public static UndoQueueCheckpoint capture(MinecraftServer server, long recordId) {
//$$         if (recordId == 0L) throw new IllegalArgumentException("Missing queue owner");
//$$         requireSafeBoundary(server);
//$$         UndoQueueCheckpoint snapshot = new UndoQueueCheckpoint(server, recordId);
//$$         for (ServerLevel level : server.getAllLevels()) {
//$$             snapshot.captureTicks(level, level.getBlockTicks());
//$$             snapshot.captureTicks(level, level.getFluidTicks());
//$$             List<BlockEventData> owned = new ArrayList<>();
//$$             for (BlockEventData event : eventAccess(level).dds$undoBlockEvents()) {
//$$                 if (ownedBy(event, recordId)) owned.add(event);
//$$             }
//$$             requireUnmixedBlockEvents(owned.size(), eventAccess(level).dds$undoBlockEvents().size());
//$$             // Retain even an empty batch so detach detects newly accepted owned work. | 保留空批次以检测捕获后新增的归属任务。
//$$             snapshot.events.add(new EventBatch(level, List.copyOf(owned)));
//$$         }
//$$         return snapshot;
//$$     }
//$$
//$$     private <T> void captureTicks(ServerLevel level, LevelTicks<T> scheduler) {
//$$         List<TickEntry<T>> owned = new ArrayList<>();
//$$         for (LevelChunkTicks<T> container : tickAccess(scheduler).dds$undoContainers().values()) {
//$$             container.getAll().filter(tick -> ownedBy(tick, recordId)).forEach(tick -> owned.add(
//$$                     new TickEntry<>(tick, UndoQueueTiming.capture(tick.triggerTick(),
//$$                             level.getGameTime(), tick.subTickOrder()))));
//$$         }
//$$         ticks.add(new TickBatch<>(level, scheduler, level.getGameTime(), List.copyOf(owned)));
//$$     }
//$$
//$$     /** Removes accepted native entries and their native dedup keys before restoring the world.
//$$      *  恢复世界前先移除原生任务及其原生去重键。 */
//$$     public void detach(MinecraftServer currentServer) {
//$$         requireServer(currentServer);
//$$         requireSafeBoundary(currentServer);
//$$         if (detached) throw new IllegalStateException("Queue checkpoint is already detached");
//$$         int levelCount = 0;
//$$         for (ServerLevel level : server.getAllLevels()) {
//$$             levelCount++;
//$$             if (events.stream().noneMatch(batch -> batch.level() == level))
//$$                 throw new IllegalStateException("Server dimensions changed after queue capture");
//$$         }
//$$         if (levelCount != events.size()) throw new IllegalStateException("Server dimensions changed after queue capture");
//$$         for (TickBatch<?> batch : ticks) batch.validateCapture(server, recordId);
//$$         for (EventBatch batch : events) batch.validateCapture(server, recordId);
//$$         List<List<BlockEventData>> eventBackups = new ArrayList<>();
//$$         for (EventBatch batch : events)
//$$             eventBackups.add(new ArrayList<>(eventAccess(batch.level()).dds$undoBlockEvents()));
//$$         try {
//$$             for (TickBatch<?> batch : ticks) batch.removeOwned(recordId);
//$$             for (EventBatch batch : events) {
//$$                 UndoBlockEventQueueAccess access = eventAccess(batch.level());
//$$                 access.dds$undoBlockEvents().removeIf(event -> ownedBy(event, recordId));
//$$                 // Native scratch retains references after dispatch; it is cleared at the next HEAD. | 原生临时列表会保留引用，直到下次分发开始。
//$$                 access.dds$undoRescheduledBlockEvents().removeIf(event -> ownedBy(event, recordId));
//$$             }
//$$             detached = true;
//$$         } catch (RuntimeException failure) {
//$$             for (TickBatch<?> batch : ticks) {
//$$                 try { batch.restoreOriginal(); }
//$$                 catch (RuntimeException rollbackFailure) { failure.addSuppressed(rollbackFailure); }
//$$             }
//$$             for (int i = 0; i < events.size(); i++) {
//$$                 try {
//$$                     ObjectLinkedOpenHashSet<BlockEventData> queue = eventAccess(events.get(i).level()).dds$undoBlockEvents();
//$$                     queue.clear();
//$$                     queue.addAll(eventBackups.get(i));
//$$                 } catch (RuntimeException rollbackFailure) { failure.addSuppressed(rollbackFailure); }
//$$             }
//$$             throw failure;
//$$         }
//$$     }
//$$
//$$     /** Must run before any Redo world writes; null means all queue preconditions hold.
//$$      *  必须在重做写入世界前检查；null 表示全部队列前提成立。 */
//$$     public String validateResume(MinecraftServer currentServer) {
//$$         try {
//$$             requireServer(currentServer);
//$$             requireSafeBoundary(currentServer);
//$$             if (!detached) return "Queue checkpoint is not detached";
//$$             for (TickBatch<?> batch : ticks) batch.validateResume(server);
//$$             for (EventBatch batch : events) {
//$$                 requireLevel(server, batch.level());
//$$                 ObjectLinkedOpenHashSet<BlockEventData> pending = eventAccess(batch.level()).dds$undoBlockEvents();
//$$                 for (BlockEventData event : batch.owned()) {
//$$                     if (pending.contains(event))
//$$                         return "A pending block event occupies the checkpoint key";
//$$                 }
//$$                 // No commutativity guarantee exists between independent block-event queues. | 独立方块事件之间无法保证可交换执行。
//$$                 if (!batch.owned().isEmpty() && !pending.isEmpty())
//$$                     return "Other pending block events prevent preserving checkpoint event order";
//$$             }
//$$             return null;
//$$         } catch (RuntimeException failure) {
//$$             return failure.getMessage() == null ? failure.getClass().getSimpleName() : failure.getMessage();
//$$         }
//$$     }
//$$
//$$     /** Reinserts native work with its frozen remaining delay, priority, and original tie-breaker.
//$$      *  按冻结剩余延迟、优先级和原始同刻顺序重新插入原生任务。 */
//$$     public void restore(MinecraftServer currentServer) {
//$$         String reason = validateResume(currentServer);
//$$         if (reason != null) throw new IllegalStateException(reason);
//$$         List<Runnable> rollback = new ArrayList<>();
//$$         try {
//$$             for (TickBatch<?> batch : ticks) batch.restore(recordId, rollback);
//$$             for (EventBatch batch : events) {
//$$                 ObjectLinkedOpenHashSet<BlockEventData> queue = eventAccess(batch.level()).dds$undoBlockEvents();
//$$                 for (BlockEventData event : batch.owned()) {
//$$                     rollback.add(() -> queue.removeIf(candidate -> candidate == event));
//$$                     if (!queue.add(event)) throw new IllegalStateException("Block-event checkpoint key collision");
//$$                 }
//$$             }
//$$             detached = false;
//$$         } catch (RuntimeException failure) {
//$$             for (int i = rollback.size() - 1; i >= 0; i--) {
//$$                 try { rollback.get(i).run(); }
//$$                 catch (RuntimeException rollbackFailure) { failure.addSuppressed(rollbackFailure); }
//$$             }
//$$             throw failure;
//$$         }
//$$     }
//$$
//$$     public boolean isDetached() { return detached; }
//$$
//$$     static void requireUnmixedBlockEvents(int owned, int total) {
//$$         if (owned > 0 && owned != total)
//$$             throw new IllegalStateException("Owned and unrelated block events are interleaved");
//$$     }
//$$
//$$     /** Reject records whose pending ticks lose their runtime owner on unload.
//$$      *  待执行刻随区块卸载而丢失运行时归属时，明确拒绝对应记录。 */
//$$     public static <T> void onContainerRemoved(UndoQueueAccess<T> access, long key) {
//$$         LevelChunkTicks<T> container = access.dds$undoContainers().get(key);
//$$         if (container == null) return;
//$$         container.getAll().forEach(tick -> {
//$$             long owner = ((UndoOriginAccess) (Object) tick).dds$getUndoOriginId();
//$$             if (owner != 0L) UndoAsyncOrigin.invalidate(owner, "pending causal ticks unloaded");
//$$         });
//$$     }
//$$
//$$     public int eventCount() {
//$$         return ticks.stream().mapToInt(batch -> batch.owned.size()).sum()
//$$                 + events.stream().mapToInt(batch -> batch.owned().size()).sum();
//$$     }
//$$
//$$     /** Accounting estimate, including retained native objects and checkpoint entries.
//$$      *  包括保留的原生对象及快照条目的内存记账估算。 */
//$$     public long estimatedBytes() {
//$$         // Captured batches and owned lists never change after capture returns.
//$$         // capture 返回后批次及归属任务列表不再改变；保留原估算公式。
//$$         if (estimatedBytes >= 0L) return estimatedBytes;
//$$         long result = 128L + ticks.size() * 80L + events.size() * 64L;
//$$         for (TickBatch<?> batch : ticks) result += batch.owned.size() * 256L;
//$$         for (EventBatch batch : events) result += batch.owned().size() * 128L;
//$$         estimatedBytes = result;
//$$         return result;
//$$     }
//$$
//$$     private void requireServer(MinecraftServer currentServer) {
//$$         if (server != currentServer) throw new IllegalStateException("Queue checkpoint belongs to another server");
//$$     }
//$$
//$$     private static void requireSafeBoundary(MinecraftServer server) {
//$$         if (!server.isSameThread()) throw new IllegalStateException("Queue checkpoint requires the server thread");
//$$         for (ServerLevel level : server.getAllLevels()) {
//$$             if (!tickAccess(level.getBlockTicks()).dds$undoQueueIdle()
//$$                     || !tickAccess(level.getFluidTicks()).dds$undoQueueIdle()
//$$                     || !eventAccess(level).dds$undoBlockEventsIdle())
//$$                 throw new IllegalStateException("Native tick or block-event dispatch is active");
//$$         }
//$$     }
//$$
//$$     private static void requireLevel(MinecraftServer server, ServerLevel level) {
//$$         if (server.getLevel(level.dimension()) != level)
//$$             throw new IllegalStateException("Queue checkpoint dimension is unavailable");
//$$     }
//$$
//$$     private static boolean ownedBy(Object event, long recordId) {
//$$         return ((UndoOriginAccess) event).dds$getUndoOriginId() == recordId;
//$$     }
//$$
//$$     @SuppressWarnings("unchecked")
//$$     private static <T> UndoQueueAccess<T> tickAccess(LevelTicks<T> ticks) {
//$$         return (UndoQueueAccess<T>) (Object) ticks;
//$$     }
//$$
//$$     private static UndoBlockEventQueueAccess eventAccess(ServerLevel level) {
//$$         return (UndoBlockEventQueueAccess) (Object) level;
//$$     }
//$$
//$$     private static <T> Set<T> identitySet() {
//$$         return Collections.newSetFromMap(new IdentityHashMap<>());
//$$     }
//$$
//$$     private static <T> void refreshHead(UndoQueueAccess<T> access, long pos, LevelChunkTicks<T> container) {
//$$         ScheduledTick<T> head = container.peek();
//$$         if (head == null) access.dds$undoNextTicks().remove(pos);
//$$         else access.dds$undoNextTicks().put(pos, head.triggerTick());
//$$     }
//$$
//$$     private record TickEntry<T>(ScheduledTick<T> original, UndoQueueTiming timing) {}
//$$
//$$     private record TickBatch<T>(ServerLevel level, LevelTicks<T> scheduler, long capturedTime,
//$$                                 List<TickEntry<T>> owned) {
//$$         void validateCapture(MinecraftServer server, long recordId) {
//$$             requireLevel(server, level);
//$$             if (capturedTime != level.getGameTime()) throw new IllegalStateException("Queue capture is no longer current");
//$$             Set<ScheduledTick<T>> expected = identitySet();
//$$             owned.forEach(entry -> expected.add(entry.original()));
//$$             for (LevelChunkTicks<T> container : tickAccess(scheduler).dds$undoContainers().values()) {
//$$                 container.getAll().filter(tick -> ownedBy(tick, recordId)).forEach(tick -> {
//$$                     if (!expected.remove(tick)) throw new IllegalStateException("Owned native queue changed after capture");
//$$                 });
//$$             }
//$$             if (!expected.isEmpty()) throw new IllegalStateException("Captured native ticks are no longer pending");
//$$         }
//$$
//$$         void validateResume(MinecraftServer server) {
//$$             requireLevel(server, level);
//$$             for (TickEntry<T> entry : owned) {
//$$                 ScheduledTick<T> tick = entry.original();
//$$                 if (!tickAccess(scheduler).dds$undoContainers().containsKey(chunkKey(tick)))
//$$                     throw new IllegalStateException("Checkpoint tick chunk is not loaded");
//$$                 if (scheduler.hasScheduledTick(tick.pos(), tick.type()))
//$$                     throw new IllegalStateException("A pending tick occupies the checkpoint position/type key");
//$$                 entry.timing().triggerAt(level.getGameTime());
//$$             }
//$$         }
//$$
//$$         void removeOwned(long recordId) {
//$$             UndoQueueAccess<T> access = tickAccess(scheduler);
//$$             for (var entry : access.dds$undoContainers().long2ObjectEntrySet()) {
//$$                 LevelChunkTicks<T> container = entry.getValue();
//$$                 container.removeIf(tick -> ownedBy(tick, recordId));
//$$                 refreshHead(access, entry.getLongKey(), container);
//$$             }
//$$         }
//$$
//$$         void restoreOriginal() {
//$$             RuntimeException failure = null;
//$$             for (TickEntry<T> entry : owned) {
//$$                 try { scheduler.schedule(entry.original()); }
//$$                 catch (RuntimeException rollbackFailure) {
//$$                     if (failure == null) failure = rollbackFailure;
//$$                     else failure.addSuppressed(rollbackFailure);
//$$                 }
//$$             }
//$$             if (failure != null) throw failure;
//$$         }
//$$
//$$         void restore(long recordId, List<Runnable> rollback) {
//$$             for (TickEntry<T> entry : owned) {
//$$                 ScheduledTick<T> original = entry.original();
//$$                 ScheduledTick<T> restored = new ScheduledTick<>(original.type(), original.pos(),
//$$                         entry.timing().triggerAt(level.getGameTime()), original.priority(), entry.timing().subTickOrder());
//$$                 ((UndoOriginAccess) (Object) restored).dds$setUndoOriginId(recordId);
//$$                 UndoScheduledTickAccess source = (UndoScheduledTickAccess) (Object) original;
//$$                 UndoScheduledTickAccess target = (UndoScheduledTickAccess) (Object) restored;
//$$                 target.dds$setUndoCausalTrace(source.dds$getUndoCausalTrace());
//$$                 target.dds$setUndoPauseBaseline(UndoAsyncFreeze.pauseTicks(recordId));
//$$                 DirectDropScheduledTickOwner.copy(original, restored);
//$$                 UndoQueueAccess<T> access = tickAccess(scheduler);
//$$                 long pos = chunkKey(restored);
//$$                 LevelChunkTicks<T> container = access.dds$undoContainers().get(pos);
//$$                 rollback.add(() -> {
//$$                     container.removeIf(candidate -> candidate == restored);
//$$                     refreshHead(access, pos, container);
//$$                 });
//$$                 scheduler.schedule(restored);
//$$                 if (!container.getAll().anyMatch(candidate -> candidate == restored))
//$$                     throw new IllegalStateException("Native scheduler rejected a checkpoint tick");
//$$             }
//$$         }
//$$
//$$         private long chunkKey(ScheduledTick<T> tick) {
//$$             // ChunkPos packing is x in low bits and z in high bits across every supported target. | 全部支持版本均以 x 为低位、z 为高位。
//$$             return (tick.pos().getX() >> 4 & 0xffffffffL) | ((tick.pos().getZ() >> 4 & 0xffffffffL) << 32);
//$$         }
//$$     }
//$$
//$$     private record EventBatch(ServerLevel level, List<BlockEventData> owned) {
//$$         void validateCapture(MinecraftServer server, long recordId) {
//$$             requireLevel(server, level);
//$$             Set<BlockEventData> expected = identitySet();
//$$             expected.addAll(owned);
//$$             for (BlockEventData event : eventAccess(level).dds$undoBlockEvents()) {
//$$                 if (ownedBy(event, recordId) && !expected.remove(event))
//$$                     throw new IllegalStateException("Owned block-event queue changed after capture");
//$$             }
//$$             if (!expected.isEmpty()) throw new IllegalStateException("Captured block events are no longer pending");
//$$         }
//$$     }
//$$ }
//#else
public final class UndoQueueCheckpoint { private UndoQueueCheckpoint() {} }
//#endif
