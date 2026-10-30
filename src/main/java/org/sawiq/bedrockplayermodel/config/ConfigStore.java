package org.sawiq.bedrockplayermodel.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import org.sawiq.bedrockplayermodel.BedrockPlayerModel;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Loads and saves {@link BedrockModelConfig}; writes go through a temp file so a crash cannot truncate it. */
public final class ConfigStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path file;
    private BedrockModelConfig config = new BedrockModelConfig();

    public ConfigStore(Path configDir) {
        this.file = configDir.resolve("bedrockplayermodel.json");
    }

    public BedrockModelConfig get() {
        return config;
    }

    public void load() {
        if (Files.isRegularFile(file)) {
            try {
                BedrockModelConfig loaded = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), BedrockModelConfig.class);
                if (loaded != null) {
                    config = loaded;
                }
            } catch (IOException | JsonParseException e) {
                BedrockPlayerModel.LOGGER.warn("Could not read {}, using defaults", file, e);
            }
        }
        config.sanitize();
    }

    public void save() {
        config.sanitize();
        try {
            Files.createDirectories(file.getParent());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(temp, GSON.toJson(config), StandardCharsets.UTF_8);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            BedrockPlayerModel.LOGGER.warn("Could not save {}", file, e);
        }
    }
}
