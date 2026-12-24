package net.kozibrodka.ww2.properties.tank;

import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.model.tank.ModelPanzer_Classic;
import net.kozibrodka.ww2.properties.LandVehicle_properties;
import net.kozibrodka.ww2.properties.Tank_properties;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class PropertiesClassic_Panzer extends LandVehicle_properties {

    public PropertiesClassic_Panzer() {
        name = "classic_Panzer";
        longName = "Panzer";
        texture = "Panzer.png";
        if(SdkEnvTool.isEnvClient()) {
            model_tank = new ModelPanzer_Classic();
        }
        SOUND_RIDING = "ww2:engine";
        shootSound = "ww2:tankshell";
        SOUND_LOOP_TIME_MAX = 20;
        przedmiot = mod_Vehicles.vehicleClassic_Panzer;
        gunMachineGun = new ItemStack(ww2Parts.itemGunMachineGun);
        vehEnum = VehEnum.TANK;

        MAX_HEALTH = 500;
        hasTurret = true;
        hasGuns = true;
        vehicleFuelAdd = 1000;
        vehicleShootDelay = 2;
        vehicleShellDelay = 110;
        numCargoSlots = 5;
        numBulletSlots = 5;
        numShellSlots = 5;
        autoWidth = 2.5F;
        autoHeight = 3.0F;

        playerXOffset = 30;
        playerYOffset = 35;
        playerZOffset = 30;
        barrelLength = 75;
        barrelX = -28;
        barrelY = 5;
        barrelZ = -10;
        gunYawMin = -180;
        gunYawMax = 180;
        topViewLimit = 45;
        bottomViewLimit = -10;
        turretPitchSpeed = 2.5F;
        turretYawSpeed = 5.5F;

        cannonDamage = 12; //toodo wszystko
        cannonVehicleDamage = 10;
        cannonPenetration = 0.0F;
        cannonMuzzleVelocity = 3.0F;
        cannonSpread = 1.0F;
        cannonBulletDrop = 0.005F; //0.005F;
        cannonExploPower = 3.0F;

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
        TURN_SPEED_RENDER_MULT = 1D;
        COLLISION_SPEED_MIN = 0.2D;
        COLLISION_DAMAGE_ENTITY = 30;
        COLLISION_DAMAGE_SELF = 10;
        COLLISION_DAMAGE = true;
        COLLISION_FLIGHT_ENTITY = true;

//        item_track =  new ItemStack(ww2Parts.trackPiece.id, 1, 0);
//        item_body =  new ItemStack(ww2Parts.lightTankBody.id, 1, 0);
//        item_mg =  new ItemStack(ww2Parts.machinegun.id, 1, 0);
//        item_turret =  new ItemStack(ww2Parts.lightTankTurret.id, 1, 0);
//        item_cannon =  new ItemStack(Item.EGG.id, 1, 0);
//        dyeColor = new ItemStack(Item.DYE.id, 1, 8);
//        itemlist1 = "QW ";
//        itemlist2 = "ASD";
//        itemlist3 = " X ";
//        itemlist4 = " X ";

        recipelist[0] = "QW ";
        recipelist[1] = "ASD";
        recipelist[2] = " C ";
        recipelist[3] = " C ";
        recipeItem[0] = new ItemStack(ww2Parts.machinegun); /// "Q" | body-gun
        recipeItem[1] = new ItemStack(ww2Parts.lightTankTurret); /// "W" | turret
        recipeItem[4] = new ItemStack(ww2Parts.lightTankBody); /// "S" | body
        recipeItem[5] = new ItemStack(Item.DYE, 1, 8); /// "D" | symbol
        recipeItem[7] = new ItemStack(ww2Parts.caterpillarTrack); /// "C" | track

    }
}
