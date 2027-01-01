package net.kozibrodka.ww2.properties.plane;


import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.model.plane.ModelBF109_125;
import net.kozibrodka.ww2.properties.ContentEnum;
import net.kozibrodka.ww2.properties.NationEnum;
import net.kozibrodka.ww2.properties.Plane_properties;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class Properties_BF109 extends Plane_properties {
    public Properties_BF109() {
        /// Main
        longName = "BF109";
        name = "classic_BF109";
        przedmiot = mod_Vehicles.planeClassic_BF109;
        contentE = ContentEnum.CLASSIC;
        nationE = NationEnum.GERMANY;

        /// Size and Health
        planeWidth = 6.0F;
        planeHeight = 1.8F;
        MAX_HEALTH = 300;
        planeFuelAdd = 1800;

        /// Points and Visuals
        if (SdkEnvTool.isEnvClient()) {
            modelNew = new ModelBF109_125();
        }
        setPassengerSeats(

        );
        setTextures(
                "BF109"
        );
        setPlayerPos( // (x, y, z)
                tab(-40, 22, 0)
        );
        setBombs( // (x, y, z)
                tab(0, -200, 0)
        );
        alternatingFire = true; // Changing +- barrelZ every shot
        setBarrels( // (x, y, z)
                tab(330, 72, 25)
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
        numRocketSlots = 1;

        /// Combat
        planeShootDelay = 1;
        planeBombDelay = 15;
        planeRocketDelay = 10;

        /// Physics
        maxPropSpeed = 4.5F; // Maksymalny ciąg/prędkość śmigła  (+ engineType * 1.0D)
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
        recipelist[0] = "SSWMS";
        recipelist[1] = "TBCEP";
        recipelist[2] = "SSWMS";
        recipeItem[0] = new ItemStack(Item.DYE, 1, 8); /// "S" | symbol-dye
        recipeItem[1] = new ItemStack(ww2Parts.metalWing); /// "W" | wing
        recipeItem[2] = new ItemStack(ww2Parts.machinegun); /// "M" | machine-gun
        recipeItem[3] = new ItemStack(ww2Parts.metalTail); /// "T" | tail
        recipeItem[4] = new ItemStack(ww2Parts.bombBay); /// "B" | bomb-bay
        recipeItem[5] = new ItemStack(ww2Parts.metalCockpit); /// "C" | cockpit
        recipeItem[7] = new ItemStack(ww2Parts.metalPropeller); /// "P" | propeller
    }
}
