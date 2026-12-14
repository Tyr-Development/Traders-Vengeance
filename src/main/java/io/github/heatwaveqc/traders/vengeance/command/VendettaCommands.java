package io.github.heatwaveqc.traders.vengeance.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.heatwaveqc.traders.vengeance.runtime.GolemMinigunEvents;
import io.github.heatwaveqc.traders.vengeance.state.TraderBlacklist;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.animal.IronGolem;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Operator-only test and recovery surface. Accepts offline player UUIDs. */
public final class VendettaCommands {
    private VendettaCommands() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("tradersvengence")
            .requires(source -> source.hasPermission(2))
            .then(Commands.literal("inspect_golem")
                .then(Commands.argument("golem", EntityArgument.entity())
                    .executes(ctx -> {
                        if (!(EntityArgument.getEntity(ctx, "golem") instanceof IronGolem golem)) {
                            ctx.getSource().sendFailure(Component.literal("Expected an iron golem"));
                            return 0;
                        }
                        ctx.getSource().sendSuccess(() -> Component.literal(GolemMinigunEvents.describe(golem)), false);
                        return 1;
                    })))
            .then(action("status"))
            .then(action("pardon"))
            .then(action("accuse")));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> action(String action) {
        // Both arguments accept UUIDs. Resolve them first without requiring a connected player.
        return Commands.literal(action)
            .then(Commands.argument("uuid", UuidArgument.uuid())
                .executes(ctx -> apply(ctx.getSource(), UuidArgument.getUuid(ctx, "uuid"), action)))
            .then(Commands.argument("player", EntityArgument.player())
                .executes(ctx -> apply(ctx.getSource(), EntityArgument.getPlayer(ctx, "player").getUUID(), action)));
    }

    private static int apply(CommandSourceStack source, UUID uuid, String action) {
        TraderBlacklist list = TraderBlacklist.get(source.getLevel());
        boolean result = switch (action) {
            case "pardon" -> list.pardon(uuid);
            case "accuse" -> list.accuse(uuid);
            default -> list.contains(uuid);
        };
        source.sendSuccess(() -> Component.literal(action + " " + uuid + " -> " + result), true);
        return 1;
    }
}
