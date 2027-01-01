package net.kozibrodka.ww2.properties.plane;


import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.ww2.entity.SeatEnum;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.model.plane.ModelTwoSeaterBiplane_125;
import net.kozibrodka.ww2.properties.ContentEnum;
import net.kozibrodka.ww2.properties.NationEnum;
import net.kozibrodka.ww2.properties.PassengerSeatData;
import net.kozibrodka.ww2.properties.Plane_properties;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class Properties_TwoSeaterBiplane extends Plane_properties {
    public Properties_TwoSeaterBiplane()
    {
        /// Main
        longName = "Two Seater Biplane";
        name = "classic_TwoSeaterBiplane";
        przedmiot = mod_Vehicles.planeClassic_TwoSeaterBiplane;
        contentE = ContentEnum.CLASSIC;
        nationE = NationEnum.NONE;

        /// Size and Health
        planeWidth = 3F;
        planeHeight = 1.8F;
        MAX_HEALTH = 140;
        planeFuelAdd = 2200;

        /// Points and Visuals
        if(SdkEnvTool.isEnvClient()) {
            modelNew = new ModelTwoSeaterBiplane_125();
        }
        setPassengerSeats(
                new PassengerSeatData(0,-180, -0, 0, SeatEnum.PLANE)
        );
        setTextures(
                "TwoSeaterBiplane"
        );
        setPlayerPos( // (x, y, z)
                tab(-20, -25, 0)
        );
        setBombs( // (x, y, z)
                tab(0, 100, 0)
        );
        alternatingFire = true; // Changing +- barrelZ every shot
        setBarrels( // (x, y, z)
                tab(300, -56, -19)
        );
        setPropellers( //     (x, y, z)
                tab(88, 63, 0)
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
        numCargoSlots = 5;
        numBulletSlots = 0;
        numBombSlots = 0;
        numRocketSlots = 0;

        /// Combat
        planeShootDelay = 999;
        planeBombDelay = 999;
        planeRocketDelay = 10;

        /// Physics
        maxPropSpeed = 0.5F; // Maksymalny ciąg/prędkość śmigła  (+ engineType * 1.0D)
        takeOffSpeed = 1.0F; // miminalna prędkość gdzie (lookUp/Down) jest odblokowane : można oderwać się od ziemi
        turnLeftModifier = 4.0D; // mnożnik siły skrętu w lewo (oraz przechylenia roll) : (im wolniej lecę powyżej takeOffSpeed, tym mocniej działa)
        turnRightModifier = 4.0D; // mnożnik siły skrętu w prawo (oraz przechylenia roll) : (im wolniej lecę powyżej takeOffSpeed, tym mocniej działa)
        lookUpModifier = 1.0D; // mnożnik siły PODNOSZENIA dziobu. Rośnie liniowo wraz z prędkością powyżej "takeOffSpeed"
        lookDownModifier = 1.0D; // mnożnik siły OPUSZCZANIA dziobu. Rośnie liniowo wraz z prędkością powyżej "takeOffSpeed"
        acceleration = 1.0D; // Szybkość rozpędzania śmigła przy trzymaniu gazu
        decceleration = 1.0D; // Szybkość hamowania śmigła przy trzymaniu wstecznego, oraz bezwładnego zwalniania
        sloped = false;
        slopedPitch = 0;
        maxHeight = 115; // Max wysokość LOTU (sufit)

        /// Crafting
        recipelist[0] = "  W  ";
        recipelist[1] = "TBCEP";
        recipelist[2] = "  W  ";
        recipeItem[1] = new ItemStack(ww2Parts.biplaneWing); /// "W" | wing
        recipeItem[3] = new ItemStack(ww2Parts.woodenTail); /// "T" | tail
        recipeItem[4] = new ItemStack(ww2Parts.vehicleSeat); /// "B" | bomb-bay
        recipeItem[5] = new ItemStack(ww2Parts.woodenCockpit); /// "C" | cockpit
        recipeItem[7] = new ItemStack(ww2Parts.woodenPropeller); /// "P" | propeller
    }

}
