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
import net.minecraft.server.level.ServerPlayer;

/**
 * Registers the player-only /hat command without client dependencies.
 * 注册只允许玩家执行的服务端帽子命令。
 */
public final class HatCommandCompat {
    private HatCommandCompat() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("hat")
                .requires(source -> source.getEntity() instanceof ServerPlayer)
                .executes(context -> Hat.equipOne(context.getSource().getPlayerOrException())));
    }
}

