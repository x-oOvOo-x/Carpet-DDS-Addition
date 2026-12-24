/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.bettertotemofundying;

import carpet.patches.EntityPlayerMPFake;
import carpetddsaddition.feature.bettertotemofundying.compat.BetterTotemCompat;
import carpetddsaddition.feature.bettertotemofundying.compat.BetterTotemMessages;
import carpetddsaddition.generated.DDSRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Adds server-side totem sources without modifying the player's real hands. */
public final class BetterTotemOfUndying {
    private BetterTotemOfUndying() {}

    public static boolean enabled() { return DDSRules.betterTotemOfUndying(); }

    public static PendingUse prepare(ServerPlayer player) {
        return enabled() && !BetterTotemCompat.hasHandProtection(player)
                ? BetterTotemCompat.find(player) : null;
    }

    public static ItemStack handTotemBeforeUse(ServerPlayer player) {
        return enabled() && !(player instanceof EntityPlayerMPFake)
                ? BetterTotemCompat.handTotem(player) : ItemStack.EMPTY;
    }

    /** Commit the stored source before warning; vanilla has already consumed its hand source.
     * 扩展来源先提交真实消耗，原版手持来源此时已完成消耗。
     */
    public static void finish(ServerPlayer player, PendingUse pending, ItemStack handTotem, int before) {
        if (pending != null) {
            if (!pending.consume()) {
                org.apache.logging.log4j.LogManager.getLogger("carpet-dds-addition")
                        .error("Stored totem source was invalidated after vanilla protection succeeded");
                return;
            }
        } else if (before <= 0 || handTotem == null || handTotem.getCount() >= before) {
            return;
        }
        if (!enabled() || player instanceof EntityPlayerMPFake) return;
        // Feedback must not interrupt a completed death-protection operation.
        // 预警异常不得影响已经完成的死亡保护。
        try {
            BetterTotemMessages.warn(player, BetterTotemCompat.remaining(player, 4));
        } catch (RuntimeException error) {
            org.apache.logging.log4j.LogManager.getLogger("carpet-dds-addition")
                    .warn("Unable to send totem reserve warning", error);
        }
    }

    public interface PendingUse {
        /** Detached one-count stack offered only inside vanilla's protection check. */
        ItemStack preview();
        /** Consume exactly one totem from the selected authoritative source. */
        boolean consume();
    }
}
