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
        MAX_HEALTH = 250;
        vehicleFuelAdd = 1000;

        /// Points and Visuals
        if(SdkEnvTool.isEnvClient()) {
            model_car = new ModelKubel_Classic();
        }
        setPassengerSeats(
                new PassengerSeatData(0,25, 90, 50, SeatEnum.LAND_VEHICLE),
                new PassengerSeatData(1,-69, 90, -50, SeatEnum.LAND_VEHICLE),
                new PassengerSeatData(2, -69, 90, 50, SeatEnum.LAND_VEHICLE)
        );
        setTextures(
                "kubelwagen"
        );
        setPlayerPos( // (x, y, z)
                tab(25, 37, -50)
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
        MAX_SPEED = 0.5D;
        ACCEL_FORWARD_STOPPED = 0.01D;
        ACCEL_FORWARD_FULL = 0.003D;
        ACCEL_BACKWARD_STOPPED = 0.002D;
        ACCEL_BACKWARD_FULL = 0.0005D;
        ACCEL_BRAKE = 0.04D;
        TURN_SPEED_STOPPED = 12D;
        TURN_SPEED_FULL = 4D;
        FALL_SPEED = 0.06D; /// 0.08 - w Vanilla jest żekomo
        ROTATION_PITCH_DELTA_MAX = 10D;
        SPEED_MULT_WATER = 0.85D;
        SPEED_MULT_UNMOUNTED = 0.95D; //0.95
        SPEED_MULT_DECEL = 0.95D;
        SPEED_MULT_UPHILL = 0.9D;
        STOP_SPEED = 0.01D;
        TURN_SPEED_RENDER_MULT = 2D;
        COLLISION_SPEED_MIN = 0.2D;
        COLLISION_DAMAGE_ENTITY = 10;
        COLLISION_DAMAGE_SELF = 10;
        COLLISION_DAMAGE = true;
        COLLISION_FLIGHT_PLAYER = true;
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
