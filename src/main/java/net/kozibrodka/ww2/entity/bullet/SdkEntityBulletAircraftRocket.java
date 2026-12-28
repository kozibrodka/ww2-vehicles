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
        /// USUNIĘTA logika ustawiania kuli przed oczami gracza na postawie kątów... czyste kordy jedynie przychodzą.

        setPositionAndAnglesKeepPrevAngles(spawnX, spawnY, spawnZ, entity.yaw + addYaw, entity.pitch);
        setBoundingBoxSpacing(sdkitemgun.bulletWidth, sdkitemgun.bulletHeight);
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

    @Override
    public void tick(){
        if(timeInAir == 0  && mod_Vehicles.ww2Glass.dev_donfig.debugShellFreeze) { /// DEBUG for setting ShellPosParameters for Tanks. ^
            velocityX = 0;
            velocityY = 0;
            velocityZ = 0;
            return;
        }
        super.tick();
    }

    @Override
    public Identifier getHandlerIdentifier() {
        return Identifier.of(mod_Vehicles.MOD_ID, "SdkEntityBulletAircraftRocket");
    }
}
