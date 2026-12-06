/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 */
package carpetddsaddition.platform.carpet;

import carpet.CarpetServer;
import carpet.utils.Messenger;
import carpetddsaddition.core.rules.DdsRule;
import carpetddsaddition.generated.DDSRules;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

//#if MC >= 11902
//$$ import carpet.api.settings.CarpetRule;
//$$ import carpet.api.settings.RuleHelper;
//#else
import carpet.settings.ParsedRule;
//#endif

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Supplies CDA-owned rules to Carpet's browse UI without changing their manager.
 * 将 CDA 自有规则接入 Carpet 浏览列表，不改变规则归属。
 */
public final class DdsRuleBrowseCompat {
    private DdsRuleBrowseCompat() {}

    static boolean isNonDefault(DdsRule<?> rule) {
        return !Objects.equals(rule.value(), rule.defaultValue());
    }

    /**
     * Adds only modified CDA rules to the native Carpet list, preserving its single heading.
     * 仅将非默认 CDA 规则合入 Carpet 原生列表，避免第二套标题和重复条目。
     */
    public static Collection<?> mergeNonDefault(Collection<?> original) {
        List<Object> merged = new ArrayList<Object>(original);
        Set<String> names = new HashSet<String>();
        for (Object rule : original) names.add(ruleName(rule));

        //#if MC >= 11902
        //$$ for (CarpetRule<?> rule : CarpetRuleCompat.settingsManager().getCarpetRules()) {
        //$$     if (!RuleHelper.isInDefaultValue(rule) && names.add(rule.name())) merged.add(rule);
        //$$ }
        //#else
        for (ParsedRule<?> rule : CarpetRuleCompat.settingsManager().getRules()) {
            if (!rule.isDefault() && names.add(rule.name)) merged.add(rule);
        }
        //#endif

        merged.sort(Comparator.comparing(DdsRuleBrowseCompat::ruleName));
        return merged;
    }

    private static String ruleName(Object rule) {
        //#if MC >= 11902
        //$$ return ((CarpetRule<?>) rule).name();
        //#else
        return ((ParsedRule<?>) rule).name;
        //#endif
    }

    /**
     * Keeps Carpet's original /carpet list header and appends only CDA rule rows.
     * 保留 /carpet list 原版标题，仅追加 CDA 规则行。
     */
    public static int showAll(CommandSourceStack source) {
        List<DdsRule<?>> rules = new ArrayList<DdsRule<?>>(DDSRules.registry().available());
        rules.sort(Comparator.comparing(DdsRule::name));
        int count = 0;
        for (DdsRule<?> rule : rules) {
            if (isAlreadyInCarpet(rule.name())) continue;
            Messenger.m(source, interactiveSetting(rule));
            count++;
        }
        return count;
    }

    private static boolean isAlreadyInCarpet(String name) {
        //#if MC >= 11902
        //$$ return CarpetServer.settingsManager.getCarpetRule(name) != null;
        //#else
        return CarpetServer.settingsManager.getRule(name) != null;
        //#endif
    }

    private static String displayName(String name) {
        //#if MC >= 11902
        //$$ return RuleHelper.translatedName(CarpetRuleCompat.settingsManager().getCarpetRule(name));
        //#elseif MC >= 11500
        return CarpetRuleCompat.settingsManager().getRule(name).translatedName();
        //#else
        //$$ return name;
        //#endif
    }

    private static String description(String name) {
        //#if MC >= 11902
        //$$ return RuleHelper.translatedDescription(CarpetRuleCompat.settingsManager().getCarpetRule(name));
        //#elseif MC >= 11500
        return CarpetRuleCompat.settingsManager().getRule(name).translatedDescription();
        //#else
        //$$ return name;
        //#endif
    }

    private static <T> Component interactiveSetting(DdsRule<T> rule) {
        String current = rule.serialize(rule.value());
        String defaultValue = rule.serialize(rule.defaultValue());
        List<Object> parts = new ArrayList<Object>();

        parts.add("w - " + displayName(rule.name()) + " ");
        parts.add("!/cda " + rule.name());
        parts.add("^y " + description(rule.name()));

        for (String option : rule.suggestions()) {
            boolean selected = option.equalsIgnoreCase(current);
            String style = selected ? "yu" : (option.equalsIgnoreCase(defaultValue) ? "e" : "y");
            parts.add(style + " [" + option + "]");
            if (!selected) {
                parts.add("^g " + option);
                parts.add("?/cda " + rule.name() + " " + option);
            }
            parts.add("w  ");
        }
        if (!rule.suggestions().contains(current)) {
            parts.add("g [" + current + "]");
            parts.add("w  ");
        }
        // Keep free-form rule names clickable; remove only a trailing separator.
        // 自由输入规则仍可点击名称进入编辑页面，仅去掉末尾分隔空格。
        if (parts.size() > 3) parts.remove(parts.size() - 1);
        return Messenger.c(parts.toArray(new Object[0]));
    }
}
