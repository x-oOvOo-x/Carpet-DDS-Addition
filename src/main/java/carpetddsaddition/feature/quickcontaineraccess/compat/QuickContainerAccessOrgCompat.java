/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 */
package carpetddsaddition.feature.quickcontaineraccess.compat;

import carpetddsaddition.core.inventory.DdsRemotePlayerOwnerResolver;
import net.minecraft.server.level.ServerPlayer;

/**
 * Optional ownership bridge for Carpet Org Addition remote player menus.
 * 解析可选 Carpet Org 远程背包的所属玩家。
 */
final class QuickContainerAccessOrgCompat {
    private QuickContainerAccessOrgCompat() {}

    static ServerPlayer owner(Object value) {
        return DdsRemotePlayerOwnerResolver.owner(value);
    }
}
