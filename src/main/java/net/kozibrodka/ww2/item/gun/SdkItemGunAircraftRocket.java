package net.kozibrodka.ww2.item.gun;

import net.kozibrodka.ww2.entity.bullet.BulletAircraftRocket;
import net.kozibrodka.sdk_api.utils.SdkEntityBullet;
import net.kozibrodka.sdk_api.utils.SdkEntityCasing;
import net.kozibrodka.sdk_api.utils.SdkItemGun;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.util.Identifier;

public class SdkItemGunAircraftRocket extends SdkItemGun
{

    public SdkItemGunAircraftRocket(Identifier i)
    {
        super(i);
        firingSound = "ww2:rocket";
        requiredBullet = Item.MAP;
        numBullets = 1;
        damage = 30;
        muzzleVelocity = 1.5F;
        spread = 0.0F;
        useDelay = 1;
        recoil = 0.0F;
        penetration = 3;
        soundRangeFactor = 4F;
        explosionPower = 2F;
        bulletWidth = 0.25F;
        bulletHeight = 0.25F;
    }

    @Override
    public SdkEntityBullet getBulletEntity(World world, Entity entity, float f, float f1, float f2, float f3, float f4)
    {
        return new BulletAircraftRocket(world, entity, this, f, f1, f2, f3, f4);
    }

    @Override
    public SdkEntityCasing getBulletCasingEntity(World world, Entity entity, float f)
    {
        return null;
    }
}
