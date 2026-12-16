package net.kozibrodka.ww2.properties_unused;

import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.model_unused.ModelM41_Old;
import net.kozibrodka.ww2.properties.Tank_properties;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class PropertiesOld_M41 extends Tank_properties {

    public PropertiesOld_M41() {
        name = "old_M41";
        longName = "M4 Sherman";
        texture = "SkinM41.png";
        if(SdkEnvTool.isEnvClient()) {
            model = new ModelM41_Old();
        }
        SOUND_RIDING = "ww2:engine";
        shootSound = "ww2:tankshell";
        SOUND_LOOP_TIME_MAX = 20;
        przedmiot = mod_Vehicles.vehicleOld_M41;
        gunMachineGun = new ItemStack(ww2Parts.itemGunMachineGun);

        MAX_HEALTH = 500;
        hasTurret = true;
        hasGuns = true;
        vehicleFuelAdd = 1000;
        vehicleShootDelay = 3;
        vehicleShellDelay = 90; //110
        numCargoSlots = 5;
        numBulletSlots = 5;
        numShellSlots = 5;
        autoWidth = 2.5F;
        autoHeight = 2.5F;
        standingOko = 2.25F; // test old 0.625F

        playerXOffset = 0;
        playerYOffset = 19;
        playerZOffset = 0;;
        barrelLength = 70;
        barrelX = -48;
        barrelY = 0;
        barrelZ = -6;
        gunYawMin = -180;
        gunYawMax = 180;
        topViewLimit = -45;
        bottomViewLimit = 10;

        MAX_SPEED = 0.15D;
        TURN_SPEED_STOPPED = 3.5D;
        TURN_SPEED_FULL = 2D;
        ACCEL_FORWARD_STOPPED = 0.005D;
        ACCEL_FORWARD_FULL = 0.001D;
        ACCEL_BACKWARD_STOPPED = 0.002D;
        ACCEL_BACKWARD_FULL = 0.0005D;
        ACCEL_BRAKE = 0.04D;
        FALL_SPEED = 0.06D;
        ROTATION_PITCH_DELTA_MAX = 10D;
        SPEED_MULT_WATER = 0.85D;
        SPEED_MULT_UNMOUNTED = 0.13D; //0.95
        SPEED_MULT_DECEL = 0.95D;
        STOP_SPEED = 0.01D;
        TURN_SPEED_RENDER_MULT = 2D;
        COLLISION_SPEED_MIN = 0.1D;
        COLLISION_DAMAGE_ENTITY = 30;
        COLLISION_DAMAGE_SELF = 10;
        COLLISION_DAMAGE = true;
        COLLISION_FLIGHT_ENTITY = true;

//        item_track =  new ItemStack(ww2Parts.trackPiece.id, 1, 0);
//        item_body =  new ItemStack(ww2Parts.mediumTankBody.id, 1, 0);
//        item_mg =  new ItemStack(ww2Parts.machinegun.id, 1, 0);
//        item_turret =  new ItemStack(ww2Parts.mediumTankTurret.id, 1, 0);
//        item_cannon =  new ItemStack(Item.EGG.id, 1, 0);
//        dyeColor = new ItemStack(Item.DYE.id, 1, 2);
//        itemlist1 = "QW ";
//        itemlist2 = "ASD";
//        itemlist3 = " X ";
//        itemlist4 = " X ";
    }
}
