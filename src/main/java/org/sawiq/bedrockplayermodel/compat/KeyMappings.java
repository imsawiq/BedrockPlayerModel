package org.sawiq.bedrockplayermodel.compat;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

/**
 * Key mapping creation across the 1.21.9 category rework and the 26.3 move to SDL, where
 * keyboard keys became {@code Type.KEYBOARD} scancodes. Key codes always come from
 * {@link InputConstants}, so they match whatever backend the running version uses.
 */
public final class KeyMappings {
    public static final int UNBOUND = InputConstants.UNKNOWN.getValue();
    public static final int KEY_B = InputConstants.KEY_B;
    public static final int KEY_O = InputConstants.KEY_O;
    public static final int RIGHT_ALT = InputConstants.KEY_RALT;
    public static final int KEY_ENTER = InputConstants.KEY_RETURN;
    public static final int KEY_NUMPAD_ENTER = InputConstants.KEY_NUMPADENTER;
    public static final int KEY_ESCAPE = InputConstants.KEY_ESCAPE;
    public static final int KEY_BACKSPACE = InputConstants.KEY_BACKSPACE;

    //? if >=1.21.9 {
    private static final java.util.Map<String, KeyMapping.Category> CATEGORIES = new java.util.HashMap<>();
    //?}

    private KeyMappings() {
    }

    /** Creates a mapping in the mod's own category ({@code key.category.<categoryId>}). */
    public static KeyMapping create(String name, int defaultKey, String categoryId) {
        //? if >=1.21.9 {
        // A category may only be registered once, but a mod usually has several keys in it.
        KeyMapping.Category category = CATEGORIES.computeIfAbsent(categoryId,
                id -> KeyMapping.Category.register(Ids.of(id, "keys")));
        return new KeyMapping(name, keyboard(), defaultKey, category);
        //?} else {
        /*return new KeyMapping(name, keyboard(), defaultKey, "key.category." + categoryId);
        *///?}
    }

    /**
     * Creates a mapping in the vanilla Miscellaneous category. Needs no category registration,
     * which NeoForge 1.21.9+ would otherwise want through its own event.
     */
    public static KeyMapping createInMisc(String name, int defaultKey) {
        //? if >=1.21.9 {
        return new KeyMapping(name, keyboard(), defaultKey, KeyMapping.Category.MISC);
        //?} else {
        /*return new KeyMapping(name, keyboard(), defaultKey, "key.categories.misc");
        *///?}
    }

    /** The saved name of a keyboard key code, e.g. {@code key.keyboard.g}. */
    public static String keyboardKeyName(int key) {
        return keyboard().getOrCreate(key).getName();
    }

    /** The saved name of a mouse button as the running version numbers it. */
    public static String mouseKeyName(int button) {
        return InputConstants.Type.MOUSE.getOrCreate(button).getName();
    }

    private static InputConstants.Type keyboard() {
        //? if >=26.3 {
        return InputConstants.Type.KEYBOARD;
        //?} else {
        /*return InputConstants.Type.KEYSYM;
        *///?}
    }
}
