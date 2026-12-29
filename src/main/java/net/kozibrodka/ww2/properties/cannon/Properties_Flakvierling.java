package net.kozibrodka.ww2.properties.cannon;

import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.model.cannon.ModelFlakvierling;
import net.kozibrodka.ww2.properties.Cannon_properties;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class Properties_Flakvierling extends Cannon_properties {

    public Properties_Flakvierling(){
        name = "classic_Flakvierling";
        longName = "Flakvierling-38 AA Gun";
        if(SdkEnvTool.isEnvClient()) {
            model = new ModelFlakvierling();
        }
        przedmiot = mod_Vehicles.flakvierling;
        cannonShootSound = "ww2:aafire";
        overheatSound = "planes:barreload";
        isAntiAircraft = true;
        numBarrels = 4;

        setTextures(
                "AAAxis"
        );

        barrelLength = 188;
        barrelPivotXOffset = 0;
        barrelPivotYOffset = 88;
        barrelPivotZOffset = 0;

        shellYOffset = new double[numBarrels];
        shellZOffset = new double[numBarrels];

        shellYOffset[0] = -13    /100.0D;
        shellZOffset[0] = 25     /100.0D;

        shellYOffset[1] = -63    /100.0D;
        shellZOffset[1] = 25     /100.0D;

        shellYOffset[2] = -81    /100.0D;
        shellZOffset[2] = -25    /100.0D;

        shellYOffset[3] = -63    /100.0D;
        shellZOffset[3] = -25    /100.0D;

        MAX_HEALTH = 100;
        artWidth = 2.0F;
        artHeight = 1.0F;
        playerXOffset = -13;
        playerYOffset = 6;
        playerZOffset = -50;
        numCargoSlots = 0;
        numBulletSlots = 0;
        numShellSlots = 5;

        topViewLimit = 90F;
        bottomViewLimit = 0F;
        maxCannonDeviation = 180F;
        cannonPitchSpeed = 3F;
        cannonYawSpeed = 3F;
        bodyTurnSpeed = 3F;

        shootDelay = 10;
        recoil = 5;
        cannonDamage = 25;
        cannonVehicleDamage = 25;
        cannonPenetration = 2.5F;
        cannonBulletDrop = 0.005F;
        cannonSpread = 0.0F;
        cannonMuzzleVelocity = 3.0F;
        cannonExploPower = 4.0F;
        cannonRange = 20;

        renderYoffset = -artHeight/2.0F;

        recipelist[0] = "QWQ";
        recipelist[1] = "ASD";
        recipelist[2] = "QCQ";
        recipelist[3] = "   ";
        recipeItem[0] = new ItemStack(ww2Parts.aaBarrel); /// "Q" | body-gun
        recipeItem[1] = new ItemStack(Item.IRON_INGOT); /// "W" | turret
        recipeItem[3] = new ItemStack(Item.IRON_INGOT); /// "A" | engine
        recipeItem[4] = new ItemStack(Block.IRON_BLOCK); /// "S" | body
        recipeItem[5] = new ItemStack(Item.DYE,1,8); /// "D" | symbol
        recipeItem[7] = new ItemStack(Item.LEATHER); /// "C" | track
    }

}
