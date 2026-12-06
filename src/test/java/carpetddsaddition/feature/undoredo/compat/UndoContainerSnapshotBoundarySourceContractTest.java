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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class UndoContainerSnapshotBoundarySourceContractTest {
    private static Path repositoryRoot() {
        Path current = Path.of("").toAbsolutePath();
        while (current != null) {
            if (Files.isRegularFile(current.resolve("src/main/rules/rules.json"))) return current;
            current = current.getParent();
        }
        throw new IllegalStateException("Unable to find repository root");
    }

    @Test
    void containerAfterStateIsCapturedAtTheMutationBoundary() throws Exception {
        Path root = repositoryRoot();
        String blocks = Files.readString(root.resolve(
                "src/main/java/carpetddsaddition/feature/undoredo/compat/UndoBlockChanges.java"));
        String origin = Files.readString(root.resolve(
                "src/main/java/carpetddsaddition/feature/undoredo/compat/UndoAsyncOrigin.java"));

        int recordAfterStart = blocks.indexOf("void recordAfter(ServerLevel level, BlockPos pos)");
        int recordAfterEnd = blocks.indexOf("boolean confirmBlockEntityChange", recordAfterStart);
        String recordAfter = blocks.substring(recordAfterStart, recordAfterEnd);

        assertTrue(recordAfter.contains(
                "putSnapshot(after, afterSize, dimension, key, BlockSnapshot.capture(level, pos))"));
        assertFalse(recordAfter.contains("markAfterDirty"));
        assertFalse(blocks.contains("dirtyAfter"));
        assertFalse(origin.contains("flushAfterSnapshots"));
    }

    @Test
    void everyContainerUsesTheSameRecursiveEndpointTraversal() throws Exception {
        String containers = Files.readString(repositoryRoot().resolve(
                "src/main/java/carpetddsaddition/feature/undoredo/compat/UndoContainerCompat.java"));

        int captureSingleStart = containers.indexOf("private static void captureSingle(");
        int captureSingleEnd = containers.indexOf("private static void captureContainer(", captureSingleStart);
        String captureSingle = containers.substring(captureSingleStart, captureSingleEnd);

        assertTrue(captureSingle.contains("captureContainer(container, visited, before);"));
        assertFalse(captureSingle.contains("captureLeaf(container, before);"));
    }
}
