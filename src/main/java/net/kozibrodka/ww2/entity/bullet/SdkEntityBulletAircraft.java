package net.kozibrodka.ww2.entity.bullet;


import net.kozibrodka.sdk_api.utils.RecoilAccess;
import net.kozibrodka.sdk_api.utils.SdkItemGun;
import net.kozibrodka.sdk_api.utils.SdkMap;
import net.kozibrodka.ww2.item.gun.SdkItemGunAircraft;
import net.kozibrodka.sdk_api.utils.SdkEntityBullet;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.util.Identifier;

public class SdkEntityBulletAircraft extends SdkEntityBullet { //todo to może być wspólna klasa EntityBehicleBullet w sumie

    public SdkEntityBulletAircraft(World world)
    {
        super(world);
        setBoundingBoxSpacing(0.35F, 0.35F);
    }

    public SdkEntityBulletAircraft(World world, double d, double d1, double d2)
    {
        super(world, d, d1, d2);
        setBoundingBoxSpacing(0.35F, 0.35F);
    }

    public SdkEntityBulletAircraft(World world, Entity entity, SdkItemGun sdkitemgun, float spawnX, float spawnY, float spawnZ, float addYaw,
                                   float addPitch)
    {
        this(world);
        setBoundingBoxSpacing(0.35F, 0.35F);
        owner = entity;
        damage = sdkitemgun.damage;
        penetration = sdkitemgun.penetration;
        bulletDrop = sdkitemgun.bulletDrop;
        vehicleDamage = sdkitemgun.panzerDamage;
        hsMultiplier = sdkitemgun.headshotMultiplier;
        spread = sdkitemgun.spread;
        ricochetAngle = sdkitemgun.ricochetMaxAngle;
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
        doFlash(true); /// Jednak jest potrzebne, to jedyne miejsce wywołania w całym API + konstruktor remote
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
        return Identifier.of(mod_Vehicles.MOD_ID, "SdkEntityBulletAircraft");
    }
}
