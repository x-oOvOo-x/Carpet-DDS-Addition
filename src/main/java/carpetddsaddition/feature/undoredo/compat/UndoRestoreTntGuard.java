/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

//#if MC >= 12109
//$$ import it.unimi.dsi.fastutil.longs.LongSet;
//$$ import net.minecraft.core.BlockPos;
//$$ import net.minecraft.resources.ResourceKey;
//$$ import net.minecraft.server.level.ServerLevel;
//$$ import net.minecraft.world.level.Level;
//#endif

/**
 * Opt-in M1a guard: suppress only synthetic post-restore neighbor ignition of
 * TNT positions explicitly present as TNT in the restored block snapshots.
 * Does not intercept ordinary neighbor updates, TNT onPlace, or explosions.
 */
public final class UndoRestoreTntGuard {
    private static final boolean ENABLED = Boolean.getBoolean("dds.undoredo.restoreTntGuard");

    private UndoRestoreTntGuard() {}

    public static boolean enabled() { return ENABLED; }

    //#if MC >= 12109
    //$$ private static final ThreadLocal<Context> ACTIVE = new ThreadLocal<>();
    //$$ private record Context(ResourceKey<Level> dimension, LongSet positions) {}
    //$$
    //$$ static void duringPostProcess(ServerLevel level, LongSet positions, Runnable action) {
    //$$     if (!ENABLED || !UndoManager.isRestoring() || positions.isEmpty()) {
    //$$         action.run();
    //$$         return;
    //$$     }
    //$$     Context previous = ACTIVE.get();
    //$$     ACTIVE.set(new Context(level.dimension(), positions));
    //$$     try {
    //$$         action.run();
    //$$     } finally {
    //$$         if (previous == null) ACTIVE.remove();
    //$$         else ACTIVE.set(previous);
    //$$     }
    //$$ }
    //$$
    //$$ public static boolean shouldSuppress(Level level, BlockPos pos) {
    //$$     Context current = ACTIVE.get();
    //$$     return current != null && UndoManager.isRestoring()
    //$$             && current.dimension().equals(level.dimension())
    //$$             && current.positions().contains(pos.asLong());
    //$$ }
    //#endif
}
