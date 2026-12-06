/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance.compat;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.commands.CommandSourceStack;

//#if MC >= 12104
//$$ import carpet.patches.EntityPlayerMPFake;
//$$ import carpetddsaddition.generated.DDSRules;
//$$ import java.util.Iterator;
//$$ import java.util.LinkedHashMap;
//$$ import java.util.Locale;
//$$ import java.util.Map;
//$$ import java.util.concurrent.TimeUnit;
//#endif

/**
 * Carpet resolves player profiles asynchronously. A completed future can
 * also run the join callback before spawn() returns, so registration occurs
 * at method entry and unsuccessful command returns cancel their request.
 * Feedback is sent only when a matching non-shadow fake actually joins.
 */
public final class FakePlayerDistanceSpawnFeedback {
    private FakePlayerDistanceSpawnFeedback() {}

    //#if MC >= 12104
    //$$ private static final long EXPIRY_NANOS = TimeUnit.MINUTES.toNanos(2);
    //$$ private static final int MAX_PENDING = 128;
    //$$ private static MinecraftServer boundServer;
    //$$ private static final Map<String, Pending> PENDING = new LinkedHashMap<>();
    //$$ private static final class Pending {
    //$$     final CommandSourceStack source;
    //$$     final long created;
    //$$     Pending(CommandSourceStack source, long created) {
    //$$         this.source = source;
    //$$         this.created = created;
    //$$     }
    //$$ }
    //#endif

    public static void begin(CommandSourceStack source, String name) {
        //#if MC >= 12104
        //$$ if (!DDSRules.fakePlayerChunkDistanceControl()) return;
        //$$ MinecraftServer server = source.getServer();
        //$$ if (boundServer != server) {
        //$$     PENDING.clear();
        //$$     boundServer = server;
        //$$ }
        //$$ long now = System.nanoTime();
        //$$ prune(now);
        //$$ if (PENDING.size() >= MAX_PENDING) PENDING.remove(PENDING.keySet().iterator().next());
        //$$ PENDING.put(name.toLowerCase(Locale.ROOT), new Pending(source, now));
        //#endif
    }

    public static void cancel(CommandSourceStack source, String name) {
        //#if MC >= 12104
        //$$ if (source.getServer() != boundServer) return;
        //$$ String key = name.toLowerCase(Locale.ROOT);
        //$$ Pending request = PENDING.get(key);
        //$$ if (request != null && request.source == source) PENDING.remove(key);
        //#endif
    }

    public static void onPlayerJoined(ServerPlayer player) {
        //#if MC >= 12104
        //$$ if (!(player instanceof EntityPlayerMPFake) || ((EntityPlayerMPFake) player).isAShadow) return;
        //$$ MinecraftServer server = FakePlayerDistanceCompat.serverOf(player);
        //$$ if (server != boundServer) return;
        //$$ long now = System.nanoTime();
        //$$ prune(now);
        //$$ Pending request = PENDING.remove(player.getName().getString().toLowerCase(Locale.ROOT));
        //$$ if (request == null) return;
        //$$ if (!DDSRules.fakePlayerChunkDistanceControl()) return;
        //$$ ServerPlayer sender = request.source.getPlayer();
        //$$ if (sender != null && server.getPlayerList().getPlayer(sender.getUUID()) != sender) return;
        //$$ FakePlayerDistanceMessages.sendStatus(request.source, player, true);
        //#endif
    }

    public static void onServerClosed(MinecraftServer server) {
        //#if MC >= 12104
        //$$ if (boundServer == server) {
        //$$     PENDING.clear();
        //$$     boundServer = null;
        //$$ }
        //#endif
    }

    //#if MC >= 12104
    //$$ private static void prune(long now) {
    //$$     Iterator<Pending> it = PENDING.values().iterator();
    //$$     while (it.hasNext()) if (now - it.next().created > EXPIRY_NANOS) it.remove();
    //$$ }
    //#endif
}
