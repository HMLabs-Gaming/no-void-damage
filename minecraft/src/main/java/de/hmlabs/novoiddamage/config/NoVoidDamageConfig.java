package de.hmlabs.novoiddamage.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class NoVoidDamageConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("no_void_damage");
    private static final String FILE_NAME = "no_void_damage.json";
    private static Path configPath;
    private static boolean enabled;

    private NoVoidDamageConfig() {
    }

    public static synchronized void load(MinecraftServer server) {
        configPath = server.getWorldPath(LevelResource.ROOT).resolve(FILE_NAME);
        enabled = false;

        if (!Files.exists(configPath)) {
            persist(false);
            return;
        }

        boolean valid = false;
        try (Reader reader = Files.newBufferedReader(configPath, StandardCharsets.UTF_8)) {
            JsonElement root = JsonParser.parseReader(reader);
            JsonElement enabledValue = root.isJsonObject()
                    ? root.getAsJsonObject().get("enabled")
                    : null;

            if (enabledValue == null || !enabledValue.isJsonPrimitive()
                    || !enabledValue.getAsJsonPrimitive().isBoolean()) {
                LOGGER.warn("Invalid enabled value in {}; disabling void protection.", configPath);
            } else {
                enabled = enabledValue.getAsBoolean();
                valid = true;
            }
        } catch (IOException | JsonParseException exception) {
            LOGGER.error("Could not read {}; void protection is disabled.", configPath, exception);
        }

        if (!valid) {
            enabled = false;
            persist(false);
        }
    }

    public static synchronized boolean isEnabled() {
        return enabled;
    }

    public static synchronized boolean setEnabled(MinecraftServer server, boolean value) {
        if (configPath == null) {
            configPath = server.getWorldPath(LevelResource.ROOT).resolve(FILE_NAME);
        }

        if (!persist(value)) {
            return false;
        }

        enabled = value;
        return true;
    }

    private static boolean persist(boolean value) {
        Path temporaryPath = null;
        try {
            Files.createDirectories(configPath.getParent());
            temporaryPath = Files.createTempFile(configPath.getParent(), "no-void-damage-", ".tmp");
            Files.writeString(temporaryPath, "{\n  \"enabled\": " + value + "\n}\n", StandardCharsets.UTF_8);

            try {
                Files.move(temporaryPath, configPath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryPath, configPath, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException exception) {
            LOGGER.error("Could not save {}; the protection setting was not changed.", configPath, exception);
            if (temporaryPath != null) {
                try {
                    Files.deleteIfExists(temporaryPath);
                } catch (IOException cleanupException) {
                    LOGGER.warn("Could not remove temporary configuration file {}.", temporaryPath, cleanupException);
                }
            }
            return false;
        }
    }
}
