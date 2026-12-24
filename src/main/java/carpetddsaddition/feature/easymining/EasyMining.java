/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.easymining;

import carpetddsaddition.feature.easymining.compat.EasyMiningCompat;
import carpetddsaddition.generated.DDSRules;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Objects;

/**
 * Selects the effective hardness used only in the vanilla mining calculation.
 * 仅为原版挖掘计算选择等效硬度。
 */
public final class EasyMining {
    private static final float OBSIDIAN_HARDNESS = 3.0F;
    private static final float STONE_HARDNESS = 1.5F;
    private static final float NETHERRACK_HARDNESS = 0.4F;
    private static final int OBSIDIAN = 1, CRYING_OBSIDIAN = 2, DEEPSLATE = 4, ORES = 8;
    private static final int ALL = OBSIDIAN | CRYING_OBSIDIAN | DEEPSLATE | ORES;
    private static volatile Selection cached = new Selection("false", 0);

    private EasyMining() {}

    public static float adjustHardness(BlockState state, ItemStack tool, float hardness) {
        return adjustHardness(flags(DDSRules.easyMining()), state, tool, hardness);
    }

    static float adjustHardness(int flags, BlockState state, ItemStack tool, float hardness) {
        if (flags == 0 || !(hardness > 0.0F) || !Float.isFinite(hardness)) return hardness;
        float target = targetHardness(flags, state);
        if (!(hardness > target) || !EasyMiningCompat.isCorrectTool(tool, state)) return hardness;
        // Honor a lower effective hardness supplied by other mods; never compound the acceleration.
        // 保留其他模组提供的更低有效硬度，不叠加加速。
        return target;
    }

    private static float targetHardness(int flags, BlockState state) {
        if ((flags & OBSIDIAN) != 0 && EasyMiningCompat.isObsidian(state)
                || (flags & CRYING_OBSIDIAN) != 0 && EasyMiningCompat.isCryingObsidian(state)) {
            return OBSIDIAN_HARDNESS;
        }
        if ((flags & DEEPSLATE) != 0 && EasyMiningCompat.isDeepslate(state)) {
            return STONE_HARDNESS;
        }
        if ((flags & ORES) != 0 && EasyMiningCompat.isOre(state)) {
            return EasyMiningCompat.isNetherOre(state) ? NETHERRACK_HARDNESS : STONE_HARDNESS;
        }
        return Float.POSITIVE_INFINITY;
    }

    // Publish the source and parsed flags together: client/server may read concurrently.
    // 同时发布原值和解析结果，避免客户端与服务端并发读取时不一致。
    static int flags(String value) {
        Selection current = cached;
        if (!Objects.equals(current.source, value)) {
            current = new Selection(value, parse(value));
            cached = current;
        }
        return current.flags;
    }

    static int parse(String value) {
        if (value == null || "false".equals(value.trim())) return 0;
        int flags = 0;
        for (String option : value.split(",", -1)) {
            switch (option.trim()) {
                case "obsidian": flags |= OBSIDIAN; break;
                case "crying_obsidian": flags |= CRYING_OBSIDIAN; break;
                case "deepslate": flags |= DEEPSLATE; break;
                case "ores": flags |= ORES; break;
                case "all": flags |= ALL; break;
                default: return 0;
            }
        }
        return flags;
    }

    private static final class Selection {
        final String source;
        final int flags;

        Selection(String source, int flags) {
            this.source = source;
            this.flags = flags;
        }
    }
}
