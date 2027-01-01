package net.kozibrodka.ww2.properties.car;

import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.entity.SeatEnum;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.model.car.ModelKubel_Classic;
import net.kozibrodka.ww2.properties.ContentEnum;
import net.kozibrodka.ww2.properties.LandVehicle_properties;
import net.kozibrodka.ww2.properties.NationEnum;
import net.kozibrodka.ww2.properties.PassengerSeatData;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class PropertiesClassic_Kubelwagen extends LandVehicle_properties {

    public PropertiesClassic_Kubelwagen() {
        /// Main
        name = "classic_Kubel";
        longName = "Kubelwagen";
        przedmiot = mod_Vehicles.tankClassic_Kubelwagen;
        vehEnum = VehEnum.TRUCK;
        contentE = ContentEnum.CLASSIC;
        nationE = NationEnum.GERMANY;

        /// Size and Health
        autoWidth = 1.8F;
        autoHeight = 1.05F;
        MAX_HEALTH = 220;
        vehicleFuelAdd = 3600;

        /// Points and Visuals
        if(SdkEnvTool.isEnvClient()) {
            model_car = new ModelKubel_Classic();
        }
        setPassengerSeats(
                new PassengerSeatData(0,-10, 56, 50, SeatEnum.LAND_VEHICLE),
                new PassengerSeatData(1,-102, 56, -50, SeatEnum.LAND_VEHICLE),
                new PassengerSeatData(2, -102, 56, 50, SeatEnum.LAND_VEHICLE)
        );
        setTextures(
                "kubelwagen"
        );
        // STANDARDOWY SYSTEM :
//        setPlayerPos( // (x, y, z)
//                tab(-10, -30, -50)
//        );
        // SZTUCZNE TYŁUMIENIE
        setPlayerPos( // (x, y, z)
                tab(30, -83, -50)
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

        /// Inventory
        numCargoSlots = 5;

        /// Combat

        /// Physics
        MAX_SPEED = 0.365D; // maksymalna prędkość (+ engineType * 0.03D)
        ACCEL_FORWARD_STOPPED = 0.0085D; // przyspieszenie dodawane przy ruszaniu z miejsca (+ engineType * 0.001D)
        ACCEL_FORWARD_FULL = 0.0020D; // przyspieszenie do przodu przy osiąganiu MAX_SPEED (+ engineType * 0.001D)
        ACCEL_BACKWARD_STOPPED = 0.002D; // przyspieszenie dodawane przy ruszaniu z miejsca (wsteczny) (+ engineType * 0.0025D)
        ACCEL_BACKWARD_FULL = 0.00028D; // prędkość do tyłu, nie ma Max_speed_back (+ engineType * 0.001D)
        ACCEL_BRAKE = 0.042D; // siła hamowania aplikowana co tick
        TURN_SPEED_STOPPED = 14D; // prędkość obrotu (stopień/tick) w miejscu
        TURN_SPEED_FULL = 2.65D; // prędkość obrotu (stopień/tick) w jeździe
        FALL_SPEED = 0.08D; // prędkość przyspieszania spadku (grawitacja)
        SPEED_MULT_DECEL = 0.95D; // mnożnik tarcia/oporu
        SPEED_MULT_WATER = 0.80D; // mnożnik prędkośći w wodzie
        SPEED_MULT_UNMOUNTED = 0.95D; // mnożnik prędkośći bez pasażera
        SPEED_MULT_UPHILL = 0.85D; // mnożnik prędkości spowolnienia pod górke
        STOP_SPEED = 0.01D; // Gdy spadnie poniżej tego, pojazd się zatrzymuje

        ROTATION_PITCH_DELTA_MAX = 10D;
        TURN_SPEED_RENDER_MULT = 2D;
        COLLISION_SPEED_MIN = 0.2D;
        COLLISION_DAMAGE_ENTITY = 10;
        COLLISION_DAMAGE_SELF = 10;
        COLLISION_DAMAGE = true;
        COLLISION_FLIGHT_PASSENGER = false;
        COLLISION_FLIGHT_ENTITY = true;

        /// Crafting
        recipelist[0] = "QWW";
        recipelist[1] = "ASD";
        recipelist[2] = "X X";
        recipelist[3] = "X X";
        recipeItem[0] = new ItemStack(ww2Parts.towBar); /// "Q" | body-gun
        recipeItem[1] = new ItemStack(ww2Parts.vehicleSeat); /// "W" | turret
        recipeItem[4] = new ItemStack(ww2Parts.smallCarChassis); /// "S" | body
        recipeItem[5] = new ItemStack(Item.DYE, 1, 8); /// "D" | symbol
        recipeItem[6] = new ItemStack(ww2Parts.largeWheel); /// "X" | wheel
    }
}
