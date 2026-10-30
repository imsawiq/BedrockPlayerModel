package org.sawiq.bedrockplayermodel.config;

import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

/**
 * User settings, persisted as JSON. Field names are the file format and match older releases,
 * so existing configs keep working.
 */
public final class BedrockModelConfig {
    public static final float MAX_ARM_OFFSET = 5.0F;

    public boolean enableSlimArmsOffset = true;
    /** How many model pixels slim arms are lowered by. */
    public float armOffsetValue = 1.2F;
    /** Player names that keep the vanilla Java arm position; compared case-insensitively. */
    public Set<String> excludedPlayers = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

    public boolean isExcluded(String playerName) {
        return playerName != null && excludedPlayers.contains(playerName);
    }

    /** Returns true if the player is excluded after the call. */
    public boolean toggleExcluded(String playerName) {
        if (excludedPlayers.remove(playerName)) {
            return false;
        }
        excludedPlayers.add(playerName.trim());
        return true;
    }

    /** Repairs values a hand-edited or older file could have broken. */
    void sanitize() {
        if (!Float.isFinite(armOffsetValue)) {
            armOffsetValue = 1.2F;
        }
        armOffsetValue = Math.clamp(armOffsetValue, 0.0F, MAX_ARM_OFFSET);

        // Gson fills the field with a plain, case-sensitive set; rebuild it with our comparator.
        Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        if (excludedPlayers != null) {
            excludedPlayers.stream()
                    .filter(name -> name != null && !name.isBlank())
                    .map(String::trim)
                    .forEach(names::add);
        }
        excludedPlayers = names;
    }

    public String formattedOffset() {
        return String.format(Locale.ROOT, "%.1f", armOffsetValue);
    }
}
