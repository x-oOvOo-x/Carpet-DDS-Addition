/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance.compat;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceCapabilities;
import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceFailSafe;
import carpetddsaddition.generated.DDSRules;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;
//#if MC >= 12111 && MC <= 260401
//$$ import carpet.patches.EntityPlayerMPFake;
//$$ import net.minecraft.network.chat.Component;
//$$ import net.minecraft.network.chat.HoverEvent;
//$$ import net.minecraft.network.chat.ClickEvent;
//$$ import net.minecraft.ChatFormatting;
//$$ import net.minecraft.server.MinecraftServer;
//$$ import java.util.logging.Logger;
//#endif
//#if MC >= 12104
//$$ import carpet.CarpetSettings;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistance;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceProfile;
//$$ import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceResolver;
//#endif
import carpet.utils.Messenger;

/**
 * Server-side translation, independent of installing CDA/DT on the client.
 * Client-side Component.translatable alone would show untranslated keys on
 * vanilla clients, so all messages are resolved using bundled language JSON.
 */
public final class FakePlayerDistanceMessages {
    private static final String PREFIX = "assets/carpet-dds-addition/lang/";
    private static final Map<String, String> EN = load("en_us");
    private static final Map<String, String> ZH = load("zh_cn");

    private FakePlayerDistanceMessages() {}

    public static String format(CommandSourceStack source, String key, Object... args) {
        String lang = locale(source);
        String pattern = ("zh_cn".equals(lang) ? ZH : EN).getOrDefault(
                key, EN.getOrDefault(key, key));
        return String.format(Locale.ROOT, pattern, args);
    }

    private static final String DISTANCE = "carpetddsaddition.fakeplayerdistance.";

    public static void send(CommandSourceStack source, String key, Object... args) {
        String value = format(source, key, args);
        if (key.startsWith(DISTANCE + "changed.")) {
            String hint = key.endsWith(".verified") ? "hint.verified" : "hint.experimental";
            Messenger.m(source, "c [CDA] ", "w " + value,
                    key.endsWith(".verified") ? "l  ✓" : "y  " + format(source, DISTANCE + "label.pending"),
                    "^g " + format(source, DISTANCE + hint));
        } else if (key.startsWith(DISTANCE + "error.")) {
            Messenger.m(source, "r " + value);
        } else {
            Messenger.m(source, "w " + value);
        }
    }

    private static void capability(CommandSourceStack source, String label, boolean supported) {
        capability(source, label, supported ? "l" : "g", supported ? "label.yes" : "label.no");
    }

    private static void capability(CommandSourceStack source, String label, String color, String value) {
        Messenger.m(source, "g " + format(source, DISTANCE + label) + ": ",
                color + " " + format(source, DISTANCE + value));
    }

    /** Keep implemented and verified capabilities distinct. */
    public static void sendCapabilities(CommandSourceStack source) {
        FakePlayerDistanceCapabilities caps = FakePlayerDistanceCompat.capabilities();
        Messenger.m(source, "c " + format(source, DISTANCE + "capabilities.title"));
        capability(source, "capabilities.persistence", caps.persistentProfiles());
        capability(source, "capabilities.tracking", caps.trackingHookAvailable());
        capability(source, "capabilities.loading", caps.nativeRuntimeVerified() ? "l" : "y",
                caps.nativeRuntimeVerified() ? "label.verified" : "label.pending");
        capability(source, "capabilities.simulationSetting", caps.simulationSettingExists());
        capability(source, "capabilities.simulation", !caps.simulationSettingExists() ? "g"
                        : caps.nativeRuntimeVerified() ? "l" : "y",
                !caps.simulationSettingExists() ? "label.no"
                        : caps.nativeRuntimeVerified() ? "label.verified" : "label.pending");
        capability(source, "capabilities.editor", caps.editorAvailable());
        Messenger.m(source, "g " + format(source, DISTANCE + "capabilities.bounds",
                caps.distanceMin(), caps.distanceMax()));
        sendHealth(source);
    }

    public static String yesNo(CommandSourceStack source, boolean value) {
        return format(source, DISTANCE + (value ? "label.yes" : "label.no"));
    }

    private static void sendHealth(CommandSourceStack source) {
        FakePlayerDistanceFailSafe.Status state = FakePlayerDistanceFailSafe.status();
        if (state == FakePlayerDistanceFailSafe.Status.ACTIVE) {
            Messenger.m(source, "g " + format(source, DISTANCE + "health.label") + ": ",
                    "l " + format(source, DISTANCE + "health.normal"));
            return;
        }
        Messenger.m(source, "r " + format(source, DISTANCE + "fallback.status", state.name()),
                "^g " + format(source, DISTANCE + "hint.rollback"));
    }

    /**
     * Display configured/effective server-side state after a fake joins or
     * for an explicit query. MC 1.21.11, 26.1.2, 26.2, 26.3, 26.4 and 26.4.1 have completed native runtime
     * acceptance; other source-ported versions remain experimental.
     * 1.21.11、26.1.2、26.2、26.3、26.4、26.4.1 已通过原生运行验收，其余已移植源码仍按实验版本处理。
     */
    public static void sendStatus(CommandSourceStack source, ServerPlayer player, boolean spawned) {
        //#if MC >= 12104
        //$$ if (!FakePlayerDistanceFailSafe.isFaulted()) {
        //$$     try { FakePlayerDistance.ensureLoaded(source.getServer()); }
        //$$     catch (RuntimeException error) {
        //$$         FakePlayerDistanceFailSafe.onFailure("status-profile-load", error);
        //$$     }
        //$$ }
        //$$ Messenger.m(source, "c " + format(source, DISTANCE + "status.title", player.getName().getString()));
        //$$ int loadingServer = source.getServer().getPlayerList().getViewDistance();
        //$$ int simulationServer = source.getServer().getPlayerList().getSimulationDistance();
        //$$ FakePlayerDistanceResolver.Result result = FakePlayerDistance.resolve(
        //$$         true, player.getUUID(), loadingServer, simulationServer, true);
        //$$ // Vanilla already announces the join; avoid a redundant chat line.
        //$$ String configured = result.loadingConfigured() == FakePlayerDistanceProfile.INHERIT
        //$$         ? format(source, "carpetddsaddition.fakeplayerdistance.label.server")
        //$$         : Integer.toString(result.loadingConfigured());
        //$$ String origin = format(source, "carpetddsaddition.fakeplayerdistance.label."
        //$$         + (result.loadingConfigured() != FakePlayerDistanceProfile.INHERIT ? "saved" : "server"));
        //#if MC >= 12111 && MC <= 260401
        //$$ send(source, "carpetddsaddition.fakeplayerdistance.status.loading.verified",
        //$$         player.getName().getString(), configured, result.loadingEffective(), loadingServer, origin);
        //#elseif MC >= 12105 && MC <= 260401
        //$$ send(source, "carpetddsaddition.fakeplayerdistance.status.loading.experimental",
        //$$         player.getName().getString(), configured, result.loadingEffective(), loadingServer, origin);
        //#elseif MC >= 12104
        //$$ send(source, "carpetddsaddition.fakeplayerdistance.status.loading.legacy",
        //$$         player.getName().getString(), configured, result.loadingEffective(), loadingServer, origin);
        //#else
        //$$ send(source, "carpetddsaddition.fakeplayerdistance.status.loading",
        //$$         player.getName().getString(), configured, result.loadingEffective(), loadingServer, origin);
        //#endif
        //$$ // Native ticket, entity and block-tick acceptance covers the six accepted versions.
        //$$ // 本期六个目标版本均已验证原生票据、实体刻与方块刻。
        //$$ String simulationConfigured = result.simulationConfigured() == FakePlayerDistanceProfile.INHERIT
        //$$         ? format(source, "carpetddsaddition.fakeplayerdistance.label.server")
        //$$         : Integer.toString(result.simulationConfigured());
        //#if MC >= 12111 && MC <= 260401
        //$$ send(source, "carpetddsaddition.fakeplayerdistance.status.simulation.verified",
        //$$         simulationConfigured, result.simulationEffective(), simulationServer);
        //#elseif MC >= 12104
        //$$ send(source, "carpetddsaddition.fakeplayerdistance.status.simulation.experimental",
        //$$         simulationConfigured, result.simulationEffective(), simulationServer);
        //#else
        //$$ send(source, "carpetddsaddition.fakeplayerdistance.status.simulation.pending",
        //$$         simulationConfigured, simulationServer);
        //#endif
        //$$ if (!DDSRules.fakePlayerChunkDistanceControl()) {
        //$$     Messenger.m(source, "g " + format(source, DISTANCE + "status.disabled"));
        //$$ } else if (!FakePlayerDistanceFailSafe.isFaulted() && !FakePlayerDistanceCompat.capabilities().nativeRuntimeVerified()) {
        //$$     Messenger.m(source, "y " + format(source, DISTANCE + "label.experimental"),
        //$$             "^g " + format(source, DISTANCE + "hint.experimental"));
        //$$ }
        //$$ if (FakePlayerDistanceFailSafe.isFaulted()) sendHealth(source);
        //#endif
    }

    //#if MC >= 12111 && MC <= 260401
    //$$ private static final Logger JOIN_LOGGER = Logger.getLogger("CDA/FakePlayerDistance");
    //$$
    //$$ /** Snapshot the configured target before native ticket work settles.
    //$$  * 在原生票据完成更新前仅展示目标配置，不宣称已生效。
    //$$  */
    //$$ public static Component decorateJoin(Component original, ServerPlayer player, MinecraftServer server) {
    //$$     if (!(player instanceof EntityPlayerMPFake fake) || fake.isAShadow
    //$$             || !FakePlayerDistanceFailSafe.controlEnabled()
    //$$             || !FakePlayerDistanceCompat.isOverworldReady(server)) return original;
    //$$     try {
    //$$         FakePlayerDistance.ensureLoaded(server);
    //$$         if (!FakePlayerDistanceFailSafe.controlEnabled()) return original;
    //$$         int loading = server.getPlayerList().getViewDistance();
    //$$         int simulation = server.getPlayerList().getSimulationDistance();
    //$$         FakePlayerDistanceResolver.Result result = FakePlayerDistance.resolve(
    //$$                 true, player.getUUID(), loading, simulation, true);
    //$$         boolean limited = (result.loadingFromSaved() && result.loadingConfigured() > loading)
    //$$                 || (result.simulationFromSaved() && result.simulationConfigured() > simulation);
    //$$         CommandSourceStack source = FakePlayerDistanceSpawnFeedback.sourceForJoin(server, player);
    //$$         String name = player.getName().getString();
    //$$         String origin = format(source, DISTANCE + (result.loadingFromSaved() ? "label.saved" : "label.server"));
    //$$         String acceptance = FakePlayerDistanceCompat.capabilities().nativeRuntimeVerified() ? ".verified" : ".experimental";
    //$$         Component hover = Messenger.c(
    //$$                 "c " + format(source, DISTANCE + "status.title", name),
    //$$                 "w \n" + format(source, DISTANCE + "status.loading" + acceptance, name,
    //$$                         configuredDistance(source, result.loadingConfigured()), result.loadingEffective(), loading, origin),
    //$$                 "w \n" + format(source, DISTANCE + "status.simulation" + acceptance,
    //$$                         configuredDistance(source, result.simulationConfigured()), result.simulationEffective(), simulation),
    //$$                 "g \n" + format(source, DISTANCE + "status.joinHint"));
    //$$         Component icon = Component.literal("[i]").withStyle(style -> style
    //$$                 .withColor(limited ? ChatFormatting.YELLOW : ChatFormatting.GREEN)
    //$$                 .withClickEvent(new ClickEvent.RunCommand("/player " + name + " distance"))
    //$$                 .withHoverEvent(new HoverEvent.ShowText(hover)));
    //$$         return original.copy().append(Component.literal(" ")).append(icon);
    //$$     } catch (RuntimeException error) {
    //$$         JOIN_LOGGER.warning("Unable to decorate fake-player join; keeping original feedback: " + error);
    //$$         return original;
    //$$     }
    //$$ }
    //$$
    //$$ private static String configuredDistance(CommandSourceStack source, int configured) {
    //$$     return configured == FakePlayerDistanceProfile.INHERIT
    //$$             ? format(source, DISTANCE + "label.server") : Integer.toString(configured);
    //$$ }
    //#endif

    private static String locale(CommandSourceStack source) {
        // Prefer the requesting player's language. Automatic restoration and
        // console commands have no player, so use Carpet's configured language.
        // 优先使用发起者语言；自动恢复与控制台命令无玩家时使用 Carpet 语言设置。
        //#if MC >= 12104
        //$$ String language = source != null && source.getPlayer() != null
        //$$         ? source.getPlayer().clientInformation().language()
        //$$         : CarpetSettings.language;
        //$$ return normalizeLocale(language);
        //#else
        return "en_us";
        //#endif
    }

    /** Only the bundled Chinese and English translations are available.
     * 仅提供内置中英文翻译，其他语言回退至英文。
     */
    public static String normalizeLocale(String language) {
        return language != null && language.toLowerCase(Locale.ROOT).startsWith("zh")
                ? "zh_cn" : "en_us";
    }

    private static Map<String, String> load(String language) {
        String resource = PREFIX + language + ".json";
        try (InputStream stream = FakePlayerDistanceMessages.class.getClassLoader().getResourceAsStream(resource)) {
            if (stream == null) throw new IllegalStateException("Missing language resource " + resource);
            JsonObject json = new JsonParser().parse(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            Map<String, String> values = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
                if (entry.getValue().isJsonPrimitive() && entry.getValue().getAsJsonPrimitive().isString())
                    values.put(entry.getKey(), entry.getValue().getAsString());
            }
            return Collections.unmodifiableMap(values);
        } catch (IOException failure) {
            throw new IllegalStateException("Failed to load bundled translation " + resource, failure);
        }
    }
}
