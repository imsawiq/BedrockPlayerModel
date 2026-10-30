package com.terraformersmc.modmenu.api;

/**
 * Compile-time copy of Mod Menu's entrypoint interface. It is excluded from the built jar;
 * at runtime the real interface from Mod Menu is used, if Mod Menu is installed.
 */
public interface ModMenuApi {
    default ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> null;
    }
}
