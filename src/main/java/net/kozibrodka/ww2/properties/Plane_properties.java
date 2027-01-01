package net.kozibrodka.ww2.properties;

import net.kozibrodka.ww2.model.ModelPlane;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/// Plane Propeties (change name later propably...)
public class Plane_properties {
    public float maxPropSpeed;
    public float takeOffSpeed;
    public boolean alternatingFire;
    public int numBarrels;
    public double[] barrelX;
    public double[] barrelY;
    public double[] barrelZ;
    public double bombXOffset;
    public double bombYOffset;
    public double bombZOffset;
    public int numPropellers;
    public double[] propellerX;
    public double[] propellerY;
    public double[] propellerZ;
    public String longName;
    public String name;
    public String[] textures;
    public short numCamos;
    public int MAX_HEALTH;
    public int planeShootDelay;
    public int planeBombDelay;
    public int planeRocketDelay;
    public double lookDownModifier;
    public double lookUpModifier;
    public double turnLeftModifier;
    public double turnRightModifier;
    public double acceleration;
    public double decceleration;
    public int maxHeight;
    public String startSound;
    public int startSoundLength;
    public String propSound;
    public int propSoundLength;
    public String shootSound;
    public int numCargoSlots;
    public int numBulletSlots;
    public int numBombSlots;
    public int numRocketSlots;
    public String bombSound;
    public double playerYOffset;
    public double playerXOffset;
    public double playerZOffset;
    public int numPassengers;
    public PassengerSeatData passengerSeats[];
    public int planeFuelAdd;
    public boolean sloped;
    public int slopedPitch;
    public float planeWidth;
    public float planeHeight;
    public ContentEnum contentE;
    public NationEnum nationE;


    public ModelPlane modelNew;
    public Item przedmiot;

    public float renderXoffset;
    public float renderYoffset;
    public float renderZoffset;
    public float renderPivotY;
    public float renderXScale = 1.0F;
    public float renderYScale = 1.0F;
    public float renderZScale = 1.0F;

    public ItemStack[] recipeItem = new ItemStack[8];
    public String[] recipelist = new String[3];

//    recipeItem[0] = new ItemStack(Item.DYE, X, X); /// "S" | symbol-dye
//    recipeItem[1] = new ItemStack(ww2Parts.XXX); /// "W" | wing
//    recipeItem[2] = new ItemStack(ww2Parts.XXX); /// "M" | machine-gun
//    recipeItem[3] = new ItemStack(ww2Parts.XXX); /// "T" | tail
//    recipeItem[4] = new ItemStack(ww2Parts.XXX); /// "B" | bomb-bay
//    recipeItem[5] = new ItemStack(ww2Parts.XXX); /// "C" | cockpit
//    recipeItem[6] = //puste                    ; /// "E" | engine
//    recipeItem[7] = new ItemStack(ww2Parts.XXX); /// "P" | propeller

    protected void setPassengerSeats(PassengerSeatData... seatData){
        numPassengers = seatData.length;
        passengerSeats = new PassengerSeatData[numPassengers];
        passengerSeats = seatData.clone();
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

    protected void setBombs(int[] bombOffsets) {
        bombXOffset = bombOffsets[0] / -100.D; /// Przód(x), Prawo(z) = wartość na plus WSZĘDZIE
        bombYOffset = bombOffsets[1] / 100.D;
        bombZOffset = bombOffsets[2] / -100.D;
    }

    protected void setPlayerPos(int[] passOffsets) {
        playerXOffset = passOffsets[0] / -100.D;
        playerYOffset = passOffsets[1] / 100.D;
        playerZOffset = passOffsets[2] / -100.D;
    }

    protected void setTextures(String... camos){
        numCamos = (short) camos.length;
        textures = camos.clone();
    }

    protected void setBarrels(int[]... barrels) {
        numBarrels = barrels.length;
        barrelX = new double[numBarrels];
        barrelY = new double[numBarrels];
        barrelZ = new double[numBarrels];
        for (int i = 0; i < numBarrels; i++) {
            barrelX[i] = barrels[i][0] / -100.0D;
            barrelY[i] = barrels[i][1] / 100.0D;
            barrelZ[i] = barrels[i][2] / -100.0D;
        }
    }

    protected void setPropellers(int[]... propellers) {
        numPropellers = propellers.length;
        propellerX = new double[numPropellers];
        propellerY = new double[numPropellers];
        propellerZ = new double[numPropellers];
        for (int i = 0; i < numPropellers; i++) {
            propellerX[i] = propellers[i][0] / -100.0D;
            propellerY[i] = propellers[i][1] / 100.0D;
            propellerZ[i] = propellers[i][2] / -100.0D;
        }
    }

    protected static int[] tab(int x, int y, int z) {
        return new int[] { x, y, z };
    }

    protected static float[] tab(float x, float y, float z, float pivotY) {
        return new float[] { x, y, z, pivotY};
    }

    protected static float[] tab(float xScale, float yScale, float zScale) {
        return new float[] { xScale, yScale, zScale};
    }

}
