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
//#if MC >= 12104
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
        capability(source, "capabilities.loading", caps.loadingContributionImplemented() ? "l" : "y",
                caps.loadingContributionImplemented() ? "label.verified" : "label.pending");
        capability(source, "capabilities.simulationSetting", caps.simulationSettingExists());
        capability(source, "capabilities.simulation", !caps.simulationSettingExists() ? "g"
                        : caps.simulationContributionImplemented() ? "l" : "y",
                !caps.simulationSettingExists() ? "label.no"
                        : caps.simulationContributionImplemented() ? "label.verified" : "label.pending");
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
     * for an explicit query. MC 1.21.11, 26.1.2, 26.2 and 26.3 have completed native runtime
     * acceptance; other source-ported versions remain experimental.
     * 1.21.11、26.1.2、26.2、26.3 已通过原生运行验收，其余已移植源码仍按实验版本处理。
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
        //#if MC >= 12111 && MC <= 260300
        //$$ send(source, "carpetddsaddition.fakeplayerdistance.status.loading.verified",
        //$$         player.getName().getString(), configured, result.loadingEffective(), loadingServer, origin);
        //#elseif MC >= 12105 && MC <= 260300
        //$$ send(source, "carpetddsaddition.fakeplayerdistance.status.loading.experimental",
        //$$         player.getName().getString(), configured, result.loadingEffective(), loadingServer, origin);
        //#elseif MC >= 12104
        //$$ send(source, "carpetddsaddition.fakeplayerdistance.status.loading.legacy",
        //$$         player.getName().getString(), configured, result.loadingEffective(), loadingServer, origin);
        //#else
        //$$ send(source, "carpetddsaddition.fakeplayerdistance.status.loading",
        //$$         player.getName().getString(), configured, result.loadingEffective(), loadingServer, origin);
        //#endif
        //$$ // Native ticket, entity and block-tick acceptance covers all four scoped versions.
        //$$ // 本期四个目标版本均已验证原生票据、实体刻与方块刻。
        //$$ String simulationConfigured = result.simulationConfigured() == FakePlayerDistanceProfile.INHERIT
        //$$         ? format(source, "carpetddsaddition.fakeplayerdistance.label.server")
        //$$         : Integer.toString(result.simulationConfigured());
        //#if MC >= 12111 && MC <= 260300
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
        //$$ } else if (!FakePlayerDistanceFailSafe.isFaulted() && !FakePlayerDistanceCompat.capabilities().serverControlAvailable()) {
        //$$     Messenger.m(source, "y " + format(source, DISTANCE + "label.experimental"),
        //$$             "^g " + format(source, DISTANCE + "hint.experimental"));
        //$$ }
        //$$ if (FakePlayerDistanceFailSafe.isFaulted()) sendHealth(source);
        //#endif
    }

    private static String locale(CommandSourceStack source) {
        // Older targets do not register this command; the modern client-language
        // accessor is used only on 1.21.5+.
        // 旧版本不注册对应命令，避免调用不存在的客户端语言接口。
        //#if MC >= 12104
        //$$ if (source.getPlayer() != null) {
        //$$     String value = source.getPlayer().clientInformation().language().toLowerCase(Locale.ROOT);
        //$$     if (value.startsWith("zh")) return "zh_cn";
        //$$ }
        //#endif
        return "en_us";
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
