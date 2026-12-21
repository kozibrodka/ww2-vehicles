package net.kozibrodka.ww2.entity.bullet;

import net.kozibrodka.sdk_api.utils.*;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.item.gun.SdkItemGunAircraftRocket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.util.Identifier;

public class SdkEntityBulletAircraftRocket  extends SdkEntityShell {

    public SdkEntityBulletAircraftRocket(World world) {
        super(world);
        setBoundingBoxSpacing(0.25F, 0.25F);
    }

    public SdkEntityBulletAircraftRocket(World world, double d, double d1, double d2) {
        super(world, d, d1, d2);
        setBoundingBoxSpacing(0.25F, 0.25F);
    }

    public SdkEntityBulletAircraftRocket(World world, Entity entity, SdkItemGun sdkitemgun, float spawnX, float spawnY, float spawnZ, float addYaw,
                                         float addPitch)
    {
        this(world);
        setBoundingBoxSpacing(0.25F, 0.25F);
        owner = entity;
        damage = sdkitemgun.damage;
        penetration = sdkitemgun.penetration;
        bulletDrop = sdkitemgun.bulletDrop;
        vehicleDamage = sdkitemgun.panzerDamage;
        hsMultiplier = sdkitemgun.headshotMultiplier;
        spread = sdkitemgun.spread;
        exploPower = sdkitemgun.explosionPower;
        exploDeBlocks = sdkitemgun.explosionBlocks;
        exploFire = sdkitemgun.explosionFire;
        itemGun = sdkitemgun;
        standingEyeHeight = 0.0F;
        setPositionAndAnglesKeepPrevAngles(spawnX, spawnY, spawnZ, entity.yaw + addYaw, entity.pitch);
        setPosition(x, y, z);

        if (entity instanceof LivingEntity) {
            if (entity instanceof PlayerEntity) {
                float f8 = sdkitemgun.recoil / (float) sdkitemgun.useDelay;
                float f9 = f8 / 0.1F;
                if (f9 > 0.0F) {
                    spread = (float) ((double) spread * (1.0D + ((RecoilAccess)entity).getRecoilV() / (double) f9));
                }
            }
            boolean flag = Math.abs(entity.velocityX) > 0.1D || Math.abs(entity.velocityY) > 0.1D || Math.abs(entity.velocityZ) > 0.1D;
            if (flag) {
                spread *= 2.0F;
                if (SdkMap.HEAVYMG_LIST.contains(sdkitemgun)) {
                    spread *= 2.0F;
                }
            }
            if (!entity.onGround) {
                spread *= 2.0F;
                if (SdkMap.HEAVYMG_LIST.contains(sdkitemgun)) {
                    spread *= 2.0F;
                }
            }
            if (entity instanceof PlayerEntity entityplayer) {
                /// Niecelność pierwszego strzału. Domyślnie brak +0.0D
                if (flag) {
                    spread = (float) ((double) spread + sdkitemgun.moveUnAccuracy);
                }
                if (!entity.onGround) {
                    spread = (float) ((double) spread + sdkitemgun.jumpUnAccuracy);
                }
                if (!entityplayer.isSneaking()) {
                    spread = (float) ((double) spread + sdkitemgun.noSneakUnAccuracy);
                }
                if (!((RecoilAccess)entityplayer).getZoomedIn() && SdkMap.SCOPED_LIST.contains(sdkitemgun)) {
                    spread += sdkitemgun.unscopedUnAccuracy;
                }
            }
        }

        if(entity.passenger instanceof PlayerEntity passPlayer){ /// Kiedy strzelam z ATV, owner Bulletsa (czyli od czego dostanie dmg living entity) to będzie gracz a nie ATV.
            owner = passPlayer;
        }
        velocityX = -MathHelper.sin((yaw / 180F) * 3.141593F) * MathHelper.cos((pitch / 180F) * 3.141593F);
        velocityZ = MathHelper.cos((yaw / 180F) * 3.141593F) * MathHelper.cos((pitch / 180F) * 3.141593F);
        velocityY = -MathHelper.sin((pitch / 180F) * 3.141593F);
        setBulletHeading(velocityX, velocityY, velocityZ, sdkitemgun.muzzleVelocity, spread / 2.0F);

        double d2 = 0.0D;
        double d3 = 0.0D;
        double d4 = 0.0D;
        if (entity.vehicle != null) {
            d2 = entity.vehicle.velocityX;
            d3 = entity.vehicle.onGround ? 0.0D : entity.vehicle.velocityY;
            d4 = entity.vehicle.velocityZ;
        }
        velocityX += d2;
        velocityY += d3;
        velocityZ += d4;
    }

    @Override
    public void addMoveParticle(int i) {
        double d = 0.625D;
        double d1 = Math.sqrt(velocityX * velocityX + velocityZ * velocityZ + velocityY * velocityY);
        world.addParticle("smoke", x - (velocityX / d1) * d, y - (velocityY / d1) * d, z - (velocityZ / d1) * d, 0.0D, 0.0D, 0.0D);
    }

//    @Override
//    public void playServerSound(World world) {
//        world.playSound(this, ((SdkItemGun) ww2Parts.itemGunAircraftRocket).firingSound, ((SdkItemGun) ww2Parts.itemGunAircraftRocket).soundRangeFactor, 1.0F / (random.nextFloat() * 0.1F + 0.95F));
//    }

//    @Override
//    public void tick()
//    {
//        baseTick();
//        if(timeInAir == 200)
//        {
//            explode();
//            return;
//        }
//        if(timeInAir % 2 == 0)
//        {
//            double d = 0.625D;
//            double d1 = Math.sqrt(velocityX * velocityX + velocityZ * velocityZ + velocityY * velocityY);
//            world.addParticle("smoke", x - (velocityX / d1) * d, y - (velocityY / d1) * d, z - (velocityZ / d1) * d, 0.0D, 0.0D, 0.0D);
//        }
//        if(inGround)
//        {
//            int i = world.getBlockId(xTile, yTile, zTile);
//            if(i != inTile)
//            {
//                inGround = false;
//                velocityX *= random.nextFloat() * 0.2F;
//                velocityY *= random.nextFloat() * 0.2F;
//                velocityZ *= random.nextFloat() * 0.2F;
//                timeInTile = 0;
//                timeInAir = 0;
//            }
//        } else
//        {
//            timeInAir++;
//        }
//        Vec3d vec3d = Vec3d.createCached(x, y, z);
//        Vec3d vec3d1 = Vec3d.createCached(x + velocityX, y + velocityY, z + velocityZ);
//        HitResult movingobjectposition = world.raycast(vec3d, vec3d1);
//        vec3d = Vec3d.createCached(x, y, z);
//        vec3d1 = Vec3d.createCached(x + velocityX, y + velocityY, z + velocityZ);
//        if(movingobjectposition != null)
//        {
//            vec3d1 = Vec3d.createCached(movingobjectposition.pos.x, movingobjectposition.pos.y, movingobjectposition.pos.z);
//        }
//        Entity entity = null;
//        List list = world.getEntities(this, boundingBox.stretch(velocityX, velocityY, velocityZ).expand(1.0D, 1.0D, 1.0D));
//        double d2 = 0.0D;
//        for(int j = 0; j < list.size(); j++)
//        {
//            Entity entity1 = (Entity)list.get(j);
//            if(!entity1.isCollidable() || (entity1 == owner || owner != null && entity1 == owner.vehicle) && timeInAir < 5 || serverSpawned)
//            {
//                continue;
//            }
//            float f2 = 0.3F;
//            Box axisalignedbb = entity1.boundingBox.expand(f2, f2, f2);
//            HitResult movingobjectposition1 = axisalignedbb.raycast(vec3d, vec3d1);
//            if(movingobjectposition1 == null)
//            {
//                continue;
//            }
//            double d3 = vec3d.distanceTo(movingobjectposition1.pos);
//            if(d3 < d2 || d2 == 0.0D)
//            {
//                entity = entity1;
//                d2 = d3;
//            }
//        }
//
//        if(entity != null)
//        {
//            movingobjectposition = new HitResult(entity);
//        }
//        if(movingobjectposition != null)
//        {
//            int k = world.getBlockId(movingobjectposition.blockX, movingobjectposition.blockY, movingobjectposition.blockZ);
//            if(movingobjectposition.entity != null || k != Block.GRASS.id)
//            {
//                if(movingobjectposition.entity != null)
//                {
//                    int l = damage;
//                    if((owner instanceof Monster) && (movingobjectposition.entity instanceof PlayerEntity))
//                    {
//                        if(world.difficulty == 0)
//                        {
//                            l = 0;
//                        }
//                        if(world.difficulty == 1)
//                        {
//                            l = l / 3 + 1;
//                        }
//                        if(world.difficulty == 3)
//                        {
//                            l = (l * 3) / 2;
//                        }
//                    }
//                    if(movingobjectposition.entity instanceof LivingEntity)
//                    {
//                        SdkTools.attackEntityIgnoreDelay((LivingEntity)movingobjectposition.entity, owner, l);
//                    } else
//                    {
//                        if(movingobjectposition.entity instanceof WW2Plane || movingobjectposition.entity instanceof WW2Tank || movingobjectposition.entity instanceof WW2Truck || movingobjectposition.entity instanceof WW2Cannon)
//                        {
//                            if(movingobjectposition.entity instanceof WW2Truck && penetration >= 1)
//                            {
//                                movingobjectposition.entity.damage(this, l);
//                            }
//                            if(movingobjectposition.entity instanceof WW2Plane && penetration >= 2)
//                            {
//                                movingobjectposition.entity.damage(this, l);
//                            }
//                            if((movingobjectposition.entity instanceof WW2Tank && penetration >= 3) || (movingobjectposition.entity instanceof WW2Cannon && penetration >= 3))
//                            {
//                                movingobjectposition.entity.damage(this, l);
//                            }
//                        }else {
//                            movingobjectposition.entity.damage(owner, l);
//                        }
//                    }
//                }
//                explode();
//            }
//        }
//        x += velocityX;
//        y += velocityY;
//        z += velocityZ;
//        float f = MathHelper.sqrt(velocityX * velocityX + velocityZ * velocityZ);
//        yaw = (float)((Math.atan2(velocityX, velocityZ) * 180D) / 3.1415927410125732D);
//        for(pitch = (float)((Math.atan2(velocityY, f) * 180D) / 3.1415927410125732D); pitch - prevPitch < -180F; prevPitch -= 360F) { }
//        for(; pitch - prevPitch >= 180F; prevPitch += 360F) { }
//        for(; yaw - prevYaw < -180F; prevYaw -= 360F) { }
//        for(; yaw - prevYaw >= 180F; prevYaw += 360F) { }
//        pitch = prevPitch + (pitch - prevPitch) * 0.2F;
//        yaw = prevYaw + (yaw - prevYaw) * 0.2F;
//        float f1 = 1.002557F;
//        float f3 = 0.005F;   //oryginal 0.0F; -opad
//        if(isSubmergedInWater())
//        {
//            for(int i1 = 0; i1 < 4; i1++)
//            {
//                float f4 = 0.25F;
//                world.addParticle("bubble", x - velocityX * (double)f4, y - velocityY * (double)f4, z - velocityZ * (double)f4, velocityX, velocityY, velocityZ);
//            }
//
//            f1 = 0.95F;
//            f3 = 0.03F;
//        }
//        velocityX *= f1;
//        velocityY *= f1;
//        velocityZ *= f1;
//        velocityY -= f3;
//        setPosition(x, y, z);
//    }

//    private void explode()
//    {
//        Explosion explosion = new Explosion(world, null, x, (float)y, (float)z, 2F);
//        explosion.explode();
//        explosion.playExplosionSound(true); ///kaboom phase 2
//        for(int i = 0; i < 32; i++)
//        {
//            world.addParticle("explode", x, y, z, world.random.nextDouble() - 0.5D, world.random.nextDouble() - 0.5D, world.random.nextDouble() - 0.5D);
//            world.addParticle("smoke", x, y, z, world.random.nextDouble() - 0.5D, world.random.nextDouble() - 0.5D, world.random.nextDouble() - 0.5D);
//        }
//
//        markDead();
//    }

    @Override
    public Identifier getHandlerIdentifier() {
        return Identifier.of(mod_Vehicles.MOD_ID, "SdkEntityBulletAircraftRocket");
    }
}
