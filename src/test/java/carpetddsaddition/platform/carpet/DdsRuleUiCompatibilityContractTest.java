/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 */
package carpetddsaddition.platform.carpet;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

final class DdsRuleUiCompatibilityContractTest {
    private static Path root() {
        for (Path p = Path.of("").toAbsolutePath(); p != null; p = p.getParent())
            if (Files.exists(p.resolve("settings.json")) && Files.isDirectory(p.resolve("src/main")))
                return p;
        throw new IllegalStateException("repo root not found");
    }

    private static String read(String path) throws IOException {
        return Files.readString(root().resolve(path));
    }

    @Test
    void carpetRootKeepsDdsVersionAndVirtualBrowseEntry() throws IOException {
        String mixin = read("src/main/java/carpetddsaddition/mixin/integration/carpet/SettingsManagerMixin.java");

        assertTrue(mixin.contains("manager != CarpetServer.settingsManager"));
        assertTrue(mixin.contains("categories.add(\"DDS\")"));
        assertTrue(mixin.contains("CarpetDDSAddition.getVersion()"));
        assertTrue(mixin.contains("method = \"getNonDefault\""));
        assertTrue(mixin.contains("DdsRuleBrowseCompat.mergeNonDefault(cir.getReturnValue())"));
        org.junit.jupiter.api.Assertions.assertFalse(mixin.contains("DdsRuleBrowseCompat.showNonDefault(source)"));
    }

    @Test
    void virtualDdsCategoryForwardsWithoutDualRegistration() throws IOException {
        String commands = read("src/main/java/carpetddsaddition/platform/carpet/DdsRuleCommandCompat.java");
        String ruleCompat = read("src/main/java/carpetddsaddition/platform/carpet/CarpetRuleCompat.java");

        assertTrue(commands.contains("literal(\"DDS\")"));
        assertTrue(commands.contains("forward(dispatcher, c.getSource(), \"list\")"));
        assertTrue(ruleCompat.contains("manager.addCarpetRule(new DdsCarpetRule<T>(manager, rule))"));
        assertTrue(ruleCompat.contains("manager.parseSettingsClass(CarpetDDSAdditionSettings.class)"));
    }

    @Test
    void modernRuleFeedbackUsesCarpetReadableRuleFormat() throws IOException {
        String adapter = read("src/main/java/carpetddsaddition/platform/carpet/DdsCarpetRule.java");

        assertTrue(adapter.contains("//$$     public String toString() {"));
        assertTrue(adapter.contains("//$$         return rule.name() + \": \" + rule.serialize(rule.value());"));
    }
    @Test
    void carpetListAppendsCdaWithoutReplacingNativeOutput() throws IOException {
        String commands = read("src/main/java/carpetddsaddition/platform/carpet/DdsRuleCommandCompat.java");
        String browse = read("src/main/java/carpetddsaddition/platform/carpet/DdsRuleBrowseCompat.java");

        assertTrue(commands.contains("originalList.run(c) + DdsRuleBrowseCompat.showAll(c.getSource())"));
        assertTrue(browse.contains("DDSRules.registry().available()"));
        assertTrue(browse.contains("getCarpetRules()"));
        assertTrue(browse.contains("getRules()"));
        assertTrue(browse.contains("names.add(rule.name())"));
        assertTrue(browse.contains("RuleHelper.translatedName"));
        org.junit.jupiter.api.Assertions.assertFalse(browse.contains("modified settings:"));
        org.junit.jupiter.api.Assertions.assertFalse(browse.contains("CarpetDDSAddition.MOD_NAME"));
        assertTrue(browse.contains("!/cda "));
        assertTrue(browse.contains("?/cda "));
    }

    @Test
    void translationGeneratorSupportsModernAndLegacyNamespaces() throws IOException {
        String generator = read("common.gradle");
        String extension = read("src/main/java/carpetddsaddition/platform/carpet/CarpetExtensionCompat.java");

        assertTrue(generator.contains("def ruleTranslationPrefix = project.rule_api == 'modern'"));
        assertTrue(generator.contains("'carpet-dds-addition.rule.'"));
        assertTrue(generator.contains("'rule.'"));
        assertTrue(extension.contains("MC >= 11500"));
        assertTrue(extension.contains("DDSRuleTranslations.forLanguage(lang)"));

        java.util.Map<String, String> chinese =
                carpetddsaddition.generated.DDSRuleTranslations.forLanguage("zh_cn");
        org.junit.jupiter.api.Assertions.assertEquals(
                "自动补货", chinese.get("carpet-dds-addition.rule.autoRestock.name"));
        assertTrue(chinese.containsKey("carpet-dds-addition.rule.autoRestock.desc"));
    }

    @Test
    void nonDefaultFilterDoesNotAssumeBooleanTrueMeansEnabled() {
        carpetddsaddition.core.rules.DdsRule<Boolean> enabledByDefault =
                carpetddsaddition.core.rules.DdsRule.owned(
                        "enabledByDefault", Boolean.class, true,
                        new String[]{"DDS"}, new String[]{"true", "false"}, true,
                        carpetddsaddition.core.rules.DdsRuleCodecs.BOOLEAN
                );
        org.junit.jupiter.api.Assertions.assertFalse(DdsRuleBrowseCompat.isNonDefault(enabledByDefault));
        enabledByDefault.setSilently(false);
        assertTrue(DdsRuleBrowseCompat.isNonDefault(enabledByDefault));

        carpetddsaddition.core.rules.DdsRule<String> stringRule =
                carpetddsaddition.core.rules.DdsRule.owned(
                        "mode", String.class, "off",
                        new String[]{"DDS"}, new String[0], false,
                        carpetddsaddition.core.rules.DdsRuleCodecs.STRING
                );
        org.junit.jupiter.api.Assertions.assertFalse(DdsRuleBrowseCompat.isNonDefault(stringRule));
        stringRule.setSilently("custom");
        assertTrue(DdsRuleBrowseCompat.isNonDefault(stringRule));
    }

}
