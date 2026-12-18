package net.kozibrodka.ww2.item;

import net.kozibrodka.sdk_api.utils.SdkEntityBullet;
import net.kozibrodka.sdk_api.utils.SdkEntityCasing;
import net.kozibrodka.sdk_api.utils.SdkItemGun;
import net.kozibrodka.ww2.entityBullet.TankBulletMachineGun;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.util.Identifier;

public class SdkItemGunMachineGun extends SdkItemGun {

    public SdkItemGunMachineGun(Identifier i) {
        super(i);
        firingSound = "ww2:bullet";
        requiredBullet = Item.MAP;
        numBullets = 1;
        damage = 10;
        muzzleVelocity = 4F;
        spread = 2.0F;
        useDelay = 1;
        recoil = 1.0F;
        soundRangeFactor = 4F;
        penetration = 2.0F;
        doRenderHud = 1; /// Brak Huda + wyłączone strzelanie. //todo zamień na false po update.
    }

    @Override
    public boolean useOryginal(ItemStack itemstack, World world, Entity entity, float f, float f1, float f2, float f3, float f4) {
        if(entity instanceof PlayerEntity){
            return false;
        }else{
            return this.fireBullet(world, entity, itemstack, false, f, f1, f2, f3, f4);
        }
    }

    @Override
    public SdkEntityBullet getBulletEntity(World world, Entity entity, float f, float f1, float f2, float f3, float f4) {
        System.out.println("daje kile");
        return new TankBulletMachineGun(world, entity, this, f, f1, f2, f3, f4);
    }

    @Override
    public SdkEntityCasing getBulletCasingEntity(World world, Entity entity, float f) {
        return null;
    }

    //todo zobacz jakby useOryginal edytować i ten item byłby od razu do craftingu.
}
