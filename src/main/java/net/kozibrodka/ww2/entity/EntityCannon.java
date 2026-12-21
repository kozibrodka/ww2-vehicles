package net.kozibrodka.ww2.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kozibrodka.sdk_api.particle.SdkParticleFactory;
import net.kozibrodka.sdk_api.utils.*;
import net.kozibrodka.ww2.entity.bullet.ShellFactory;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.network.PassengerEnterPacket;
import net.kozibrodka.ww2.network.VehicleLoadPacket;
import net.kozibrodka.ww2.properties.CannonType;
import net.kozibrodka.ww2.utils.WW2Utils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.network.packet.PacketHelper;
import net.modificationstation.stationapi.api.server.entity.EntitySpawnDataProvider;
import net.modificationstation.stationapi.api.server.entity.HasTrackingParameters;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.TriState;

@HasTrackingParameters(trackingDistance = 160, updatePeriod = 2, sendVelocity = TriState.TRUE)
public class EntityCannon extends EntityVehicle implements WW2Cannon, EntitySpawnDataProvider {
    public int health;
    public float gunYaw;
    public float gunPitch;
    public float[] barrelRecoil;
    public CannonType cannonType;
    protected int barrelHeat;
    protected int overHeat;
//    public Entity towedByEntity;
    public int shellDelay;
    public int currentBarrel;
    public boolean receivedP = false;

    public EntityCannon(World world) {
        super(world);
        standingEyeHeight = 0.0F;
        gunYaw = 180.0F;
        gunPitch = 0.0F;
        currentBarrel = 0;
        currentShell = ArtShellType.NULL;
    }

    public EntityCannon(World world, double d, double d1, double d2) {
        this(world);
        setPosition(d, d1 + (double)standingEyeHeight, d2);
        velocityX = 0.0D;
        velocityY = 0.0D;
        velocityZ = 0.0D;
        prevX = d;
        prevY = d1;
        prevZ = d2;
    }

    public EntityCannon(World world, CannonType type1, double d, double d1, double d2) {
        this(world);
        cannonType = type1;
        setDataFromCannon(cannonType);
        setBoundingBoxSpacing(cannonType.artWidth, cannonType.artHeight);
        setPosition(d, d1 + (double)standingEyeHeight, d2);
        health = cannonType.MAX_HEALTH;
        cargoItems = new ItemStack[inventorySize];
        barrelRecoil = new float[cannonType.numBarrels];
    }

    @Override
    public Box getCollisionAgainstShape(Entity entity) {
        return entity.boundingBox;
    }

    @Override
    public Box getBoundingBox() {
        return boundingBox;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isCollidable() {
        return !dead;
    }

    @Override
    public double getPassengerRidingHeight() {
        return 0.0D;
    }

    @Override
    public float getShadowRadius() {
        return 0.0F;
    }

    @Override
    public void tick() {
        super.tick();
        if(world.isRemote){
            if(!receivedP){
                receivedP = true;
                PacketHelper.send(new VehicleLoadPacket(this.id));
            }
            remoteTick();
            return;
        }
        if(passenger != null) {
            tickTurret();
            /// Body Yaw
            if(clientRIGHT){
                this.yaw += cannonType.bodyTurnSpeed;
            }
            if(clientLEFT){
                this.yaw -= cannonType.bodyTurnSpeed;
            }
            if(clientDOWN){
                this.pitch = 45F;
            }else if (clientUP){
                this.pitch = -45F;
            } else {
                this.pitch = 0;
            }
            if(clientFIRE){
                fireCannon();
            }
        }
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
        if(!onGround) {
            velocityY -= 0.0245D;
        }
        velocityX *= 0.5D;
        velocityZ *= 0.5D;
        setRotation(yaw, pitch);
        move(velocityX, velocityY, velocityZ);
        if(passenger != null && passenger.dead) {
            passenger = null;
        }
    }

    public void tickTurret(){
        if(passenger!=null){
            float passYaw = ((passenger.yaw + 90F) - yaw) % 360.0F;
            while (gunYaw > 360) gunYaw -= 360F;
            while (gunYaw < 0) gunYaw += 360F;
            while (passYaw < 0) passYaw += 360F;
            float checkYaw = Math.abs(gunYaw-passYaw);
            if(checkYaw < cannonType.cannonYawSpeed || checkYaw > (360.0F - cannonType.cannonYawSpeed)){
                gunYaw = passYaw;
            }else{
                if(gunYaw > passYaw){
                    if(gunYaw-passYaw <= 180F){
                        gunYaw -= cannonType.cannonYawSpeed;
                    }else{
                        gunYaw += cannonType.cannonYawSpeed;
                    }
                }
                if(gunYaw < passYaw){
                    if(passYaw-gunYaw >= 180F){
                        gunYaw -= cannonType.cannonYawSpeed;
                    }else{
                        gunYaw += cannonType.cannonYawSpeed;
                    }
                }
            }
            /// Max Deviation
            if(cannonType.maxCannonDeviation > 0) {
                if (gunYaw > 180) {
                    if (gunYaw > (180 + cannonType.maxCannonDeviation)) {
                        gunYaw = 180 + cannonType.maxCannonDeviation;
                    }
                }
                if (gunYaw < 180) {
                    if (gunYaw < (180 - cannonType.maxCannonDeviation)) {
                        gunYaw = 180 - cannonType.maxCannonDeviation;
                    }
                }

            }
            /// Pitch
            float passPitch = passenger.pitch - Math.abs(pitch);
            if(Math.abs(passPitch - gunPitch) < cannonType.cannonPitchSpeed){
                gunPitch = passPitch;
            }else{
                if(passPitch > gunPitch){
                    gunPitch += cannonType.cannonPitchSpeed;
                }
                if(passPitch < gunPitch){
                    gunPitch -= cannonType.cannonPitchSpeed;
                }
            }
            if(gunPitch > -cannonType.bottomViewLimit) {gunPitch = -cannonType.bottomViewLimit;}
            if(gunPitch < -cannonType.topViewLimit) {gunPitch = -cannonType.topViewLimit;}
        }
    }

    @Override
    public boolean damage(Entity entity, int i) {
        if(health > 0)
        {
            if(entity instanceof LivingEntity){ /// RACZEJ DO ZMIANY, przemyślenia
                if(entity instanceof Monster){
                    health -= i /5;
                    System.out.println("AA DAMAGED from: " + entity + " DMG: " + i /5);
                    playHurtSound();
                }
                health -= i; ///addon NISZCZENIE RĘKĄ DEV
            }else{
                health -= i;
                System.out.println("AA DAMAGED from: " + entity + " DMG: " + i);
                playHurtSound();
            }
            if(health <= 0)
            {
                destroyVehicle();
                broadcastEventExplode();
            }
        }
        return true;
    }

    public void destroyVehicle(){
        boolean flagW = checkWaterCollisions();
        SdkExplosion explosion = new SdkExplosion(world, null, x, y, z, 1.5F, true, false, "random.explode", flagW);
        explosion.setVolume(6.0F);
        explosion.fireChance = 0.2F;
        explosion.explodeA();
        explosion.explodeB(true);
        if(SdkEnvTool.isEnvClient()) {
            if(flagW){
                spawnParticles("splash", 32, true);
                spawnParticles("bubble", 32, true);
            }else{
                spawnParticles("explode", 32, true);
                spawnParticles("smoke", 32, true);
                spawnParticles("lava", 32, false);
            }
        }
        if(!world.isRemote){
            dropParts();
            markDead();
        }
        //todo damage dla pasażerów + kierowcy dodatkowy / TANK też
    }

    public void dropParts(){
        int r8 = 2;
        float f8 = 1.5F;

        int index = 0;
        for(String znak : WW2Utils.recipeCharList_vehicle){
            int ilosc = WW2Utils.countCharInRecipeList(cannonType.recipelist, znak.charAt(0));
            for (int i = 0; i < ilosc; i++) { /// BEZ WYKLUCZENIA SILNIKA...
                dropItem(new ItemStack(cannonType.recipeItem[index].getItem().id, 1 ,cannonType.recipeItem[index].getDamage()), 1.5F);
            }
            index++;
        }
    }

    @Override
    public void dropVehicleItemAndDissapear(){
        if(cannonType.przedmiot != null) {
            dropItem(new ItemStack(cannonType.przedmiot, 1, engineType), 1.5F);
        }
        markDead();
    }

    public void spawnParticles(String s, int i, boolean flag)
    {
        for(int j = 0; j < i; j++)
        {
            double d = (x + random.nextDouble() * (double)width * 1.5D) - (double)width * 0.75D;
            double d1 = ((y + random.nextDouble() * (double)height) - (double)height * 0.5D) + 0.75D; //TODO zobacz wysokosc...
            double d2 = (z + random.nextDouble() * (double)width) - (double)width * 0.5D;
            double d3 = flag ? random.nextDouble() - 0.5D : 0.0D;
            double d4 = flag ? random.nextDouble() - 0.5D : 0.0D;
            double d5 = flag ? random.nextDouble() - 0.5D : 0.0D;
            SdkParticleFactory.addVanillaParticle(world, s, d, d1, d2, d3, d4, d5);
        }
    }

    @Override
    public void updatePassengerPosition(){
        /// 1. OffSety z int na pixele. (1=0.0625 kratki = 1pixel w grze na bloku)
        double dX = cannonType.gunnerX / 16.0;
        double dY = cannonType.gunnerY / 16.0 + passenger.standingEyeHeight;
        double dZ = cannonType.gunnerZ / 16.0;

        /// 2. Kąty w radianach
        double cosG = Math.cos(Math.toRadians(gunYaw - 180.0F));
        double sinG = Math.sin(Math.toRadians(gunYaw - 180.0F));
        double cosP = Math.cos(Math.toRadians(pitch));
        double sinP = Math.sin(Math.toRadians(pitch));
        double cosY = Math.cos(Math.toRadians(-yaw));
        double sinY = Math.sin(Math.toRadians(-yaw));

        /// --- wektor siedzenia (dX, dY, dZ) ---
        double sX1 = dX * cosG - dZ * sinG;
        double sZ1 = dX * sinG + dZ * cosG;
        double sX2 = sX1 * cosP - dY * sinP;
        double sY2 = sX1 * sinP + dY * cosP;

        /// --- wektor pochylenia siedzenia do przodu (0.4, 0, 0) ---
        /// x1 = 0.4*cosG, z1 = 0.4*sinG  (bo lokalny y=0, z=0 na starcie)
        double lX1 = 0.4 * cosG;
        double lZ1 = 0.4 * sinG;
        double lX2 = lX1 * cosP;          // -0*sinP pominięte
        double lY2 = lX1 * sinP;          // +0*cosP pominięte

        passenger.setPosition(
                x + (sX2 * cosY + sZ1 * sinY) + (lX2 * cosY + lZ1 * sinY),
                y + sY2 + lY2,
                z + (-sX2 * sinY + sZ1 * cosY) + (-lX2 * sinY + lZ1 * cosY)
        );
    }

    @Override
    protected void writeNbt(NbtCompound nbttagcompound) {
        super.writeNbt(nbttagcompound);
        nbttagcompound.putString("Type", cannonType.name);
        nbttagcompound.putFloat("GunYaw", gunYaw);
        nbttagcompound.putFloat("GunPitch", gunPitch);
    }

    @Override
    protected void readNbt(NbtCompound nbttagcompound) {
        cannonType = mod_Vehicles.getCannonType(nbttagcompound.getString("Type"));
        setDataFromCannon(cannonType);
        setBoundingBoxSpacing(cannonType.artWidth, cannonType.artHeight);
        setPosition(x, y, z);
        super.readNbt(nbttagcompound);
        gunYaw = nbttagcompound.getFloat("GunYaw");
        gunPitch = nbttagcompound.getFloat("GunPitch");
        barrelRecoil = new float[cannonType.numBarrels];

        health = 250;
    }

    public void fireCannon(){
        if(overHeat > 0){
            return;
        }
        if(shellDelay <= 0 && currentShell == ArtShellType.NULL){
            broadcastEventEmptySound();
            shellDelay = cannonType.shootDelay;
        }
        if(shellDelay > 0  || currentShell == ArtShellType.NULL)
        {
            return;
        }

        int itemAmmo = 0;
        for(int j1 = slots_FirstShell; j1 < slots_Last; j1++)
        {
            if(cargoItems[j1] != null && cargoItems[j1].itemId == currentShell.ammoID)
            {
                itemAmmo = j1;
                break;
            }
        }

        if(itemAmmo != 0) {

            SdkEntityBullet tShell = ShellFactory.getShellBasedOnCannon(world,this, cannonType, currentShell);
            world.spawnEntity(tShell);

            removeStack(itemAmmo, 1);
            shellDelay = cannonType.shootDelay;
            barrelHeat += (shellDelay + 10);
            barrelRecoil[currentBarrel] = (float) cannonType.recoil;
            currentBarrel = (currentBarrel + 1) % cannonType.numBarrels;
        }

    }

    @Override
    public boolean interact(PlayerEntity entityplayer) {
        if(world.isRemote){
            if(!(passenger != null && passenger != entityplayer))
            {
                SdkItemCustomUseDelay.doNotUseThisTick = world.getTime();
            }
            return true;
        }
        if(passenger != null)
        {
            if(passenger != entityplayer){
                return true;
            }else{
                passenger.setVehicle(null);
            }
        }
        if(passenger == null)
        {
            SdkItemCustomUseDelay.doNotUseThisTick = world.getTime();
            if(currentShell.ordinal() == 0){
                currentShell = getFirstShell();
            }
            broadcastEventShellChange(currentShell.ordinal());
            entityplayer.setVehicle(this);
            if(SdkEnvTool.isEnvServ()) {
                PacketHelper.sendToAllTracking(this, new PassengerEnterPacket(id, entityplayer.name));
            }
        }
        return true;
    }

    @Override
    public void bombKey() {
        fireCannon();
    }

    @Override
    public void exitKey(PlayerEntity entityplayer) {
        passenger.setVehicle(null);
    }

    @Override
    public int getPercentHealth() {
        return (int) (((double)health/(double)cannonType.MAX_HEALTH)*100D);
    }

    @Override
    public void reloadKey() {
        changeShell(currentShell);
    }

    @Override
    public String getAmmoName() {
        return currentShell.hudName;
    }

    @Override
    public VehEnum getTypeE() {
        return VehEnum.CANNON;
    }

    public void broadcastEventReload(){
        world.playSound(this, "ww2:tankreload", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        world.broadcastEntityEvent(this, (byte)9);
    }

    public void broadcastEventShellChange(int numer){
        world.broadcastEntityEvent(this, (byte)(numer + 10));
    }

    public void broadcastEventExit(){
        world.broadcastEntityEvent(this, (byte)6);
    }

    public void playHurtSound()
    {
        world.playSound(this, "ww2:mechhurt", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        world.broadcastEntityEvent(this, (byte)7);
    }

    public void broadcastEventExplode(){
        world.broadcastEntityEvent(this, (byte)8);
    }

    public void broadcastEventEmptySound(){
        world.playSound(this, "ww2:tnkfireempty", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        world.broadcastEntityEvent(this, (byte)14);
    }

    public void broadcastEventOverHeat(){
        world.playSound(x, y, z, "random.fizz", 4F, (1.0F + (world.random.nextFloat() - world.random.nextFloat()) * 0.2F) * 0.7F);
        world.broadcastEntityEvent(this, (byte)15);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void processServerEntityStatus(byte status) {
        if (status == 6) {
            passenger = null;
        } else if (status == 7) {
            world.playSound(this, "ww2:mechhurt", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        } else if (status == 8) {
            destroyVehicle();
        } else if (status == 9){
            world.playSound(this, "ww2:tankreload", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        } else if (status >= 10 && status < 14) { //todo to powinno byc na koncu...
//            currentShell = EntityTank.ShellType.values()[status - 10];
        }else if (status == 14) {
            world.playSound(this, "ww2:tnkfireempty", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        }else if (status == 15) {
            world.playSound(this, "ww2:gunempty", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        }else if (status == 16) {
            //  System.out.println("healing sound");
//            world.playSound(this, "sdk:wrench", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        }else{
            super.processServerEntityStatus(status);
        }
    }

    @Override
    protected void initDataTracker() {
        dataTracker.startTracking(16, (byte) 0); //onGround
        dataTracker.startTracking(29, 0); //HEALTH
    }

    private int field_9394_d;
    private double field_9393_e;
    private double field_9392_f;
    private double field_9391_g;
    private double field_9390_h;
    private double field_9389_i;
    private double field_9388_j;
    private double field_9387_k;
    private double field_9386_l;

    /// CLIENT TICK
    public void remoteTick(){
//        if(field_9394_d > 0) { //todo interpolotaion stuff
//            double var9 = x + (field_9393_e - x) / (double)field_9394_d;
//            double d5 = y + (field_9392_f - y) / (double)field_9394_d;
//            double d9 = z + (field_9391_g - z) / (double)field_9394_d;
//
//            double d12;
//            for(d12 = field_9390_h - (double)yaw; d12 < -180.0D; d12 += 360.0D) {
//            }
//
//            while(d12 >= 180.0D) {
//                d12 -= 360.0D;
//            }
//
//            yaw = (float)((double)yaw + d12 / (double)field_9394_d);
//            pitch = (float)((double)pitch + (field_9389_i - (double)pitch) / (double)field_9394_d);
//            --field_9394_d;
//            setPosition(var9, d5, d9);
//            setRotation(yaw, pitch);
//        }
    }

    //GROUND
    public boolean getOnGround()
    {
        return (dataTracker.getByte(16) & 1) != 0;
    }
    public void setOnGround(boolean flag)
    {
        if(flag)
        {
            dataTracker.set(16, (byte) 1);
        } else
        {
            dataTracker.set(16, (byte) 0);
        }
    }

    /// Shells ENUMs
    public enum ArtShellType {
        NULL(0, "", false),
        AP(ww2Parts.tankShell.id, "§9AP", false),
        HE(ww2Parts.tankShellHE.id, "§6HE", false),
        AA(ww2Parts.aaShell.id, "§bAA", true);

        final int ammoID;
        final String hudName;
        final boolean isAA;

        ArtShellType(int id, String hud, boolean aa) {
            ammoID = id;
            hudName = hud;
            isAA = aa;
        }
    }

    public ArtShellType currentShell;

    public void changeShell(ArtShellType type){
        ArtShellType swappedType = type;
        ArtShellType currentType = type;

        for(int i = 0; i < ArtShellType.values().length; i++){
            swappedType = getNextShell(swappedType);
            if(isAmmoPresent(swappedType)){
                currentType = swappedType;
            }

            if(currentType != type){
                broadcastEventReload();
                broadcastEventShellChange(currentType.ordinal());
                break;
            }
        }

        currentShell = currentType;
    }

    public ArtShellType getNextShell(ArtShellType current) {
        ArtShellType[] wartosci = ArtShellType.values();
        int next = (current.ordinal() + 1) % wartosci.length;
        if(next == 0){
            next = 1;
        }
        return wartosci[next];
    }

    public boolean isAmmoPresent(ArtShellType type){
        boolean flag = false;
        for(int j1 = slots_FirstShell; j1 < slots_Last; j1++)
        {
            if (cargoItems[j1] != null && cargoItems[j1].itemId == type.ammoID && doesAmmoFitCannon(type)) {
                flag = true;
                break;
            }
        }
        return flag;
    }

    public ArtShellType getFirstShell(){
        ArtShellType flag = ArtShellType.NULL;
        boolean stop = false;
        for(int j1 = slots_FirstShell; j1 < slots_Last; j1++)
        {
            if(cargoItems[j1] != null){
                ArtShellType[] values = ArtShellType.values();
                for(int a = 0; a < values.length; a++){
                    if(cargoItems[j1].itemId == values[a].ammoID && doesAmmoFitCannon(values[a])){
                        flag = values[a];
                        stop = true;
                        break;
                    }
                }
                if(stop){
                    break;
                }
            }
        }
        return flag;
    }

    @Override
    public void checkAmmoPresence(){
        checkIfRemoved(currentShell);
    }

    @Override
    public int getAmmoID(Enum<?> type) {
        return 0;
    }

    @Override
    public void broadcastEventReload(Enum<?> type) {

    }

    @Override
    public void broadcastEventAmmoChange(Enum<?> type, int ammoOrdinal) {

    }

    public void checkIfRemoved(ArtShellType type){
        if(!isAmmoPresent(type)){
            currentShell = getFirstShell();
            broadcastEventShellChange(currentShell.ordinal());
        }
    }

    public boolean doesAmmoFitCannon(ArtShellType type){
        return  type.isAA && cannonType.isAntiAircraft || !type.isAA && !cannonType.isAntiAircraft;
    }

    @Override
    public Identifier getHandlerIdentifier() {
        return Identifier.of(mod_Vehicles.MOD_ID, "Cannon");
    }
}
