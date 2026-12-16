package net.kozibrodka.ww2.properties;

import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.model.ModelPlaneNew;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/// Plane Propeties (change name later propably...)
public class Plane_properties {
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
    public int planeFuelAdd;
    public boolean sloped;
    public int slopedPitch;
    public float planeWidth;
    public float planeHeight;
    public ContentEnum contentE;
    public NationEnum nationE;


    public ModelPlaneNew modelNew;
    public Item przedmiot;

    public float renderXoffset;
    public float renderYoffset;
    public float renderZoffset;

    public ItemStack[] recipeItem = new ItemStack[8];
    public String[] recipelist = new String[3];

//    recipelist[0] = "SSWMS";
//    recipelist[1] = "TBCEP";
//    recipelist[2] = "SSWMS";
//    recipeItem[0] = new ItemStack(Item.DYE, 1, XXX); /// "S" | symbol-dye
//    recipeItem[1] = new ItemStack(ww2Parts.XXXXX); /// "W" | wing
//    recipeItem[2] = new ItemStack(ww2Parts.XXXXX); /// "M" | machine-gun
//    recipeItem[3] = new ItemStack(ww2Parts.XXXXX); /// "T" | tail
//    recipeItem[4] = new ItemStack(ww2Parts.XXXXX); /// "B" | bomb-bay
//    recipeItem[5] = new ItemStack(ww2Parts.XXXXX); /// "C" | cockpit
//    recipeItem[6] = new ItemStack(ww2Parts.XXXXX); /// "E" | engine
//    recipeItem[7] = new ItemStack(ww2Parts.XXXXX); /// "P" | propeller

}
