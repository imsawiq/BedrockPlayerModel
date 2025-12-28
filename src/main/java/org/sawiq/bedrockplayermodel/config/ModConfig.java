package org.sawiq.bedrockplayermodel.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.sawiq.bedrockplayermodel.BedrockPlayerModel;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ModConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = new File(
            FabricLoader.getInstance().getConfigDir().toFile(),
            "bedrockplayermodel.json"
    );

    public boolean enableSlimArmsOffset = true;
    public float armOffsetValue = 1.2F; // насколько опускать руки
    public List<String> excludedPlayers = new ArrayList<>(); // ники игроков без эффекта

    public static ModConfig load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                ModConfig config = GSON.fromJson(reader, ModConfig.class);
                if (config == null) config = new ModConfig();
                if (config.excludedPlayers == null) config.excludedPlayers = new ArrayList<>();
                return config;
            } catch (IOException e) {
                BedrockPlayerModel.LOGGER.error("не удалось загрузить конфиг", e);
            }
        }

        ModConfig config = new ModConfig();
        config.save();
        return config;
    }

    public void save() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(this, writer);
        } catch (IOException e) {
            BedrockPlayerModel.LOGGER.error("не удалось сохранить конфиг", e);
        }
    }
}
