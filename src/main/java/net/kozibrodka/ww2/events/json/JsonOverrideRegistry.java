package net.kozibrodka.ww2.events.json;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.modificationstation.stationapi.api.util.Identifier;

@Environment(EnvType.CLIENT)
public class JsonOverrideRegistry {

    public static final Object2ObjectOpenHashMap<Identifier, String> modelOverrides = new Object2ObjectOpenHashMap<>();
    public static final Object2ObjectOpenHashMap<Identifier, Object2ObjectOpenHashMap<String, Identifier>> modelTextureOverrides = new Object2ObjectOpenHashMap<>();


    // Item Model Override
    public static void registerItemModelOverride(Identifier itemIdentifier, String model) {
        Identifier identifier = Identifier.of(itemIdentifier.namespace + ":item/" + itemIdentifier.path + "#inventory");
        modelOverrides.put(identifier, model);
    }

    public static void registerItemModelOverride(String  itemIdentifier, String model) {
        registerItemModelOverride(Identifier.of(itemIdentifier), model);
    }

    // Item Model Texture Override
    public static void registerItemModelTextureOverride(Identifier itemIdentifier, String texture, Identifier textureIdentifier) {
        Identifier identifier = Identifier.of(itemIdentifier.namespace + ":item/" + itemIdentifier.path + "#inventory");

        Object2ObjectOpenHashMap<String, Identifier> modelTextures = modelTextureOverrides.computeIfAbsent(identifier, (id) -> new Object2ObjectOpenHashMap<>());
        modelTextures.put(texture, textureIdentifier);
    }

    public static void registerItemModelTextureOverride(String itemIdentifier, String texture, Identifier textureIdentifier) {
        registerItemModelTextureOverride(Identifier.of(itemIdentifier), texture, textureIdentifier);
    }
}
