/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

//#if MC >= 12109
//$$ import com.mojang.brigadier.CommandDispatcher;
//$$ import net.minecraft.commands.CommandSourceStack;
//$$ import net.minecraft.commands.Commands;
//#if MC >= 260400
//$$ import carpet.helpers.CommandSourceRequirement;
//$$ import net.minecraft.server.level.ServerPlayer;
//#else
//$$ import net.minecraft.server.level.ServerPlayer;
//#endif
//#endif

/**
 * Registers version-compatible undo and redo commands.
 * 注册与 Minecraft 版本兼容的撤销重做命令。
 */
public final class UndoRedoCommandCompat {
    private UndoRedoCommandCompat() {
    }

    //#if MC >= 12109
    //$$ public static void register(
    //$$         CommandDispatcher<CommandSourceStack> dispatcher
    //$$ ) {
    //$$     dispatcher.register(
    //$$             Commands.literal("undo")
    //#if MC >= 260400
    //$$                     .requires(new CommandSourceRequirement<CommandSourceStack>(source -> source.getEntity() instanceof ServerPlayer))
    //#else
    //$$                     .requires(source -> source.getEntity() instanceof ServerPlayer)
    //#endif
    //$$                     .executes(context -> UndoManager.undo(
    //$$                             context.getSource().getPlayerOrException()))
    //$$     );
    //$$
    //$$     dispatcher.register(
    //$$             Commands.literal("redo")
    //#if MC >= 260400
    //$$                     .requires(new CommandSourceRequirement<CommandSourceStack>(source -> source.getEntity() instanceof ServerPlayer))
    //#else
    //$$                     .requires(source -> source.getEntity() instanceof ServerPlayer)
    //#endif
    //$$                     .executes(context -> UndoManager.redo(
    //$$                             context.getSource().getPlayerOrException()))
    //$$     );
    //$$ }
    //#endif
}
