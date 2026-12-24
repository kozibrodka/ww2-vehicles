package net.kozibrodka.ww2.properties;

import net.kozibrodka.ww2.model.ModelCannon;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class CannonType {

    public CannonType(Cannon_properties klasa){
        artWidth = klasa.artWidth;
        artHeight = klasa.artHeight;
        recoil = klasa.recoil;
        contentE = klasa.contentE;
        nationE = klasa.nationE;

        cannonDamage = klasa.cannonDamage;
        cannonVehicleDamage = klasa.cannonVehicleDamage;
        cannonPenetration = klasa.cannonPenetration;
        cannonBulletDrop = klasa.cannonBulletDrop;
        cannonSpread = klasa.cannonSpread;
        cannonMuzzleVelocity = klasa.cannonMuzzleVelocity;
        cannonExploPower = klasa.cannonExploPower;
        cannonRange = klasa.cannonRange;
        cannonShootSound = klasa.shootSound;
        shellYOffset = klasa.shellYOffset;
        shellZOffset = klasa.shellZOffset;
        barrelLength = -klasa.barrelLength;
        barrelPivotXOffset = -klasa.barrelPivotXOffset;
        barrelPivotYOffset = klasa.barrelPivotYOffset;
        barrelPivotZOffset = -klasa.barrelPivotZOffset;  ///

        shootDelay = klasa.shootDelay;
        numBarrels = klasa.numBarrels;
        numCargoSlots = klasa.numCargoSlots;
        numBulletSlots = klasa.numBulletSlots;
        numShellSlots = klasa.numShellSlots;
        isAntiAircraft = klasa.isAntiAircraft;
        MAX_HEALTH = klasa.MAX_HEALTH;
        gunnerX = -klasa.gunnerX;  /// Przód(x), Prawo(y) = wartość na plus
        gunnerY = klasa.gunnerY;
        gunnerZ = -klasa.gunnerZ;
        overheatSound = klasa.overheatSound;
        model = klasa.model;
        texture = klasa.texture;
        name = klasa.name;
        longName = klasa.longName;
        topViewLimit = klasa.topViewLimit;
        bottomViewLimit = klasa.bottomViewLimit;
        cannonYawSpeed = klasa.cannonYawSpeed;
        cannonPitchSpeed = klasa.cannonPitchSpeed;
        maxCannonDeviation = klasa.maxCannonDeviation;
        bodyTurnSpeed = klasa.bodyTurnSpeed;
        przedmiot = klasa.przedmiot;
        recipeItem = klasa.recipeItem;
        recipelist = klasa.recipelist;
        types_cannon.add(this);
    }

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

    public int shellXOffset[];
    public int shellYOffset[];
    public int shellZOffset[];

    public int barrelLength;
    public int barrelPivotXOffset ;  /// Z modelu można przekopiować łatwo
    public int barrelPivotYOffset ;
    public int barrelPivotZOffset ;

    public int shootDelay;
    public int numBarrels;
    public boolean isAntiAircraft;
    public int MAX_HEALTH;
    public int gunnerX;
    public int gunnerY;
    public int gunnerZ;
    public int numCargoSlots;
    public int numBulletSlots;
    public int numShellSlots;
    public String cannonShootSound;
    public String overheatSound;
    public ModelCannon model;
    public String texture;
    public String name;
    public String longName;
    public float topViewLimit;
    public float bottomViewLimit;
    public float cannonYawSpeed;
    public float cannonPitchSpeed;
    public float maxCannonDeviation;
    public float bodyTurnSpeed;
    public Item przedmiot;
    public ContentEnum contentE;
    public NationEnum nationE;
    public static List<CannonType> types_cannon = new ArrayList();

    public ItemStack[] recipeItem;
    public String[] recipelist;
}
