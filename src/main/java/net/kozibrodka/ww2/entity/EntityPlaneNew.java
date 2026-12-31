package net.kozibrodka.ww2.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.kozibrodka.sdk_api.particle.SdkParticleFactory;
import net.kozibrodka.sdk_api.utils.*;
import net.kozibrodka.ww2.entity.bullet.BombEnum;
import net.kozibrodka.ww2.entity.bullet.EntityBomb;
import net.kozibrodka.ww2.entity.bullet.RocketEnum;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.properties.PlaneTypeNew;
import net.kozibrodka.ww2.utils.WW2Utils;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.network.packet.MessagePacket;
import net.modificationstation.stationapi.api.server.entity.HasTrackingParameters;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.TriState;
import net.modificationstation.stationapi.api.util.math.Vec3d;

@HasTrackingParameters(trackingDistance = 160, updatePeriod = 2, sendVelocity = TriState.TRUE)
public class EntityPlaneNew extends EntityVehicle

{
    //TODO Klasa nie została jeszcze WYCZYSZCZONA , maxMaxy.... toRadians... ETC.

    public EntityPlaneNew(World world)
    {
        super(world);
        gunAircraft = new ItemStack(ww2Parts.itemGunAircraft);
        gunRocketAircraft = new ItemStack(ww2Parts.itemGunAircraftRocket);
        gunRocketAircraftPanzer = new ItemStack(ww2Parts.itemGunAircraftRocketPanzer);
    }

    public EntityPlaneNew(World world, double d, double d1, double d2)
    {
        super(world, d, d1, d2);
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
        yaw = entityplayer.yaw - 90F;
        prevX = d;
        prevY = d1;
        prevZ = d2;
        engineType = WW2Utils.verifyEngineTier(engineTier, VehEnum.PLANE);
        cargoItems = new ItemStack[inventorySize];
        health = planeType.MAX_HEALTH;
        localGunZOffset = planetype.barrelZ;
        localRocketZOffset = planetype.barrelZ;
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
        /// DO MODYFIKACJI NA PEWNO
        return entity.boundingBox;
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

    @Override
    public void performHurtAnimation(int damage){
        hurtAnimation(damage); //TODO mniej gibania przy małym damage.
        broadcastEventHurtWobble(damage);
        scheduleVelocityUpdate();
        /// broadCastEvent for hurt animation....
    }

    @Override
    public void dropCraftingParts(){
        dropParts(planeType.recipelist, planeType.recipeItem);
    }

    @Override
    public void createVehicleExplosion(){
        if(mod_Vehicles.ww2Glass.gameplay.planes_explode)
        {
            super.createVehicleExplosion();
//            world.createExplosion(null, x, y, z, 5F * (float)Math.sqrt(velocityX * velocityX + velocityY * velocityY + velocityZ * velocityZ));
//            spawnParticles("explode", 64, true);
            if(world.isRemote){
                return;
            }
            for(int l = (int)x - 3; l < (int)x + 3; l++)
            {
                for(int i1 = (int)y - 2; i1 < (int)y + 2; i1++)
                {
                    for(int k1 = (int)z - 3; k1 < (int)z + 3; k1++)
                    {
                        if(world.getBlockId(l, i1, k1) == 0 && random.nextInt(4) == 0)
                        {
                            world.setBlock(l, i1, k1, Block.FIRE.id); /// dodatkowy ogień, nawet jak velocity* = 0 (explode powet 0:brak ognia... sdk_api update maybe in future. czyli opcja brak damage dla entity.)
                        }
                    }
                }
            }
        }
    }

    @Override
    public void dropVehicleItemAndDissapear(){
        if(planeType.przedmiot != null) {
            dropItem(new ItemStack(planeType.przedmiot, 1, engineType), 1.5F);
        }
        markDead();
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
            if(isFueled || world.isRemote)
            {
                propellerSpeed += 0.01D * (planeType.acceleration + (double)(engineType / 2));
                vehicleFuel--;
            }
        }
        if(clientBACK){
            propellerSpeed -= 0.02D * (planeType.decceleration + (double)(engineType / 4));
        }
        if(clientLEFT){
            if(isFueled) {
                velocityYaw -= (float) (((((double) (((planeType.maxPropSpeed + (float) engineType) - planeType.takeOffSpeed) * 2.0F) - propD) * planeType.turnLeftModifier) / 20D) * Math.cos((rotationRoll * 3.141593F) / 180F));
                velocityPitch -= (float) (((((double) (((planeType.maxPropSpeed + (float) engineType) - planeType.takeOffSpeed) * 2.0F) - propD) * planeType.turnLeftModifier) / 20D) * Math.sin((rotationRoll * 3.141593F) / 180F));
                flapsYaw += 3F;
            }
        }
        if(clientRIGHT){
            if(isFueled) {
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
        if(world.isRemote){
            remoteTick();
            return;
        }
        prevRotationRoll = rotationRoll;
        ///
        if(SdkEnvTool.isEnvClient()){
            tickEffects(); /// Particles + Driving Sound
        }
        ///
        fallDistance = 0.0F; /// usunąć być może?? -> żenby w onLanding było
        isFueled = vehicleFuel > 0;
        hurtAnimationTick();
//        prevX = x; -> to jest już wywoływane w BaseTick? //fixme dla vehicle ogólnie.
//        prevY = y;
//        prevZ = z;
        checkForDeadPassenger();
        if(passenger != null){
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

//        calculateTrigonometryRoll();

        fuelTick(); /// Fuel logic
        if((planeType.MAX_HEALTH-health) > (4.5 * planeType.MAX_HEALTH) / 5 && random.nextInt(30) == 0) //samoniszczenie
        {
            damage(this, 1);
        }
        if(passenger != null && (passenger instanceof LivingEntity) && !(passenger instanceof PlayerEntity))
        { /// A co za logika do kurwy nędzy... Pilot nie gracz??? //TODO co to właśnie jest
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
        /// Ochrona interpolacji klatek w OpenGL przed przeskokiem 360°
        while (this.rotationRoll - this.prevRotationRoll < -180.0F) this.prevRotationRoll -= 360.0F;
        while (this.rotationRoll - this.prevRotationRoll >= 180.0F) this.prevRotationRoll += 360.0F;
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
        double d13 = getSpeedXZ() * 0.9D + propellerSpeed;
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
//            velocityY = 0.0D; //PODEJRZENIE MOJE +++ usunięte psuje onGround (miganie)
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

        calculateTrigonometryRoll(); //TODO strzelanie PO

        if(onGround && lastOnGround){ /// stabilizacja onGround - aby było TRUE cały czas na ziemi (bez migania true-false zjebanego)
            velocityY -= 0.001D;
        }
        lastOnGround = onGround;

        /// Handling Collision
        updateEntityCollisionList();

        /// Jakiś ala RAMMING SYSTEM dla Plane ---
        if(passenger != null && getPrevSpeedXZ() - getSpeedXZ() > COLLISION_MIN)
        {
            if(lastCollidedEntity != null && !(lastCollidedEntity instanceof ItemEntity))
            {
                lastCollidedEntity.addVelocity(prevMotionX, prevMotionY + 1.0D, prevMotionZ);
                lastCollidedEntity.damage(this, 50); //zderzenie z samolotem
            }
            damage(lastCollidedEntity, 50);
        }
        lastCollidedEntity = null;
        ///
        if(passenger == null && propellerSpeed == 0 && planeType.sloped)
        {
            if(pitch > planeType.slopedPitch)
                pitch = pitch - 1F;
        }
        prevMotionX = velocityX;
        prevMotionY = velocityY;
        prevMotionZ = velocityZ;

        if(!spawnedSeats){ /// Pass-Seat Spawn
            spawnedSeats = true;
            this.seats = new EntityPassengerSeat[planeType.numPassengers];
            addPassengerSeats();
        }

        if(mod_Vehicles.ww2Glass.dev_donfig.debugCarPitch){
            devDebugTick();
        }

        tickDataTracking();  /// Server Data-Tracker send
        ///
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
//        System.out.println("info1337 " + boatTimeSinceHit + "  " + boatCurrentDamage);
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
                removeStack(slots_Fuel, 1);
            } else
            {
                propellerSpeed -= 0.01D * planeType.decceleration;
            }
        }
        if(isFueled && passenger != null)
        {
            vehicleFuel--;
        }
    }

    @Override
    public void tickEffects(){
        /// PARTICLE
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
            Vec3d ved3d = getModelPointRoll(planeType.propellerX[a], planeType.propellerY[a], planeType.propellerZ[a]);
            addPropellerHealthParticles(particleAmmount, ved3d.x, ved3d.y, ved3d.z);
        }
        if(health < (0.5 * planeType.MAX_HEALTH) / 5) {
            addCriticalHealthParticles(particleAmmount);
        }
        /// SOUND
        if(propellerSpeed > 0.0D && propellerSpeed < 1.0D && soundPosition == 0 && isFueled)
        {
            world.playSound(this, planeType.startSound, 0.5F, 1.0F); //oryg 1.0F
            soundPosition = planeType.startSoundLength;
        }
        if(propellerSpeed > 1.0D && soundPosition == 0 && isFueled)
        {
            world.playSound(this, planeType.propSound, 0.5F, 1.0F); //oryg 1.0F
            soundPosition = planeType.propSoundLength;
        }
        if(soundPosition > 0) {soundPosition--;}
    }

    public void spawnPropellerParticles(String name, int healthFactor, double particleX, double particleY, double particleZ){
        for(int k = 0; k < healthFactor; k++) {
            SdkParticleFactory.addVanillaParticle(world, name, particleX, particleY, particleZ, velocityX, velocityY, velocityZ);
        }
    }

    public void addPropellerHealthParticles(int healthFactor, double particleX, double particleY, double particleZ){
        for(int k = 0; k < healthFactor; k++)
        {
            if(health < planeType.MAX_HEALTH / 5)
            {
//                world.addParticle("largesmoke", particleX, particleY, particleZ, velocityX, velocityY, velocityZ);
                SdkParticleFactory.addVanillaParticle(world, "largesmoke", particleX, particleY, particleZ, velocityX, velocityY, velocityZ);
            } else
            {
//                world.addParticle("smoke", particleX, particleY, particleZ, velocityX, velocityY, velocityZ);
                SdkParticleFactory.addVanillaParticle(world, "smoke", particleX, particleY, particleZ, velocityX, velocityY, velocityZ);
            }
        }
    }

    public void addCriticalHealthParticles(int healthFactor){
        for(int k = 0; k < healthFactor; k++) {
            double ad = (x + random.nextDouble() * 1.5D) - 0.75D;
            double ad1 = ((y + random.nextDouble() - 0.5D)) + 0.25D;
            double ad2 = (z + random.nextDouble() - 0.5D);
                if(Math.random() < 0.2D) {
                    SdkParticleFactory.addVanillaParticle(world, "flame", ad, ad1, ad2, velocityX, velocityY, velocityZ);
                }
        }
    }

    @Override
    public void updatePassengerPosition()
    {
        if(!mod_Vehicles.ww2Glass.dev_donfig.debugRealRotation){
            /// Obracanie gdzie punkt gracza - przyjmujemy punkt KAMERY gracza - czemu? BO TO JEDYNY PUNKT ODNIESIENIA PRZY BRAKU RZECZYWISTEJ ROTACJI samego gracze i pozycji kamery. - jedyny sposób aby widok FPS był tam gdzie powinien.
            if(passenger == null) {return;}
            Vec3d ved3d1 = getModelPointRoll(
                    planeType.playerXOffset,
                    planeType.playerYOffset + passenger.getStandingEyeHeight() + getPassengerRidingHeight(),
                    planeType.playerZOffset
            );
            passenger.setPosition(
                    ved3d1.x,
                    ved3d1.y,
                    ved3d1.z);
        }else{
            /// Matematycznie poprawne - stopy gracza (box.minY) zawsze w poprawnej pozycji... (GDYBY MODEL SIĘ OBRACAŁ!!!) : a się nie obraca - więc wygląda TRAGICZNIE
            if(passenger == null) {return;}
            Vec3d ved3d = getModelPointRoll(
                    planeType.playerXOffset,
                    planeType.playerYOffset,
                    planeType.playerZOffset
            );
            passenger.setPosition(
                    ved3d.x,
                    ved3d.y + passenger.getStandingEyeHeight() + getPassengerRidingHeight(),
                    ved3d.z);
        }
    }



    /// NBT DATA -------------------------------------------------------------------------------------------------------

    @Override
    protected void writeNbt(NbtCompound nbttagcompound)
    {
        super.writeNbt(nbttagcompound);
        nbttagcompound.putString("Type", planeType.name);
        nbttagcompound.putByte("Rocket0", (byte) currentRocketE.ordinal());
        nbttagcompound.putByte("Bomb0", (byte) currentBombE.ordinal());
    }

    @Override
    protected void readNbt(NbtCompound nbttagcompound)
    {
        planeType = mod_Vehicles.getPlaneTypeNew(nbttagcompound.getString("Type"));
        setDataFromPlane(planeType);
        standingEyeHeight = planeType.planeHeight/2.0F;
        setBoundingBoxSpacing(planeType.planeWidth, planeType.planeHeight);
        setPosition(x, y, z);
        super.readNbt(nbttagcompound);
        currentRocketE = RocketEnum.values()[nbttagcompound.getByte("Rocket0")];
        currentBombE = BombEnum.values()[nbttagcompound.getByte("Bomb0")];
        localGunZOffset = planeType.barrelZ;
        localRocketZOffset = planeType.barrelZ;
    }

    @Override
    public float getShadowRadius()
    {
        return 0.0F;
    }

    @Override
    public boolean interact(PlayerEntity entityplayer)
    {
        /// BlowTorch w interaction do wyjanbania do klasy Itema //todo
        if(FabricLoader.getInstance().isDevelopmentEnvironment()) {
            if (entityplayer.getHand() != null && entityplayer.getHand().itemId == ww2Parts.planeBlowTorch.id) {
                if (health > 0 && health < planeType.MAX_HEALTH) {
                    world.playSound(this, "ww2:blowtorch", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
                    health = Math.min(health + 30, planeType.MAX_HEALTH);
                    entityplayer.swingHand();
                    entityplayer.getHand().damage(1, entityplayer);
                    if (entityplayer.getHand().getDamage() <= 0) {
                        entityplayer.inventory.main[entityplayer.inventory.selectedSlot] = null;
                    }
                }
                return true;
            }
        }
        return super.interact(entityplayer);
    }

    @Override
    public void checkAmmoBeforeBeingMounted() {
        if(currentBombE.ordinal() == 0){
            currentBombE = getFirstAmmo(currentBombE);
        }
        if(currentRocketE.ordinal() == 0){
            currentRocketE = getFirstAmmo(currentRocketE);
        }
        if(currentBombE.ordinal() != 0){
            broadcastEventAmmoChange(currentBombE, currentBombE.ordinal());
        }
        if(currentRocketE.ordinal() != 0){
            broadcastEventAmmoChange(currentRocketE, currentRocketE.ordinal());
        }
    }

    public void fireKey() {
        if(shootDelay > 0 || !planeType.hasGuns || !mod_Vehicles.ww2Glass.gameplay.bullets_enabled){return;}

        int ammoStackIndex = getStackIndexFromBulletSlots(ww2Parts.bulletAircraft.id);

        if(ammoStackIndex > 0){
            for(int a = 0; a < planeType.numBarrels; a++)
            {
                if (a > 0) {
                    ammoStackIndex = getStackIndexFromBulletSlots(ww2Parts.bulletAircraft.id);
                    if (ammoStackIndex <= 0) break; /// BRAK DARMOWYCH KUL
                }

                Vec3d ved3d = getModelPointRoll(planeType.barrelX[a], planeType.barrelY[a], localGunZOffset[a]);
                ((SdkItemGun)gunAircraft.getItem()).onItemRightClickEntity(gunAircraft, world, this, (float) ved3d.x, (float) ved3d.y,(float) ved3d.z, 90F, 0.0F, a);
                removeStack(ammoStackIndex, 1);

                if(planeType.alternatingFire){
                    localGunZOffset[a] = -localGunZOffset[a];
                }
            }
            shootDelay = planeType.planeShootDelay;
        }else{
            broadcastEventEmptyMGSound();
            shootDelay = planeType.planeShootDelay;
        }

    }

    /// SDK INTERFACE -----------------------------------------------------------------------------------------------------------------------------------------------

    @Override
    public void bombKey() {
        if(bombDelay > 0 || !planeType.hasBombs || !mod_Vehicles.ww2Glass.gameplay.bombs_enabled || currentBombE == BombEnum.NULL) {return;}

        int ammoStackIndex = getStackIndexFromBombSlots(getAmmoID(currentBombE));
        if(ammoStackIndex == 0) {return;}

        Vec3d ved3d = getModelPointRoll(planeType.bombXOffset, planeType.bombYOffset, planeType.bombZOffset);
        if(currentBombE == BombEnum.NAPALM && (passenger instanceof PlayerEntity))
        {
            ((PlayerEntity)passenger).increaseStat(mod_Vehicles.dropNapalm, 1);
        }
        world.spawnEntity(new EntityBomb(world, ved3d.x, ved3d.y, ved3d.z, velocityX, velocityY, velocityZ, 0, currentBombE)); //bomba
        broadcastEventBombSound();
        removeStack(ammoStackIndex, 1);
        bombDelay = planeType.planeBombDelay;
    }

    @Override
    public void rocketKey() {
        if(rocketDelay > 0 || !planeType.hasRockets || !mod_Vehicles.ww2Glass.gameplay.bullets_enabled || currentRocketE == RocketEnum.NULL) {return;}
            for(int a = 0; a < planeType.numBarrels; a++)
            {
                int ammoStackIndex = getStackIndexFromCargoSlots(getAmmoID(currentRocketE));
                if(ammoStackIndex == 0) {return;}
                Vec3d ved3d = getModelPointRoll(planeType.barrelX[a], planeType.barrelY[a], localRocketZOffset[a]);
                if(currentRocketE == RocketEnum.AP){
                    ((SdkItemGun)gunRocketAircraftPanzer.getItem()).onItemRightClickEntity(gunAircraft, world, this, (float) ved3d.x, (float) ved3d.y,(float) ved3d.z, 90F, 0.0F, a);
                }else{
                    ((SdkItemGun)gunRocketAircraft.getItem()).onItemRightClickEntity(gunAircraft, world, this, (float) ved3d.x, (float) ved3d.y,(float) ved3d.z, 90F, 0.0F, a);
                }
                rocketDelay = planeType.planeRocketDelay;
                removeStack(ammoStackIndex, 1);
                if(planeType.alternatingFire){
//                    planeType.barrelZ[a] = -planeType.barrelZ[a];
                    localRocketZOffset[a] = -localRocketZOffset[a];
                }
            }
    }

    @Override
    public int getPercentHealth() {return (int) (((double)health/(double)planeType.MAX_HEALTH)*100D);}
    @Override
    public float getArmorFactor() {return 2.0F;}
    @Override
    public float getDmgReduce() {return 0.1F;}
    @Override
    public float getDmgBroken() {return 0.2F;}
    @Override
    public String getAmmoName() {return currentRocketE.hudName;}
    @Override
    public String getBombName() {return currentBombE.hudName;}
    @Override
    public boolean canPassengerUseGun() {return false;}
    @Override
    public VehEnum getTypeE() {return VehEnum.PLANE;}
    @Override
    public void reloadKey() {
        currentBombE = changeAmmo(currentBombE);
    }
    @Override
    public void reloadKey2() {
        currentRocketE = changeAmmo(currentRocketE);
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
    public int boatRockDirection = 1;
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
    private int soundPosition;
    private int bombDelay;
    public float angle;
    public ItemStack gunAircraft;
    public ItemStack gunRocketAircraft;
    public ItemStack gunRocketAircraftPanzer;
    public boolean spawnedSeats;
    private double motionG;
    public float velocityYaw;
    public float velocityPitch;
    public float velocityRoll;
    public PlaneTypeNew planeType;
    protected double[] localGunZOffset;
    protected double[] localRocketZOffset;


    /// CLIENT - SERVER Sync Logic -----------------------------------------------------------------------------------------------------------------------------

    @Override
    protected void initDataTracker()
    {
        super.initDataTracker();
        dataTracker.startTracking(18, 0); /// GunnerYaw/Roll, GunnerPitch
        dataTracker.startTracking(19, 0); /// wheelsYaw, FlapsYaw, FlapsPitchLeft, FlapsPitchRight
    }

    @Override
    public void tickDataTracking(){
        super.tickDataTracking();
//        dataTracker.set(18, packRemoteFullAngles(rotationRoll, 0));
        dataTracker.set(18, packRemateFullAndNarrowAngles(rotationRoll, (float) propellerSpeed));
        dataTracker.set(19, packRemoteNarrowAngles(0, flapsYaw, flapsPitchLeft, flapsPitchRight));
    }

    @Override
    public void readFromMessage(MessagePacket message) {
        /// String []
        if (message.strings != null && message.strings.length > 1) {
            /// Type and box position
            String remotePlaneType = message.strings[1];
            planeType = mod_Vehicles.getPlaneTypeNew(remotePlaneType);
            setDataFromPlane(planeType);
            standingEyeHeight = planeType.planeHeight/2F;
            setBoundingBoxSpacing(planeType.planeWidth, planeType.planeHeight);
            setPosition(x, y, z);
            /// Passenger (player)
            remotePassName = message.strings[2];
        }

        if (message.ints != null && message.ints.length > 5) {
            /// Passenger (entity)
            remotePassID = message.ints[5];
            /// Data
            engineType = message.ints[6];
            camoIndex = message.ints[7];
        }
    }

    /// INTERPOLATION -----------------------------------------------------------------------------------------------------------------------------------------

    @Override
    public boolean isRemoteVehicleTypeNull(){
        return planeType == null;
    }

    @Override
    public void calcucateRemoteTrigonometry(){
        calculateTrigonometryRoll();
    }

    @Override
    public void remoteTickExtra(){
        float remoteInterpRoll = getRemoteRoll();
        float remoteInterpFlapsYaw = getRemoteFlapsYaw();
        float remoteInterpFlapsPitchLeft = getRemoteFlapsPitchLeft();
        float remoteInterpFlapsPitchRight = getRemoteFlapsPitchRight();
        rotationRoll += (float) ((remoteInterpRoll - rotationRoll) / remoteDivisorAngle);
        flapsYaw += (float) ((remoteInterpFlapsYaw - flapsYaw) / remoteDivisorAngle);
        flapsPitchLeft += (float) ((remoteInterpFlapsPitchLeft - flapsPitchLeft) / remoteDivisorAngle);
        flapsPitchRight += (float) ((remoteInterpFlapsPitchRight - flapsPitchRight) / remoteDivisorAngle);
        propellerSpeed = (double)getRemotePropellerSpeed();
        hurtAnimationTick();
    }

    /// BroadCastedEvents -------------------------------------------------------------------------------------------------------------------------------------

    @Override
    @Environment(EnvType.CLIENT)
    public void processServerEntityStatus(byte status) {
        if (status >= 10 && status < 17) {
            currentBombE = BombEnum.values()[status - 10];
        }else if (status == 17) {
            world.playSound(this, planeType!=null ? planeType.bombSound:" ", 1.0F, 1.0F);
        }else if (status == 18) {
            world.playSound(this, "ww2:gunempty", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        }else if (status == 19) {
            world.playSound(this, "ww2:tankreload", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        }else if(status >= 20 && status < 23){
            currentRocketE = RocketEnum.values()[status - 20];
        }else if(status >= 30 && status <= 40){
            hurtAnimation((int)status - 30);
        }else {
            super.processServerEntityStatus(status);
        }
    }

    @Override
    public void broadcastEventReload(Enum<?> type) {
        world.broadcastEntityEvent(this, (byte)19);
    }

    public void broadcastEventEmptyMGSound(){
        world.playSound(this, "ww2:gunempty", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        world.broadcastEntityEvent(this, (byte)18);
    }

    public void broadcastEventBombSound(){
        world.playSound(this, planeType.bombSound, 1.0F, 1.0F);
        world.broadcastEntityEvent(this, (byte)17);
    }

    @Override
    public void broadcastEventAmmoChange(Enum<?> type, int ammoOrdinal) {
        if(type instanceof BombEnum){
            world.broadcastEntityEvent(this, (byte)(ammoOrdinal + 10));
        }else if (type instanceof RocketEnum){
            world.broadcastEntityEvent(this, (byte)(ammoOrdinal + 20));
        }
    }

    public void broadcastEventHurtWobble(int damage){
        world.broadcastEntityEvent(this, (byte)(30 + Math.max(damage, 10)));
    }

    @Override
    public Identifier getHandlerIdentifier() {
        return Identifier.of(mod_Vehicles.MOD_ID, "Plane");
    }

    @Override
    public void emergencyKey(PlayerEntity playerEntity) {

    }
}

