package net.kozibrodka.ww2.properties.tank;

import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.model.tank.ModelSherman_Classic;
import net.kozibrodka.ww2.properties.ContentEnum;
import net.kozibrodka.ww2.properties.LandVehicle_properties;
import net.kozibrodka.ww2.properties.NationEnum;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class PropertiesClassic_Sherman extends LandVehicle_properties {

    public PropertiesClassic_Sherman() {
        /// Main
        name = "classic_Sherman";
        longName = "Sherman M4";
        przedmiot = mod_Vehicles.tankClassic_Sherman;
        vehEnum = VehEnum.TANK;
        contentE = ContentEnum.CLASSIC;
        nationE = NationEnum.USA;

        /// Size and Health
        autoWidth = 2.5F;
        autoHeight = 3.0F;
        MAX_HEALTH = 800;
        vehicleFuelAdd = 850;

        /// Points and Visuals
        if(SdkEnvTool.isEnvClient()) {
            model_tank = new ModelSherman_Classic();
        }
        setTextures(
                "Sherman"
        );
        setPlayerPos( // (x, y, z)
                tab(25, 160, 38)
        );
        setCannonPos( // (x, y, z, lenght)
                tab(94, 255, 0, 375)
        );
        setMGBarrelPos( // (x, y, z)
                tab(265, 150, 100)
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
        numCargoSlots = 2;
        numBulletSlots = 5;
        numShellSlots = 4;

        /// Combat
        hasGuns = true;
        gunMachineGun = new ItemStack(ww2Parts.itemGunMachineGun);
        vehicleShootDelay = 3;
        vehicleShellDelay = 100;
        cannonDamage = 35;
        cannonVehicleDamage = 100;
        cannonPenetration = 3.5F;
        cannonBulletDrop = 0.005F;
        cannonMuzzleVelocity = 2.8F;
        cannonSpread = 1.15F;
        cannonExploPower = 2.5F;

        /// Turret Physics
        hasTurret = true;
        topViewLimit = 25.0F; // elewacja działa
        bottomViewLimit = -10.0F; // depresja działa
        gunYawMin = -180.0F;
        gunYawMax = 180.0F;
        turretPitchSpeed = 0.2F;
        turretYawSpeed = 1.2F;

        /// Movement Physics
        MAX_SPEED = 0.15D; // maksymalna prędkość (+ engineType * 0.03D)
        ACCEL_FORWARD_STOPPED = 0.0028D; //  przyspieszenie dodawane przy ruszaniu z miejsca (+ engineType * 0.001D)
        ACCEL_FORWARD_FULL = 0.0005D; // przyspieszenie do przodu przy osiąganiu MAX_SPEED (+ engineType * 0.001D)
        ACCEL_BACKWARD_STOPPED = 0.0006D; // przyspieszenie dodawane przy ruszaniu z miejsca (wsteczny) (+ engineType * 0.0025D)
        ACCEL_BACKWARD_FULL = 0.0003D; // prędkość do tyłu, nie ma Max_speed_back (+ engineType * 0.001D)
        ACCEL_BRAKE = 0.025D; // siła hamowania aplikowana co tick
        TURN_SPEED_STOPPED = 0.75D; // prędkość obrotu (stopień/tick) w miejscu
        TURN_SPEED_FULL = 1.75D; // prędkość obrotu (stopień/tick) w jeździe
        FALL_SPEED = 0.08D; // prędkość przyspieszania spadku (vanilla 0.08 ziemskie?)
        SPEED_MULT_DECEL = 0.86D; // mnożnik tarcia/oporu (brak wciśniętego gazu jedynie)
        SPEED_MULT_WATER = 0.80D; // mnożnik prędkośći w wodzie
        SPEED_MULT_UNMOUNTED = 0.90D; // mnożnik prędkośći bez pasażera   //todo0.95
        SPEED_MULT_UPHILL = 0.86D; // mnożnik spowolnienia pod górke  //todo tak samo jak auto na razie ,//todo dodać propsy jednorazowego spowolnienia też
        STOP_SPEED = 0.01D; // Gdy spadnie poniżej, pojazd się zatrzymuje

        ROTATION_PITCH_DELTA_MAX = 10D; // do wygładzania Pitch, max zmiana na tick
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
        recipeItem[5] = new ItemStack(Item.DYE, 1, 2); /// "D" | symbol
        recipeItem[7] = new ItemStack(ww2Parts.caterpillarTrack); /// "C" | track
    }
}
