/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026  DDS and contributors
 *
 * Carpet DDS Addition is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Carpet DDS Addition is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Carpet DDS Addition.  If not, see <https://www.gnu.org/licenses/>.
 */

package carpetddsaddition.mixin.integration.carpet;

import carpet.CarpetServer;
import carpet.utils.Messenger;
//#if MC >= 11500
import carpet.utils.Translations;
//#endif
import carpetddsaddition.CarpetDDSAddition;
import carpetddsaddition.platform.carpet.DdsRuleBrowseCompat;
import net.minecraft.commands.CommandSourceStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

//#if MC >= 11901
//$$ import carpet.api.settings.SettingsManager;
//#else
import carpet.settings.SettingsManager;
//#endif
// Keeps the DDS rule browse entry separate from Carpet's own rule registry.
// 保留 DDS 规则入口，同时避免在 Carpet 中重复注册。

@Mixin(SettingsManager.class)
public abstract class SettingsManagerMixin {

    /**
     * Keeps the historical [DDS] browse entry on /carpet without registering
     * CDA rules in Carpet's main manager. The click target remains
     * /carpet list DDS and is forwarded by DdsRuleCommandCompat.
     */
    @Redirect(
            method = "listAllSettings",
            at = @At(
                    value = "INVOKE",
                    //#if MC >= 11901
                    //$$ target = "Lcarpet/api/settings/SettingsManager;getCategories()Ljava/lang/Iterable;",
                    //#else
                    target = "Lcarpet/settings/SettingsManager;getCategories()Ljava/lang/Iterable;",
                    //#endif
                    remap = false
            )
    )
    private Iterable<String> carpetDDSAddition$appendVirtualDdsCategory(SettingsManager manager) {
        Iterable<String> original = manager.getCategories();
        if (manager != CarpetServer.settingsManager) return original;

        List<String> categories = new ArrayList<String>();
        boolean hasDds = false;
        for (String category : original) {
            categories.add(category);
            if ("DDS".equals(category)) hasDds = true;
        }
        if (!hasDds) categories.add("DDS");
        return categories;
    }

    // Reuse Carpet's own translated/sorted rule rows instead of printing a second CDA list.
    // 复用 Carpet 原生规则列表，避免重复标题和英文原始规则名。
    @Inject(method = "getNonDefault", at = @At("RETURN"), cancellable = true, remap = false)
    private void carpetDDSAddition$mergeNonDefault(
            CallbackInfoReturnable<Collection<?>> cir) {
        if ((SettingsManager) (Object) this != CarpetServer.settingsManager) return;
        cir.setReturnValue(DdsRuleBrowseCompat.mergeNonDefault(cir.getReturnValue()));
    }

    @Inject(
            method = "listAllSettings",
            //#if MC < 11901
            slice = @Slice(from = @At(
                    value = "CONSTANT",
                    //#if MC >= 11500
                    args = "stringValue=ui.version",
                    //#else
                    //$$ args = "stringValue= version: ",
                    //#endif
                    ordinal = 0
            )),
            //#endif
            at = @At(
                    value = "INVOKE",
                    //#if MC >= 11901
                    //$$ target = "Lcarpet/api/settings/SettingsManager;getCategories()Ljava/lang/Iterable;"
                    //#elseif MC >= 11600
                    //$$ target = "Lcarpet/settings/SettingsManager;getCategories()Ljava/lang/Iterable;",
                    //$$ ordinal = 0
                    //#else
                    target = "Lnet/minecraft/commands/CommandSourceStack;getPlayerOrException()Lnet/minecraft/server/level/ServerPlayer;",
                    ordinal = 0,
                    remap = true
                    //#endif
            ),
            remap = false
    )
    private void carpetDDSAddition$showVersion(CommandSourceStack source, CallbackInfoReturnable<Integer> cir) {
        if ((SettingsManager) (Object) this != CarpetServer.settingsManager) return;
        Messenger.m(source,
                //#if MC >= 11901
                //$$ "g " + CarpetDDSAddition.MOD_NAME + " " + Translations.tr("carpet.settings.command.version", "version")
                //$$         + ": " + CarpetDDSAddition.getVersion()
                //#elseif MC >= 11500
                "g " + CarpetDDSAddition.MOD_NAME + " " + Translations.tr("ui.version", "version")
                        + ": " + CarpetDDSAddition.getVersion()
                //#else
                //$$ "g " + CarpetDDSAddition.MOD_NAME + " version: " + CarpetDDSAddition.getVersion()
                //#endif
        );
    }
}