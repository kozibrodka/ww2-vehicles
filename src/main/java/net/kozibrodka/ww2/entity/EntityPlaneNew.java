package net.kozibrodka.ww2.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kozibrodka.sdk_api.utils.*;
import net.kozibrodka.ww2.entity.bullet.BombEnum;
import net.kozibrodka.ww2.entity.bullet.RocketEnum;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.network.PassengerEnterPacket;
import net.kozibrodka.ww2.network.PassengerLivingEnterPacket;
import net.kozibrodka.ww2.properties.PlaneTypeNew;
import net.kozibrodka.ww2.utils.WW2Utils;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Monster;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.network.packet.PacketHelper;
import net.modificationstation.stationapi.api.server.entity.EntitySpawnDataProvider;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.math.Vec3d;

import java.util.List;
import java.util.Objects;


public class EntityPlaneNew extends EntityVehicle implements EntitySpawnDataProvider, WW2Plane
//        WW2Plane
{

    public EntityPlaneNew(World world)
    {
        super(world);
        boatRockDirection = 1;
        blocksSameBlockSpawning = true;  //prevententityfromspawn
        ignoreFrustumCull = true; //ignoreFrustumCheck
        gunAircraft = new ItemStack(ww2Parts.itemGunAircraft);
        gunRocketAircraft = new ItemStack(ww2Parts.itemGunAircraftRocket);
        gunRocketAircraftPanzer = new ItemStack(ww2Parts.itemGunAircraftRocketPanzer);
        lastCollidedEntity = null;
        prevMotionX = 0.0D;
        prevMotionY = 0.0D;
        prevMotionZ = 0.0D;
    }

    public EntityPlaneNew(World world, double d, double d1, double d2)
    {
        this(world);
//        standingEyeHeight = height / 2.0F - 0.17F;
        setPosition(d, d1 + (double)standingEyeHeight, d2); /// ?
        velocityX = 0.0D;
        velocityY = 0.0D;
        velocityZ = 0.0D;
        prevX = d;
        prevY = d1;
        prevZ = d2;
    }

    public EntityPlaneNew(World world, double d, double d1, double d2,
                          PlayerEntity entityplayer, int engineTier, PlaneTypeNew planetype)
    {
        this(world);
        planeType = planetype;
        setDataFromPlane(planeType);
        setBoundingBoxSpacing(planeType.planeWidth, planeType.planeHeight);
        standingEyeHeight = height/2.0F;
        setPosition(d, d1 + (double)standingEyeHeight, d2);
        velocityX = 0.0D;
        velocityY = 0.0D;
        velocityZ = 0.0D;
        yaw = entityplayer.yaw - 90F;
        prevX = d;
        prevY = d1;
        prevZ = d2;
        engineType = WW2Utils.verifyEngineTier(engineTier, VehEnum.PLANE);

        cargoItems = new ItemStack[inventorySize];
//        cargoItems[0] = new ItemStack(ww2Parts.planeFuel, 64, 0); ///DEBUG
        health = planeType.MAX_HEALTH;
    }

    public void addPassengerSeats()
    {
        for(int i = 0; i < planeType.numPassengers; i++)
        {
            seats[i] = new EntityPassengerSeat(world, this, planeType.passengerSeats[i]);
            world.spawnEntity(seats[i]);
        }
    }


    @Override
    protected boolean bypassesSteppingEffects()
    {
        return false;
    }

    public void setEngineSpeed(int i)
    {
        engineType = i;
    }

    public void setRotationRoll(float f)
    {
        velocityRoll = (f - rotationRoll) / 3F;
    }

    @Override
    public Box getCollisionAgainstShape(Entity entity)
    {
        return entity.boundingBox;
    }

    @Override
    public Box getBoundingBox()
    {
        return boundingBox;
    }

    @Override
    public boolean isPushable()
    {
        return true;
    }

    public void spawnParticles(String s, int i, boolean flag)
    {
        for(int j = 0; j < i; j++)
        {
            double d = (x + random.nextDouble() * 1.5D) - 0.75D;
            double d1 = ((y + random.nextDouble() - 0.5D)) + 0.25D;
            double d2 = (z + random.nextDouble() - 0.5D);
            double d3 = flag ? random.nextDouble() - 0.5D : 0.0D;
            double d4 = flag ? random.nextDouble() - 0.5D : 0.0D;
            double d5 = flag ? random.nextDouble() - 0.5D : 0.0D;
            if(Math.random() < 0.75D)
            {
                world.addParticle(s, d, d1, d2, d3, d4, d5);
            } else
            {
                world.addParticle(s, d, d1, d2, d3, d4, d5);
            }
        }

    }

    public void hurtAnimation(int damage)
    {
        boatRockDirection = -boatRockDirection;
        boatTimeSinceHit = 10;
        boatCurrentDamage += damage * 10;
        if(boatCurrentDamage > 40)
        {
            boatCurrentDamage = 40;
        }
    }

    public void performHurtAnimation(int damage){
        /// broadCastEvent for hurt ....
        hurtAnimation(damage); //TODO mniej gibania przy małym damage.
    }

    @Override
    public boolean damage(Entity entity, int amount)
    {
        if(health > 0) {
            if (entity instanceof LivingEntity) {
                if (entity instanceof Monster) {
                    performHurtAnimation(amount);
                    scheduleVelocityUpdate();
                    health -= amount / 5;
                    world.playSound(this, "ww2:mechhurt", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
                    System.out.println("PLANE DAMAGED from: " + entity + " DMG: " + (int) amount / 5);
                }
            } else {
                performHurtAnimation(amount);
                scheduleVelocityUpdate();
                health -= amount;
                world.playSound(this, "ww2:mechhurt", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
                System.out.println("PLANE DAMAGED from: " + entity + " DMG: " + amount);
            }
            if (health <= 0) {
                destroyVehicle();
                broadcastEventExplode();
            }
        }
        return true;
    }

    public void destroyVehicle(){ //todo
        if(!world.isRemote) //oryg >600
        {
            if(mod_Vehicles.ww2Glass.gameplay.planes_explode)
            {
                world.createExplosion(null, x, y, z, 5F * (float)Math.sqrt(velocityX * velocityX + velocityY * velocityY + velocityZ * velocityZ));
                spawnParticles("explode", 64, true);
                for(int l = (int)x - 3; l < (int)x + 3; l++)
                {
                    for(int i1 = (int)y - 2; i1 < (int)y + 2; i1++)
                    {
                        for(int k1 = (int)z - 3; k1 < (int)z + 3; k1++)
                        {
                            if(world.getBlockId(l, i1, k1) == 0 && random.nextInt(4) == 0)
                            {
                                world.setBlock(l, i1, k1, Block.FIRE.id);
                            }
                        }

                    }

                }

            }
        }
        if(!world.isRemote){
            dropParts(planeType.recipelist, planeType.recipeItem);
            dropCargoItems();
            markDead();
        }
    }

    @Override
    public void dropVehicleItemAndDissapear(){
        if(planeType.przedmiot != null) {
            dropItem(new ItemStack(planeType.przedmiot, 1, engineType), 1.5F);
        }
        markDead();
    }

    @Override
    public boolean isCollidable() //canBeCollidedWith
    {
        return !dead;
    }

    public double getSpeed()
    {
        return Math.sqrt(velocityX * velocityX + velocityZ * velocityZ);
    }

    public double getPrevSpeed()
    {
        return Math.sqrt(prevMotionX * prevMotionX + prevMotionZ * prevMotionZ);
    }

    public void handleControls(double propD){
        /// CONTROLS
        if(health < 0)return;

        if(clientUP){
            velocityPitch -= (float) (((propD * planeType.lookUpModifier) / 30D) * Math.cos((rotationRoll * 3.141593F) / 180F));
            velocityYaw += (float) (((propD * planeType.lookUpModifier) / 30D) * Math.sin((rotationRoll * 3.141593F) / 180F));
            flapsPitchLeft -= 3F;
            flapsPitchRight -= 3F;
        }
        if(clientDOWN){
            velocityPitch += (float) (((propD * planeType.lookDownModifier) / 30D) * Math.cos((rotationRoll * 3.141593F) / 180F));
            velocityYaw -= (float) (((propD * planeType.lookDownModifier) / 30D) * Math.sin((rotationRoll * 3.141593F) / 180F));
            flapsPitchLeft += 3F;
            flapsPitchRight += 3F;
        }
        if(clientFORWARD){
            if(vehicleFuel > 0 || world.isRemote)
            {
                propellerSpeed += 0.01D * (planeType.acceleration + (double)(engineType / 2));
                vehicleFuel--;
            }
        }
        if(clientBACK){
            propellerSpeed -= 0.02D * (planeType.decceleration + (double)(engineType / 4));
        }
        if(clientLEFT){
            if(vehicleFuel > 0) {
                velocityYaw -= (float) (((((double) (((planeType.maxPropSpeed + (float) engineType) - planeType.takeOffSpeed) * 2.0F) - propD) * planeType.turnLeftModifier) / 20D) * Math.cos((rotationRoll * 3.141593F) / 180F));
                velocityPitch -= (float) (((((double) (((planeType.maxPropSpeed + (float) engineType) - planeType.takeOffSpeed) * 2.0F) - propD) * planeType.turnLeftModifier) / 20D) * Math.sin((rotationRoll * 3.141593F) / 180F));
                flapsYaw += 3F;
            }
        }
        if(clientRIGHT){
            if(vehicleFuel > 0) {
                velocityYaw += (float) (((((double) (((planeType.maxPropSpeed + (float) engineType) - planeType.takeOffSpeed) * 2.0F) - propD) * planeType.turnRightModifier) / 20D) * Math.cos((rotationRoll * 3.141593F) / 180F));
                velocityPitch += (float) (((((double) (((planeType.maxPropSpeed + (float) engineType) - planeType.takeOffSpeed) * 2.0F) - propD) * planeType.turnRightModifier) / 20D) * Math.sin((rotationRoll * 3.141593F) / 180F));
                flapsYaw -= 3F;
            }
        }
        if(clientFIRE){
            fireKey();
        }
    }

    public void handleMouseControl(double propD){
        /// Mouse Control
        if(health < 0)return;

        int mouseLeftMax = mouseLEFT;
        for(int a1 = 0; a1 < mouseLeftMax; a1++)
        {
            velocityRoll -= (float) ((((double) (((planeType.maxPropSpeed + (float) engineType) - planeType.takeOffSpeed) * 2.0F) - propD) / 30D) * planeType.turnLeftModifier);
            flapsPitchLeft -= 3F;
            flapsPitchRight += 3F;
            mouseLEFT--;
        }
        int mouseRightMax = mouseRIGHT;
        for(int b1 = 0; b1 < mouseRightMax; b1++)
        {
            velocityRoll += (float) ((((double)(((planeType.maxPropSpeed + (float)engineType) - planeType.takeOffSpeed) * 2.0F) - propD) / 30D) * planeType.turnRightModifier);
            flapsPitchLeft += 3F;
            flapsPitchRight -= 3F;
            mouseRIGHT--;
        }
        int mouseUpMax = mouseUP;
        for(int c1 = 0; c1 < mouseUpMax; c1++)
        {
            velocityPitch -= (float) (((propD * planeType.lookUpModifier) / 30D) * Math.cos((rotationRoll * 3.141593F) / 180F));
            velocityYaw += (float) (((propD * planeType.lookUpModifier) / 30D) * Math.sin((rotationRoll * 3.141593F) / 180F));
            flapsPitchLeft -= 3F;
            flapsPitchRight -= 3F;
            mouseUP--;
        }
        int mouseDownMax = mouseDOWN;
        for(int d1 = 0; d1 < mouseDownMax; d1++)
        {
            velocityPitch += (float) (((propD * planeType.lookDownModifier) / 30D) * Math.cos((rotationRoll * 3.141593F) / 180F));
            velocityYaw -= (float) (((propD * planeType.lookDownModifier) / 30D) * Math.sin((rotationRoll * 3.141593F) / 180F));
            flapsPitchLeft += 3F;
            flapsPitchRight += 3F;
            mouseDOWN--;
        }
    }


    @Override
    public void tick()
    {
        super.tick();
        fallDistance = 0.0F;
        hurtAnimationTick();
        prevX = x;
        prevY = y;
        prevZ = z;
        if(!world.isRemote && passenger != null){
            double propD = propellerSpeed - (double) planeType.takeOffSpeed;
            if(propD < 0.0D)
            {
                propD = 0.0D;
            }
            handleControls(propD);
            handleMouseControl(propD);
        }

        if(shootDelay > 0) {shootDelay--;}
        if(bombDelay > 0) {bombDelay--;}
        if(rocketDelay > 0) {rocketDelay--;}
        if(flapsPitchLeft < -15F) {flapsPitchLeft = -15F;}
        if(flapsPitchLeft > 15F) {flapsPitchLeft = 15F;}
        if(flapsPitchRight < -15F) {flapsPitchRight = -15F;}
        if(flapsPitchRight > 15F) {flapsPitchRight = 15F;}
        if(flapsYaw < -15F) {flapsYaw = -15F;}
        if(flapsYaw > 15F) {flapsYaw = 15F;}

        flapsYaw *= 0.8F;
        flapsPitchLeft *= 0.8F;
        flapsPitchRight *= 0.8F;

        if(propellerSpeed < 0.0D) {propellerSpeed = 0.0D;}

        if(propellerSpeed > (double)(planeType.maxPropSpeed + (float)engineType))
        {
            propellerSpeed = planeType.maxPropSpeed + (float)engineType;
        }
        if(propellerSpeed > 0.0D && propellerSpeed < 1.0D && soundPosition == 0 && vehicleFuel > 0)
        {
            world.playSound(this, planeType.startSound, 0.5F, 1.0F); //oryg 1.0F
            soundPosition = planeType.startSoundLength;
        }
        if(propellerSpeed > 1.0D && soundPosition == 0 && vehicleFuel > 0)
        {
            world.playSound(this, planeType.propSound, 0.5F, 1.0F); //oryg 1.0F
            soundPosition = planeType.propSoundLength;
        }
        if(soundPosition > 0) {soundPosition--;}


//        if(world.isRemote)
//        {
//            if(field_9394_d > 0)
//            {
//                double d10 = x + (field_9393_e - x) / (double)field_9394_d;
//                double d14 = y + (field_9392_f - y) / (double)field_9394_d;
//                double d17 = z + (field_9391_g - z) / (double)field_9394_d;
//                double d20;
//                for(d20 = field_9390_h - (double)yaw; d20 < -180D; d20 += 360D) { }
//                for(; d20 >= 180D; d20 -= 360D) { }
//                yaw += d20 / (double)field_9394_d;
//                pitch += (field_9389_i - (double)pitch) / (double)field_9394_d;
//                field_9394_d--;
//                setPosition(d10, d14, d17);
//                setRotation(yaw, pitch);
//            } else
//            {
//                double d11 = x + velocityX;
//                double d15 = y + velocityY;
//                double d18 = z + velocityZ;
//                setPosition(d11, d15, d18);
//                if(onGround)
//                {
//                    velocityX *= 0.5D;
//                    velocityY *= 0.5D;
//                    velocityZ *= 0.5D;
//                }
//                velocityX *= 0.99000000953674316D;
//                velocityY *= 0.94999998807907104D;
//                velocityZ *= 0.99000000953674316D;
//            }
//            return;
//        }
        calculateTrigonometryRoll();

        particleTick(); /// Particle Logic
        fuelTick(); /// Fuel logic
        if((planeType.MAX_HEALTH-health) > (4.5 * planeType.MAX_HEALTH) / 5 && random.nextInt(30) == 0) //samoniszczenie
        {
            damage(this, 1);
        }
        if(passenger != null && (passenger instanceof LivingEntity) && !(passenger instanceof PlayerEntity))
        {
            double d12 = (propellerSpeed + (double)engineType) - (double) planeType.takeOffSpeed;
            if(d12 < 0.0D)
            {
                d12 = 0.0D;
            }
            double d16 = passenger.velocityX;
            double d19 = passenger.velocityY;
            double d21 = passenger.velocityZ;
            double d22 = Math.sqrt(d16 * d16 + d19 * d19 + d21 * d21);
            propellerSpeed += d22;
            double d23 = passenger.yaw;
            double d24 = passenger.pitch;
            if(d23 - (double)yaw > 1.0D)
            {
                yaw += (float) (d12 / 3D);
            }
            if(d23 - (double)yaw < 1.0D)
            {
                yaw -= (float) (d12 / 3D);
            }
            if(d24 - (double)pitch > 1.0D)
            {
                pitch += (float) (d12 / 3D);
            }
            if(d24 - (double)pitch < 1.0D)
            {
                pitch -= (float) (d12 / 3D);
            }
        }
        if(velocityYaw < -5F) {velocityYaw = -5F;}
        if(velocityYaw > 5F) {velocityYaw = 5F;}
        if(velocityPitch < -5F) {velocityPitch = -5F;}
        if(velocityPitch > 5F) {velocityPitch = 5F;}
        if(velocityRoll < -5F) {velocityRoll = -5F;}
        if(velocityRoll > 5F) {velocityRoll = 5F;}
        velocityYaw *= 0.8F;
        velocityPitch *= 0.8F;
        velocityRoll *= 0.8F;
        if(yaw > 180F) {yaw -= 360F;}
        if(yaw < -180F) {yaw += 360F;}
        if(pitch > 180F) {pitch -= 360F;}
        if(pitch < -180F) {pitch += 360F;}
        if(rotationRoll > 180F) {rotationRoll -= 360F;}
        if(rotationRoll < -180F) {rotationRoll += 360F;}
        if(propellerSpeed >= (double)(planeType.maxPropSpeed + 4F) && passenger != null && (passenger instanceof PlayerEntity))
        {
            ((PlayerEntity)passenger).increaseStat(mod_Vehicles.maxSpeed, 1);
        }
        if(y > (double) planeType.maxHeight && pitch < 0.0F)
        {
            pitch *= 0.8F;
        }
        if(y > (double) planeType.maxHeight)
        {
            setPosition(x, planeType.maxHeight, z);
        }
        if ((double)health <= (double)planeType.MAX_HEALTH * 0.2D)
        {
            propellerSpeed -= 0.01D;
        }
        if(propellerSpeed > 0.0D && passenger == null)
        {
            propellerSpeed -= 0.005D * planeType.decceleration; /// Spowalnianie bezwładnie bez kierowcy
        }
        double d13 = getSpeed() * 0.9D + propellerSpeed;
        if(d13 < 0.0D)
        {
            d13 = 0.0D;
        }
        velocityX = -((d13 / 10D) * Math.cos(((double)yaw / 180D) * Math.PI) * Math.cos(((double)pitch / 180D) * Math.PI));
        velocityY = motionG - (d13 / 10D) * Math.sin(((double)pitch / 180D) * Math.PI);
        velocityZ = -((d13 / 10D) * Math.sin(((double)yaw / 180D) * Math.PI) * Math.cos(((double)pitch / 180D) * Math.PI));
        if(onGround && passenger == null)
        {
            velocityX = 0.0D;
            velocityY = 0.0D;
            velocityZ = 0.0D;
            if (!planeType.sloped) {
                pitch *= 0.8F;
            }
            propellerSpeed *= 0.8D;
        }
        if(onGround)
        {
            motionG = 0.0D;
            rotationRoll *= 0.8F;
        }
        if((onGround || hasCollided) && Math.sqrt(velocityX * velocityX + velocityY * velocityY + velocityZ * velocityZ) > EXPLOSION_MIN && (pitch > 30F || rotationRoll > 30F || rotationRoll < -30F || horizontalCollision))
        {
            damage(null, planeType.MAX_HEALTH);
        }
        if(!world.isRemote)
        {
            motionG += propellerSpeed / 100D - 0.0245D;
        }
        if(motionG > 0.0D) {motionG = 0.0D;}
        angle += (float)propellerSpeed * 0.07F;
        move(velocityX, velocityY, velocityZ);
        yaw += velocityYaw;
        pitch += velocityPitch;
        rotationRoll += velocityRoll;
        setRotation(yaw, pitch);

        /// Co to kurwa jest??? //TODO
        List list = world.getEntities(this, boundingBox.expand(0.2D, 0.0D, 0.2D));
        if(list != null && !list.isEmpty())
        {
            for (Object o : list) {
                Entity entity = (Entity) o;
                boolean flag = true;
                for (int l1 = 0; l1 < planeType.numPassengers; l1++) {
                    if (entity == seats[l1] || seats[l1].passenger != null && entity == seats[l1].passenger) {
                        flag = false;
                    }
                }

                if (flag && entity != passenger && entity.isPushable() && (entity instanceof EntityPlaneNew)) {
                    entity.onCollision(this);
                }
                if (entity != passenger && entity.isPushable()) {
                    handleCollision(entity);
                }
            }
        }

        if(passenger != null && getPrevSpeed() - getSpeed() > COLLISION_MIN)
        {
            if(lastCollidedEntity != null && !(lastCollidedEntity instanceof ItemEntity))
            {
                lastCollidedEntity.addVelocity(prevMotionX, prevMotionY + 1.0D, prevMotionZ);
                lastCollidedEntity.damage(this, 50); //zderzenie z samolotem
            }
            damage(lastCollidedEntity, 50);
        }
        lastCollidedEntity = null;
        if(passenger != null && passenger.dead)
        {
            passenger = null;
        }
        if(passenger == null && propellerSpeed == 0 && planeType.sloped)
        {
            if(pitch > planeType.slopedPitch)
                pitch = pitch - 1F;
        }
        prevMotionX = velocityX;
        prevMotionY = velocityY;
        prevMotionZ = velocityZ;

        if(mod_Vehicles.ww2Glass.dev_donfig.debugCarPitch){
            devDebugTick();
        }
    }

    public void devDebugTick(){
        if(clientDOWN){
            this.pitch = 45F;
        }if (clientUP){
            this.pitch = -45F;}
        if (clientFIRE){
            this.rotationRoll = rotationRoll + 25F;
        }
    }

    public void hurtAnimationTick(){
        if(boatTimeSinceHit > 0)
        {
            boatTimeSinceHit--;
        }
        if(boatCurrentDamage > 0)
        {
            boatCurrentDamage--;
        }
    }

    public void fuelTick(){
        if(vehicleFuel <= 0 && passenger != null && !world.isRemote)
        {
            if(cargoItems[0] != null && cargoItems[0].itemId == ww2Parts.planeFuel.id)  //PALIWO
            {
                vehicleFuel = planeType.planeFuelAdd;
                removeStack(0, 1);
            } else
            {
                propellerSpeed -= 0.01D * planeType.decceleration;
            }
        }
        if(vehicleFuel > 0 && passenger != null)
        {
            vehicleFuel--;
        }
    }

    public void particleTick(){
        int particleAmmount = 0;
        if(propellerSpeed > 0.0D && propellerSpeed < 0.20000000000000001D)
        {
            particleAmmount = 1;
        }
        if(health < planeType.MAX_HEALTH / 2)
        {
            particleAmmount = (10 * (planeType.MAX_HEALTH - health)) / planeType.MAX_HEALTH; // od 0-10 cyfra na podstawie stopnia uszkodzenia.
        }
        for(int a = 0; a < planeType.numPropellers; a++)
        {
            Vec3d ved3d = getModelPointRoll(planeType.propellerX[a] / 16.0, (planeType.propellerY[a] / 16.0) + planeType.renderYoffset, -planeType.propellerZ[a] / 16.0);
            addPropellerHealthParticles(particleAmmount, ved3d.x, ved3d.y, ved3d.z);
        }
        if(health < (0.5 * planeType.MAX_HEALTH) / 5) {
            addCriticalHealthParticles(particleAmmount);
        }
    }

    public void addPropellerHealthParticles(int healthFactor, double particleX, double particleY, double particleZ){
        for(int k = 0; k < healthFactor; k++)
        {
            if(health < planeType.MAX_HEALTH / 5)
            {
                world.addParticle("largesmoke", particleX, particleY, particleZ, velocityX, velocityY, velocityZ);
            } else
            {
                world.addParticle("smoke", particleX, particleY, particleZ, velocityX, velocityY, velocityZ);
            }
        }
    }

    public void addCriticalHealthParticles(int healthFactor){
        for(int k = 0; k < healthFactor; k++)
        {
            double ad = (x + random.nextDouble() * 1.5D) - 0.75D;
            double ad1 = ((y + random.nextDouble() - 0.5D)) + 0.25D;
            double ad2 = (z + random.nextDouble() - 0.5D);

                if(Math.random() < 0.2D) {
                    world.addParticle("flame", ad, ad1, ad2, velocityX, velocityY, velocityZ);
                }
        }
    }

    public void handleCollision(Entity entity)
    {
        if(entity.passenger != this && entity.vehicle != this)
        {
            lastCollidedEntity = entity;
        }
    }

    @Override
    public void onCollision(Entity entity)
    {
        if(entity.passenger == this || entity.vehicle == this)
        {
            return;
        }
        for(int i = 0; i < planeType.numPassengers; i++)
        {
            if(entity == seats[i] || seats[i].passenger != null && entity == seats[i].passenger)
            {
                return;
            }
        }

        super.onCollision(entity);
    }

    @Override
    public double getPassengerRidingHeight()
    {
//        return (planeType.playerYOffset / 16.0D) - 0.2D;
        return 0.0D;
        /// ewentualnie dla różnych Entity różne wartośći (np. psa podnieść, tygrysa upuścic)
    }


    @Override
    public void updatePassengerPosition()
    {
        if(passenger == null) {return;}
        Vec3d ved3d = getModelPointRoll(planeType.playerXOffset, planeType.playerYOffset + passenger.getStandingEyeHeight() + getPassengerRidingHeight(), planeType.playerZOffset);
        passenger.setPosition(ved3d.x, ved3d.y, ved3d.z);
    }

    //    public boolean shouldRenderAtDistance(double d) {
//        return true;
//    }

    /// NBT DATA -------------------------------------------------------------------------------------------------------

    @Override
    protected void writeNbt(NbtCompound nbttagcompound)
    {
        super.writeNbt(nbttagcompound);

        nbttagcompound.putFloat("RotationYaw", yaw);
        nbttagcompound.putString("Type", planeType.name);
    }

    @Override
    protected void readNbt(NbtCompound nbttagcompound)
    {
        planeType = mod_Vehicles.getPlaneTypeNew(nbttagcompound.getString("Type"));
        setDataFromPlane(planeType);
        setBoundingBoxSpacing(planeType.planeWidth, planeType.planeHeight);
        standingEyeHeight = height/2.0F;
        setPosition(x, y, z);
        super.readNbt(nbttagcompound);
        yaw = nbttagcompound.getFloat("RotationYaw");

    }

    @Override
    public float getShadowRadius()
    {
        return 0.0F;
    }

    @Override
    public boolean interact(PlayerEntity entityplayer)
    {
        if(world.isRemote){
            if(!(passenger != null && passenger != entityplayer))
            {
                SdkItemCustomUseDelay.doNotUseThisTick = world.getTime();
            }
            return true;
        }

        /// BlowTorch w interaction do wyjanbania do klasy Itema //todo
        if(entityplayer.getHand() != null && entityplayer.getHand().itemId == ww2Parts.planeBlowTorch.id)
        {
            if(health > 0 && health < planeType.MAX_HEALTH)
            {
                world.playSound(this, "ww2:blowtorch", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
                health = Math.min(health + 10, planeType.MAX_HEALTH);
                entityplayer.swingHand();
                entityplayer.getHand().damage(1, entityplayer);
                if(entityplayer.getHand().getDamage() <= 0)
                {
                    entityplayer.inventory.main[entityplayer.inventory.selectedSlot] = null;
                }
            }
            return true;
        }

        if(passenger != null && passenger != entityplayer)
        {
            return true;
        }
        if(passenger == null)
        {
            SdkItemCustomUseDelay.doNotUseThisTick = world.getTime();
            if(currentBombE.ordinal() == 0){
                currentBombE = getFirstAmmo(currentBombE);
                broadcastEventAmmoChange(currentBombE, currentBombE.ordinal());
                //TODO funkcja uniwersalna - checkAmmoOnWejściedoPojazdu - i przenieś potem interacta do Vehicle.
            }
            if(currentRocketE.ordinal() == 0){
                currentRocketE = getFirstAmmo(currentRocketE);
                broadcastEventAmmoChange(currentRocketE, currentRocketE.ordinal());
                //TODO funkcja uniwersalna - checkAmmoOnWejściedoPojazdu - i przenieś potem interacta do Vehicle.
            }
            entityplayer.setVehicle(this);
            occupySeatsWithPupils(entityplayer);
            if(SdkEnvTool.isEnvServ()) {
                PacketHelper.sendToAllTracking(this, new PassengerEnterPacket(this.id, entityplayer.name));
            }
        }
        return true;
    }

    public void occupySeatsWithPupils(PlayerEntity player){
        Box searchBox = Box.createCached(x, y, z, x, y, z).expand(16.0D, 4.0D, 16.0D);
        List<WolfEntity> wolves = world.collectEntitiesByClass(WolfEntity.class, searchBox);
        for (WolfEntity entitywolf : wolves) {

            if (entitywolf.isTamed() && !entitywolf.isInSittingPose() && player.name.equals(entitywolf.getOwnerName())) {
                boolean seatFound = false;

                for (int j = 0; j < planeType.numPassengers; j++) {
                    if (seats[j].passenger == null) {
                        entitywolf.setVehicle(seats[j]);
                        entitywolf.setSitting(true);
                        if (SdkEnvTool.isEnvServ()) {
                            PacketHelper.sendToAllTracking(this, new PassengerLivingEnterPacket(this.id, entitywolf.id));
                        }
                        seatFound  = true;
                        break;
                    }
                }

                if (!seatFound ) { // Jeśli żaden fotel nie był wolny, pojazd jest pełny – kończymy sprawdzanie reszty wilków
                    break;
                }
            }
        }
    }

    @Override
    public boolean canPlayerUse(PlayerEntity entityplayer)
    {
        if(dead)
        {
            return false;
        } else
        {
            return entityplayer.getSquaredDistance(this) <= 64D;
        }
    }


    public void fireKey() {
        if(shootDelay <= 0 && planeType.hasGuns && mod_Vehicles.ww2Glass.gameplay.bullets_enabled)
        {
            for(int a = 0; a < planeType.numBarrels; a++)
            {
                int ammoStackIndex = getStackIndexFromBulletSlots(ww2Parts.bullet.id);
                if(ammoStackIndex != 0){
                    /// DOCELOWO ZREZYGNOWAĆ Z .onItemRightClickEntity - dać system jak w czołgu ale przekazuj EnumBulletType (AP,HE) i na tej podstawie konstruktor entity ustawia odpowiednie propsy.
                    Vec3d ved3d = getModelPointRoll(-planeType.barrelX[a], planeType.barrelY[a], -planeType.barrelZ[a]);
                    ((SdkItemGun)gunAircraft.getItem()).onItemRightClickEntity(gunAircraft, world, this, (float) ved3d.x, (float) ved3d.y,(float) ved3d.z, 90F, 0.0F, a);
                    shootDelay = planeType.planeShootDelay;
                    removeStack(ammoStackIndex, 1);

                    if(planeType.alternatingFire){
                        planeType.barrelZ[a] = -planeType.barrelZ[a];
                    }
                }
            }
        }
    }

    public void exitWithPupils(PlayerEntity player){ //TODO do klasyVehicle. + occupyWith Pupils też w sumie chyba? w ogóle interact może pójść do Vehicle całe...
        int j = 0;
        while(j < planeType.numPassengers)
        {
            if(seats[j].passenger instanceof WolfEntity wolf && Objects.equals(wolf.getOwnerName(), player.name))
            {
                /// Klasa Utils z integracją z mocreatures?
                wolf.setSitting(false);
                wolf.setVehicle(null);
                seats[j].broadcastEventExit();
            }
            j++;
        }
    }

    /// SDK INTERFACE -----------------------------------------------------------------------------------------------------------------------------------------------

    @Override
    public void exitKey(PlayerEntity entityplayer) {
        passenger.setVehicle(null);
        broadcastEventExit();
        exitWithPupils(entityplayer);
    }

    @Override
    public void bombKey() {
        if(bombDelay > 0 || !planeType.hasBombs || !mod_Vehicles.ww2Glass.gameplay.bombs_enabled) {return;}

        int ammoStackIndex = getStackIndexFromBombSlots(getAmmoID(currentBombE));
        if(ammoStackIndex == 0) {return;}

        Vec3d ved3d = getModelPointRoll(planeType.bombXOffset, planeType.bombYOffset, planeType.bombZOffset);
        if(currentBombE == BombEnum.NAPALM && (passenger instanceof PlayerEntity))
        {
            ((PlayerEntity)passenger).increaseStat(mod_Vehicles.dropNapalm, 1);
        }
        world.spawnEntity(new EntityBomb(world, ved3d.x, ved3d.y, ved3d.z, velocityX, velocityY, velocityZ, 0, currentBombE)); //bomba
        world.playSound(this, planeType.bombSound, 1.0F, 1.0F);
        removeStack(ammoStackIndex, 1);
        bombDelay = planeType.planeBombDelay;
    }


    @Override
    public void rocketKey() {
        if(rocketDelay <= 0 && planeType.hasRockets && mod_Vehicles.ww2Glass.gameplay.bullets_enabled)
        {
            for(int a = 0; a < planeType.numBarrels; a++)
            {
//                int ammoStackIndex = getStackIndexFromCargoSlots(ww2Parts.bullet.id);
                int ammoStackIndex = 0;
                boolean isAP = false;
                for(int p1 = 1; p1 < slots_FirstBullet; p1++) /// Na razie tylko - gówno kod stary.
                {
                    if(cargoItems[p1] != null && cargoItems[p1].itemId == ww2Parts.rocketAircraft.id)
                    {
                        ammoStackIndex = p1;
                    }
                    if(cargoItems[p1] != null && cargoItems[p1].itemId == ww2Parts.rocketAircraftPanzer.id)
                    {
                        ammoStackIndex = p1;
                        isAP = true;
                    }
                }

                if(ammoStackIndex != 0){
                    Vec3d ved3d = getModelPointRoll(-planeType.barrelX[a], planeType.barrelY[a], -planeType.barrelZ[a]);
                    if(isAP){
                        ((SdkItemGun)gunRocketAircraftPanzer.getItem()).onItemRightClickEntity(gunAircraft, world, this, (float) ved3d.x, (float) ved3d.y,(float) ved3d.z, 90F, 0.0F, a);
                    }else{
                        ((SdkItemGun)gunRocketAircraft.getItem()).onItemRightClickEntity(gunAircraft, world, this, (float) ved3d.x, (float) ved3d.y,(float) ved3d.z, 90F, 0.0F, a);
                    }
                    rocketDelay = planeType.planeRocketDelay;
                    removeStack(ammoStackIndex, 1);
                    if(planeType.alternatingFire){
                        planeType.barrelZ[a] = -planeType.barrelZ[a];
                    }
                }
            }
        }
    }
    /// todo wartosci
    @Override
    public int getPercentHealth() {return (int) (((double)health/(double)planeType.MAX_HEALTH)*100D);}
    @Override
    public float getArmorFactor() {return 0;}
    @Override
    public float getDmgReduce() {return 0;}
    @Override
    public float getDmgBroken() {return 0;}

    @Override
    public String getAmmoName() {
        return currentRocketE.hudName;
    }

    @Override
    public String getBombName() {
        return currentBombE.hudName;
    }

    @Override
    public boolean canPassengerUseGun() {return false;}
    @Override
    public VehEnum getTypeE() {return VehEnum.PLANE;}
    @Override
    public void reloadKey() {
        currentBombE = changeAmmo(currentBombE);
        currentRocketE = changeAmmo(currentRocketE); //todo gdzie indziej.
    }

    /// ENUM AMMO STUFF - move to Vehicle Later.

    public BombEnum currentBombE = BombEnum.NULL;
    public RocketEnum currentRocketE = RocketEnum.NULL;

    @Override
    public int getAmmoID(Enum<?> type) {
        if (type instanceof BombEnum bombE) {
            switch (bombE){
                case SMALL -> {
                    return ww2Parts.smallBomb.id;
                }
                case BIG -> {
                    return ww2Parts.largeBomb.id;
                }
                case AP -> {
                    return ww2Parts.panzerBomb.id;
                }
                case NAPALM -> {
                    return ww2Parts.napalm.id;
                }
                case NUKE -> {
                    return Block.TNT.asItem().id;
                }
                case OBS -> {
                    return Block.OBSIDIAN.asItem().id;
                }
            }
        } else if(type instanceof RocketEnum rocketE){
            if(rocketE == RocketEnum.AP){
                return ww2Parts.rocketAircraftPanzer.id;
            }else if(rocketE == RocketEnum.HE){
                return ww2Parts.rocketAircraft.id;
            }
        }
        return -1;
    }

    @Override
    public void checkAmmoPresence(){
        currentBombE = checkIfRemoved(currentBombE);
        currentRocketE = checkIfRemoved(currentRocketE);
    }





//    public RotatedAxes axes;

    public int boatCurrentDamage;
    public int boatTimeSinceHit;
    public int boatRockDirection;
//    private int field_9394_d;
//    private double field_9393_e;
//    private double field_9392_f;
//    private double field_9391_g;
//    private double field_9390_h;
//    private double field_9389_i;
//    private double field_9388_j;
//    private double field_9387_k;
//    private double field_9386_l;
    public double propellerSpeed;
    private final double EXPLOSION_MIN  = 0.4D;
    private final double COLLISION_MIN  = 0.2D;
    public static double speed;
    private float length;
    public float flapsYaw;
    public float flapsPitchLeft;
    public float flapsPitchRight;
    private int shootDelay;
    private int rocketDelay;
//    public float rotationRoll;
    private int soundPosition;
    private int bombDelay;
    public float angle;
    public ItemStack gunAircraft;
    public ItemStack gunRocketAircraft;
    public ItemStack gunRocketAircraftPanzer;
    public EntityPassengerSeat seats[];
    private double motionG;
    public float velocityYaw;
    public float velocityPitch;
    public float velocityRoll;
    public PlaneTypeNew planeType;
    public Entity lastCollidedEntity;
    public double prevMotionX;
    public double prevMotionY;
    public double prevMotionZ;

    /// CLIENT - SERVER Sync Logic -----------------------------------------------------------------------------------------------------------------------------

    @Override
    protected void initDataTracker()
    {
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void processServerEntityStatus(byte status) {
        if (status == 6) {
//            passenger = null;
        } else if (status == 7){

        } else{
            super.processServerEntityStatus(status);
        }
    }

    /// BroadCastedEvents

    public void broadcastEventExit(){
//        world.broadcastEntityEvent(this, (byte)6);
    }

    public void broadcastEventExplode(){

    }


    @Override
    public void broadcastEventReload(Enum<?> type) {

    }

    @Override
    public void broadcastEventAmmoChange(Enum<?> type, int ammoOrdinal) {

    }

    @Override
    public Identifier getHandlerIdentifier() {
        return Identifier.of(mod_Vehicles.MOD_ID, "Plane");
    }

    @Override
    public void emergencyKey(PlayerEntity playerEntity) {

    }
}

