package net.kozibrodka.ww2.entity.bullet;

import net.kozibrodka.sdk_api.utils.SdkEntityBullet;
import net.kozibrodka.sdk_api.utils.SdkEntityShell;
import net.kozibrodka.ww2.entity.EntityCannon;
import net.kozibrodka.ww2.entity.EntityTank;
import net.kozibrodka.ww2.properties.CannonType;
import net.kozibrodka.ww2.properties.LandVehicleType;
import net.kozibrodka.ww2.properties.TankType;
import net.minecraft.world.World;

public class ShellFactory {

//    public static void fireShellBasedOnType(World world, EntityTank tankEntity, TankType tankType, EntityTank.ShellType shellEnum){
//        switch (shellEnum){
//            case AP -> world.spawnEntity(new TankShellAP(world, tankEntity, tankType))
//        }
//    }

    public static SdkEntityBullet getShellBasedOnTank(World world, EntityTank tankEntity, LandVehicleType tankType, ShellEnum shellEnum){
        switch (shellEnum){
            case AP -> {
                return new TankShellAP(world, tankEntity, tankType);
            }
            case HE -> {
                return new TankShellHE(world, tankEntity, tankType);
            }
            case OBS -> {
                return new TankShellOBS(world, tankEntity, tankType);
            }
            case AA -> {
                return new SdkEntityAAShell(world, tankEntity, tankType);
            }
        }
        return null;
    }

    public static SdkEntityBullet getShellBasedOnCannon(World world, EntityCannon entityCannon, CannonType cannonType, ShellEnum shellEnum){
        switch (shellEnum){
            case AP -> {
                return new TankShellAP(world, entityCannon, cannonType);
            }
            case HE -> {
                return new TankShellHE(world, entityCannon, cannonType);
            }
            case AA -> {
                return new SdkEntityAAShell(world, entityCannon, cannonType);
            }
//            case OBS -> {
//                return new TankShellOBS(world, entityCannon, cannonType);
//            }
        }
        return null;
    }
}
