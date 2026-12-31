package net.kozibrodka.ww2.item.gun;

import net.kozibrodka.ww2.entity.bullet.BulletAircraftRocket;
import net.kozibrodka.sdk_api.utils.SdkEntityBullet;
import net.kozibrodka.sdk_api.utils.SdkEntityCasing;
import net.kozibrodka.sdk_api.utils.SdkItemGun;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.util.Identifier;

public class GunAircraftRocketPanzer extends SdkItemGun
{

    public GunAircraftRocketPanzer(Identifier i)
    {
        super(i);
        firingSound = "ww2:rocket";
        numBullets = 1;
        damage = 30;
        panzerDamage = 60;
        muzzleVelocity = 1.5F;
        spread = 0.0F;
        useDelay = 1;
        recoil = 0.0F;
        penetration = 3.5F;
        explosionPower = 1F;
        explosionBlocks = false;
        bulletWidth = 0.25F;
        bulletHeight = 0.25F;
        doRenderHud = false; /// Brak Huda
        requiredBullet = Item.MAP;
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

    @Override
    public boolean useOryginal(ItemStack itemstack, World world, Entity entity, float f, float f1, float f2, float f3, float f4) {
        if(entity instanceof PlayerEntity){ /// wyłączone strzelanie poprzez itemRightClick!
            return false;
        }else{
            return this.fireBullet(world, entity, itemstack, false, f, f1, f2, f3, f4);
        }
    }
}
