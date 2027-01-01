package net.kozibrodka.ww2.properties.cannon;

import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.model.cannon.ModelFlakvierling;
import net.kozibrodka.ww2.properties.Cannon_properties;
import net.kozibrodka.ww2.properties.ContentEnum;
import net.kozibrodka.ww2.properties.NationEnum;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class Properties_Flakvierling extends Cannon_properties {

    public Properties_Flakvierling(){
        /// Main
        name = "classic_Flakvierling";
        longName = "Flakvierling-38 AA Gun";
        przedmiot = mod_Vehicles.cannonClassic_Flakvierling;
        contentE = ContentEnum.CLASSIC;
        nationE = NationEnum.GERMANY;

        /// Size and Health
        artWidth = 2.0F;
        artHeight = 1.05F;
        MAX_HEALTH = 200;

        /// Points and Visuals
        if(SdkEnvTool.isEnvClient()) {
            model = new ModelFlakvierling();
        }
        setTextures(
                "AAAxis"
        );
        setPlayerPos( // (x, y, z)
                tab(-40, 0, -50) // przed przeskalowaniem, chyba zniwelowalem buga
        );
        setCannonPos( // (x, y, z, lenght)
                tab(0, 88, 0, 188)
        );
        setShellOffsets( // (y, z)
                tab(-13, 25),
                tab(-63, 25),
                tab(-13,-25),
                tab(-63,-25)
        );
        setRenderOffsets( // (x, y, z) - float
                tab(0F, 0F, 0F, 0F)
        );
        setRenderScale(
                tab(1.0F, 1.0F, 1.0F)
        );

        /// Sound
        cannonShootSound = "ww2:aafire";
        overheatSound = "planes:barreload";

        /// Inventory
        numCargoSlots = 0;
        numBulletSlots = 0;
        numShellSlots = 5;

        /// Combat
        isAntiAircraft = true;
        shootDelay = 4;
        recoil = 5;
        cannonDamage = 25;
        cannonVehicleDamage = 10;
        cannonPenetration = 2.5F;
        cannonBulletDrop = 0.005F;
        cannonMuzzleVelocity = 3.2F;
        cannonSpread = 1.3F;
        cannonExploPower = 4.0F;
        cannonRange = 20;

        /// Turret Physics
        topViewLimit = 90.0F; // elewacja działa
        bottomViewLimit = -10.F; // depresja działa
        maxCannonDeviation = 180.0F;
        cannonPitchSpeed = 2.0F;
        cannonYawSpeed = 2.4F;

        /// Movement Physics
        bodyTurnSpeed = 0.0F;

        /// Crafting
        recipelist[0] = "QWQ";
        recipelist[1] = "ASD";
        recipelist[2] = "QCQ";
        recipelist[3] = "   ";
        recipeItem[0] = new ItemStack(ww2Parts.aaBarrel); /// "Q" | body-gun
        recipeItem[1] = new ItemStack(Item.IRON_INGOT); /// "W" | turret
        recipeItem[3] = new ItemStack(Item.IRON_INGOT); /// "A" | engine
        recipeItem[4] = new ItemStack(ww2Parts.gunShield); /// "S" | body
        recipeItem[5] = new ItemStack(Item.DYE,1,8); /// "D" | symbol
        recipeItem[7] = new ItemStack(Item.LEATHER); /// "C" | track

//        barrelLength = 188;
//        barrelPivotXOffset = 0;
//        barrelPivotYOffset = 88;
//        barrelPivotZOffset = 0;

//        shellYOffset = new double[numBarrels];
//        shellZOffset = new double[numBarrels];
//
//        shellYOffset[0] = -13    /100.0D;
//        shellZOffset[0] = 25     /100.0D;
//
//        shellYOffset[1] = -63    /100.0D;
//        shellZOffset[1] = 25     /100.0D;
//
//        shellYOffset[2] = -81    /100.0D;
//        shellZOffset[2] = -25    /100.0D;
//
//        shellYOffset[3] = -63    /100.0D;
//        shellZOffset[3] = -25    /100.0D;


//        renderYoffset = -artHeight/2.0F;

    }

}
