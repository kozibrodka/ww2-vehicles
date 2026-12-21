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
        longName = "Fokker Dev Kozibrodka";
        name = "DevFokker";
        texture = "fokker/Fokker_green"; //Fokker
        if(SdkEnvTool.isEnvClient()) {
            modelNew = new ModelClassic_DevFokker();
        }
        if(FabricLoader.getInstance().isDevelopmentEnvironment()) {
            przedmiot = mod_Vehicles.planeClassic_DevFokker;
        }
        planeWidth = 3F;
        planeHeight = 1.8F;
        MAX_HEALTH = 600;
        sloped = false;
        slopedPitch = 0;
        contentE = ContentEnum.CLASSIC;
        nationE = NationEnum.DEV;

        numPassengers = 2;
        passengerSeats = new PassengerSeatData[numPassengers];
        passengerSeats[0] = new PassengerSeatData(0,200, 37, 200, SeatEnum.PLANE); /// Przód(x), Prawo(z) = wartość na plus
        passengerSeats[1] = new PassengerSeatData(1,-200, 37, 200, SeatEnum.PLANE);

        planeShootDelay = 4;
        planeRocketDelay = 8;
        numBarrels = 2;
        barrelX = new double[numBarrels];
        barrelY = new double[numBarrels];
        barrelZ = new double[numBarrels];
        barrelX[0] = 300  /100.0D;
        barrelY[0] = -56   /100.0D;
        barrelZ[0] = 200    /100.0D;
        barrelX[1] = 300  /100.0D;
        barrelY[1] = -56   /100.0D;
        barrelZ[1] = -200    /100.0D;

        bombXOffset = 300;
        bombYOffset = -200;
        bombZOffset = 300;

        numPropellers = 3; /// modelNew.propellerModels.length;
        propellerX = new int[numPropellers];
        propellerY = new int[numPropellers];
        propellerZ = new int[numPropellers];
        propellerX[0] = -29;  /// - wypycha w przód, + w tył. (classic_plane)
        propellerY[0] = 0; // najbliżej -0.275F , po dzieleniu przez 16. -4
        propellerZ[0] = 0; //og 0
        propellerX[1] = -29;
        propellerY[1] = 0;
        propellerZ[1] = 30;
        propellerX[2] = -29;
        propellerY[2] = 0;
        propellerZ[2] = -30;

        //todo kwestia przesunięcia o renderOffset - raczej w kodzie jedynie dla Propellera - bo logika modelu Stara.
        /// poza tym ustawić ręcznie wartośći od nowa - bo i tak są niedokładne bo nie robiłem Debuga z zatrzymaniem kul...

        //todo tablice, init w PlaneTYpe żeby tutaj nie musiec tworzyć 3x. tutaj samo wypełnienie danych.

        planeBombDelay = 60; //999 ? po co?

        numCargoSlots = 0;
        numBulletSlots = 5;
        numBombSlots = 5; /// og 0
        numRocketSlots = 5;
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
        playerXOffset = -37; /// Przód(x), Prawo(z) = wartość na plus 6
        playerYOffset = -62; // og 2,  dodałem 4 bo - .275F
        playerZOffset = 0;

        renderXoffset = 0F;
//        renderYoffset = -0.09F;
        renderYoffset = -0.275F; //TODO -0.275F przesunięcie (przy wysokości 1.8 i wcześniejszym eyeHeight == 0.625)
        renderZoffset = 0F;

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
