package net.kozibrodka.ww2.properties.cannon;

import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.model.cannon.ModelBofors;
import net.kozibrodka.ww2.properties.Cannon_properties;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class Properties_Bofors extends Cannon_properties {

    public Properties_Bofors(){
        name = "classic_Bofors"; //todo classic_
        longName = "Bofors 40mm AA Gun";
        if(SdkEnvTool.isEnvClient()) {
            model = new ModelBofors();
        }
        texture = "AAAllies.png";
        przedmiot = mod_Vehicles.bofors;
        shootSound = "ww2:aafire";
        overheatSound = "planes:barreload";
        isAntiAircraft = true;
//        numBarrels = 1;
//        barrelLength = 294;
//        barrelPivotXOffset = -38;
//        barrelPivotYOffset = -38;
//        barrelPivotZOffset = 25;
//        shellYOffset = new double[numBarrels];
//        shellZOffset = new double[numBarrels];
//        shellYOffset[0] = -13  /100.0D;
//        shellZOffset[0] = 0    /100.0D;

        MAX_HEALTH = 100;
        artWidth = 2.0F;
        artHeight = 2.10F; /// 2.0F OG
//        playerXOffset = 0; ///6
//        playerYOffset = -106; /// -1
//        playerZOffset = -50;
        numCargoSlots = 5;
        numBulletSlots = 5;
        numShellSlots = 5;

        setShellOffsets( // (y, z)
                tab(-13, 0)
        );

        setPlayerPos( // (x, y, z)
                tab(0, -1, -50)
        );

        setCannonPos( // (x, y, z, lenght)
                tab(-38, 67, 25, 294)
        );

        setRenderOffsets( // (x, y, z) - float
                tab(0F, -artHeight/2.0F, 0F)
        );



        topViewLimit = 90.0F;
        bottomViewLimit = 0;
        maxCannonDeviation = 180F;
        cannonPitchSpeed = 2F;
        cannonYawSpeed = 2F;
        bodyTurnSpeed = 1F;

        shootDelay = 20;
        recoil = 5;
        cannonDamage = 25;
        cannonVehicleDamage = 25;
        cannonPenetration = 2.5F;
        cannonBulletDrop = 0.005F;
        cannonSpread = 1.0F;
        cannonMuzzleVelocity = 3.0F;
        cannonExploPower = 4.0F;
        cannonRange = 20;

        renderYoffset = -artHeight/2.0F;

        recipelist[0] = "QW ";
        recipelist[1] = "ASD";
        recipelist[2] = "X X";
        recipelist[3] = "X X";
        recipeItem[0] = new ItemStack(ww2Parts.aaBarrel); /// "Q" | body-gun //TODO itemsy z Planes...
        recipeItem[1] = new ItemStack(Item.IRON_INGOT); /// "W" | turret
        recipeItem[3] = new ItemStack(Item.IRON_INGOT); /// "A" | engine
        recipeItem[4] = new ItemStack(Block.IRON_BLOCK); /// "S" | body
        recipeItem[5] = new ItemStack(Item.DYE, 1, 2); /// "D" | symbol
        recipeItem[6] = new ItemStack(ww2Parts.wheel); /// "X" | wheel //todo LARGE WHEEL

    }
}
