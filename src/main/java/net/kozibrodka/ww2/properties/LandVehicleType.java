package net.kozibrodka.ww2.properties;

import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.model.ModelTank;
import net.kozibrodka.ww2.model.ModelTruck;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class LandVehicleType {

    public LandVehicleType(LandVehicle_properties klasa)
    {
        name = klasa.name;
        longName = klasa.longName;
        textures = klasa.textures;
        numCamos = klasa.numCamos;
        model_car = klasa.model_car;
        model_tank = klasa.model_tank;
        SOUND_RIDING = klasa.SOUND_RIDING;
        shootSound = klasa.shootSound;
        cannonShootSound = klasa.cannonShootSound;
        SOUND_LOOP_TIME_MAX = klasa.SOUND_LOOP_TIME_MAX;
        przedmiot = klasa.przedmiot;
        gunMachineGun = klasa.gunMachineGun;
        MAX_HEALTH = klasa.MAX_HEALTH;
        autoWidth = klasa.autoWidth;
        autoHeight = klasa.autoHeight;
        contentE = klasa.contentE;
        nationE = klasa.nationE;

        vehicleFuelAdd = klasa.vehicleFuelAdd;
        numCargoSlots = klasa.numCargoSlots;
        numBulletSlots = klasa.numBulletSlots;
        numShellSlots = klasa.numShellSlots;

        playerXOffset = klasa.playerXOffset; /// Przód(x), Prawo(y) = wartość na plus
        playerYOffset = klasa.playerYOffset;
        playerZOffset = klasa.playerZOffset;

        numPassengers = klasa.numPassengers;
        passengerSeats = klasa.passengerSeats;

        hasTurret = klasa.hasTurret;
        hasGuns = klasa.hasGuns;
        tankDestroyer = klasa.tankDestroyer;
        antiAircraft = klasa.antiAircraft;
        specialWeapon = klasa.specialWeapon;
        vehEnum = klasa.vehEnum;

        barrelLength = klasa.barrelLength; ///
        barrelPivotXOffset = klasa.barrelPivotXOffset; /// Przód(x), Prawo(y) = wartość na plus   /// Z modelu można przekopiować łatwo
        barrelPivotYOffset = klasa.barrelPivotYOffset;
        barrelPivotZOffset = klasa.barrelPivotZOffset;
        mgBarrelX = klasa.mgBarrelX ; /// Przód(x), Prawo(y) = wartość na plus
        mgBarrelY = klasa.mgBarrelY ;
        mgBarrelZ = klasa.mgBarrelZ ;
        gunYawMin = klasa.gunYawMin;
        gunYawMax = klasa.gunYawMax;
        topViewLimit = klasa.topViewLimit;
        bottomViewLimit = klasa.bottomViewLimit;
        turretYawSpeed = klasa.turretYawSpeed;
        turretPitchSpeed = klasa.turretPitchSpeed;

        cannonDamage = klasa.cannonDamage;
        cannonVehicleDamage = klasa.cannonVehicleDamage;
        cannonPenetration = klasa.cannonPenetration;
        cannonMuzzleVelocity = klasa.cannonMuzzleVelocity;
        cannonSpread = klasa.cannonSpread;
        cannonBulletDrop = klasa.cannonBulletDrop;
        cannonExploPower = klasa.cannonExploPower;
        vehicleShootDelay = klasa.vehicleShootDelay;
        vehicleShellDelay = klasa.vehicleShellDelay;
        gunFlakRange = klasa.gunFlakRange;

        ACCEL_FORWARD_STOPPED = klasa.ACCEL_FORWARD_STOPPED;
        ACCEL_FORWARD_FULL = klasa.ACCEL_FORWARD_FULL;
        ACCEL_BACKWARD_STOPPED = klasa.ACCEL_BACKWARD_STOPPED;
        ACCEL_BACKWARD_FULL = klasa.ACCEL_BACKWARD_FULL;
        ACCEL_BRAKE = klasa.ACCEL_BRAKE;
        TURN_SPEED_STOPPED = klasa.TURN_SPEED_STOPPED;
        TURN_SPEED_FULL = klasa.TURN_SPEED_FULL;
        MAX_SPEED = klasa.MAX_SPEED;
        FALL_SPEED = klasa.FALL_SPEED;
        ROTATION_PITCH_DELTA_MAX = klasa.ROTATION_PITCH_DELTA_MAX;
        SPEED_MULT_WATER = klasa.SPEED_MULT_WATER;
        SPEED_MULT_UNMOUNTED = klasa.SPEED_MULT_UNMOUNTED;
        SPEED_MULT_DECEL = klasa.SPEED_MULT_DECEL;
        STOP_SPEED = klasa.STOP_SPEED;
        TURN_SPEED_RENDER_MULT = klasa.TURN_SPEED_RENDER_MULT;
        COLLISION_SPEED_MIN = klasa.COLLISION_SPEED_MIN;
        COLLISION_DAMAGE_ENTITY = klasa.COLLISION_DAMAGE_ENTITY;
        COLLISION_DAMAGE_SELF = klasa.COLLISION_DAMAGE_SELF;
        COLLISION_DAMAGE = klasa.COLLISION_DAMAGE;
        COLLISION_FLIGHT_PASSENGER = klasa.COLLISION_FLIGHT_PASSENGER;
        COLLISION_FLIGHT_ENTITY = klasa.COLLISION_FLIGHT_ENTITY;
        UPHILL_SLOWDOWN = klasa.SPEED_MULT_UPHILL;

        renderXoffset = klasa.renderXoffset;
        renderYoffset = klasa.renderYoffset;
        renderZoffset = klasa.renderZoffset;
        renderPivotY = klasa.renderPivotY;
        renderXScale = klasa.renderXScale;
        renderYScale = klasa.renderYScale;
        renderZScale = klasa.renderZScale;

        recipeItem = klasa.recipeItem;
        recipelist = klasa.recipelist;

        if(vehEnum == VehEnum.TANK){
            types_tank.add(this);
        }else if(vehEnum == VehEnum.TRUCK){
            types_car.add(this);
        }
    }

    public static List<LandVehicleType> types_tank = new ArrayList<>();
    public static List<LandVehicleType> types_car = new ArrayList<>();



    public String name;
    public String longName;
    public String[] textures;
    public short numCamos;
    public ModelTruck model_car;
    public ModelTank model_tank;
    public String SOUND_RIDING;
    public String shootSound;
    public String cannonShootSound;
    public int SOUND_LOOP_TIME_MAX;
    public Item przedmiot;
    public ItemStack gunMachineGun;
    public int MAX_HEALTH;
    public float autoWidth;
    public float autoHeight;

    public int vehicleFuelAdd;
    public int numCargoSlots;
    public int numBulletSlots;
    public int numShellSlots;

    public double playerXOffset;
    public double playerYOffset;
    public double playerZOffset;

    public int numPassengers;
    public PassengerSeatData passengerSeats[];

    public boolean hasTurret;
    public boolean hasGuns;
    public boolean tankDestroyer;
    public boolean antiAircraft;
    public String specialWeapon;
    public VehEnum vehEnum;

    public double barrelLength;
    public double barrelPivotXOffset ;  /// Z modelu można przekopiować łatwo
    public double barrelPivotYOffset ;
    public double barrelPivotZOffset ;
    public double mgBarrelX;
    public double mgBarrelY;
    public double mgBarrelZ;
    public float gunYawMin;
    public float gunYawMax;
    public float topViewLimit;
    public float bottomViewLimit;
    public float turretYawSpeed;
    public float turretPitchSpeed;

    public int cannonDamage;
    public int cannonVehicleDamage;
    public float cannonPenetration;
    public float cannonMuzzleVelocity;
    public float cannonSpread;
    public float cannonBulletDrop;
    public float cannonExploPower;
    public int vehicleShootDelay;
    public int vehicleShellDelay;
    public int gunFlakRange;

    public double ACCEL_FORWARD_STOPPED;/// ruszenie do przodu
    public double ACCEL_FORWARD_FULL; /// jazda do przodu
    public double ACCEL_BACKWARD_STOPPED; /// ruszenie do tylu
    public double ACCEL_BACKWARD_FULL; ///j azda do tylu
    public double ACCEL_BRAKE; /// hamulec
    public double TURN_SPEED_STOPPED; /// obrót w miejscu
    public double TURN_SPEED_FULL; /// obrót w jezdzie
    public double MAX_SPEED; /// MAX
    public double FALL_SPEED;
    public double ROTATION_PITCH_DELTA_MAX;
    public double SPEED_MULT_WATER; /// woda
    public double SPEED_MULT_UNMOUNTED; /// pchnięcie
    public double SPEED_MULT_DECEL;
    public double STOP_SPEED;
    public double TURN_SPEED_RENDER_MULT;
    public double COLLISION_SPEED_MIN;
    public int COLLISION_DAMAGE_ENTITY;
    public int COLLISION_DAMAGE_SELF;
    public boolean COLLISION_DAMAGE;
    public boolean COLLISION_FLIGHT_PASSENGER;
    public boolean COLLISION_FLIGHT_ENTITY;
    public double UPHILL_SLOWDOWN; /// spowolnienie pod górke

    public ItemStack[] recipeItem = new ItemStack[8];
    public String[] recipelist = new String[4];
    public ContentEnum contentE;
    public NationEnum nationE;

    public float renderXoffset;
    public float renderYoffset;
    public float renderZoffset;
    public float renderPivotY;
    public float renderXScale;
    public float renderYScale;
    public float renderZScale;
}
