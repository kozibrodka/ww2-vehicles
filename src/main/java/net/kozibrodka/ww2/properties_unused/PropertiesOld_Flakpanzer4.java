package net.kozibrodka.ww2.properties_unused;

import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.model_unused.ModelFlakpanzer4_Old;
import net.kozibrodka.ww2.properties.Tank_properties;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class PropertiesOld_Flakpanzer4 extends Tank_properties {

    public PropertiesOld_Flakpanzer4() {
        name = "old_Flakpanzer4";
        longName = "Flakpanzer IV";
        texture = "SkinPanzer4.png";
        if(SdkEnvTool.isEnvClient()) {
            model = new ModelFlakpanzer4_Old();
        }
        SOUND_RIDING = "ww2:engine";
        shootSound = "ww2:flak";
        SOUND_LOOP_TIME_MAX = 20;
        przedmiot = mod_Vehicles.vehicleOld_Flakpanzer4;
        gunMachineGun = new ItemStack(ww2Parts.itemGunMachineGun);

        MAX_HEALTH = 300;
        hasTurret = true;
        hasGuns = true;
        antiAircraft = true;
        vehicleFuelAdd = 1000;
        vehicleShootDelay = 5;
        vehicleShellDelay = 5;
        numCargoSlots = 5;
        numBulletSlots = 5;
        numShellSlots = 5;
        gunFlakRange = 20;
        autoWidth = 2.5F;
        autoHeight = 2.5F;
        standingOko = 0.625F;

        playerXOffset = 0;
        playerYOffset = 19;
        playerZOffset = 0;;
        barrelLength = 55;
        barrelX = -48;
        barrelY = 2;
        barrelZ = -8;
        gunYawMin = -180;
        gunYawMax = 180;
        topViewLimit = -90;
        bottomViewLimit = -10; //-10

        MAX_SPEED = 0.15D;
        TURN_SPEED_STOPPED = 2D;
        TURN_SPEED_FULL = 2D;
        ACCEL_FORWARD_STOPPED = 0.008D;
        ACCEL_FORWARD_FULL = 0.002D;
        ACCEL_BACKWARD_STOPPED = 0.002D;
        ACCEL_BACKWARD_FULL = 0.0005D;
        ACCEL_BRAKE = 0.04D;
        FALL_SPEED = 0.06D;
        ROTATION_PITCH_DELTA_MAX = 10D;
        SPEED_MULT_WATER = 0.85D;
        SPEED_MULT_UNMOUNTED = 0.3D;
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
//        item_turret =  new ItemStack(ww2Parts.gunShield.id, 1, 0);
//        item_cannon =  new ItemStack(ww2Parts.tankBarrel.id, 1, 0);
//        dyeColor = new ItemStack(Item.DYE.id, 1, 8);
//        itemlist1 = "QWE";
//        itemlist2 = "ASD";
//        itemlist3 = " X ";
//        itemlist4 = " X ";
    }
}
