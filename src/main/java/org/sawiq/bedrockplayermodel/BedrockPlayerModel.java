package org.sawiq.bedrockplayermodel;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import org.sawiq.bedrockplayermodel.compat.FabricKeys;
import org.sawiq.bedrockplayermodel.compat.KeyMappings;
import org.sawiq.bedrockplayermodel.compat.Screens;
import org.sawiq.bedrockplayermodel.config.BedrockModelConfig;
import org.sawiq.bedrockplayermodel.config.ConfigStore;
import org.sawiq.bedrockplayermodel.gui.ExclusionsScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BedrockPlayerModel implements ClientModInitializer {
    public static final String MOD_ID = "bedrockplayermodel";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static ConfigStore configStore;

    @Override
    public void onInitializeClient() {
        configStore = new ConfigStore(FabricLoader.getInstance().getConfigDir());
        configStore.load();

        KeyMapping openExclusions = FabricKeys.register("key.bedrockplayermodel.open_exclusions", KeyMappings.KEY_B, MOD_ID);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openExclusions.consumeClick()) {
                if (Screens.current() == null) {
                    Screens.open(new ExclusionsScreen(null));
                }
            }
        });
    }

    public static BedrockModelConfig config() {
        return configStore.get();
    }

    public static void saveConfig() {
        configStore.save();
    }
}
