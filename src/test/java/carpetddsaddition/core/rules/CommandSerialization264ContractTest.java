package carpetddsaddition.core.rules;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class CommandSerialization264ContractTest {
    private static Path root() {
        for (Path path=Path.of("").toAbsolutePath();path!=null;path=path.getParent())
            if (Files.exists(path.resolve("settings.json")) && Files.isDirectory(path.resolve("src/main")))
                return path;
        throw new IllegalStateException("repo root not found");
    }

    @Test void playerCommandsKeepExecutionIdentityChecks() throws Exception {
        for (String name:new String[]{"hat/compat/HatCommandCompat",
                "undoredo/compat/UndoRedoCommandCompat","commandcamera/compat/CommandCameraCommandCompat"}) {
            String source=Files.readString(root().resolve("src/main/java/carpetddsaddition/feature/"+name+".java"));
            assertTrue(source.contains("MC >= 260400"),name);
            assertTrue(source.contains("new CommandSourceRequirement<CommandSourceStack>(source -> source.getEntity() instanceof ServerPlayer)"),name);
            assertTrue(source.contains("getEntity()"),name);
            assertTrue(source.contains("instanceof ServerPlayer"),name);
            assertTrue(source.contains("getPlayerOrException()"),name);
        }
    }

    @Test void fakePlayerArgumentsUseVanillaSerializableTypesOn264() throws Exception {
        String source=Files.readString(root().resolve("src/main/java/carpetddsaddition/mixin/feature/fakeplayerdistance/PlayerCommandDistanceMixin.java"));
        assertTrue(source.contains("import net.minecraft.commands.arguments.IntegerArgument;"));
        assertTrue(source.contains("import net.minecraft.commands.arguments.StringArgument;"));
        assertTrue(source.contains("IntegerArgument.integer("));
        assertTrue(source.contains("IntegerArgument.getInteger(c, \"chunks\")"));
        assertTrue(source.contains("StringArgument.getString(context, \"player\")"));
        assertTrue(source.contains("MC >= 12104 && MC <= 260401"));
        assertTrue(source.contains("updateSimulation(c, IntegerArgument.getInteger(c, \"chunks\"))"));
        assertTrue(source.contains("IntegerArgument.getInteger(context, \"dx\")"));
        assertTrue(source.contains("IntegerArgument.getInteger(context, \"dz\")"));
        assertTrue(source.contains("IntegerArgumentType.integer("));
        assertTrue(source.contains("IntegerArgumentType.getInteger(c, \"chunks\")"));
        assertTrue(source.contains("StringArgumentType.getString(context, \"player\")"));
    }
}
