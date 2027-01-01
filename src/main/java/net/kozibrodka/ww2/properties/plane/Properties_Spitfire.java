package net.kozibrodka.ww2.properties.plane;


import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.model.plane.ModelSpitfire_125;
import net.kozibrodka.ww2.properties.ContentEnum;
import net.kozibrodka.ww2.properties.NationEnum;
import net.kozibrodka.ww2.properties.Plane_properties;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class Properties_Spitfire extends Plane_properties {
    public Properties_Spitfire()
    {
        /// Main
        longName = "Spitfire";
        name = "classic_Spitfire";
        przedmiot = mod_Vehicles.planeClassic_Spitfire;
        contentE = ContentEnum.CLASSIC;
        nationE = NationEnum.BRITAIN;

        /// Size and Health
        planeWidth = 6.0F;
        planeHeight = 1.8F;
        MAX_HEALTH = 350;
        planeFuelAdd = 1900;

        /// Points and Visuals
        if(SdkEnvTool.isEnvClient()) {
            modelNew = new ModelSpitfire_125();
        }
        setPassengerSeats(

        );
        setTextures(
                "Spitfire"
        );
        setPlayerPos( // (x, y, z)
                tab(-40, 22, 0)
        );
        setBombs( // (x, y, z)
                tab(0, -200, 0)
        );
        /// BALANS JEDYNY, alternatingFire = false, zamiast tego dwie lufy
        alternatingFire = false; // Changing +- barrelZ every shot
        setBarrels( // (x, y, z)
                tab(235, 42, 275),
                tab(235, 42, -275)
        );
        setPropellers( //     (x, y, z)
                tab(335, 77, 0)
        );
        setRenderOffsets(
                tab(0F, 0.75F, 0F, 0.9F)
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
        numBombSlots = 3;
        numRocketSlots = 4;

        /// Combat
        planeShootDelay = 5;
        planeBombDelay = 15;
        planeRocketDelay = 8;

        /// Physics
        maxPropSpeed = 4.0F; // Maksymalny ciąg/prędkość śmigła  (+ engineType * 1.0D)
        takeOffSpeed = 3.0F; // miminalna prędkość gdzie (lookUp/Down) jest odblokowane : można oderwać się od ziemi
        turnLeftModifier = 4.0D; // mnożnik siły skrętu w lewo (oraz przechylenia roll) : (im wolniej lecę powyżej takeOffSpeed, tym mocniej działa)
        turnRightModifier = 4.0D; // mnożnik siły skrętu w prawo (oraz przechylenia roll) : (im wolniej lecę powyżej takeOffSpeed, tym mocniej działa)
        lookUpModifier = 2.0D; // mnożnik siły PODNOSZENIA dziobu. Rośnie liniowo wraz z prędkością powyżej "takeOffSpeed"
        lookDownModifier = 2.0D; // mnożnik siły OPUSZCZANIA dziobu. Rośnie liniowo wraz z prędkością powyżej "takeOffSpeed"
        acceleration = 3.0D; // Szybkość rozpędzania śmigła przy trzymaniu gazu
        decceleration = 3.0D; // Szybkość hamowania śmigła przy trzymaniu wstecznego, oraz bezwładnego zwalniania
        sloped = false;
        slopedPitch = 0;
        maxHeight = 125; // Max wysokość LOTU (sufit)

        /// Crafting
        recipelist[0] = "SSW S";
        recipelist[1] = "TBCEP";
        recipelist[2] = "SSW S";
        recipeItem[0] = new ItemStack(Item.DYE, 1, 2); /// "S" | symbol-dye
        recipeItem[1] = new ItemStack(ww2Parts.metalWingMG); /// "W" | wing
        recipeItem[3] = new ItemStack(ww2Parts.metalTail); /// "T" | tail
        recipeItem[4] = new ItemStack(ww2Parts.bombBay); /// "B" | bomb-bay
        recipeItem[5] = new ItemStack(ww2Parts.metalCockpit); /// "C" | cockpit
        recipeItem[7] = new ItemStack(ww2Parts.metalPropeller); /// "P" | propeller
    }

}
