/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.BlockEventData;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.LevelTicks;
import net.minecraft.world.ticks.SavedTick;
import net.minecraft.world.ticks.ScheduledTick;
import net.minecraft.world.ticks.TickPriority;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Native MC >= 12109 contracts; Gradle runs these only on the canonical 1.21.11 test target.
 *  MC >= 12109 的原生队列契约；Gradle 仅在规范 1.21.11 测试目标中运行。 */
final class UndoNativeQueueContractTest {
    private static final BlockPos POSITION = new BlockPos(-17, 64, 31);

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void nativeTickDedupUsesPositionAndTypeRatherThanTimePriorityOrOrder() {
        Object type = new Object(), otherType = new Object();
        LevelChunkTicks<Object> container = new LevelChunkTicks<>();
        ScheduledTick<Object> first = new ScheduledTick<>(type, POSITION, 125L, TickPriority.HIGH, 19L);
        container.schedule(first);
        container.schedule(new ScheduledTick<>(type, POSITION, 1L, TickPriority.EXTREMELY_HIGH, 0L));
        container.schedule(new ScheduledTick<>(otherType, POSITION, 130L, TickPriority.NORMAL, 20L));

        assertEquals(2, container.count());
        assertSame(first, container.peek());
        assertTrue(container.hasScheduledTick(POSITION, type));
        assertTrue(container.hasScheduledTick(POSITION, otherType));
    }

    @Test
    void removalFreesNativeKeyAndAllowsExactFrozenTimingAndOrderToResume() {
        Object type = new Object(), otherType = new Object();
        LevelChunkTicks<Object> container = new LevelChunkTicks<>();
        ScheduledTick<Object> owned = new ScheduledTick<>(type, POSITION, 125L, TickPriority.HIGH, 19L);
        ScheduledTick<Object> unrelated = new ScheduledTick<>(otherType, POSITION, 130L, TickPriority.NORMAL, 20L);
        container.schedule(owned);
        container.schedule(unrelated);
        container.removeIf(tick -> tick == owned);

        assertFalse(container.hasScheduledTick(POSITION, type));
        assertTrue(container.hasScheduledTick(POSITION, otherType));
        UndoQueueTiming timing = UndoQueueTiming.capture(owned.triggerTick(), 100L, owned.subTickOrder());
        ScheduledTick<Object> restored = new ScheduledTick<>(type, POSITION, timing.triggerAt(7298L),
                owned.priority(), timing.subTickOrder());
        container.schedule(restored);

        assertEquals(2, container.count());
        assertSame(unrelated, container.poll());
        assertSame(restored, container.peek());
        assertEquals(7323L, restored.triggerTick());
        assertEquals(TickPriority.HIGH, restored.priority());
        assertEquals(19L, restored.subTickOrder());
    }

    @Test
    void chunkRemovalRequiresRefreshingOrRemovingTheLevelHeadIndex() throws ReflectiveOperationException {
        Object type = new Object();
        int chunkX = POSITION.getX() >> 4, chunkZ = POSITION.getZ() >> 4;
        long chunkKey = (chunkX & 0xffffffffL) | ((chunkZ & 0xffffffffL) << 32);
        LevelChunkTicks<Object> container = new LevelChunkTicks<>();
        LevelTicks<Object> scheduler = new LevelTicks<>(key -> true);
        scheduler.addContainer(new ChunkPos(chunkX, chunkZ), container);
        ScheduledTick<Object> first = new ScheduledTick<>(type, POSITION, 125L, TickPriority.HIGH, 19L);
        ScheduledTick<Object> survivor = new ScheduledTick<>(type, POSITION.offset(0, 1, 0), 130L, TickPriority.NORMAL, 20L);
        scheduler.schedule(first);
        scheduler.schedule(survivor);

        var field = LevelTicks.class.getDeclaredField("nextTickForContainer");
        field.setAccessible(true);
        Long2LongMap heads = (Long2LongMap) field.get(scheduler);
        assertEquals(125L, heads.get(chunkKey));
        container.removeIf(tick -> tick == first);
        // Public chunk removal frees its dedup key but does not notify the level index.
        // 公共区块删除 API 会清理去重键，但不会通知世界调度索引。
        assertFalse(scheduler.hasScheduledTick(POSITION, type));
        assertEquals(125L, heads.get(chunkKey));
        assertSame(survivor, container.peek());
        heads.put(chunkKey, container.peek().triggerTick());
        assertEquals(130L, heads.get(chunkKey));

        container.removeIf(tick -> true);
        heads.remove(chunkKey);
        assertFalse(heads.containsKey(chunkKey));
        assertFalse(container.hasScheduledTick(survivor.pos(), type));
    }

    @Test
    void savedPendingTicksStillOccupyNativeDedupKeys() {
        Object type = new Object();
        LevelChunkTicks<Object> container = new LevelChunkTicks<>(
                List.of(new SavedTick<>(type, POSITION, 25, TickPriority.HIGH)));

        assertEquals(0L, container.getAll().count());
        assertTrue(container.hasScheduledTick(POSITION, type));
        container.removeIf(tick -> true);
        assertTrue(container.hasScheduledTick(POSITION, type));
        container.schedule(new ScheduledTick<>(type, POSITION, 125L, TickPriority.NORMAL, 19L));
        assertEquals(1, container.count());
        assertEquals(0L, container.getAll().count());
    }

    @Test
    void blockEventsUsePayloadDedupAndAppendingBehindOtherEventsChangesOrder() {
        BlockEventData owned = new BlockEventData(POSITION, Blocks.PISTON, 1, 2);
        BlockEventData unrelated = new BlockEventData(POSITION.offset(1, 0, 0), Blocks.PISTON, 1, 2);
        ObjectLinkedOpenHashSet<BlockEventData> queue = new ObjectLinkedOpenHashSet<>();
        assertTrue(queue.add(owned));
        assertFalse(queue.add(new BlockEventData(POSITION, Blocks.PISTON, 1, 2)));
        assertTrue(queue.add(unrelated));
        assertEquals(List.of(owned, unrelated), new ArrayList<>(queue));

        queue.removeIf(event -> event == owned);
        assertTrue(queue.add(owned));
        // This changed order is why resume refuses a nonempty unrelated event queue.
        // 重做会因此拒绝非空的无关事件队列，避免改变原有事件顺序。
        assertEquals(List.of(unrelated, owned), new ArrayList<>(queue));
        queue.clear();
        queue.add(owned);
        assertSame(owned, queue.removeFirst());
    }
}
