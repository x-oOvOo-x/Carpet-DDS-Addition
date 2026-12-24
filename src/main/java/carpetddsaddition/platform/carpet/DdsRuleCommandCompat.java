/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 */
package carpetddsaddition.platform.carpet;

import carpetddsaddition.core.rules.DdsRule;
import carpetddsaddition.generated.DDSRules;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;
//#if MC >= 260400
//$$ import carpet.fakes.CommandsInterface;
//$$ import net.minecraft.server.level.ServerPlayer;
//$$ import net.minecraft.commands.arguments.StringArgument;
//$$ import net.minecraft.commands.suggestions.SuggestionProviders;
//#else
import com.mojang.brigadier.arguments.StringArgumentType;
//#endif
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.CompletableFuture;

/**
 * Adds /cda and literal-only legacy /carpet entry points without registering a second rule.
 * 提供 /cda 和旧版 /carpet 兼容入口，不重复注册规则。
 */
final class DdsRuleCommandCompat {
    private static final Set<Object> REGISTERED =
            Collections.newSetFromMap(new WeakHashMap<Object, Boolean>());

    private DdsRuleCommandCompat() {}

    static void register(MinecraftServer server) {
        //#if MC >= 260400
        //$$ CommandsInterface commands = (CommandsInterface) server.getCommands();
        //$$ CommandDispatcher<CommandSourceStack> dispatcher = commands.carpet$getDispatcher();
        //$$ synchronized (DdsRuleCommandCompat.class) {
        //$$     if (REGISTERED.contains(dispatcher)) return;
        //$$     register(dispatcher);
        //$$ }
        //$$ commands.carpet$refreshCommandTrees();
        //$$ for (ServerPlayer player : server.getPlayerList().getPlayers()) server.getCommands().sendCommands(player);
        //#else
        register(server.getCommands().getDispatcher());
        //#endif
    }

    static synchronized void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        if (!REGISTERED.add(dispatcher)) return;

        registerCdaAlias(dispatcher);
        registerCarpetCompatibility(dispatcher);
    }

    private static void registerCdaAlias(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> cda =
                LiteralArgumentBuilder.<CommandSourceStack>literal("cda")
                        .executes(c -> forward(dispatcher, c.getSource(), ""));

        LiteralArgumentBuilder<CommandSourceStack> list =
                LiteralArgumentBuilder.<CommandSourceStack>literal("list")
                        .executes(c -> forward(dispatcher, c.getSource(), "list"));
        list.then(LiteralArgumentBuilder.<CommandSourceStack>literal("defaults")
                .executes(c -> forward(dispatcher, c.getSource(), "list defaults")));
        list.then(RequiredArgumentBuilder
                //#if MC >= 260400
                //$$ .<CommandSourceStack, String>argument("tag", StringArgument.word())
                //#else
                .<CommandSourceStack, String>argument("tag", StringArgumentType.word())
                //#endif
                //#if MC >= 260400
                //$$ .suggests(SuggestionProviders.serverOnly((server, c, b) -> suggestCategories(b)))
                //#else
                .suggests((c, b) -> suggestCategories(b))
                //#endif
                .executes(c -> forward(dispatcher, c.getSource(),
                        //#if MC >= 260400
                        //$$ "list " + StringArgument.getString(c, "tag"))));
                        //#else
                        "list " + StringArgumentType.getString(c, "tag"))));
                        //#endif
        cda.then(list);

        LiteralArgumentBuilder<CommandSourceStack> setDefault =
                LiteralArgumentBuilder.literal("setDefault");
        LiteralArgumentBuilder<CommandSourceStack> removeDefault =
                LiteralArgumentBuilder.literal("removeDefault");

        for (DdsRule<?> rule : DDSRules.registry().available()) {
            cda.then(ruleCommand(dispatcher, rule));
            setDefault.then(defaultCommand(dispatcher, rule));
            removeDefault.then(removeDefaultCommand(dispatcher, rule));
        }

        cda.then(setDefault);
        cda.then(removeDefault);

        // Preserve forward compatibility with manager commands that are not mirrored above.
        cda.then(RequiredArgumentBuilder
                //#if MC >= 260400
                //$$ .<CommandSourceStack, String>argument("arguments", StringArgument.greedyString())
                //#else
                .<CommandSourceStack, String>argument("arguments", StringArgumentType.greedyString())
                //#endif
                .executes(c -> forward(dispatcher, c.getSource(),
                        //#if MC >= 260400
                        //$$ StringArgument.getString(c, "arguments"))));
                        //#else
                        StringArgumentType.getString(c, "arguments"))));
                        //#endif
        dispatcher.register(cda);
    }

    private static void registerCarpetCompatibility(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> carpet =
                LiteralArgumentBuilder.literal("carpet");

        // Keep Carpet's existing /carpet list executor; only append the CDA-owned view.
        // 保留 Carpet 原有列表执行逻辑，仅追加 CDA 独立规则的展示。
        CommandNode<CommandSourceStack> carpetNode = dispatcher.getRoot().getChild("carpet");
        CommandNode<CommandSourceStack> listNode = carpetNode == null ? null : carpetNode.getChild("list");
        Command<CommandSourceStack> originalList = listNode == null ? null : listNode.getCommand();

        LiteralArgumentBuilder<CommandSourceStack> list =
                LiteralArgumentBuilder.literal("list");
        if (originalList != null) {
            list.executes(c -> originalList.run(c) + DdsRuleBrowseCompat.showAll(c.getSource()));
        }
        list.then(LiteralArgumentBuilder.<CommandSourceStack>literal("DDS")
                .executes(c -> forward(dispatcher, c.getSource(), "list")));
        list.then(LiteralArgumentBuilder.<CommandSourceStack>literal("dds")
                .executes(c -> forward(dispatcher, c.getSource(), "list")));

        LiteralArgumentBuilder<CommandSourceStack> setDefault =
                LiteralArgumentBuilder.literal("setDefault");
        LiteralArgumentBuilder<CommandSourceStack> removeDefault =
                LiteralArgumentBuilder.literal("removeDefault");

        for (DdsRule<?> rule : DDSRules.registry().available()) {
            carpet.then(ruleCommand(dispatcher, rule));
            setDefault.then(defaultCommand(dispatcher, rule));
            removeDefault.then(removeDefaultCommand(dispatcher, rule));
        }

        carpet.then(list);
        carpet.then(setDefault);
        carpet.then(removeDefault);
        dispatcher.register(carpet);
    }

    private static LiteralArgumentBuilder<CommandSourceStack> ruleCommand(
            CommandDispatcher<CommandSourceStack> dispatcher, DdsRule<?> rule) {
        String name = rule.name();
        return LiteralArgumentBuilder.<CommandSourceStack>literal(name)
                .executes(c -> forward(dispatcher, c.getSource(), name))
                .then(RequiredArgumentBuilder
                        //#if MC >= 260400
                        //$$ .<CommandSourceStack, String>argument("value_" + name, StringArgument.greedyString())
                        //#else
                        .<CommandSourceStack, String>argument("value_" + name, StringArgumentType.greedyString())
                        //#endif
                        //#if MC >= 260400
                        //$$ .suggests(SuggestionProviders.serverOnly((server, c, b) -> suggest(rule, b)))
                        //#else
                        .suggests((c, b) -> suggest(rule, b))
                        //#endif
                        .executes(c -> forward(dispatcher, c.getSource(),
                                //#if MC >= 260400
                                //$$ name + " " + StringArgument.getString(c, "value_" + name))));
                                //#else
                                name + " " + StringArgumentType.getString(c, "value_" + name))));
                                //#endif
    }

    private static LiteralArgumentBuilder<CommandSourceStack> defaultCommand(
            CommandDispatcher<CommandSourceStack> dispatcher, DdsRule<?> rule) {
        String name = rule.name();
        return LiteralArgumentBuilder.<CommandSourceStack>literal(name)
                .then(RequiredArgumentBuilder
                        //#if MC >= 260400
                        //$$ .<CommandSourceStack, String>argument("default_" + name, StringArgument.greedyString())
                        //#else
                        .<CommandSourceStack, String>argument("default_" + name, StringArgumentType.greedyString())
                        //#endif
                        //#if MC >= 260400
                        //$$ .suggests(SuggestionProviders.serverOnly((server, c, b) -> suggest(rule, b)))
                        //#else
                        .suggests((c, b) -> suggest(rule, b))
                        //#endif
                        .executes(c -> forward(dispatcher, c.getSource(),
                                "setDefault " + name + " "
                                        //#if MC >= 260400
                                        //$$ + StringArgument.getString(c, "default_" + name))));
                                        //#else
                                        + StringArgumentType.getString(c, "default_" + name))));
                                        //#endif
    }

    private static LiteralArgumentBuilder<CommandSourceStack> removeDefaultCommand(
            CommandDispatcher<CommandSourceStack> dispatcher, DdsRule<?> rule) {
        String name = rule.name();
        return LiteralArgumentBuilder.<CommandSourceStack>literal(name)
                .executes(c -> forward(dispatcher, c.getSource(), "removeDefault " + name));
    }

    private static CompletableFuture<Suggestions> suggest(DdsRule<?> rule, SuggestionsBuilder builder) {
        String remaining = builder.getRemaining().toLowerCase();
        for (String value : rule.suggestions())
            if (remaining.isEmpty() || value.toLowerCase().startsWith(remaining))
                builder.suggest(value);
        return builder.buildFuture();
    }

    private static CompletableFuture<Suggestions> suggestCategories(SuggestionsBuilder builder) {
        Set<String> categories = new LinkedHashSet<String>();
        for (DdsRule<?> rule : DDSRules.registry().available())
            categories.addAll(rule.categories());

        String remaining = builder.getRemaining().toLowerCase();
        for (String category : categories)
            if (remaining.isEmpty() || category.toLowerCase().startsWith(remaining))
                builder.suggest(category);
        return builder.buildFuture();
    }

    private static int forward(CommandDispatcher<CommandSourceStack> dispatcher,
                               CommandSourceStack source, String arguments) throws CommandSyntaxException {
        String command = DdsSettingsManager.IDENTIFIER + (arguments.isEmpty() ? "" : " " + arguments);
        return dispatcher.execute(command, source);
    }
}
