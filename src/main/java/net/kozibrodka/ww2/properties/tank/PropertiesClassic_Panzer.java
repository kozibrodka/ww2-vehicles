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
        longName = "Panzer IV Ausf. H"; //kampfwagen
        przedmiot = mod_Vehicles.tankClassic_Panzer;
        vehEnum = VehEnum.TANK;
        contentE = ContentEnum.CLASSIC;
        nationE = NationEnum.GERMANY;

        /// Size and Health
        autoWidth = 2.5F;
        autoHeight = 2.75F;
        MAX_HEALTH = 700;
        vehicleFuelAdd = 1050;

        /// Points and Visuals
        if(SdkEnvTool.isEnvClient()) {
            model_tank = new ModelPanzer_Classic();
        }
        setTextures(
                "Panzer"
        );
        setPlayerPos( // (x, y, z)
                tab(0, 135, 0)
        );
        setCannonPos( // (x, y, z, lenght)
                tab(94, 230, 0, 375)
        );
        setMGBarrelPos( // (x, y, z) ///31X
                tab(230, 150, 100)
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
        numCargoSlots = 0;
        numBulletSlots = 4;
        numShellSlots = 5;

        /// Combat
        hasGuns = true;
        gunMachineGun = new ItemStack(ww2Parts.itemGunMachineGun);
        vehicleShootDelay = 3;
        vehicleShellDelay = 110;
        cannonDamage = 35;
        cannonVehicleDamage = 150;
        cannonPenetration = 3.5F;
        cannonBulletDrop = 0.005F;
        cannonMuzzleVelocity = 3.4F;
        cannonSpread = 0.85F;
        cannonExploPower = 3.5F;

        /// Turret Physics
        hasTurret = true;
        topViewLimit = 20.0F; // elewacja działa
        bottomViewLimit = -8.0F; // depresja działa
        gunYawMin = -180.0F;
        gunYawMax = 180.0F;
        turretPitchSpeed = 0.2F;
        turretYawSpeed = 0.8F;

        /// Movement Physics
        MAX_SPEED = 0.1185D; // maksymalna prędkość (+ engineType * 0.03D)
        ACCEL_FORWARD_STOPPED = 0.0020D; // przyspieszenie dodawane przy ruszaniu z miejsca (+ engineType * 0.001D)
        ACCEL_FORWARD_FULL = 0.0003D; // przyspieszenie do przodu przy osiąganiu MAX_SPEED (+ engineType * 0.001D)
        ACCEL_BACKWARD_STOPPED = 0.0010D; // przyspieszenie dodawane przy ruszaniu z miejsca (wsteczny) (+ engineType * 0.0025D)
        ACCEL_BACKWARD_FULL = 0.0008D; // prędkość do tyłu, nie ma Max_speed_back (+ engineType * 0.001D)
        ACCEL_BRAKE = 0.022D; // siła hamowania aplikowana co tick
        TURN_SPEED_STOPPED = 1.8D; // prędkość obrotu (stopień/tick) w miejscu
        TURN_SPEED_FULL = 1.25D; // prędkość obrotu (stopień/tick) w jeździe
        ROTATION_PITCH_DELTA_MAX = 10D;
        FALL_SPEED = 0.08D; // prędkość przyspieszania spadku (grawitacja)
        SPEED_MULT_DECEL = 0.89D; // mnożnik tarcia/oporu (brak wciśniętego gazu jedynie)
        SPEED_MULT_WATER = 0.75D; // mnożnik prędkośći w wodzie
        SPEED_MULT_UNMOUNTED = 0.90D; // mnożnik prędkośći bez pasażera
        SPEED_MULT_UPHILL = 0.81D; // mnożnik prędkości spowolnienia pod górke
        STOP_SPEED = 0.01D; // Gdy spadnie poniżej tego, pojazd się zatrzymuje

        TURN_SPEED_RENDER_MULT = 2D;
        COLLISION_SPEED_MIN = 0.1D;
        COLLISION_DAMAGE_ENTITY = 30;
        COLLISION_DAMAGE_SELF = 10;
        COLLISION_DAMAGE = true;
        COLLISION_FLIGHT_ENTITY = true;
        COLLISION_FLIGHT_PASSENGER = false;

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
