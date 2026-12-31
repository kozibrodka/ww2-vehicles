package net.kozibrodka.ww2.properties;

import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.model.ModelTank;
import net.kozibrodka.ww2.model.ModelTruck;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class LandVehicle_properties {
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
    public ContentEnum contentE;
    public NationEnum nationE;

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

    public double MAX_SPEED; /// maksymalna prędkość (+ engineType * 0.03D)
    public double ACCEL_FORWARD_STOPPED;/// przyspieszenie dodawane przy ruszaniu z miejsca (+ engineType * 0.001D)
    public double ACCEL_FORWARD_FULL; /// przyspieszenie do przodu przy osiąganiu MAX_SPEED (+ engineType * 0.001D)
    public double ACCEL_BACKWARD_STOPPED; /// przyspieszenie dodawane przy ruszaniu z miejsca (wsteczny) (+ engineType * 0.0025D)
    public double ACCEL_BACKWARD_FULL; /// prędkość do tyłu, nie ma Max_speed_back (+ engineType * 0.001D)
    public double ACCEL_BRAKE; /// siła hamowania aplikowana co tick
    public double TURN_SPEED_STOPPED; /// prędkość obrotu (stopień/tick) w miejscu
    public double TURN_SPEED_FULL; /// prędkość obrotu (stopień/tick) w jeździe
    public double FALL_SPEED; /// prędkość przyspieszania spadku (grawitacja)
    public double SPEED_MULT_DECEL; /// mnożnik tarcia/oporu
    public double SPEED_MULT_WATER; /// mnożnik prędkośći w wodzie
    public double SPEED_MULT_UNMOUNTED; /// mnożnik prędkośći bez pasażera
    public double SPEED_MULT_UPHILL; /// mnożnik prędkości spowolnienia pod górke //todo tak samo jak auto na razie ,//todo dodać propsy jednorazowego spowolnienia też
    public double STOP_SPEED; /// Gdy spadnie poniżej tego, pojazd się zatrzymuje

    public double TURN_SPEED_RENDER_MULT; // bez funkcji
    public double ROTATION_PITCH_DELTA_MAX; /// do wygładzania Pitch, max zmiana na tick
    public double COLLISION_SPEED_MIN; /// mimimalna prędkość powodująca "kolizje"
    public int COLLISION_DAMAGE_ENTITY; /// obrażanie dla Entity przy kolizji
    public int COLLISION_DAMAGE_SELF; /// obrażanie dla Samego Siebie przy kolizji
    public boolean COLLISION_DAMAGE;
    public boolean COLLISION_FLIGHT_PASSENGER;
    public boolean COLLISION_FLIGHT_ENTITY;

    public ItemStack[] recipeItem = new ItemStack[8];
    public String[] recipelist = new String[4];

    public float renderXoffset;
    public float renderYoffset;
    public float renderZoffset;
    public float renderPivotY;
    public float renderXScale = 1.0F;
    public float renderYScale = 1.0F;
    public float renderZScale = 1.0F;

    protected void setPassengerSeats(PassengerSeatData... seatData){
        numPassengers = seatData.length;
        passengerSeats = new PassengerSeatData[numPassengers];
        passengerSeats = seatData.clone();
    }

    protected void setPlayerPos(int[] passOffsets) {
        playerXOffset = passOffsets[0] / -100.D;
        playerYOffset = passOffsets[1] /  100.D;
        playerZOffset = passOffsets[2] / -100.D;
    }

    protected void setMGBarrelPos(int[] barrelOffsets) {
        mgBarrelX = barrelOffsets[0] / -100.D;
        mgBarrelY = barrelOffsets[1] /  100.D;
        mgBarrelZ = barrelOffsets[2] / -100.D;
    }

    protected void setRenderOffsets(float[] renderOffsets) {
        renderXoffset = renderOffsets[0];
        renderYoffset = renderOffsets[1];
        renderZoffset = renderOffsets[2];
        renderPivotY = renderOffsets[3];
    }

    protected void setRenderScale(float[] renderOffsets) {
        renderXScale = renderOffsets[0];
        renderYScale = renderOffsets[1];
        renderZScale = renderOffsets[2];
    }

    protected void setCannonPos(int[] renderOffsets) {
        barrelPivotXOffset = renderOffsets[0] / -100.D;
        barrelPivotYOffset = renderOffsets[1] /  100.D;
        barrelPivotZOffset = renderOffsets[2] / -100.D;
        barrelLength = renderOffsets[3] / -100.D;
    }

    protected void setTextures(String... camos){
        numCamos = (short) camos.length;
        textures = camos.clone();
    }

    protected static int[] tab(int x, int y, int z) {
        return new int[] { x, y, z };
    }

    protected static int[] tab(int x, int y, int z, int lenght) {
        return new int[] { x, y, z, lenght};
    }

    protected static float[] tab(float x, float y, float z, float pivotY) {
        return new float[] { x, y, z, pivotY};
    }

    protected static float[] tab(float xScale, float yScale, float zScale) {
        return new float[] { xScale, yScale, zScale};
    }

//    recipelist[0] = "QWE";
//    recipelist[1] = "ASD";
//    recipelist[2] = "XCX";
//    recipelist[3] = "XCX";
//    recipeItem[0] = new ItemStack(ww2Parts.XXXXX); /// "Q" | body-gun
//    recipeItem[1] = new ItemStack(ww2Parts.XXXXX); /// "W" | turret
//    recipeItem[2] = new ItemStack(ww2Parts.XXXXX); /// "E" | turret-gun
//    recipeItem[3] = new ItemStack(ww2Parts.XXXXX); /// "A" | engine
//    recipeItem[4] = new ItemStack(ww2Parts.XXXXX); /// "S" | body
//    recipeItem[5] = new ItemStack(ww2Parts.XXXXX); /// "D" | symbol-dye
//    recipeItem[6] = new ItemStack(ww2Parts.XXXXX); /// "X" | wheel
//    recipeItem[7] = new ItemStack(ww2Parts.XXXXX); /// "C" | track
}
