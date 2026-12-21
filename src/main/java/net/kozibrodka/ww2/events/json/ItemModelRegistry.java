package net.kozibrodka.ww2.events.json;

import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.modificationstation.stationapi.api.util.Identifier;

public class ItemModelRegistry {

    public static void registerJsonVehicleIcons(Identifier itemIdentifier, Identifier texture){
        if (SdkEnvTool.isEnvServ()) {
            return;
        }
        /// ItemModels
        JsonOverrideRegistry.registerItemModelOverride(itemIdentifier, itemGeneratedTemplate);
        JsonOverrideRegistry.registerItemModelTextureOverride(itemIdentifier, "layer0", texture);

    }

    public static final String itemGeneratedTemplate = ("""
        {
          "parent": "item/generated",
          "textures": {
          }
        }"""
    );



}
