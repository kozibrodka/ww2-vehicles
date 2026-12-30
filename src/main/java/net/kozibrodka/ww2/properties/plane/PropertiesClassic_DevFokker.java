package net.kozibrodka.ww2.properties.plane;


import net.fabricmc.loader.api.FabricLoader;
import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.ww2.entity.SeatEnum;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.model.plane.ModelClassic_DevFokker;
import net.kozibrodka.ww2.model.plane.ModelFokker_125;
import net.kozibrodka.ww2.properties.ContentEnum;
import net.kozibrodka.ww2.properties.NationEnum;
import net.kozibrodka.ww2.properties.PassengerSeatData;
import net.kozibrodka.ww2.properties.Plane_properties;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class PropertiesClassic_DevFokker extends Plane_properties {
    public PropertiesClassic_DevFokker()
    {
        /// Main
        longName = "Fokker Dev Kozibrodka";
        name = "classic_DevFokker_unused";
        if(FabricLoader.getInstance().isDevelopmentEnvironment()) {
            przedmiot = mod_Vehicles.planeClassic_DevFokker;
        }
        contentE = ContentEnum.CLASSIC;
        nationE = NationEnum.DEV;

        /// Size and Health
        planeWidth = 3F;
        planeHeight = 1.8F;
        MAX_HEALTH = 600;
        planeFuelAdd = 1000;

        /// Points and Visuals
        if(SdkEnvTool.isEnvClient()) {
            modelNew = new ModelClassic_DevFokker();
        }
        setPassengerSeats(
                new PassengerSeatData(0,200, 37, 200, SeatEnum.PLANE),
                new PassengerSeatData(1,-200, 37, 200, SeatEnum.PLANE)
        );
        setTextures(
                "fokker/Fokker_lime"
        );
        setPlayerPos( // (x, y, z)
                tab(-37, 28, 0)
        );
        setBombs( // (x, y, z)
                tab(300, -110, 300)
        );
        alternatingFire = true; // Changing +- barrelZ every shot
        setBarrels( // (x, y, z)
                tab(300, -56,200), /// niezależne od modelPivotY - bo to zwykły onUse SdkItem
                tab(300, -56,-200)
        );
        setPropellers( // (x, y, z)
                tab(181, 63,0),
                tab(181, 63,188),
                tab(181, 63,-188)
        );
        setRenderOffsets(
                tab(0F, 0.625F, 0F, 0.9F)
        );
        setRenderScale( // (x, y, z) 1.0F = default
                tab(-1.0F, -1.0F, 1.0F)
        );

        /// Sound
        startSound = "ww2:propstart";
        startSoundLength = 20;
        propSound = "ww2:propsound";
        propSoundLength = 30;
        shootSound = "ww2:bullet";
        bombSound = "ww2:bomb";

        /// Inventory
        numCargoSlots = 0;
        numBulletSlots = 5;
        numBombSlots = 5;
        numRocketSlots = 5;

        /// Combat
        planeShootDelay = 4;
        planeRocketDelay = 8;
        planeBombDelay = 60;

        /// Physics
        maxPropSpeed = 2.0F; ///todo opisać przed planesami (bo aż 6x)
        takeOffSpeed = 2.0F;
        turnLeftModifier = 4.0D;
        turnRightModifier = 4.0D;
        lookUpModifier = 1.0D;
        lookDownModifier = 1.0D;
        acceleration = 3.0D;
        decceleration = 2.0D;
        sloped = false;
        slopedPitch = 0;
        maxHeight = 128; // Max wysokość LOTU (sufit)

        /// Crafting
        recipelist[0] = "SSWMS";
        recipelist[1] = "T CEP";
        recipelist[2] = "SSWMS";
        recipeItem[0] = new ItemStack(Item.DYE, 1, 10); /// "S" | symbol-dye
        recipeItem[1] = new ItemStack(ww2Parts.triplaneWing); /// "W" | wing
        recipeItem[2] = new ItemStack(ww2Parts.machinegun); /// "M" | machine-gun
        recipeItem[3] = new ItemStack(ww2Parts.woodenTail); /// "T" | tail
        recipeItem[5] = new ItemStack(ww2Parts.woodenCockpit); /// "C" | cockpit
        recipeItem[7] = new ItemStack(ww2Parts.woodenPropeller); /// "P" | propeller
    }

}
