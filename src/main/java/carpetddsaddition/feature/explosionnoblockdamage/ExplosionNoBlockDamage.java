/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.explosionnoblockdamage;

import carpetddsaddition.generated.DDSRules;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.entity.vehicle.MinecartTNT;
import carpetddsaddition.feature.explosionnoblockdamage.compat.SulfurCubeSource;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * Selects explosion sources whose block damage is suppressed.
 * 根据规则确定哪些爆炸不破坏方块。
 */
public final class ExplosionNoBlockDamage {
    public enum Type {
        CREEPER(1 << 0), TNT(1 << 1), TNT_MINECART(1 << 2), END_CRYSTAL(1 << 3), GHAST(1 << 4),
        WITHER(1 << 5), WITHER_SKULL(1 << 6), BED(1 << 7), RESPAWN_ANCHOR(1 << 8), SULFUR_CUBE(1 << 9);
        private final int bit;
        Type(int bit) { this.bit = bit; }
    }

    private static final int ALL_MASK = Type.CREEPER.bit | Type.TNT.bit | Type.TNT_MINECART.bit | Type.END_CRYSTAL.bit
            | Type.GHAST.bit | Type.WITHER.bit | Type.WITHER_SKULL.bit
            | Type.BED.bit | Type.RESPAWN_ANCHOR.bit | Type.SULFUR_CUBE.bit;
    private static final ThreadLocal<Type> BLOCK_SOURCE = new ThreadLocal<>();
    private static volatile String cachedRaw;
    private static volatile int cachedMask;
    private ExplosionNoBlockDamage() {}

    public static boolean prevents(Type type) { return type != null && (mask() & type.bit) != 0; }

    public static boolean shouldProtectBlocks(Entity entity) {
        // A null-entity explosion is recognized only inside its block interaction scope.
        // 无实体爆炸仅在对应方块交互范围内识别，避免误拦截其他来源。
        return prevents(entity == null ? BLOCK_SOURCE.get() : typeOf(entity));
    }

    public static <T> T withBlockSource(Type type, Supplier<T> action) {
        if (!prevents(type)) return action.get();
        Type previous = BLOCK_SOURCE.get();
        BLOCK_SOURCE.set(type);
        try {
            return action.get();
        } finally {
            if (previous == null) BLOCK_SOURCE.remove();
            else BLOCK_SOURCE.set(previous);
        }
    }

    private static Type typeOf(Entity entity) {
        if (entity instanceof Creeper) return Type.CREEPER;
        if (entity instanceof PrimedTnt) return Type.TNT;
        if (entity instanceof MinecartTNT) return Type.TNT_MINECART;
        if (entity instanceof EndCrystal) return Type.END_CRYSTAL;
        if (entity instanceof LargeFireball) return Type.GHAST;
        if (entity instanceof WitherBoss) return Type.WITHER;
        if (entity instanceof WitherSkull) return Type.WITHER_SKULL;
        if (SulfurCubeSource.matches(entity)) return Type.SULFUR_CUBE;
        return null;
    }

    private static int mask() {
        String raw = DDSRules.explosionNoBlockDamage();
        if (raw == null) raw = "none";
        String currentRaw = cachedRaw;
        // Reference comparison keeps the unchanged path cheap; equals() covers equivalent String instances.
        if (raw != currentRaw && !raw.equals(currentRaw)) synchronized (ExplosionNoBlockDamage.class) {
            currentRaw = cachedRaw;
            if (raw != currentRaw && !raw.equals(currentRaw)) {
                cachedMask = parse(raw);
                cachedRaw = raw;
            }
        }
        return cachedMask;
    }

    static int parse(String raw) {
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        if ("none".equals(normalized) || normalized.isEmpty()) return 0;
        if ("all".equals(normalized)) return ALL_MASK;
        int mask = 0;
        // Preserve trailing empties so malformed values such as "tnt," fail safe.
        for (String rawToken : normalized.split(",", -1)) {
            String token = rawToken.trim();
            if (token.isEmpty()) return 0;
            switch (token) {
                case "creeper": mask |= Type.CREEPER.bit; break;
                case "tnt": mask |= Type.TNT.bit; break;
                case "tnt_minecart": mask |= Type.TNT_MINECART.bit; break;
                case "end_crystal": mask |= Type.END_CRYSTAL.bit; break;
                case "ghast": mask |= Type.GHAST.bit; break;
                case "wither": mask |= Type.WITHER.bit; break;
                case "wither_skull": mask |= Type.WITHER_SKULL.bit; break;
                case "bed": mask |= Type.BED.bit; break;
                case "respawn_anchor": mask |= Type.RESPAWN_ANCHOR.bit; break;
                case "sulfur_cube": mask |= Type.SULFUR_CUBE.bit; break;
                default: return 0; // Invalid configuration fails safe to vanilla behavior.
            }
        }
        return mask;
    }
}
