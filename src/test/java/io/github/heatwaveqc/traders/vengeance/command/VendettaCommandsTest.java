package io.github.heatwaveqc.traders.vengeance.command;

import static org.junit.jupiter.api.Assertions.*;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.UuidArgument;
import org.junit.jupiter.api.Test;

class VendettaCommandsTest {
    private final CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();

    VendettaCommandsTest() {
        dispatcher.register(VendettaCommands.action("pardon"));
    }

    @Test
    void uuidDoesNotRequireAnOnlinePlayerLookup() {
        UUID id = UUID.fromString("de305d54-75b4-431b-adb2-eb6b9e546014");
        assertEquals(id, UuidArgument.getUuid(parse(id.toString()), "uuid"));
    }

    @Test
    void acceptsNamesAndSinglePlayerSelectors() {
        parse("Alex");
        parse("@s");
        parse("@p");
    }

    @Test
    void rejectsBulkAndUnrestrictedEntitySelectors() {
        assertTrue(dispatcher.parse("pardon @a", null).getReader().canRead());
        assertTrue(dispatcher.parse("pardon @e", null).getReader().canRead());
    }

    private CommandContext<CommandSourceStack> parse(String target) {
        String input = "pardon " + target;
        var result = dispatcher.parse(input, null);
        assertFalse(result.getReader().canRead(), input);
        assertNotNull(result.getContext().getCommand(), input);
        return result.getContext().build(input);
    }
}
