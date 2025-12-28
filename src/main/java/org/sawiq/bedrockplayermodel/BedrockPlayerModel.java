package org.sawiq.bedrockplayermodel;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.sawiq.bedrockplayermodel.config.ModConfig;
import org.sawiq.bedrockplayermodel.gui.ExclusionsScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BedrockPlayerModel implements ClientModInitializer {

    public static final String MOD_ID = "bedrockplayermodel";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static ModConfig config;

    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));

    private static KeyBinding openExclusionsKey;

    @Override
    public void onInitializeClient() {
        LOGGER.info("запуск bedrockplayermodel...");
        config = ModConfig.load();
        registerKeybindings();
        LOGGER.info("bedrockplayermodel загружен!");
    }

    private void registerKeybindings() {
        // кейбинд для меню исключений (по дефолту B)
        openExclusionsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bedrockplayermodel.open_exclusions",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                CATEGORY
        ));

        // открываем меню по нажатию
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openExclusionsKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ExclusionsScreen(null));
                }
            }
        });
    }

    public static ModConfig getConfig() {
        return config;
    }

    public static void saveConfig() {
        config.save();
    }
}
