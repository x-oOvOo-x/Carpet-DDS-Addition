package carpetddsaddition.core.rules;

import carpetddsaddition.generated.DDSRules;
import carpetddsaddition.generated.DDSRuleTranslations;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.LinkedHashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

final class DdsRuleManifestContractTest {
    @Test
    void generatedChineseTranslationsMatchEveryAvailableRule() throws Exception {
        Path root = Path.of("").toAbsolutePath();
        while (root != null && !Files.isRegularFile(root.resolve("src/main/rules/rules.json"))) {
            root = root.getParent();
        }
        assertNotNull(root, "repository root must contain the canonical rule specification");
        JsonArray specs = JsonParser.parseString(Files.readString(
                root.resolve("src/main/rules/rules.json"), StandardCharsets.UTF_8))
                .getAsJsonObject().getAsJsonArray("rules");
        Map<String, String> translations = DDSRuleTranslations.forLanguage("zh_cn");
        Set<String> available = new LinkedHashSet<>();
        for (DdsRule<?> rule : DDSRules.registry().available()) available.add(rule.name());
        Set<String> expectedKeys = new LinkedHashSet<>();
        for (int i = 0; i < specs.size(); i++) {
            JsonObject spec = specs.get(i).getAsJsonObject();
            String name = spec.get("name").getAsString();
            if (!available.contains(name)) continue;
            String prefix = "carpet-dds-addition.rule." + name;
            String displayName = spec.getAsJsonObject("displayName").get("zh_cn").getAsString();
            String description = spec.getAsJsonObject("description").get("zh_cn").getAsString();
            assertEquals(displayName, translations.get(prefix + ".name"), name);
            assertEquals(description, translations.get(prefix + ".desc"), name);
            expectedKeys.add(prefix + ".name");
            expectedKeys.add(prefix + ".desc");
        }
        assertEquals(available.size() * 2, expectedKeys.size());
        assertEquals(expectedKeys, translations.keySet());
    }

    @Test
    void packagedManifestMatchesCanonicalRuntimeRegistry() throws Exception {
        InputStream stream = getClass().getClassLoader()
                .getResourceAsStream("META-INF/dds/rules.json");
        assertNotNull(stream, "generated DDS rule manifest must be on the test classpath");

        JsonObject root;
        try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            root = JsonParser.parseReader(reader).getAsJsonObject();
        }

        assertEquals("carpet-dds-addition", root.get("manager").getAsString());
        assertEquals("1.21.11", root.get("minecraft").getAsString());

        Set<String> manifestNames = new LinkedHashSet<String>();
        JsonArray rules = root.getAsJsonArray("rules");
        for (int i = 0; i < rules.size(); i++)
            manifestNames.add(rules.get(i).getAsJsonObject().get("id").getAsString());

        Set<String> runtimeNames = new LinkedHashSet<String>();
        for (DdsRule<?> rule : DDSRules.registry().available())
            runtimeNames.add(rule.name());

        assertEquals(runtimeNames, manifestNames);
    }
}
