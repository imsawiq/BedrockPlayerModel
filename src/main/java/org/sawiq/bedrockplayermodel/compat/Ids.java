package org.sawiq.bedrockplayermodel.compat;

//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}

/** {@code ResourceLocation} was renamed {@code Identifier} in 1.21.11. */
public final class Ids {
    private Ids() {
    }

    //? if >=1.21.11 {
    public static Identifier of(String namespace, String path) {
        return Identifier.fromNamespaceAndPath(namespace, path);
    }
    //?} else {
    /*public static ResourceLocation of(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, path);
    }
    *///?}
}
