package net.kozibrodka.ww2.properties.plane;


import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.model.plane.ModelFokker_125;
import net.kozibrodka.ww2.properties.ContentEnum;
import net.kozibrodka.ww2.properties.NationEnum;
import net.kozibrodka.ww2.properties.Plane_properties;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class Properties_Fokker extends Plane_properties {
    public Properties_Fokker()
    {
        longName = "Fokker Dr.1";
        name = "Fokker";
        texture = "Fokker"; //Fokker
        if(SdkEnvTool.isEnvClient()) {
            modelNew = new ModelFokker_125();
        }
        przedmiot = mod_Vehicles.Fokker;
        planeWidth = 3F;
        planeHeight = 1.8F;
        MAX_HEALTH = 600;
        sloped = false;
        slopedPitch = 0;
        contentE = ContentEnum.CLASSIC;
        nationE = NationEnum.GERMANY;

//        barrelX = -48;
//        barrelY = -9;
//        barrelZ = 3;
        alternatingFire = true;
        numBarrels = 1;
        barrelX = new double[numBarrels];
        barrelY = new double[numBarrels];
        barrelZ = new double[numBarrels];
        barrelX[0] = -300  /100.0D;
        barrelY[0] = -56   /100.0D;
        barrelZ[0] = 19    /100.0D;

        bombXOffset = 0;
        bombYOffset = 16;
        bombZOffset = 0;

        numPropellers = 1; /// modelNew.propellerModels.length;
        propellerX = new int[numPropellers];
        propellerY = new int[numPropellers];
        propellerZ = new int[numPropellers];
        propellerX[0] = -29;  /// - wypycha w przód, + w tył. (classic_plane)
        propellerY[0] = 0;
        propellerZ[0] = 0;

        //todo kwestia przesunięcia o renderOffset - raczej w kodzie jedynie dla Propellera - bo logika modelu Stara.
        /// poza tym ustawić ręcznie wartośći od nowa - bo i tak są niedokładne bo nie robiłem Debuga z zatrzymaniem kul...

        planeShootDelay = 4;
        planeBombDelay = 999; //999 ? po co?

        numCargoSlots = 0;
        numBulletSlots = 5;
        numBombSlots = 0;
        numRocketSlots = 2;
        planeFuelAdd = 1000;

        maxPropSpeed = 2.0F;
        takeOffSpeed = 2.0F;
        turnLeftModifier = 4.0D;
        turnRightModifier = 4.0D;
        lookUpModifier = 1.0D;
        lookDownModifier = 1.0D;
        acceleration = 3.0D;
        decceleration = 2.0D;
        maxHeight = 115;

        startSound = "ww2:propstart";
        startSoundLength = 20;
        propSound = "ww2:propsound";
        propSoundLength = 30;
        shootSound = "ww2:bullet";
        bombSound = "ww2:bomb";

//        playerYOffset = -0.3D;
        playerXOffset = 0;
        playerYOffset = 10; // og 2,  dodałem 4 bo - .275F ///-6
        playerZOffset = 0;

        numPassengers = 0;

        renderXoffset = 0F;
        renderYoffset = -0.275F; //TODO -0.275F przesunięcie (przy wysokości 1.8 i wcześniejszym eyeHeight == 0.625)
        renderZoffset = 0F;

        recipelist[0] = "SSWMS";
        recipelist[1] = "T CEP";
        recipelist[2] = "SSWMS";
        recipeItem[0] = new ItemStack(Item.DYE, 1, 1); /// "S" | symbol-dye
        recipeItem[1] = new ItemStack(ww2Parts.triplaneWing); /// "W" | wing
        recipeItem[2] = new ItemStack(ww2Parts.machinegun); /// "M" | machine-gun
        recipeItem[3] = new ItemStack(ww2Parts.woodenTail); /// "T" | tail
        recipeItem[5] = new ItemStack(ww2Parts.woodenCockpit); /// "C" | cockpit
        recipeItem[7] = new ItemStack(ww2Parts.woodenPropeller); /// "P" | propeller


    }

}
