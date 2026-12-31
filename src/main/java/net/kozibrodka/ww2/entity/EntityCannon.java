package net.kozibrodka.ww2.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.kozibrodka.sdk_api.utils.*;
import net.kozibrodka.ww2.entity.bullet.ShellEnum;
import net.kozibrodka.ww2.entity.bullet.ShellFactory;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.properties.CannonType;
import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.network.packet.MessagePacket;
import net.modificationstation.stationapi.api.server.entity.EntitySpawnDataProvider;
import net.modificationstation.stationapi.api.server.entity.HasTrackingParameters;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.TriState;
import net.modificationstation.stationapi.api.util.math.Vec3d;

@HasTrackingParameters(trackingDistance = 160, updatePeriod = 2, sendVelocity = TriState.TRUE)
public class EntityCannon extends EntityVehicle {

    public float[] barrelRecoil;
    public CannonType cannonType;
    protected int barrelHeat;
    protected int overHeat;
//    public Entity towedByEntity;
    public int shellDelay;
    public int currentBarrel;

    public EntityCannon(World world) {
        super(world);
        gunYaw = 180.0F;
    }

    public EntityCannon(World world, double d, double d1, double d2) {
        this(world);
        setPosition(d, d1 + (double)standingEyeHeight, d2);
        prevX = d;
        prevY = d1;
        prevZ = d2;
    }

    public EntityCannon(World world, CannonType type1, double d, double d1, double d2) {
        this(world);
        cannonType = type1;
        setDataFromCannon(cannonType);
        setBoundingBoxSpacing(cannonType.artWidth, cannonType.artHeight);
        standingEyeHeight = cannonType.artHeight / 2F;
        setPosition(d, d1 + (double)standingEyeHeight, d2);
        health = cannonType.MAX_HEALTH;
        cargoItems = new ItemStack[inventorySize];
        barrelRecoil = new float[cannonType.numBarrels];
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public float getShadowRadius() {
        return 0.0F;
    }

    @Override
    public void tick() {
        super.tick();
        if(world.isRemote){
            remoteTick();
            return;
        }
        ///
        checkForDeadPassenger();
        ///
        if(passenger != null) {
            tickTurret();
            /// Body Yaw
            if(clientRIGHT){
                this.yaw += cannonType.bodyTurnSpeed;
            }
            if(clientLEFT){
                this.yaw -= cannonType.bodyTurnSpeed;
            }
            if(mod_Vehicles.ww2Glass.dev_donfig.debugCarPitch){
                devDebugTick();
            }
            setRotation(yaw, pitch);
        }
        velocityX *= 0.5D;
        velocityZ *= 0.5D;
        move(velocityX, velocityY, velocityZ);
        ///
        calculateTrigonometryGun();
        ///
        if(clientFIRE){
            fireCannon();
        }
        ///
        int i;
        for(i = 0; i < cannonType.numBarrels; ++i) {
            barrelRecoil[i] *= 0.9F;
        }
        if(shellDelay > 0) {
            --shellDelay;
        }
        if(barrelHeat > 0) {
            --barrelHeat;
        }
        if(overHeat > 0){
            --overHeat;
        }
        if(barrelHeat > 100){
            broadcastEventOverHeat();
            overHeat = 80;
        }
        ///
        if(onGround && lastOnGround){ /// stabilizacja onGround - aby było TRUE cały czas na ziemi (bez migania true-false zjebanego)
            velocityY -= 0.001D;
        }
        lastOnGround = onGround;
        ///
        if(!onGround) {
            velocityY -= 0.0245D;
        }
        tickDataTracking();
    }


    private float normalizeAngle360(float angle) {
        angle %= 360.0F;
        return angle < 0.0F ? angle + 360.0F : angle;
    }

    public void tickTurret(){
        if (passenger == null) {return;}
        /// Gun Yaw
        float targetYaw = ((passenger.yaw + 90.0F) - yaw) % 360.0F;
        if (targetYaw < 0.0F) targetYaw += 360.0F;
        gunYaw = normalizeAngle360(gunYaw);

        float yawDiff = targetYaw - gunYaw; // Różnica kątów z przedziału [-180, 180]
        if (yawDiff > 180.0F) yawDiff -= 360.0F;
        if (yawDiff < -180.0F) yawDiff += 360.0F;
        gunYaw = normalizeAngle360(gunYaw + Math.max(-cannonType.cannonYawSpeed, Math.min(cannonType.cannonYawSpeed, yawDiff))); // Dodanie yawDiff z ograniczeniem turretYawSpeed +-
        /// ewentualnie dodać "desired yaw" - aby łapalo kont gracza, jedynie gdy jest z przedziale Yaw działa (aby obrócenie się plecami do lufy nie mogło obracać)
        gunYaw = Math.max(180.0F - cannonType.maxCannonDeviation, Math.min(180.0F + cannonType.maxCannonDeviation, gunYaw)); // Ograniczenie wychylenia lufy lewo/prawo

        /// Gun Pitch
        float targetPitch = passenger.pitch - Math.abs(pitch);
        float pitchDiff = targetPitch - gunPitch;
        gunPitch += Math.max(-cannonType.cannonPitchSpeed, Math.min(cannonType.cannonPitchSpeed, pitchDiff)); // Ograniczenie prędkości depresji/elewacji do turretPitchSpeed
        gunPitch = Math.max(-cannonType.topViewLimit, Math.min(-cannonType.bottomViewLimit, gunPitch)); // Ograniczenie wychylenia lufy góra/dół
    }

    public void devDebugTick(){
        if(clientDOWN){
            this.pitch = 45F;
        }if (clientUP){
            this.pitch = -45F;}
    }

    @Override
    public void dropCraftingParts(){
        dropParts(cannonType.recipelist, cannonType.recipeItem);
    }

    @Override
    public void dropVehicleItemAndDissapear(){
        if(cannonType.przedmiot != null) {
            dropItem(new ItemStack(cannonType.przedmiot, 1, engineType), 1.5F);
        }
        markDead();
    }

    @Override
    public void updatePassengerPosition(){
        if(!mod_Vehicles.ww2Glass.dev_donfig.debugRealRotation){
            /// Rotacja CameraPoint
            Vec3d vec3d = getModelPointTurret(
                    cannonType.playerXOffset,
                    cannonType.playerYOffset + passenger.getStandingEyeHeight() + getPassengerRidingHeight(),
                    cannonType.playerZOffset
            );
            passenger.setPosition(
                    vec3d.x,
                    vec3d.y,
                    vec3d.z
            );
        }else{
            /// Matematycznie rzeczywista rotacja. player.box.minY - zawsze w dobrym miejscu (ale brak rotacji modelu to psuje kompletnie)
            Vec3d vec3d = getModelPointTurret(
                    cannonType.playerXOffset,
                    cannonType.playerYOffset,
                    cannonType.playerZOffset
            );
            passenger.setPosition(
                    vec3d.x,
                    vec3d.y + passenger.getStandingEyeHeight() + getPassengerRidingHeight(),
                    vec3d.z
            );
        }

    }

    @Override
    protected void writeNbt(NbtCompound nbttagcompound) {
        super.writeNbt(nbttagcompound);
        nbttagcompound.putString("Type", cannonType.name);
        nbttagcompound.putFloat("GunYaw", gunYaw);
        nbttagcompound.putFloat("GunPitch", gunPitch);
        nbttagcompound.putByte("Shell", (byte) currentShellE.ordinal());
    }

    @Override
    protected void readNbt(NbtCompound nbttagcompound) {
        cannonType = mod_Vehicles.getCannonType(nbttagcompound.getString("Type"));
        setDataFromCannon(cannonType);
        standingEyeHeight = cannonType.artHeight/2F;
        setBoundingBoxSpacing(cannonType.artWidth, cannonType.artHeight);
        setPosition(x, y, z);
        super.readNbt(nbttagcompound);
        gunYaw = nbttagcompound.getFloat("GunYaw");
        gunPitch = nbttagcompound.getFloat("GunPitch");
        currentShellE = ShellEnum.values()[nbttagcompound.getByte("Shell")];
        barrelRecoil = new float[cannonType.numBarrels];
    }

    public void fireCannon(){
        if(overHeat > 0){return;}
        if(shellDelay <= 0 && currentShellE == ShellEnum.NULL){
            broadcastEventEmptySound();
            shellDelay = cannonType.shootDelay;
        }
        if(shellDelay > 0  || currentShellE == ShellEnum.NULL) {return;}

        int ammoStackIndex = getStackIndexFromBombSlots(getAmmoID(currentShellE));
        if(ammoStackIndex == 0) {return;}

        SdkEntityBullet tShell = ShellFactory.getShellBasedOnCannon(world,this, cannonType, currentShellE);
        world.spawnEntity(tShell);

        removeStack(ammoStackIndex, 1);
        shellDelay = cannonType.shootDelay;
        barrelHeat += (shellDelay + 10);
        barrelRecoil[currentBarrel] = (float) cannonType.recoil;
        currentBarrel = (currentBarrel + 1) % cannonType.numBarrels;
    }

    public ShellEnum currentShellE = ShellEnum.NULL;

    @Override
    public void checkAmmoBeforeBeingMounted() {
        if(currentShellE.ordinal() == 0){
            currentShellE = getFirstAmmo(currentShellE);
        }
        if(currentShellE.ordinal() != 0){
            broadcastEventAmmoChange(currentShellE, currentShellE.ordinal());
        }
    }

    @Override
    public void checkAmmoPresence(){
        currentShellE = checkIfRemoved(currentShellE);
    }

    @Override
    public int getAmmoID(Enum<?> type) {
        if(type instanceof ShellEnum shellEnum){
            switch (shellEnum){
                case AP -> {
                    return ww2Parts.tankShell.id;
                }
                case HE -> {
                    return ww2Parts.tankShellHE.id;
                }
                case OBS -> {
                    return Block.TNT.asItem().id;
                }
                case AA -> {
                    return ww2Parts.aaShell.id;
                }
            }
        }
        return 0;
    }

    @Override
    public boolean doesAmmoFitVehicle(Enum<?> type){
        if(type instanceof ShellEnum shellEnum){
            if(shellEnum.isAntiAir && cannonType.isAntiAircraft || !shellEnum.isAntiAir && !cannonType.isAntiAircraft){
                return true;
            } else{
                return false;
            }
        }
        return false;
    }

    @Override
    public void bombKey() {
        fireCannon();
    }

    @Override
    public int getPercentHealth() {
        return (int) (((double)health/(double)cannonType.MAX_HEALTH)*100D);
    }

    @Override
    public float getArmorFactor() {
        return 3.0F;
    }

    @Override
    public float getDmgReduce() {
        return 0.4F;
    }

    @Override
    public float getDmgBroken() {
        return 0.8F;
    }

    @Override
    public void reloadKey() {
        currentShellE = changeAmmo(currentShellE);
    }

    @Override
    public String getAmmoName() {
        return currentShellE.hudName;
    }

    @Override
    public VehEnum getTypeE() {
        return VehEnum.CANNON;
    }

    public void broadcastEventEmptySound(){
        world.playSound(this, "ww2:tnkfireempty", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        world.broadcastEntityEvent(this, (byte)17);
    }

    public void broadcastEventOverHeat(){
        world.playSound(x, y, z, "random.fizz", 4F, (1.0F + (world.random.nextFloat() - world.random.nextFloat()) * 0.2F) * 0.7F);
        world.broadcastEntityEvent(this, (byte)18);
    }

    @Override
    public void broadcastEventReload(Enum<?> type) {
        world.broadcastEntityEvent(this, (byte)19);
    }

    @Override
    public void broadcastEventAmmoChange(Enum<?> type, int ammoOrdinal) {
        world.broadcastEntityEvent(this, (byte)(ammoOrdinal + 10));
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void processServerEntityStatus(byte status) {
        if (status >= 10 && status < 17) {
            currentShellE = ShellEnum.values()[status - 10];
        }else if (status == 17) {
            world.playSound(this, "ww2:tnkfireempty", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        }else if (status == 18) {
            world.playSound(x, y, z, "random.fizz", 4F, (1.0F + (world.random.nextFloat() - world.random.nextFloat()) * 0.2F) * 0.7F);
        }else if (status == 19) {
            world.playSound(this, "ww2:tankreload", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        }else{
            super.processServerEntityStatus(status);
        }
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        dataTracker.startTracking(18, 0); /// GunnerYaw/Roll, GunnerPitch
    }

    @Override
    public void tickDataTracking(){
        super.tickDataTracking();
        if(passenger != null) {
            dataTracker.set(18, packRemoteFullAngles(passenger.yaw, passenger.pitch));
        }
    }

    @Override
    public boolean isRemoteVehicleTypeNull(){
        return  cannonType == null;
    }

    @Override
    public void remoteTickExtra(){
        if(passenger != null && !(passenger instanceof PlayerEntity remotePlPass && SdkToolsRender.isPlayerClient(remotePlPass))){
            passenger.yaw = getRemoteGunnerYaw();
            passenger.pitch = getRemoteGunnerPitch();
        }
        tickTurret();
    }

    @Override
    public void readFromMessage(MessagePacket message) {
        /// String []
        if (message.strings != null && message.strings.length > 1) {
            /// Type and box position
            String remoteCannonType = message.strings[1];
            cannonType = mod_Vehicles.getCannonType(remoteCannonType);
            setDataFromCannon(cannonType);
            standingEyeHeight = cannonType.artHeight/2F;
            setBoundingBoxSpacing(cannonType.artWidth, cannonType.artHeight);
            setPosition(this.x, this.y, this.z);
            /// Passenger (player)
            remotePassName = message.strings[2];
            /// Data
            barrelRecoil = new float[cannonType.numBarrels];
        }

        if (message.ints != null && message.ints.length > 5) {
            /// Passenger (entity)
            remotePassID = message.ints[5];
            /// Data
            engineType = message.ints[6];
            camoIndex = message.ints[7];
        }

        if(message.floats != null && message.floats.length > 0){
            /// Cannon Angles
            gunYaw = message.floats[0];
            gunPitch = message.floats[1];
        }
    }

    @Override
    public Identifier getHandlerIdentifier() {
        return Identifier.of(mod_Vehicles.MOD_ID, "Cannon");
    }

    @Override
    public boolean interact(PlayerEntity entityplayer){
        /// BlowTorch w interaction do wyjanbania do klasy Itema
        if(FabricLoader.getInstance().isDevelopmentEnvironment()) {
            if(entityplayer.getHand() != null && entityplayer.getHand().itemId == ww2Parts.vehicleBlowTorch.id)
            {
                if(health > 0 && health < cannonType.MAX_HEALTH)
                {
                    world.playSound(this, "ww2:wrench", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
                    health = Math.min(health + 20, cannonType.MAX_HEALTH);
                    entityplayer.swingHand();
                    entityplayer.getHand().damage(1, entityplayer);
                    if(entityplayer.getHand().getDamage() <= 0)
                    {
                        entityplayer.inventory.main[entityplayer.inventory.selectedSlot] = null;
                    }
                }
                return true;
            }
        }
        return super.interact(entityplayer);
    }
}
