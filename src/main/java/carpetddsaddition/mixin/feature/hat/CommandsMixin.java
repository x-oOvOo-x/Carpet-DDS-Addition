/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.hat;

import carpetddsaddition.feature.hat.compat.HatCommandCompat;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
//#if MC >= 11902
//$$ import net.minecraft.commands.CommandBuildContext;
//#endif
//#if MC < 260400
import org.spongepowered.asm.mixin.Final;
//#endif
import org.spongepowered.asm.mixin.Mixin;
//#if MC < 260400
import org.spongepowered.asm.mixin.Shadow;
//#endif
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hooks the server dispatcher after vanilla command registration.
 * 原版命令注册完成后追加 /hat，兼容各版本构造函数。
 */
@Mixin(Commands.class)
public abstract class CommandsMixin {
    //#if MC >= 260400
    //$$ @Inject(method = "registerVanillaCommands", at = @At("RETURN"))
    //$$ private static void dds$registerHat(CommandDispatcher<CommandSourceStack> dispatcher,
    //$$                                    Commands.CommandSelection environment, CommandBuildContext context, CallbackInfo ci) {
    //$$     HatCommandCompat.register(dispatcher);
    //$$ }
    //#else
    @Shadow @Final private CommandDispatcher<CommandSourceStack> dispatcher;

    //#if MC <= 11502
    @Inject(method = "<init>", at = @At("RETURN"))
    private void dds$registerHat(boolean dedicatedServer, CallbackInfo ci) {
        HatCommandCompat.register(dispatcher);
    }
    //#elseif MC <= 11802
    //$$ @Inject(method = "<init>", at = @At("RETURN"))
    //$$ private void dds$registerHat(Commands.CommandSelection environment, CallbackInfo ci) {
    //$$     HatCommandCompat.register(dispatcher);
    //$$ }
    //#else
    //$$ @Inject(method = "<init>", at = @At("RETURN"))
    //$$ private void dds$registerHat(Commands.CommandSelection environment,
    //$$                              CommandBuildContext commandBuildContext, CallbackInfo ci) {
    //$$     HatCommandCompat.register(dispatcher);
    //$$ }
    //#endif
    //#endif
}

