/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.explosionprotectdecorations.compat;

import net.minecraft.world.entity.Entity;
//#if MC >= 260300
//$$ import net.minecraft.world.entity.decoration.Cushion;
//#endif

public final class CushionCompat {
    private CushionCompat() {}

    public static boolean isCushion(Entity entity) {
        // Keep the 26.3-only entity dependency outside business logic.
        // 将 26.3 专属实体的依赖限制在兼容层。
        //#if MC >= 260300
        //$$ return entity instanceof Cushion;
        //#else
        return false;
        //#endif
    }
}
