package net.kozibrodka.ww2.properties.plane;


import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.model.plane.ModelFokker_125;
import net.kozibrodka.ww2.properties.ContentEnum;
import net.kozibrodka.ww2.properties.NationEnum;
import net.kozibrodka.ww2.properties.Plane_properties;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class Properties_Fokker extends Plane_properties {
    public Properties_Fokker()
    {
        longName = "Fokker Dr.1";
        name = "Fokker";
        if(SdkEnvTool.isEnvClient()) {
            modelNew = new ModelFokker_125();
        }
        przedmiot = mod_Vehicles.Fokker;
        planeWidth = 3F;
        planeHeight = 1.8F;
        MAX_HEALTH = 600;
        sloped = false;
        slopedPitch = 0;
        contentE = ContentEnum.CLASSIC;
        nationE = NationEnum.GERMANY;


        setTextures(
                "Fokker"
        );
        setBarrels( // (x, y, z)
                tab(-300, -56,19) /// niezależne od box.minY aktualnie (bo zwykły strzał ala useItem)
        );
        alternatingFire = true;

        setBombs( // (x, y, z)
                tab(0, 190, 0)
        );

        setPropellers( //     (x, y, z)
                new int[]{ 181, 63,  0 } /// old value 0
        );

        setPlayerPos( // (x, y, z)
                tab(0, 100, 0)
        );

        setRenderOffsets(
                tab(0F, -0.275F, 0F, 0.9F)
        );

        setRenderScale( // (x, y, z) 1.0F = default
                tab(-1.0F, -1.0F, 1.0F)
        );


        planeShootDelay = 4;
        planeBombDelay = 999; //999 ? po co?

        numCargoSlots = 0;
        numBulletSlots = 5;
        numBombSlots = 0;
        numRocketSlots = 2;
        planeFuelAdd = 1000;

        maxPropSpeed = 2.0F;
        takeOffSpeed = 2.0F;
        turnLeftModifier = 4.0D;
        turnRightModifier = 4.0D;
        lookUpModifier = 1.0D;
        lookDownModifier = 1.0D;
        acceleration = 3.0D;
        decceleration = 2.0D;
        maxHeight = 115;

        startSound = "ww2:propstart";
        startSoundLength = 20;
        propSound = "ww2:propsound";
        propSoundLength = 30;
        shootSound = "ww2:bullet";
        bombSound = "ww2:bomb";


        recipelist[0] = "SSWMS";
        recipelist[1] = "T CEP";
        recipelist[2] = "SSWMS";
        recipeItem[0] = new ItemStack(Item.DYE, 1, 1); /// "S" | symbol-dye
        recipeItem[1] = new ItemStack(ww2Parts.triplaneWing); /// "W" | wing
        recipeItem[2] = new ItemStack(ww2Parts.machinegun); /// "M" | machine-gun
        recipeItem[3] = new ItemStack(ww2Parts.woodenTail); /// "T" | tail
        recipeItem[5] = new ItemStack(ww2Parts.woodenCockpit); /// "C" | cockpit
        recipeItem[7] = new ItemStack(ww2Parts.woodenPropeller); /// "P" | propeller


    }

}
