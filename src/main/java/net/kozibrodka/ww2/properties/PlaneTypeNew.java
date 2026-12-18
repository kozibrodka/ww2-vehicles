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
        texture = klasa.texture;
        modelNew = klasa.modelNew;
        planeWidth = klasa.planeWidth;
        planeHeight = klasa.planeHeight;
        sloped = klasa.sloped;
        slopedPitch = klasa.slopedPitch;
        contentE = klasa.contentE;
        nationE = klasa.nationE;
        MAX_HEALTH = klasa.MAX_HEALTH;

        barrelX = klasa.barrelX;
        barrelY = klasa.barrelY;
        barrelZ = klasa.barrelZ;
        bombXOffset = klasa.bombXOffset;
        bombYOffset = klasa.bombYOffset;
        bombZOffset = klasa.bombZOffset;

        propellerX = klasa.propellerX;
        propellerY = klasa.propellerY;
        propellerZ = klasa.propellerZ;

        hasGuns = klasa.hasGuns;
        hasBombs = klasa.hasBombs;
        planeShootDelay = klasa.planeShootDelay;
        planeBombDelay = klasa.planeBombDelay;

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

        playerYOffset = klasa.playerYOffset;
        playerZOffset = klasa.playerZOffset;
        playerXOffset = klasa.playerXOffset;

        numPassengers = klasa.numPassengers;
        seatsX = klasa.seatsX;
        seatsY = klasa.seatsY;
        seatsZ = klasa.seatsZ;
        passengerL = klasa.passengerL;
        if (klasa.passengerL > 0) {
            seatsX[passengerL] = klasa.seatsX[klasa.passengerL];
            seatsY[passengerL] = klasa.seatsX[klasa.passengerL];
            seatsZ[passengerL] = klasa.seatsX[klasa.passengerL];
        }

        renderXoffset = klasa.renderXoffset;
        renderYoffset = klasa.renderYoffset;
        renderZoffset = klasa.renderZoffset;

        recipeItem = klasa.recipeItem;
        recipelist = klasa.recipelist;


        types.add(this);
    }

    public float maxPropSpeed;
    public float takeOffSpeed;
    public int barrelX;
    public int barrelY;
    public int barrelZ;
    public int bombXOffset;
    public int bombYOffset;
    public int bombZOffset;
    public int propellerX;
    public int propellerY;
    public int propellerZ;
    public int numPassengers;
    public int passengerL;
    public boolean hasGuns;
    public String longName;
    public String name;
    public String texture;
    public int MAX_HEALTH;
    public int planeShootDelay;
    public int planeBombDelay;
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
    public String bombSound;
    public double playerYOffset;
    public double playerXOffset;
    public double playerZOffset;
    public int seatsX[];
    public int seatsY[];
    public int seatsZ[];
    public boolean sloped;
    public int slopedPitch;

    public ModelPlaneNew modelNew;
    public static List<PlaneTypeNew> types = new ArrayList<>();
    public Item przedmiot;
    public int planeFuelAdd;
    public float planeWidth;
    public float planeHeight;
    public ContentEnum contentE;
    public NationEnum nationE;
    public float renderXoffset;
    public float renderYoffset;
    public float renderZoffset;

    public ItemStack[] recipeItem;
    public String[] recipelist;
}