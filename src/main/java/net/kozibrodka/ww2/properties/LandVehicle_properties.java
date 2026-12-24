package net.kozibrodka.ww2.properties;

import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.model.ModelTank;
import net.kozibrodka.ww2.model.ModelTruck;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class LandVehicle_properties {
    public String name;
    public String longName;
    public String texture;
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
    public ContentEnum contentE;
    public NationEnum nationE;

    public int vehicleFuelAdd;
    public int numCargoSlots;
    public int numBulletSlots;
    public int numShellSlots;

    public int playerXOffset;
    public int playerYOffset;
    public int playerZOffset;

    public int numPassengers;
    public PassengerSeatData passengerSeats[];

    public boolean hasTurret;
    public boolean hasGuns;
    public boolean tankDestroyer;
    public boolean antiAircraft;
    public String specialWeapon;
    public VehEnum vehEnum;

    public int barrelLength;
    public int barrelPivotXOffset ;  /// Z modelu można przekopiować łatwo
    public int barrelPivotYOffset ;
    public int barrelPivotZOffset ;
    public int barrelX;
    public float barrelY;
    public int barrelZ;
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
    public boolean COLLISION_FLIGHT_PLAYER;
    public boolean COLLISION_FLIGHT_ENTITY;
    public double UPHILL_SLOWDOWN; /// spowolnienie pod górke

    public ItemStack[] recipeItem = new ItemStack[8];
    public String[] recipelist = new String[4];

    public float renderXoffset;
    public float renderYoffset;
    public float renderZoffset;
}
