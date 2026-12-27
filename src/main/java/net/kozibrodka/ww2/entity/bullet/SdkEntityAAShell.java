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

public class SdkEntityAAShell extends SdkEntityBullet { //todo rename bez sdk

    public SdkEntityAAShell(World world)
    {
        super(world);
        setBoundingBoxSpacing(0.25F, 0.25F);
    }

    public SdkEntityAAShell(World world, double d, double d1, double d2)
    {
        this(world);
        setBoundingBoxSpacing(0.25F, 0.25F);
        this.setPosition(d, d1, d2);
        this.standingEyeHeight = 0.0F;
        this.serverSpawned = true;
        this.doFlash(false);
        this.bulletDrop = 0.005F;
        this.penetration = 2.5F;
    }


    public float exploPower;
    public boolean exploDeBlocks;
    public boolean exploFire;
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
        double shellOffsetZ = -cannon.cannonType.shellZOffset[cannon.currentBarrel];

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
//        System.out.println("X: " + x +" Y: " + y + " Z: " + z);
//        velocityX = -MathHelper.sin((yaw / 180F) * 3.141593F) * MathHelper.cos((pitch / 180F) * 3.141593F); //todo kod do optymalizacji?
//        velocityZ = MathHelper.cos((yaw / 180F) * 3.141593F) * MathHelper.cos((pitch / 180F) * 3.141593F);
//        velocityY = -MathHelper.sin((pitch / 180F) * 3.141593F);
//        this.setBulletHeading(this.velocityX, this.velocityY, this.velocityZ, this.muzzleVelocity, f7 / 2.0F);
        setBulletHeading(dir.x, dir.y, dir.z, cannonType.cannonMuzzleVelocity, f7 / 2.0F);
        this.doFlash(true);
    }


    public void addMoveParticle(int tick){
        if(tick % 1 == 0){
            double d = 0.625D;
            double d1 = Math.sqrt(velocityX * velocityX + velocityZ * velocityZ + velocityY * velocityY);
            world.addParticle("smoke", x - (velocityX / d1) * d, y - (velocityY / d1) * d, z - (velocityZ / d1) * d, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public void tick() {
        if(timeInAir == 0 && mod_Vehicles.ww2Glass.dev_donfig.debugShellFreeze) { /// DEBUG for setting ShellPosParameters for Tanks. ^
            velocityX = 0;
            velocityY = 0;
            velocityZ = 0;
            return;
        }
        baseTick();
        if (!serverSoundPlayed) {
            playServerSound(world);
            serverSoundPlayed = true;
        }
        if(y > 256 || timeInAir >= maxTimeAir || y < 0){ /// !world.isRemote && owner == null -> relog dead
            explode();
            return;
        }
        if(SdkEnvTool.isEnvClient())
        {
            addMoveParticle(timeInAir);
        }
        if (prevPitch == 0.0F && prevYaw == 0.0F) {
            float f = MathHelper.sqrt(velocityX * velocityX + velocityZ * velocityZ);
            prevYaw = yaw = (float) ((Math.atan2(velocityX, velocityZ) * 180D) / Math.PI);
            prevPitch = pitch = (float) ((Math.atan2(velocityY, f) * 180D) / Math.PI);
        }
        timeInAir++;
        Vec3d vecNc = Vec3d.createCached(x, y, z);
        Vec3d vecNc1 = Vec3d.createCached(x + velocityX, y + velocityY, z + velocityZ);
        HitResult nonColidableObjPos = world.raycast(vecNc, vecNc1, true);  /// {BEZ KOLIZJI - ON, LIQUID - ON}

        Vec3d vec3d = Vec3d.createCached(x, y, z);
        Vec3d vec3d1 = Vec3d.createCached(x + velocityX, y + velocityY, z + velocityZ);
//        HitResult movingobjectposition = world.raycast(vec3d, vec3d1);  /// {BEZ KOLIZJI - ON, LIQUID - OFF}
//        HitResult movingobjectposition = world.raycast(vec3d, vec3d1, true);  /// {BEZ KOLIZJI - ON, LIQUID - ON}
        HitResult movingobjectposition = world.raycast(vec3d, vec3d1, false, true); /// {BEZ KOLIZJI - OFF, LIQUID - OFF}

        vec3d = Vec3d.createCached(x, y, z);
        vec3d1 = Vec3d.createCached(x + velocityX, y + velocityY, z + velocityZ);
        if (movingobjectposition != null) {
            vec3d1 = Vec3d.createCached(movingobjectposition.pos.x, movingobjectposition.pos.y, movingobjectposition.pos.z);
        }
        Entity entity = null;
        List list = world.getEntities(this, boundingBox.stretch(velocityX, velocityY, velocityZ).expand(1.0D, 1.0D, 1.0D));
        double d = 0.0D;
        for (int j = 0; j < list.size(); j++) {
            Entity entity1 = (Entity) list.get(j);
            if (!entity1.isCollidable() || (entity1 == owner || owner != null && entity1 == owner.vehicle || owner != null && entity1 == owner.passenger) && timeInAir < 5 || serverSpawned) {
                continue;
            }
            float f4 = 0.3F;
            Box axisalignedbb = entity1.boundingBox.expand(f4, f4, f4);
            HitResult movingobjectposition1 = axisalignedbb.raycast(vec3d, vec3d1);
            if (movingobjectposition1 == null) {
                continue;
            }
            double d1 = vec3d.distanceTo(movingobjectposition1.pos);
            if (d1 < d || d == 0.0D) {
                entity = entity1;
                d = d1;
            }
        }
        if (entity != null) {
            movingobjectposition = new HitResult(entity);
        }
        float fV = 1.0F; /// Prędkość  og 1.002557F; - rocket
        float fD = bulletDrop; /// Opad
        if(touchedWater){
            fV = 0.98F;
            fD = 0.025F;
        }
        /// ADVANCED HitResoult - LIQUID (still) + non-Colliding Block
        if(nonColidableObjPos != null){
            xTile = nonColidableObjPos.blockX;
            yTile = nonColidableObjPos.blockY;
            zTile = nonColidableObjPos.blockZ;
            int k = world.getBlockId(xTile, yTile, zTile);
            int kMeta = world.getBlockMeta(xTile, yTile, zTile);
            inTile = k;
            if (SdkMap.BREAK_NONCOLL_LIST.contains(inTile) && SdkGlass.sdk_apiGlass.bulletsDestroyGlass && !touchedWater) {
                if(SdkEnvTool.isEnvClient()){
                    destroyBlockClient(inTile, kMeta, 4.0F); // 8.0F też spoko
                }
                if(!world.isRemote) {
                    world.setBlock(xTile, yTile, zTile, 0);
                }
            }
            if(k == 9 && !touchedWater){ /// WODA still
                fV = 0.25F;
                fD = 0.03F;
                timeInAir += 35;
                playImpactSound(world, Material.WATER);
                touchedWater = true;
            }
            if(k == 11){ /// LAVA still
                world.playSound(this, "random.fizz", 0.5F, 1.0F / (random.nextFloat() * 0.1F + 0.95F));
                playImpactSound(world, Material.WATER);
                explode();
            }
        }
        /// BASIC HitResoult - Entity + Solid Block
        if (movingobjectposition != null) {
            int k = world.getBlockId(movingobjectposition.blockX, movingobjectposition.blockY, movingobjectposition.blockZ);
            int kMeta = world.getBlockMeta(movingobjectposition.blockX, movingobjectposition.blockY, movingobjectposition.blockZ);
            if (movingobjectposition.entity != null) {
                int l = (damage- ((timeInAir-1)/10)); /// Opad DMG z czasem
                int lV = (vehicleDamage- ((timeInAir-1)/10));
                if (movingobjectposition.entity instanceof LivingEntity) {
                    SdkTools.attackEntityIgnoreDelay((LivingEntity) movingobjectposition.entity, owner, l);
                    playImpactSound(world, Material.FIRE);
                    world.broadcastEntityEvent(this, (byte)6);
                } else {
                    if(movingobjectposition.entity instanceof SdkVehicle panzer)
                    {
                        if(penetration > panzer.getArmorFactor()){
                            movingobjectposition.entity.damage(this, l + lV); /// ADDICTIONAL DMG panzer
                            playImpactSound(world, Material.METAL);
                            world.broadcastEntityEvent(this, (byte)7);
                        }else{
                            playImpactSound(world, Material.AIR);
                            world.broadcastEntityEvent(this, (byte)8);
                        }
                    }else {
                        movingobjectposition.entity.damage(owner, l);
                        playImpactSound(world, Material.STONE);
                        world.broadcastEntityEvent(this, (byte)9);
                    }
                }
                noImpSound = true;
                world.broadcastEntityEvent(this, (byte)11);
            }
            playImpactSound(world, Block.BLOCKS[inTile].material);
            explode();
        }
        /// Anti-Aircraft Behaviour
        List list1 = world.collectEntitiesByClass(WW2Plane.class, Box.createCached(x - 4D, y - 4D, z - 4D, x + 4D, y + 4D, z + 4D));
        if(!list1.isEmpty()) //20
        {
            for (Object o : list1) {
                Entity entityplane = (Entity) o; //TODO: czy to zadziała??   --- //// DAJ TO NA POCZĄTKU TICKA + super.    żęby nie nadpisywać całości - bo to cała ExtraLogika w sumie
                entityplane.damage(this, vehicleDamage);  //50
            }
            explode();
        }
        ///
        x += velocityX;
        y += velocityY;
        z += velocityZ;
        float f1 = MathHelper.sqrt(velocityX * velocityX + velocityZ * velocityZ);
        yaw = (float) ((Math.atan2(velocityX, velocityZ) * 180D) / Math.PI);
        for (pitch = (float) ((Math.atan2(velocityY, f1) * 180D) / Math.PI); pitch - prevPitch < -180F; prevPitch -= 360F) {
        }
        for (; pitch - prevPitch >= 180F; prevPitch += 360F) {
        }
        for (; yaw - prevYaw < -180F; prevYaw -= 360F) {
        }
        for (; yaw - prevYaw >= 180F; prevYaw += 360F) {
        }
        pitch = prevPitch + (pitch - prevPitch) * 0.2F;
        yaw = prevYaw + (yaw - prevYaw) * 0.2F;
        if (checkWaterCollisions()) {
            for (int i1 = 0; i1 < 4; i1++) {
                float f6 = 0.25F;
                world.addParticle("bubble", x - velocityX * (double) f6, y - velocityY * (double) f6, z - velocityZ * (double) f6, velocityX, velocityY, velocityZ);
            }
            fV = 0.25F;
            fD = 0.03F;
            timeInAir += 50;
        }
        velocityX *= fV;
        velocityY *= fV;
        velocityZ *= fV;
        velocityY -= fD;
        setPosition(x, y, z);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void processServerEntityStatus(byte status) {
        if(status == 11){
            explode(); /// jedynie dla ekspolizji na serwerze po kolizji z Entity - ze względu na logiki onServerSpawn, client nie zna ownera (reszta jest client-side)
        }else{
            super.processServerEntityStatus(status);
        }
    }

    public String getServerExploSound(){
        return "ww2.flak";
    }

    @Override
    public void playServerSound(World world) {
        world.playSound(this, "ww2:aafire", 4.0F, 1.0F / (random.nextFloat() * 0.1F + 0.95F));
    }

    private void explode()
    {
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
