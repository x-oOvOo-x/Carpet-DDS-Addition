/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.bettertotemofundying.compat;

import carpet.utils.Messenger;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.level.ServerPlayer;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Resolve translations on the server so unmodified clients receive readable feedback.
 * 在服务端解析语言资源，原版客户端也能直接显示提示。
 */
public final class BetterTotemMessages {
    private static final String PREFIX = "carpetddsaddition.bettertotemofundying.reserve.";
    private static final JsonObject EN = load("en_us");
    private static final JsonObject ZH = load("zh_cn");

    private BetterTotemMessages() {}

    static String warningKey(int remaining) {
        if (remaining == 0) return PREFIX + "empty";
        if (remaining == 1) return PREFIX + "last";
        if (remaining == 2 || remaining == 3) return PREFIX + "low";
        return null;
    }

    public static void warn(ServerPlayer player, int remaining) {
        String key = warningKey(remaining);
        if (key == null) return;
        String language = language(player);
        JsonObject messages = language != null && language.toLowerCase(Locale.ROOT).startsWith("zh") ? ZH : EN;
        String pattern = (messages.has(key) ? messages : EN).get(key).getAsString();
        String message = (remaining == 0 ? "r " : remaining == 1 ? "d " : "y ")
                + String.format(Locale.ROOT, pattern, remaining);
        //#if MC >= 260102
        //$$ player.sendOverlayMessage(Messenger.c(message));
        //#else
        player.displayClientMessage(Messenger.c(message), true);
        //#endif
    }

    private static String language(ServerPlayer player) {
        //#if MC >= 12002
        //$$ return player.clientInformation().language();
        //#elseif MC >= 11500
        return carpet.CarpetSettings.language;
        //#else
        //$$ return "en_us";
        //#endif
    }

    private static JsonObject load(String language) {
        String resource = "assets/carpet-dds-addition/lang/" + language + ".json";
        try (InputStream stream = BetterTotemMessages.class.getClassLoader().getResourceAsStream(resource)) {
            if (stream == null) throw new IllegalStateException("Missing language resource " + resource);
            return new JsonParser().parse(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException failure) {
            throw new IllegalStateException("Failed to load bundled translation " + resource, failure);
        }
    }
}
