package net.kozibrodka.ww2.properties;

import net.kozibrodka.ww2.model.ModelPlaneNew;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class PlaneTypeNew {

    public PlaneTypeNew(Plane_properties klasa) {

        longName = klasa.longName;
        name = klasa.name;
        przedmiot = klasa.przedmiot;
        textures = klasa.textures;
        numCamos = klasa.numCamos;
        modelNew = klasa.modelNew;
        planeWidth = klasa.planeWidth;
        planeHeight = klasa.planeHeight;
        sloped = klasa.sloped;
        slopedPitch = klasa.slopedPitch;
        contentE = klasa.contentE;
        nationE = klasa.nationE;
        MAX_HEALTH = klasa.MAX_HEALTH;

        alternatingFire = klasa.alternatingFire;
        numBarrels = klasa.numBarrels;
        barrelX = klasa.barrelX; /// Przód(x), Prawo(z) = wartość na plus
        barrelY = klasa.barrelY;
        barrelZ = klasa.barrelZ;

        bombXOffset = klasa.bombXOffset; /// Przód(x), Prawo(z) = wartość na plus
        bombYOffset = klasa.bombYOffset;
        bombZOffset = klasa.bombZOffset;

        numPropellers = klasa.numPropellers;
        propellerX = klasa.propellerX; /// Przód(x), Prawo(z) = wartość na plus
        propellerY = klasa.propellerY;
        propellerZ = klasa.propellerZ;

        planeShootDelay = klasa.planeShootDelay;
        planeBombDelay = klasa.planeBombDelay;
        planeRocketDelay = klasa.planeRocketDelay;

        numCargoSlots = klasa.numCargoSlots;
        numBulletSlots = klasa.numBulletSlots;
        numBombSlots = klasa.numBombSlots;
        numRocketSlots = klasa.numRocketSlots;
        planeFuelAdd = klasa.planeFuelAdd;

        maxPropSpeed = klasa.maxPropSpeed;
        takeOffSpeed = klasa.takeOffSpeed;
        turnLeftModifier = klasa.turnLeftModifier;
        turnRightModifier = klasa.turnRightModifier;
        lookUpModifier = klasa.lookUpModifier;
        lookDownModifier = klasa.lookDownModifier;
        acceleration = klasa.acceleration;
        decceleration = klasa.decceleration;
        maxHeight = klasa.maxHeight;

        startSound = klasa.startSound;
        startSoundLength = klasa.startSoundLength;
        propSound = klasa.propSound;
        propSoundLength = klasa.propSoundLength;
        shootSound = klasa.shootSound;
        bombSound = klasa.bombSound;

        playerYOffset = klasa.playerYOffset; /// Przód(x), Prawo(z) = wartość na plus
        playerZOffset = klasa.playerZOffset;
        playerXOffset = klasa.playerXOffset;

        if(numBulletSlots > 0){
            hasGuns = true;
        }
        if(numBombSlots > 0){
            hasBombs = true;
        }
        if(numRocketSlots > 0){
            hasRockets = true;
        }

        numPassengers = klasa.numPassengers;
        passengerSeats = klasa.passengerSeats;

        renderXoffset = klasa.renderXoffset;
        renderYoffset = klasa.renderYoffset;
        renderZoffset = klasa.renderZoffset;
        renderPivotY = klasa.renderPivotY;
        renderXScale = klasa.renderXScale;
        renderYScale = klasa.renderYScale;
        renderZScale = klasa.renderZScale;

        recipeItem = klasa.recipeItem;
        recipelist = klasa.recipelist;


        types_plane.add(this);
    }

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
    public boolean hasGuns;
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
    public boolean hasBombs;
    public boolean hasRockets;
    public String bombSound;
    public double playerYOffset;
    public double playerXOffset;
    public double playerZOffset;
    public int numPassengers;
    public PassengerSeatData passengerSeats[];
    public boolean sloped;
    public int slopedPitch;

    public ModelPlaneNew modelNew;
    public static List<PlaneTypeNew> types_plane = new ArrayList<>();
    public Item przedmiot;
    public int planeFuelAdd;
    public float planeWidth;
    public float planeHeight;
    public ContentEnum contentE;
    public NationEnum nationE;
    public float renderXoffset;
    public float renderYoffset;
    public float renderZoffset;
    public float renderPivotY;
    public float renderXScale;
    public float renderYScale;
    public float renderZScale;

    public ItemStack[] recipeItem;
    public String[] recipelist;
}