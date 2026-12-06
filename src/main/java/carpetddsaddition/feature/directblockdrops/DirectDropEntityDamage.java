/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.directblockdrops;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

/**
 * Attributes only synchronous, directly player-caused decoration damage.
 * 仅将玩家直接造成的装饰实体伤害关联到当前同步掉落。
 */
public final class DirectDropEntityDamage {
    private DirectDropEntityDamage() {}

    public static DirectDropContext.Scope enter(DamageSource source) {
        Entity direct = source.getDirectEntity();
        ServerPlayer player = direct instanceof ServerPlayer && source.getEntity() == direct
                ? (ServerPlayer) direct : null;
        return DirectDropContext.enter(player);
    }
}
