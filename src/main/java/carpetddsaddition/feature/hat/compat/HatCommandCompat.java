/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.hat.compat;

import carpetddsaddition.feature.hat.Hat;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
//#if MC >= 260400
//$$ import carpet.helpers.CommandSourceRequirement;
//$$ import net.minecraft.server.level.ServerPlayer;
//#else
import net.minecraft.server.level.ServerPlayer;
//#endif

/**
 * Registers the player-only /hat command without client dependencies.
 * 注册只允许玩家执行的服务端帽子命令。
 */
public final class HatCommandCompat {
    private HatCommandCompat() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("hat")
                //#if MC >= 260400
                //$$ // Preserve the player-only requirement using Carpet's explicit source adapter.
                //$$ // 使用 Carpet 的命令来源适配器保留仅玩家可执行的限制。
                //$$ .requires(new CommandSourceRequirement<CommandSourceStack>(source -> source.getEntity() instanceof ServerPlayer))
                //#else
                .requires(source -> source.getEntity() instanceof ServerPlayer)
                //#endif
                .executes(context -> Hat.equipOne(context.getSource().getPlayerOrException())));
    }
}

