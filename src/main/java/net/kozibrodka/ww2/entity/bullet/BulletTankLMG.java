package net.kozibrodka.ww2.entity.bullet;

import net.kozibrodka.sdk_api.utils.SdkItemGun;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.util.Identifier;

public class BulletTankLMG extends SdkVehicleHullBullet {

    public BulletTankLMG(World world)
    {
        super(world);
    }

    public BulletTankLMG(World world, double d, double d1, double d2)
    {
        super(world, d, d1, d2);
    }

    public BulletTankLMG(World world, Entity entity, SdkItemGun sdkitemgun, float f, float f1, float f2, float f3,
                         float f4)
    {
        super(world, entity, sdkitemgun, f, f1, f2, f3, f4);
    }

    @Override
    public Identifier getHandlerIdentifier() {
        return Identifier.of(mod_Vehicles.MOD_ID, "TankBulletMachineGun");
    }


}
