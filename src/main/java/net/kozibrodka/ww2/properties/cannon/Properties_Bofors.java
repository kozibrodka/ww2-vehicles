package net.kozibrodka.ww2.properties.cannon;

import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.model.cannon.ModelBofors;
import net.kozibrodka.ww2.properties.Cannon_properties;
import net.kozibrodka.ww2.properties.ContentEnum;
import net.kozibrodka.ww2.properties.NationEnum;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class Properties_Bofors extends Cannon_properties {

    public Properties_Bofors(){
        /// Main
        name = "classic_Bofors";
        longName = "Bofors 40mm AA Gun";
        przedmiot = mod_Vehicles.cannonClassic_Bofors;
        contentE = ContentEnum.CLASSIC;
        nationE = NationEnum.USA;

        /// Size and Health
        artWidth = 2.0F;
        artHeight = 1.10F;
        MAX_HEALTH = 150;

        /// Points and Visuals
        if(SdkEnvTool.isEnvClient()) {
            model = new ModelBofors();
        }
        setTextures(
                "AAAllies"
        );
        setPlayerPos( // (x, y, z)
                tab(-20, -10, -50)
        );
        setCannonPos( // (x, y, z, lenght)
                tab(-38, 67, 25, 300)
        );
        setShellOffsets( // (y, z)
                tab(-17, 0)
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
        numCargoSlots = 5;
        numBulletSlots = 5;
        numShellSlots = 5;

        /// Combat
        isAntiAircraft = true;
        shootDelay = 20;
        recoil = 5;
        cannonDamage = 25;
        cannonVehicleDamage = 20;
        cannonPenetration = 2.5F;
        cannonBulletDrop = 0.005F;
        cannonMuzzleVelocity = 3.0F;
        cannonSpread = 1.0F;
        cannonExploPower = 4.0F;
        cannonRange = 20;

        /// Turret Physics
        topViewLimit = 90.0F; // elewacja działa
        bottomViewLimit = 0; // depresja działa
        maxCannonDeviation = 180F;
        cannonPitchSpeed = 2F;
        cannonYawSpeed = 2F;

        /// Movement Physics
        bodyTurnSpeed = 1F;

        /// Crafting
        recipelist[0] = "QW ";
        recipelist[1] = "ASD";
        recipelist[2] = "X X";
        recipelist[3] = "X X";
        recipeItem[0] = new ItemStack(ww2Parts.aaBarrel); /// "Q" | body-gun //TODO itemsy z Planes...
        recipeItem[1] = new ItemStack(Item.IRON_INGOT); /// "W" | turret
        recipeItem[3] = new ItemStack(Item.IRON_INGOT); /// "A" | engine
        recipeItem[4] = new ItemStack(ww2Parts.gunShield); /// "S" | body
        recipeItem[5] = new ItemStack(Item.DYE, 1, 2); /// "D" | symbol
        recipeItem[6] = new ItemStack(ww2Parts.largeWheel); /// "X" | wheel

    }
}
