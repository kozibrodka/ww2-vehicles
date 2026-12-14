package net.kozibrodka.ww2.properties_plane;


import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.model_plane.ModelFokker_125;
import net.kozibrodka.ww2.properties.Plane_properties;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class Properties_Fokker extends Plane_properties {
    public Properties_Fokker()
    {
        longName = "Fokker Dr.1";
        name = "Fokker";
        texture = "Fokker";
        modelNew = new ModelFokker_125();
        przedmiot = mod_Vehicles.Fokker;
        maxPropSpeed = 2.0F;
        takeOffSpeed = 2.0F;
        barrelX = -48;
        barrelY = -9;
        barrelZ = 3;
        bombXOffset = 0;
        bombYOffset = 16;
        bombZOffset = 0;
        propellerX = -29;
        propellerY = 0;
        propellerZ = 0;
        hasGuns = true;
        hasBombs = false;
        planeShootDelay = 4;
        planeBombDelay = 999;
        numCargoSlots = 0;
        numBulletSlots = 5;
        numBombSlots = 0;
        numRocketSlots = 2;
        planeHealth = 600;
        turnLeftModifier = 4.0D;
        turnRightModifier = 4.0D;
        lookUpModifier = 1.0D;
        lookDownModifier = 1.0D;
        acceleration = 3.0D;
        decceleration = 2.0D;
        maxHeight = 115;
        startSound = "planes:propstart";
        startSoundLength = 20;
        propSound = "planes:propsound";
        propSoundLength = 30;
        shootSound = "planes:bullet";
        bombSound = "planes:bomb";
        playerYOffset = -0.3D;
        numPassengers = 0;
        if(numPassengers > 0)
        {
            seatsX = new int[numPassengers];
            seatsY = new int[numPassengers];
            seatsZ = new int[numPassengers];
        }
        passengerL = 0;
        if(passengerL > 0)
        {
            seatsX[passengerL] = 0;
            seatsY[passengerL] = 0;
            seatsZ[passengerL] = 0;
        }

        item_propeller =  new ItemStack(ww2Parts.woodenPropeller.id, 1, 0);
        item_cockpit =  new ItemStack(ww2Parts.woodenCockpit.id, 1, 0);
        item_wings = new ItemStack(ww2Parts.triplaneWing.id,1,0);
        item_guns =  new ItemStack(ww2Parts.machinegun.id, 1, 0);
        item_tail =  new ItemStack(ww2Parts.woodenTail.id, 1, 0);
        item_bay =  new ItemStack(Item.EGG.id, 1, 0);
        dyeColor = 1;
        itemlist1 = "DDWGD";
        itemlist2 = "T CEP";
        itemlist3 = "DDWGD";
        planeFuelAdd = 1000;

        sloped = false;
        oldClassic = true;
        standingOko = 0.625F;
        planeWidth = 6F;
        planeHeight = 1.8F;
        playerYOffset = -2.0D;
    }

}
