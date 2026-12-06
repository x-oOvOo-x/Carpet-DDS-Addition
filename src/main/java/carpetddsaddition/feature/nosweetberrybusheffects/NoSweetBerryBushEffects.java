/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.nosweetberrybusheffects;

import carpetddsaddition.generated.DDSRules;

/**
 * Exposes the sweet-berry contact-effect rule.
 * 提供甜浆果丛接触效果规则状态。
 */
public final class NoSweetBerryBushEffects {
    private NoSweetBerryBushEffects() {}
    public static boolean enabled() { return DDSRules.noSweetBerryBushEffects(); }
}
