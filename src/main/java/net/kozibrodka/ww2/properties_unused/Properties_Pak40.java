package net.kozibrodka.ww2.properties_unused;

import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.model.cannon.ModelPak40;
import net.kozibrodka.ww2.properties.Cannon_properties;

import java.util.Arrays;

public class Properties_Pak40 extends Cannon_properties {

    public Properties_Pak40(){

        /// PROPS NOT SER A LITTLE.

        name = "pak40";
        longName = "Pak40mm";
        if(SdkEnvTool.isEnvClient()) {
            model = new ModelPak40();
        }
//        model = new ModelPak40_new();
//        texture = "skinpak40.png";
        przedmiot = mod_Vehicles.cannonClassic_Pak40;
        cannonShootSound = "ww2:aafire";
        overheatSound = "planes:mp44reload";
        isAntiAircraft = false;
        numBarrels = 50;
        barrelLength = 44;
        barrelPivotXOffset = 0;
        barrelPivotYOffset = 16;
        barrelPivotZOffset = 0;
        shellYOffset = new double[numBarrels];
        shellZOffset = new double[numBarrels];
        Arrays.fill(shellYOffset, 0);
        Arrays.fill(shellZOffset, 0);

        setTextures(
                "Pak40"
        );

        MAX_HEALTH = 100;
        artWidth = 2.0F;
        artHeight = 1.0F;
        playerXOffset = -8;
        playerYOffset = 28;
        playerZOffset = -8;
        numCargoSlots = 0;
        numBulletSlots = 0;
        numShellSlots = 5;

        topViewLimit = 75;
        bottomViewLimit = 0;
        maxCannonDeviation = 15F;
        cannonPitchSpeed = 3F;
        cannonYawSpeed = 3F;
        bodyTurnSpeed = 0F;

        shootDelay = 10;
        recoil = 0;
        cannonDamage = 25;
        cannonVehicleDamage = 25;
        cannonPenetration = 3.5F;
        cannonBulletDrop = 0.005F;
        cannonSpread = 1.0F;
        cannonMuzzleVelocity = 4.0F;
        cannonExploPower = 4.0F;
        cannonRange = 200;
    }

}
