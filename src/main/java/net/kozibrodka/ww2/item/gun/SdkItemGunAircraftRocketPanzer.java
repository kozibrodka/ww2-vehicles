package net.kozibrodka.ww2.item.gun;

import net.kozibrodka.ww2.entity.bullet.SdkEntityBulletAircraftRocket;
import net.kozibrodka.sdk_api.utils.SdkEntityBullet;
import net.kozibrodka.sdk_api.utils.SdkEntityCasing;
import net.kozibrodka.sdk_api.utils.SdkItemGun;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.util.Identifier;

public class SdkItemGunAircraftRocketPanzer extends SdkItemGun
{

    public SdkItemGunAircraftRocketPanzer(Identifier i)
    {
        super(i);
        firingSound = "ww2:rocket";
        requiredBullet = Item.MAP;
        numBullets = 1;
        damage = 50;
        muzzleVelocity = 1.5F;
        spread = 0.0F;
        useDelay = 1;
        recoil = 0.0F;
        penetration = 3;
        explosionPower = 3F;
        explosionBlocks = false;
    }

    @Override
    public SdkEntityBullet getBulletEntity(World world, Entity entity, float f, float f1, float f2, float f3, float f4)
    {
//        System.out.println("lets goo rocket");
        return new SdkEntityBulletAircraftRocket(world, entity, this, f, f1, f2, f3, f4);
//        return new SdkEntityBulletAircraftRocketPanzer(world, entity, this, f, f1, f2, f3, f4);
    }

    @Override
    public SdkEntityCasing getBulletCasingEntity(World world, Entity entity, float f)
    {
        return null;
    }
}
