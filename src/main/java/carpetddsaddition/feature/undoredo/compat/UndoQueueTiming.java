/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

//#if MC >= 12109
//$$ /** Relative game time and the original native tie-breaker of a detached tick.
//$$  *  已移除任务的相对游戏时间及原生同刻排序值。 */
//$$ public record UndoQueueTiming(long remainingDelay, long subTickOrder) {
//$$     public static UndoQueueTiming capture(long triggerTick, long gameTime, long subTickOrder) {
//$$         return new UndoQueueTiming(Math.subtractExact(triggerTick, gameTime), subTickOrder);
//$$     }
//$$
//$$     public long triggerAt(long gameTime) {
//$$         return Math.addExact(gameTime, remainingDelay);
//$$     }
//$$ }
//#else
public final class UndoQueueTiming { private UndoQueueTiming() {} }
//#endif
