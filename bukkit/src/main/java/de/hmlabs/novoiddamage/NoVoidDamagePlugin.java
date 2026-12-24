package de.hmlabs.novoiddamage;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;

public final class NoVoidDamagePlugin extends JavaPlugin implements Listener {
    private static final String PREFIX = "[No Void Damage] ";
    private static final List<String> ACTIONS = List.of("on", "off", "toggle", "status");
    private volatile boolean enabled;

    @Override
    public void onEnable() {
        enabled = getConfig().getBoolean("enabled", false);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (enabled && event.getEntity() instanceof Player
                && event.getCause() == EntityDamageEvent.DamageCause.VOID) {
            event.setCancelled(true);
        }
    }

    @Override
    public synchronized boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            return false;
        }
        String action = args[0].toLowerCase(Locale.ROOT);
        if (!ACTIONS.contains(action)) {
            return false;
        }
        if (action.equals("status")) {
            sender.sendMessage(PREFIX + "Protection is currently " + (enabled ? "ENABLED." : "DISABLED."));
            return true;
        }

        boolean next = action.equals("toggle") ? !enabled : action.equals("on");
        try {
            saveProtection(next);
            enabled = next;
            sender.sendMessage(PREFIX + "Void Damage protection has been " + (enabled ? "enabled." : "disabled."));
        } catch (IOException exception) {
            getLogger().log(Level.SEVERE, "Could not save config.yml", exception);
            sender.sendMessage(PREFIX + "Could not save the configuration; the setting was not changed.");
        }
        return true;
    }

    private void saveProtection(boolean value) throws IOException {
        Path directory = Files.createDirectories(getDataFolder().toPath());
        Path temporary = Files.createTempFile(directory, "protection-", ".tmp");
        try {
            YamlConfiguration config = YamlConfiguration.loadConfiguration(directory.resolve("config.yml").toFile());
            config.set("enabled", value);
            config.save(temporary.toFile());
            Files.move(temporary, directory.resolve("config.yml"),
                    StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1 || !command.testPermissionSilent(sender)) {
            return List.of();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        return ACTIONS.stream().filter(action -> action.startsWith(prefix)).toList();
    }
}
