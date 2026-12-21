package de.hmlabs.novoiddamage.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import de.hmlabs.novoiddamage.config.NoVoidDamageConfig;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.server.permissions.PermissionCheck;

public final class NoVoidDamageCommand {
    private static final String PREFIX = "[No Void Damage] ";
    private static final String USAGE = PREFIX + "Usage: /novoiddamage <on|off|toggle|status>";

    private NoVoidDamageCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("novoiddamage")
                        .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
                        .executes(context -> showUsage(context.getSource()))
                        .then(Commands.literal("on").executes(context -> setProtection(context.getSource(), true)))
                        .then(Commands.literal("off").executes(context -> setProtection(context.getSource(), false)))
                        .then(Commands.literal("toggle").executes(context -> toggleProtection(context.getSource())))
                        .then(Commands.literal("status").executes(context -> showStatus(context.getSource())))
                        .then(Commands.argument("subcommand", StringArgumentType.word())
                                .executes(context -> showUsage(context.getSource())))));
    }

    private static int setProtection(CommandSourceStack source, boolean enabled) {
        if (!NoVoidDamageConfig.setEnabled(source.getServer(), enabled)) {
            source.sendFailure(Component.literal(PREFIX + "Could not save the configuration; the setting was not changed."));
            return 0;
        }

        sendStateChange(source, enabled);
        return Command.SINGLE_SUCCESS;
    }

    private static int toggleProtection(CommandSourceStack source) {
        boolean enabled = !NoVoidDamageConfig.isEnabled();
        return setProtection(source, enabled);
    }

    private static int showStatus(CommandSourceStack source) {
        boolean enabled = NoVoidDamageConfig.isEnabled();
        source.sendSuccess(
                () -> Component.literal(PREFIX + "Protection is currently " + (enabled ? "ENABLED." : "DISABLED.")),
                false
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int showUsage(CommandSourceStack source) {
        source.sendFailure(Component.literal(USAGE));
        return 0;
    }

    private static void sendStateChange(CommandSourceStack source, boolean enabled) {
        String message = enabled
                ? PREFIX + "Void Damage protection has been enabled."
                : PREFIX + "Void Damage protection has been disabled.";
        source.sendSuccess(() -> Component.literal(message), false);
    }
}
