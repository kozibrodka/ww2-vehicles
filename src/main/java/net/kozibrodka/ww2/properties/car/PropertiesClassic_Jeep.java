package net.kozibrodka.ww2.properties.car;

import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.entity.SeatEnum;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.model.car.ModelJeep_Classic;
import net.kozibrodka.ww2.properties.LandVehicle_properties;
import net.kozibrodka.ww2.properties.PassengerSeatData;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class PropertiesClassic_Jeep extends LandVehicle_properties {

    public PropertiesClassic_Jeep() {
        name = "classic_Jeep";
        longName = "Willy's Jeep";
        if(SdkEnvTool.isEnvClient()) {
            model_car = new ModelJeep_Classic();
        }
        SOUND_RIDING = "ww2:engine";
        shootSound = "ww2:tankshell";
        SOUND_LOOP_TIME_MAX = 20;
        przedmiot = mod_Vehicles.vehicleClassic_WillysJeep;
        vehEnum = VehEnum.TRUCK;

        MAX_HEALTH = 200;
        vehicleFuelAdd = 1000;
        numCargoSlots = 5;
        autoWidth = 1.8F;
        autoHeight = 1.05F; /// 1.05F
//        playerXOffset = 25;
//        playerYOffset = -16; //37
//        playerZOffset = -50;

        setTextures(
                "Jeep"
        );

        setPlayerPos( // (x, y, z)
                tab(25, 37, -50)
        );

        setRenderOffsets( // (x, y, z) - float
                tab(0F, 0F, 0F, 0F)
        );

//        playerXOffset = 4; ///stare wartosci
//        playerYOffset = 6;
//        playerZOffset = -8;

        numPassengers = 3;
        passengerSeats = new PassengerSeatData[numPassengers];
        passengerSeats[0] = new PassengerSeatData(0,25, 90, 50, SeatEnum.LAND_VEHICLE); /// Przód(x), Prawo(z) = wartość na plus
        passengerSeats[1] = new PassengerSeatData(1,-69, 90, -50, SeatEnum.LAND_VEHICLE);
        passengerSeats[2] = new PassengerSeatData(2, -69, 90, 50, SeatEnum.LAND_VEHICLE);


//        passengerSeats[0] = new PassengerSeatData(0,4D, 6D, 8D); /// Przód(x), Prawo(z) = wartość na plus
//        passengerSeats[1] = new PassengerSeatData(1,-11D, 6D, -8D); OLD DATA /16 zjebane
//        passengerSeats[2] = new PassengerSeatData(2, -11D, 6D, 8D);
//        passengerSeats[2] = new PassengerSeatData(2,-24D, 6D, 8D); ///DEBUG - collision test

        MAX_SPEED = 0.5D;
//        TURN_SPEED_STOPPED = 8D;
        TURN_SPEED_STOPPED = 12D;
//        TURN_SPEED_STOPPED = 2D;
//        TURN_SPEED_FULL = 2D;
        TURN_SPEED_FULL = 4D;
        ACCEL_FORWARD_STOPPED = 0.01D;
        ACCEL_FORWARD_FULL = 0.003D;
        ACCEL_BACKWARD_STOPPED = 0.002D;
        ACCEL_BACKWARD_FULL = 0.0005D;
        ACCEL_BRAKE = 0.04D;
        FALL_SPEED = 0.06D; /// 0.08 - w Vanilla jest żekomo
        ROTATION_PITCH_DELTA_MAX = 10D;
        SPEED_MULT_WATER = 0.85D;
//        SPEED_MULT_UNMOUNTED = 0.13D; //0.95
        SPEED_MULT_UNMOUNTED = 0.95D; //0.95
        SPEED_MULT_DECEL = 0.95D;
        STOP_SPEED = 0.01D;
        TURN_SPEED_RENDER_MULT = 2D;
        COLLISION_SPEED_MIN = 0.2D;
        COLLISION_DAMAGE_ENTITY = 10;
        COLLISION_DAMAGE_SELF = 10;
        COLLISION_DAMAGE = true;
        COLLISION_FLIGHT_PLAYER = true;
        COLLISION_FLIGHT_ENTITY = true;
        UPHILL_SLOWDOWN = 0.9D;



        recipelist[0] = "   ";
        recipelist[1] = "ASD";
        recipelist[2] = "X X";
        recipelist[3] = "X X";
        recipeItem[4] = new ItemStack(ww2Parts.smallCarChassis); /// "S" | body
        recipeItem[5] = new ItemStack(Item.DYE, 1, 2); /// "D" | symbol
        recipeItem[6] = new ItemStack(ww2Parts.largeWheel); /// "X" | wheel

    }
}
