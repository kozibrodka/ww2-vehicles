package net.kozibrodka.ww2.properties.tank;

import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.model.tank.ModelSherman_Classic;
import net.kozibrodka.ww2.properties.LandVehicle_properties;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class PropertiesClassic_Sherman extends LandVehicle_properties {

    /// Chyba jedynie ta klasa ma w miare uporządkowane propsy - czołg niemiecki na pewno nie ma.
    public PropertiesClassic_Sherman() {
        name = "classic_Sherman";
        longName = "Sherman";
        texture = "Sherman.png";
        if(SdkEnvTool.isEnvClient()) {
            model_tank = new ModelSherman_Classic();
        }
        SOUND_RIDING = "ww2:engine";
        SOUND_LOOP_TIME_MAX = 20;
        przedmiot = mod_Vehicles.vehicleClassic_Sherman;
        gunMachineGun = new ItemStack(ww2Parts.itemGunMachineGun);
        vehEnum = VehEnum.TANK;

        MAX_HEALTH = 500;
        hasTurret = true;
        hasGuns = true;
        vehicleFuelAdd = 1000;
        vehicleShootDelay = 3;
        numCargoSlots = 5;
        numBulletSlots = 5;
        numShellSlots = 5;
        autoWidth = 2.5F;
        autoHeight = 3.0F;

        setPlayerPos( // (x, y, z)
                tab(50, 213, 38)
        );

        setCannonPos( // (x, y, z, lenght)
                tab(94, 263, 0, 406)
        );

        setMGBarrelPos( // (x, y, z)
                tab(175, 31, 63) /// niezależne od box.minY aktualnie (bo zwykły strzał ala useItem)
        );

        setRenderOffsets( // (x, y, z) - float
                tab(0F, -autoHeight/2.0F, 0F)
        );

//        playerXOffset = 50;
//        playerYOffset = 63;
//        playerZOffset = 38;
//        barrelLength = 406;
//        barrelPivotXOffset = 94;
//        barrelPivotYOffset = 113;
//        barrelPivotZOffset = 0;
//        mgBarrelX = 175;
//        mgBarrelY = 31; //5
//        mgBarrelZ = 63;
        gunYawMin = -180;
        gunYawMax = 180;
        topViewLimit = 45;
        bottomViewLimit = -2; //TODO
        turretPitchSpeed = 0.5F; //TODO
        turretYawSpeed = 1.5F; //TODO (1.0F)

        vehicleShellDelay = 10; //85
        cannonDamage = 10; //toodo wszystko
        cannonVehicleDamage = 100;
        cannonPenetration = 3.5F;
        cannonMuzzleVelocity = 3.0F;
        cannonSpread = 1.0F;
        cannonBulletDrop = 0.005F; //0.005F;
        cannonExploPower = 3.0F;
        cannonShootSound = "ww2:tankshell";

        MAX_SPEED = 0.15D; //TODO
//        TURN_SPEED_STOPPED = 3.5D;
        TURN_SPEED_STOPPED = 1.5D; //TODO
        TURN_SPEED_FULL = 2D;
        ACCEL_FORWARD_STOPPED = 0.005D; //TODO
        ACCEL_FORWARD_FULL = 0.001D; //TODO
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
        UPHILL_SLOWDOWN = 0.9D; //todo tak samo jak auto na razie

        renderYoffset = -this.autoHeight/2.0F;

        recipelist[0] = "QW ";
        recipelist[1] = "ASD";
        recipelist[2] = " C ";
        recipelist[3] = " C ";
        recipeItem[0] = new ItemStack(ww2Parts.machinegun); /// "Q" | body-gun
        recipeItem[1] = new ItemStack(ww2Parts.lightTankTurret); /// "W" | turret
        recipeItem[4] = new ItemStack(ww2Parts.lightTankBody); /// "S" | body
        recipeItem[5] = new ItemStack(Item.DYE, 1, 2); /// "D" | symbol
        recipeItem[7] = new ItemStack(ww2Parts.caterpillarTrack); /// "C" | track
    }
}
