package net.kozibrodka.ww2.entity.bullet;

import net.kozibrodka.sdk_api.utils.*;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.util.Identifier;

public class BulletAircraftRocket extends SdkVehicleHullRocket {

    public BulletAircraftRocket(World world) {
        super(world);
    }

    public BulletAircraftRocket(World world, double d, double d1, double d2) {
        super(world, d, d1, d2);
    }

    public BulletAircraftRocket(World world, Entity entity, SdkItemGun sdkitemgun, float spawnX, float spawnY, float spawnZ, float addYaw,
                                float addPitch)
    {
        super(world, entity, sdkitemgun, spawnX, spawnY, spawnZ, addYaw, addPitch);
    }

    @Override
    public Identifier getHandlerIdentifier() {
        return Identifier.of(mod_Vehicles.MOD_ID, "SdkEntityBulletAircraftRocket");
    }
}
