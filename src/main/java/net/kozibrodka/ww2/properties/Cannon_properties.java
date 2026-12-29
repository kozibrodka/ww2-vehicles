package net.kozibrodka.ww2.properties;


import net.kozibrodka.ww2.model.ModelCannon;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;


public class Cannon_properties {

    public float artWidth;
    public float artHeight;
    public int recoil = 5;
    public int cannonDamage;
    public int cannonVehicleDamage;
    public float cannonPenetration;
    public float cannonBulletDrop;
    public float cannonSpread;
    public float cannonMuzzleVelocity;
    public float cannonExploPower;
    public int cannonRange;
    public int shootDelay;
    public int numBarrels;
    public boolean isAntiAircraft;
    public int MAX_HEALTH;
    public double playerXOffset;
    public double playerYOffset;
    public double playerZOffset;
    public int numCargoSlots;
    public int numBulletSlots;
    public int numShellSlots;
    public String cannonShootSound;
    public String overheatSound;
    public ModelCannon model;
    public String[] textures;
    public short numCamos;
    public String name;
    public String longName;
    public float topViewLimit = 90.0F;
    public float bottomViewLimit = 0.0F;
    public float cannonYawSpeed;
    public float cannonPitchSpeed;
    public float maxCannonDeviation;
    public float bodyTurnSpeed;
    public Item przedmiot;

    public double shellYOffset[];
    public double shellZOffset[];

    public double barrelLength;
    public double barrelPivotXOffset ;  /// Z modelu można przekopiować łatwo
    public double barrelPivotYOffset ;
    public double barrelPivotZOffset ;

    public float renderXoffset;
    public float renderYoffset;
    public float renderZoffset;
    public float renderPivotY;
    public float renderXScale = 1.0F;
    public float renderYScale = 1.0F;
    public float renderZScale = 1.0F;

    public ContentEnum contentE;
    public NationEnum nationE;

    public ItemStack[] recipeItem = new ItemStack[8];
    public String[] recipelist = new String[4];

//    recipelist[0] = "QWE";
//    recipelist[1] = "ASD";
//    recipelist[2] = "XCX";
//    recipelist[3] = "XCX";
//    recipeItem[0] = new ItemStack(ww2Parts.largeEngine); /// "Q" | body-gun
//    recipeItem[1] = new ItemStack(ww2Parts.largeEngine); /// "W" | turret
//    recipeItem[2] = new ItemStack(ww2Parts.largeEngine); /// "E" | turret-gun
//    recipeItem[3] = new ItemStack(ww2Parts.largeEngine); /// "A" | engine
//    recipeItem[4] = new ItemStack(ww2Parts.largeEngine); /// "S" | body
//    recipeItem[5] = new ItemStack(ww2Parts.largeEngine); /// "D" | symbol
//    recipeItem[6] = new ItemStack(ww2Parts.largeEngine); /// "X" | wheel
//    recipeItem[7] = new ItemStack(ww2Parts.largeEngine); /// "C" | track

    protected void setShellOffsets(int[]... shellOffsets) {
        numBarrels = shellOffsets.length;
        shellYOffset = new double[numBarrels];
        shellZOffset = new double[numBarrels];
        for (int i = 0; i < numBarrels; i++) {
            shellYOffset[i] = shellOffsets[i][0] /  100.0D;
            shellZOffset[i] = shellOffsets[i][1] / -100.0D;
        }
    }

    protected void setPlayerPos(int[] passOffsets) {
        playerXOffset = passOffsets[0] / -100.D;
        playerYOffset = passOffsets[1] /  100.D;
        playerZOffset = passOffsets[2] / -100.D;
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

    protected static int[] tab(int y, int z) {
        return new int[] {y, z };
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

}
