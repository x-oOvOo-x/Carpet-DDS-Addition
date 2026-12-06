/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

final class UndoDispenserCaptureSourceContractTest {
    private static Path repositoryRoot() {
        Path current = Path.of("").toAbsolutePath();
        while (current != null) {
            if (Files.isRegularFile(current.resolve("src/main/rules/rules.json"))) return current;
            current = current.getParent();
        }
        throw new IllegalStateException("Unable to find repository root");
    }

    @Test
    void dispenserTickCapturesInventoryBeforeAndAfterMutation() throws Exception {
        String hook = Files.readString(repositoryRoot().resolve(
                "src/main/java/carpetddsaddition/mixin/feature/undoredo/DispenserBlockMixin.java"));

        assertTrue(hook.contains("@Mixin(DispenserBlock.class)"));
        assertTrue(hook.contains("@Inject(method = \"tick\", at = @At(\"HEAD\"))"));
        assertTrue(hook.contains("@Inject(method = \"tick\", at = @At(\"RETURN\"))"));
        assertTrue(hook.contains("instanceof DispenserBlockEntity dispenser && !dispenser.isEmpty()"));
        assertTrue(hook.contains("UndoMutationRecorder.recordBlockBefore(level, pos)"));
        assertTrue(hook.contains("UndoMutationRecorder.recordBlockAfter(level, pos)"));
        assertTrue(hook.contains("UndoContext.current() == null || UndoManager.isRestoring()"));

        assertTrue(hook.indexOf("recordBlockBefore(level, pos)") < hook.indexOf("recordBlockAfter(level, pos)"));
    }

    @Test
    void captureMixinIsRegistered() throws Exception {
        Path root = repositoryRoot();
        String mixins = Files.readString(root.resolve("src/main/resources/carpet-dds-addition.mixins.json"));
        assertTrue(mixins.contains("\"feature.undoredo.DispenserBlockMixin\""));

    }
}
