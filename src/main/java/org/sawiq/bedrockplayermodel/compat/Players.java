package org.sawiq.bedrockplayermodel.compat;

import net.minecraft.client.multiplayer.PlayerInfo;

import java.util.UUID;

/** Authlib's {@code GameProfile} became a record (accessors without "get") in 1.21.9. */
public final class Players {
    private Players() {
    }

    public static String name(PlayerInfo info) {
        //? if >=1.21.9 {
        return info.getProfile().name();
        //?} else {
        /*return info.getProfile().getName();
        *///?}
    }

    public static UUID uuid(PlayerInfo info) {
        //? if >=1.21.9 {
        return info.getProfile().id();
        //?} else {
        /*return info.getProfile().getId();
        *///?}
    }
}
