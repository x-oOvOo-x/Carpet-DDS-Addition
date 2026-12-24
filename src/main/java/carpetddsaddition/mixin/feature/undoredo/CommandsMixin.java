/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.undoredo;

//#if MC >= 12109
//$$ import com.mojang.brigadier.CommandDispatcher;
//$$ import carpetddsaddition.feature.undoredo.compat.UndoRedoCommandCompat;
//$$ import net.minecraft.commands.CommandBuildContext;
//$$ import net.minecraft.commands.CommandSourceStack;
//$$ import net.minecraft.commands.Commands;
//#if MC < 260400
//$$ import org.spongepowered.asm.mixin.Final;
//#endif
//$$ import org.spongepowered.asm.mixin.Mixin;
//#if MC < 260400
//$$ import org.spongepowered.asm.mixin.Shadow;
//#endif
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#endif

//#if MC >= 12109
//$$ // Registers undo and redo command entries in the server dispatcher.
//$$ // 在服务端命令树注册撤销与重做指令。
//$$ @Mixin(Commands.class)
//$$ public abstract class CommandsMixin {
//#if MC >= 260400
//$$     @Inject(method = "registerVanillaCommands", at = @At("RETURN"))
//$$     private static void dds$registerUndoRedo(CommandDispatcher<CommandSourceStack> dispatcher,
//$$                                             Commands.CommandSelection environment, CommandBuildContext context, CallbackInfo ci) {
//$$         UndoRedoCommandCompat.register(dispatcher);
//$$     }
//#else
//$$     @Shadow @Final private CommandDispatcher<CommandSourceStack> dispatcher;
//$$     @Inject(method = "<init>", at = @At("RETURN"))
//$$     private void dds$registerUndoRedo(Commands.CommandSelection environment,
//$$                                       CommandBuildContext commandBuildContext, CallbackInfo ci) {
//$$         UndoRedoCommandCompat.register(dispatcher);
//$$     }
//#endif
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.UndoRedoCommandsTarget")
public abstract class CommandsMixin {}
//#endif
