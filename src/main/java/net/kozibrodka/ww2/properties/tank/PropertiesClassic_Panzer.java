package net.kozibrodka.ww2.properties.tank;

import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.model.tank.ModelPanzer_Classic;
import net.kozibrodka.ww2.properties.ContentEnum;
import net.kozibrodka.ww2.properties.LandVehicle_properties;
import net.kozibrodka.ww2.properties.NationEnum;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class PropertiesClassic_Panzer extends LandVehicle_properties {

    public PropertiesClassic_Panzer() {
        /// Main
        name = "classic_Panzer";
        longName = "Panzer";
        przedmiot = mod_Vehicles.tankClassic_Panzer;
        vehEnum = VehEnum.TANK;
        contentE = ContentEnum.CLASSIC;
        nationE = NationEnum.GERMANY;

        /// Size and Health
        autoWidth = 2.5F;
        autoHeight = 3.0F;
        MAX_HEALTH = 500;
        vehicleFuelAdd = 1000;

        /// Points and Visuals
        if(SdkEnvTool.isEnvClient()) {
            model_tank = new ModelPanzer_Classic();
        }
        setTextures(
                "Panzer"
        );
        setPlayerPos( // (x, y, z)
                tab(50, 213, 38)
        );
        setCannonPos( // (x, y, z, lenght)
                tab(94, 255, 0, 469)
        );
        setMGBarrelPos( // (x, y, z)
                tab(175, 31, 63) /// niezależne od box.minY aktualnie (bo zwykły strzał ala useItem)
        );
        setRenderOffsets( // (x, y, z) - float
                tab(0F, 0F, 0F, 0F)
        );
        setRenderScale(
                tab(1.0F, 1.0F, 1.0F)
        );

        /// Sound
        SOUND_RIDING = "ww2:engine";
        SOUND_LOOP_TIME_MAX = 20;
        cannonShootSound = "ww2:tankshell";

        /// Inventory
        numCargoSlots = 5;
        numBulletSlots = 5;
        numShellSlots = 5;

        /// Combat
        hasGuns = true;
        gunMachineGun = new ItemStack(ww2Parts.itemGunMachineGun);
        vehicleShootDelay = 2;
        vehicleShellDelay = 110; //85 (sherman)
        cannonDamage = 12; //toodo wszystko
        cannonVehicleDamage = 100;
        cannonPenetration = 3.5F;
        cannonBulletDrop = 0.005F;
        cannonMuzzleVelocity = 3.0F;
        cannonSpread = 1.0F;
        cannonExploPower = 3.0F;

        /// Turret Physics
        hasTurret = true;
        topViewLimit = 45; // elewacja działa
        bottomViewLimit = -2; // depresja działa
        gunYawMin = -180;
        gunYawMax = 180;
        turretPitchSpeed = 0.5F; //TODO
        turretYawSpeed = 1.5F; //TODO (1.0F)

        /// Movement Physics
        MAX_SPEED = 0.15D; // maksymalna prędkość //TODO
        ACCEL_FORWARD_STOPPED = 0.005D; // prędkość ruszania //todo
        ACCEL_FORWARD_FULL = 0.001D; // prędkość //TODO
        ACCEL_BACKWARD_STOPPED = 0.002D; // prędkość ruszania (wsteczny)
        ACCEL_BACKWARD_FULL = 0.0005D; // prędkość (wsteczny)
        ACCEL_BRAKE = 0.04D; // hamulec
        TURN_SPEED_STOPPED = 1.5D; // prędkość obrotu w miejscu  //todo//        TURN_SPEED_STOPPED = 3.5D;
        TURN_SPEED_FULL = 2D; // prędkość obrotu w jeździe
        FALL_SPEED = 0.06D; // prędkość przyspieszania spadku (vanilla 0.08 ziemskie?)
        ROTATION_PITCH_DELTA_MAX = 10D;
        SPEED_MULT_WATER = 0.85D; // prędkość w wodzie
        SPEED_MULT_UNMOUNTED = 0.13D; //0.95
        SPEED_MULT_DECEL = 0.95D;
        SPEED_MULT_UPHILL = 0.9D; //todo tak samo jak auto na razie ,//todo dodać propsy jednorazowego spowolnienia też
        STOP_SPEED = 0.01D;
        TURN_SPEED_RENDER_MULT = 2D;
        COLLISION_SPEED_MIN = 0.1D;
        COLLISION_DAMAGE_ENTITY = 30;
        COLLISION_DAMAGE_SELF = 10;
        COLLISION_DAMAGE = true;
        COLLISION_FLIGHT_ENTITY = true;
        COLLISION_FLIGHT_PLAYER = false;

        /// Crafting
        recipelist[0] = "QW ";
        recipelist[1] = "ASD";
        recipelist[2] = " C ";
        recipelist[3] = " C ";
        recipeItem[0] = new ItemStack(ww2Parts.machinegun); /// "Q" | body-gun
        recipeItem[1] = new ItemStack(ww2Parts.mediumTankTurret); /// "W" | turret
        recipeItem[4] = new ItemStack(ww2Parts.mediumTankBody); /// "S" | body
        recipeItem[5] = new ItemStack(Item.DYE, 1, 8); /// "D" | symbol
        recipeItem[7] = new ItemStack(ww2Parts.caterpillarTrack); /// "C" | track
    }
}
