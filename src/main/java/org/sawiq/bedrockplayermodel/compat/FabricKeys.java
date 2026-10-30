package org.sawiq.bedrockplayermodel.compat;

import net.minecraft.client.KeyMapping;

/** Fabric renamed its key binding helper to match Mojang names in 26.1. */
public final class FabricKeys {
    private FabricKeys() {
    }

    public static KeyMapping register(String name, int defaultKey, String categoryId) {
        return register(KeyMappings.create(name, defaultKey, categoryId));
    }

    public static KeyMapping register(KeyMapping mapping) {
        //? if >=26.1 {
        return net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(mapping);
        //?} else {
        /*return net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(mapping);
        *///?}
    }
}
