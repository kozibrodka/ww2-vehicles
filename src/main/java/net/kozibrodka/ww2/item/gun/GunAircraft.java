package net.kozibrodka.ww2.item.gun;

import net.kozibrodka.ww2.entity.bullet.BulletAircraft;
import net.kozibrodka.sdk_api.utils.SdkEntityBullet;
import net.kozibrodka.sdk_api.utils.SdkEntityCasing;
import net.kozibrodka.sdk_api.utils.SdkItemGun;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.util.Identifier;

public class GunAircraft extends SdkItemGun {

    public GunAircraft(Identifier i) {
        super(i);
        firingSound = "ww2:bullet";
        numBullets = 1;
        damage = 10;
        panzerDamage = 7;
        muzzleVelocity = 4F;
        spread = 2.0F;
        useDelay = 1;
        recoil = 1.0F;
        soundRangeFactor = 4F;
        penetration = 3.5F;
        bulletWidth = 0.15F;
        bulletHeight = 0.15F;
        doRenderHud = false; /// Brak Huda
        requiredBullet = Item.MAP;
    }

    @Override
    public SdkEntityBullet getBulletEntity(World world, Entity entity, float f, float f1, float f2, float f3, float f4) {
        return new BulletAircraft(world, entity, this, f, f1, f2, f3, f4);
    }

    @Override
    public SdkEntityCasing getBulletCasingEntity(World world, Entity entity, float f) {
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
