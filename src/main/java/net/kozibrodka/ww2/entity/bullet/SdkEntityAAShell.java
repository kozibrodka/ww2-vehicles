package net.kozibrodka.ww2.entity.bullet;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kozibrodka.sdk_api.events.SdkGlass;
import net.kozibrodka.sdk_api.utils.*;
import net.kozibrodka.ww2.entity.EntityCannon;
import net.kozibrodka.ww2.entity.EntityTank;
import net.kozibrodka.ww2.entity.WW2EntitySmokeFX;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.properties.CannonType;
import net.kozibrodka.ww2.properties.LandVehicleType;
import net.kozibrodka.ww2.properties.PlaneTypeNew;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.util.Identifier;

import java.util.List;

public class SdkEntityAAShell extends SdkEntityShell { //todo rename bez sdk

    public SdkEntityAAShell(World world)
    {
        super(world);
        setBoundingBoxSpacing(0.25F, 0.25F);
        playSingleplayerSound = true;
    }

    public SdkEntityAAShell(World world, double d, double d1, double d2)
    {
        this(world);
        setBoundingBoxSpacing(0.25F, 0.25F);
        this.setPosition(d, d1, d2);
        this.standingEyeHeight = 0.0F;
        this.serverSpawned = true;
        this.doFlash(false);
        this.bulletDrop = 0.005F; //todo.... usunąć
        this.penetration = 2.5F; //fixme CZekaj czekaj..... to trzeba dodatkowo wysłać przecież bo nie ma ItemGUn
        //todo maxTimeAir - przesłać koniecznie.
    }

    public float spread;
    public float muzzleVelocity;

    public SdkEntityAAShell(World world, EntityTank tank, LandVehicleType tankType)
    {
        /// założenie Entity = Czołg, nie gracz
        this(world);
        this.owner = tank;
        this.damage = tankType.cannonDamage;
        this.vehicleDamage = tankType.cannonVehicleDamage;
        this.penetration = tankType.cannonPenetration;
        this.bulletDrop = tankType.cannonBulletDrop;
        this.spread = tankType.cannonSpread;
        this.muzzleVelocity = tankType.cannonMuzzleVelocity;
        this.exploPower = tankType.cannonExploPower;
        this.exploDeBlocks = true;
        this.exploFire = false;
        this.standingEyeHeight = 0.0F;

        /// optymalization - claudeAI
        double pivotX = tank.automobile.barrelPivotXOffset;
        double pivotY = tank.automobile.barrelPivotYOffset;
        double pivotZ = tank.automobile.barrelPivotZOffset;
        double barrelLength = tank.automobile.barrelLength;

        // Lokalny wektor wylotu lufy względem osi obrotu wieży (pivot + długość lufy)
        double localTipX = pivotX + barrelLength * tank.cosGP;
        double localTipY = pivotY + barrelLength * tank.sinGP;

        // 1. Pozycja wylotu lufy w świecie (jedno wywołanie zamiast dwóch)
        net.modificationstation.stationapi.api.util.math.Vec3d tipOffset = tank.getModelPointTurret(localTipX, localTipY, pivotZ);

        // 2. Kierunek lotu pocisku (sam wektor lufy bez offsetu pivotu)
        net.modificationstation.stationapi.api.util.math.Vec3d dir = tank.getModelDirectionTurret(-tank.cosGP, -tank.sinGP, 0.0);

        double horizontalDistance = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
        float bulletYaw   = (float) Math.toDegrees(Math.atan2(dir.z, dir.x)) - 90.0F;
        float bulletPitch = (float) -Math.toDegrees(Math.atan2(dir.y, horizontalDistance));

        setPositionAndAnglesKeepPrevAngles(
                tipOffset.x,
                tipOffset.y,
                tipOffset.z,
                bulletYaw,
                bulletPitch
        );
        ///

        float f7 = this.spread;
        if (!tank.onGround) {
            f7 *= 2.0F;
        }
        if (tank.passenger instanceof PlayerEntity) {
            this.owner = tank.passenger;
        }
        setBulletHeading(dir.x, dir.y, dir.z, tankType.cannonMuzzleVelocity, f7 / 2.0F);
        doFlash(true);
    }

    public SdkEntityAAShell(World world, EntityCannon cannon, CannonType cannonType)
    {
        this(world);
        this.owner = cannon;
        this.damage = cannonType.cannonDamage;
        this.vehicleDamage = cannonType.cannonVehicleDamage;
        this.penetration = cannonType.cannonPenetration;
        this.bulletDrop = cannonType.cannonBulletDrop;
        this.spread = cannonType.cannonSpread;
        this.muzzleVelocity = cannonType.cannonMuzzleVelocity;
        this.exploPower = cannonType.cannonExploPower;
        this.exploDeBlocks = true;
        this.exploFire = false;
        this.maxTimeAir = cannonType.cannonRange;
        this.standingEyeHeight = 0.0F;
        /// claude AI optymized code
        double pivotX = cannon.cannonType.barrelPivotXOffset;
        double pivotY = cannon.cannonType.barrelPivotYOffset;
        double pivotZ = cannon.cannonType.barrelPivotZOffset;
        double barrelLength = cannon.cannonType.barrelLength; /// Gdyby lufy miały różna długość, potrzebna tablica []

        // Offset konkretnej lufy (np. działko wielolufowe / Flak / podwójna armata)
        double shellOffsetY = cannon.cannonType.shellYOffset[cannon.currentBarrel];
        double shellOffsetZ = cannon.cannonType.shellZOffset[cannon.currentBarrel];

        // Lokalny punkt wylotu lufy w układzie wieżyczki:
        // pivot + długość lufy (po cosGP/sinGP) + pionowy offset lufy obrócony na kołysce (-sinGP/cosGP)
        double localTipX = pivotX + (barrelLength * cannon.cosGP) - (shellOffsetY * cannon.sinGP);
        double localTipY = pivotY + (barrelLength * cannon.sinGP) + (shellOffsetY * cannon.cosGP);
        double localTipZ = pivotZ + shellOffsetZ;

        // 1. Pozycja wylotu konkretnej lufy w świecie (jedno wywołanie zamiast trzech)
        net.modificationstation.stationapi.api.util.math.Vec3d tipOffset = cannon.getModelPointTurret(localTipX, localTipY, localTipZ);

        // 2. Czysty kierunek lotu pocisku (bez offsetu lufy i bez pivotu)
        net.modificationstation.stationapi.api.util.math.Vec3d dir = cannon.getModelDirectionTurret(-cannon.cosGP, -cannon.sinGP, 0.0);

        double horizontalDistance = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
        float bulletYaw   = (float) Math.toDegrees(Math.atan2(dir.z, dir.x)) - 90.0F;
        float bulletPitch = (float) -Math.toDegrees(Math.atan2(dir.y, horizontalDistance));

        setPositionAndAnglesKeepPrevAngles(
                tipOffset.x,
                tipOffset.y,
                tipOffset.z,
                bulletYaw,
                bulletPitch
        );
        ///
        float f7 = this.spread;
        if (!cannon.onGround) {
            f7 *= 2.0F;
        }
        if (cannon.passenger instanceof PlayerEntity) {
            this.owner = cannon.passenger;
        }

        setBulletHeading(dir.x, dir.y, dir.z, cannonType.cannonMuzzleVelocity, f7 / 2.0F);
        this.doFlash(true);
    }


    @Override
    public void addMoveParticle(int tick){
        if(tick % 1 == 0){
            double d = 0.625D;
            double d1 = Math.sqrt(velocityX * velocityX + velocityZ * velocityZ + velocityY * velocityY);
            world.addParticle("smoke", x - (velocityX / d1) * d, y - (velocityY / d1) * d, z - (velocityZ / d1) * d, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public void tick(){
        if(timeInAir == 0 && mod_Vehicles.ww2Glass.dev_donfig.debugShellFreeze) { /// DEBUG for setting ShellPosParameters for Tanks. ^
            velocityX = 0;
            velocityY = 0;
            velocityZ = 0;
            return;
        }
        super.tick();
        /// Anti-Aircraft Behaviour
        List list1 = world.collectEntitiesByClass(PlaneTypeNew.class, Box.createCached(x - 4D, y - 4D, z - 4D, x + 4D, y + 4D, z + 4D));
        if(!list1.isEmpty()) //20
        {
            for (Object o : list1) {
                Entity entityplane = (Entity) o;
                entityplane.damage(this, vehicleDamage);  //50
            }
            explode();
        }
        ///
    }


    @Override
    public String getServerExploSound(){
        return "ww2:flak";
    }

    @Override
    public void playServerSound(World world) {
        world.playSound(this, "ww2:aafire", 4.0F, 1.0F / (random.nextFloat() * 0.1F + 0.95F));
//        this.world.playSound(this.x, this.y, this.z, this.soundExplo, this.volume, (1.0F + (this.world.random.nextFloat() - this.world.random.nextFloat()) * 0.2F) * 0.7F);
    }

    @Override
    public void explode()
    {
        if(SdkEnvTool.isEnvServ()){
            this.markDead();
            return;
        }

        for(int j = 0; j < 1000; j++)
        { //TODO move to sdk particle api?
            WW2EntitySmokeFX entitysmokefx = new WW2EntitySmokeFX(world, x + random.nextGaussian(), y + random.nextGaussian(), z + random.nextGaussian(), 0.01D, 0.01D, 0.01D);
            entitysmokefx.velocityX = random.nextGaussian() / 20D;
            entitysmokefx.velocityY = random.nextGaussian() / 20D;
            entitysmokefx.velocityZ = random.nextGaussian() / 20D;
            entitysmokefx.renderDistanceMultiplier = 200D;
            SdkToolsRender.minecraft.particleManager.addParticle(entitysmokefx);
        }
        world.playSound(this, getServerExploSound(), 4.0F, 1.2F / (random.nextFloat() * 0.2F + 0.9F));

        markDead();
    }


    @Override
    public Identifier getHandlerIdentifier() {
        return Identifier.of(mod_Vehicles.MOD_ID, "ShellAA");
    }


}
