package net.kozibrodka.ww2.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.kozibrodka.sdk_api.utils.*;
import net.kozibrodka.ww2.entity.bullet.ShellEnum;
import net.kozibrodka.ww2.entity.bullet.ShellFactory;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.network.CarCrashPacket;
import net.kozibrodka.ww2.properties.LandVehicleType;
import net.kozibrodka.ww2.utils.WW2Utils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.network.packet.MessagePacket;
import net.modificationstation.stationapi.api.network.packet.PacketHelper;
import net.modificationstation.stationapi.api.server.entity.HasTrackingParameters;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.TriState;
import net.modificationstation.stationapi.api.util.math.Vec3d;

@HasTrackingParameters(trackingDistance = 160, updatePeriod = 2, sendVelocity = TriState.TRUE)
public class EntityTank extends EntityLandVehicle implements WW2Tank {

    public EntityTank(World world)
    {
        super(world);
        lastOnGround = true;
        stepHeight = 1.0F;
        gunYaw = 180.0F;
        gunMachineGun = new ItemStack(ww2Parts.itemGunMachineGun);
        renderDistanceMultiplier = 2; //jakos to dostosoawac
    }

    public EntityTank(World world, double d, double d1, double d2)
    {
        this(world);
        setPosition(d, d1 + (double)standingEyeHeight, d2); //TODO chuj wie czy w serwerowym konstruktorze tak ma byc?, czy na serwie będzie wiadomo pozycje przy nowej logice standingEye??
        prevX = d;
        prevY = d1;
        prevZ = d2;
    }

    public EntityTank(World world, double d, double d1, double d2,
                      PlayerEntity entityplayer, int engineTier, LandVehicleType tankType)
    {
        this(world);
        automobile = tankType;
        setDataFromTank(automobile);
        standingEyeHeight = automobile.autoHeight / 2F;
        setBoundingBoxSpacing(automobile.autoWidth, automobile.autoHeight);
        setPosition(d, d1 + (double)standingEyeHeight, d2);
        prevX = d;
        prevY = d1;
        prevZ = d2;
        cargoItems = new ItemStack[inventorySize];
        health = automobile.MAX_HEALTH;
        engineType = WW2Utils.verifyEngineTier(engineTier, VehEnum.TANK);
    }

    @Override
    public Box getCollisionAgainstShape(Entity other) {
        /// System aby Auto nie podjeżdzało na niskie zwierzęta - tylko je przejeżdzało.
        if(other instanceof LivingEntity piggy && piggy.height <= 1.0F){
            Box ramBox = Box.create(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
            ramBox.clone(piggy.boundingBox);
            double roznica = (1.0D - (double) piggy.height) + 0.1D;
            ramBox.maxY += roznica;
            return ramBox;
        }
        return other.boundingBox;
    }

    @Override
    protected void onLanding(float fallDistance) {
        int fallDMG = (int)Math.ceil(fallDistance - 3.0F) * 6;
        if (fallDMG > 0) {
            damage(null, fallDMG);
        }
        if (passenger instanceof LivingEntity living1) {
            living1.onLanding(fallDistance);
        }
    }

    @Override
    public float getShadowRadius()
    {
        return 0.0F;
    }

    @Override
    public boolean interact(PlayerEntity entityplayer){
        /// BlowTorch w interaction do wyjanbania do klasy Itema //todo
        if(FabricLoader.getInstance().isDevelopmentEnvironment()) {
            if(entityplayer.getHand() != null && entityplayer.getHand().itemId == ww2Parts.vehicleBlowTorch.id)
            {
                if(health > 0 && health < automobile.MAX_HEALTH)
                {
                    world.playSound(this, "ww2::blowtorch", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
                    health = Math.min(health + 10, automobile.MAX_HEALTH);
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

    @Override
    public void tickTurret(){
        if (passenger == null || !automobile.hasTurret) {return;}

        /// Gun Yaw
        float targetYaw = ((passenger.yaw + 90.0F) - yaw) % 360.0F;
        if (targetYaw < 0.0F) targetYaw += 360.0F;
        gunYaw = normalizeAngle360(gunYaw);

        float yawDiff = targetYaw - gunYaw; // Różnica kątów z przedziału [-180, 180]
        if (yawDiff > 180.0F) yawDiff -= 360.0F;
        if (yawDiff < -180.0F) yawDiff += 360.0F;
        gunYaw = normalizeAngle360(gunYaw + Math.max(-automobile.turretYawSpeed, Math.min(automobile.turretYawSpeed, yawDiff))); // Dodanie yawDiff z ograniczeniem turretYawSpeed +-

        if(automobile.tankDestroyer){
            /// ewentualnie dodać "desired yaw" - aby łapalo kont gracza, jedynie gdy jest z przedziale Yaw działa (aby obrócenie się plecami do lufy nie mogło obracać)
            gunYaw = Math.max(automobile.gunYawMin, Math.min(automobile.gunYawMax, gunYaw)); // Ograniczenie wychylenia lufy lewo/prawo
        }

        /// Gun Pitch
        float targetPitch = passenger.pitch - Math.abs(pitch);
        float pitchDiff = targetPitch - gunPitch;
        gunPitch += Math.max(-automobile.turretPitchSpeed, Math.min(automobile.turretPitchSpeed, pitchDiff)); // Ograniczenie prędkości depresji/elewacji do turretPitchSpeed
        gunPitch = Math.max(-automobile.topViewLimit, Math.min(-automobile.bottomViewLimit, gunPitch)); // Ograniczenie wychylenia lufy góra/dół
    }

    private float normalizeAngle360(float angle) {
        angle %= 360.0F;
        return angle < 0.0F ? angle + 360.0F : angle;
    }

    public float getTurnSpeedForRender()
    {
        return (float)(lastTurnSpeed * automobile.TURN_SPEED_RENDER_MULT);
    }    //?

//    @Override
//    public float getEyeHeight()
//    {
//        return 0.0F; ///0.7
//    }

    @Override
    public void writeNbt(NbtCompound nbttagcompound)
    {
        super.writeNbt(nbttagcompound);
        nbttagcompound.putFloat("GunYaw", gunYaw);
        nbttagcompound.putFloat("GunPitch", gunPitch);
        nbttagcompound.putString("Type", automobile.name);
        nbttagcompound.putInt("Shell", currentShellE.ordinal());
    }

    @Override
    public void readNbt(NbtCompound nbttagcompound)
    {
        automobile = mod_Vehicles.getTankType(nbttagcompound.getString("Type"));
        setDataFromTank(automobile);
        standingEyeHeight = automobile.autoHeight/2F;
        setBoundingBoxSpacing(automobile.autoWidth, automobile.autoHeight);
        setPosition(x, y, z);
        super.readNbt(nbttagcompound);
        gunYaw = nbttagcompound.getFloat("GunYaw");
        gunPitch = nbttagcompound.getFloat("GunPitch");
        currentShellE = ShellEnum.values()[nbttagcompound.getInt("Shell")];
    }

    @Override
    public double getPassengerRidingHeight()
    {
        return 0.0D;
    }

    @Override
    public void updatePassengerPosition() { /// optymalization - claudeAI

        Vec3d vec3d = getModelPointTurret(
                automobile.playerXOffset,
                automobile.playerYOffset + passenger.getStandingEyeHeight() + getPassengerRidingHeight(),
                automobile.playerZOffset
        );
        passenger.setPosition(vec3d.x, vec3d.y, vec3d.z);

//        double dX = automobile.playerXOffset;
//        double dY = automobile.playerYOffset + passenger.getStandingEyeHeight() + getPassengerRidingHeight();
//        double dZ = automobile.playerZOffset;
//
//        /// 1. Obrót z wieżyczką (gunYaw)
//        double sX1 = dX * cosGY - dZ * sinGY;
//        double sZ1 = dX * sinGY + dZ * cosGY;
//
//        /// 2. Pochylenie z kadłubem (pitch)
//        double sX2 = sX1 * cosP - dY * sinP;
//        double sY2 = sX1 * sinP + dY * cosP;
//
//        /// 3. Obrót z kadłubem czołgu (yaw)
//        passenger.setPosition(
//                x + sX2 * cosY + sZ1 * sinY,
//                y + sY2,
//                z - sX2 * sinY + sZ1 * cosY
//        );
    }

//    public boolean shouldRenderAtDistance(double d) {
//        return true;
//    }

    public ShellEnum currentShellE = ShellEnum.NULL;

    @Override
    public void checkAmmoBeforeBeingMounted() {
        if(currentShellE.ordinal() == 0){
            currentShellE = getFirstAmmo(currentShellE);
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
                    return ww2Parts.aaShellTank.id; /// duplikat - debug
                }
                case AA -> {
                    return ww2Parts.aaShellTank.id;
                }
            }
        }
        return 0;
    }

    @Override
    public boolean doesAmmoFitVehicle(Enum<?> type){
        if(type instanceof ShellEnum shellEnum){
            if(shellEnum.isAntiAir && automobile.antiAircraft || !shellEnum.isAntiAir && !automobile.antiAircraft){
                return true;
            } else{
                return false;
            }
        }
        return false;
    }

    /// SDK INTERFACE
    @Override
    public void reloadKey() {
        currentShellE = changeAmmo(currentShellE);
    }

    @Override
    public void exitKey(PlayerEntity entityplayer) {
        passenger.setVehicle(null);
        broadcastEventExit(); ///zobacz czy alternate exit nie potrzeba
    }

    @Override
    public void bombKey() {
        if(automobile.antiAircraft){
                /// KWEstia Ilości lóf dla FlakPanzera. chyba samo alternating fire (Z+-) nie wystarczy
//                shellDelay = automobile.vehicleShellDelay;
//                automobile.shellZOffset = -automobile.shellZOffset;
//            }
        }else{
            if(!automobile.hasTurret){return;}

            if(shellDelay <= 0 && currentShellE == ShellEnum.NULL){
                broadcastEventEmptySound();
                shellDelay = automobile.vehicleShellDelay;
            }
            if(shellDelay > 0  || currentShellE == ShellEnum.NULL) {return;}

            int ammoStackIndex = getStackIndexFromBombSlots(getAmmoID(currentShellE));
            if(ammoStackIndex == 0) {return;}

            SdkEntityBullet tShell = ShellFactory.getShellBasedOnTank(world,this, automobile, currentShellE);
            world.spawnEntity(tShell);
            removeStack(ammoStackIndex, 1);
            shellDelay = automobile.vehicleShellDelay;

        }
    }

    @Override
    public void fireMachineGun(){
        if(clientFIRE){
            if(world.isRemote || shootDelay > 0 || !automobile.hasGuns) {return;}
            int ammoStackIndex = getStackIndexFromBulletSlots(ww2Parts.tankBullet.id);

            if(ammoStackIndex > 0){
                ((SdkItemGun)gunMachineGun.getItem()).onItemRightClickEntity(gunMachineGun, world, this, (float)(automobile.barrelX), (float)(automobile.barrelY), (float)(automobile.barrelZ), 90F, 0.0F, 0); //machine gun
                removeStack(ammoStackIndex, 1);
                shootDelay = automobile.vehicleShootDelay;
            }else{
                broadcastEventEmptyMGSound();
                shootDelay = automobile.vehicleShootDelay;
            }
        }
    }

    @Override
    public int getPercentHealth() {
        return (int) (((double)health/(double)automobile.MAX_HEALTH)*100D);
    }

    @Override
    public float getArmorFactor() { //TODO props reduce + factor both Car+tank
        return 3.0F;
    }

    @Override
    public float getDmgReduce() {
        return 0.0F;
    }

    @Override
    public float getDmgBroken() {
        return 0.1F;
    }

    @Override
    public String getAmmoName() {
        return currentShellE.hudName;
    }

    @Override
    public String getBombName() {
        return "";
    }

    @Override
    public boolean canPassengerUseGun() {
        return false;
    }

    @Override
    public VehEnum getTypeE() {
        return VehEnum.TANK;
    }

    public boolean doorOpen; //dla Rendera, bez funkcji aktualnie
    public int flakGunOff;

//    public float gunYaw;
//    public float gunPitch;
    public EntityPassengerSeat[] seats;
    public RotatedAxes axes;
    public ItemStack gunMachineGun;
    public ItemStack gunSpecial;

    public void sendPlayerCrash(PlayerEntity player, double x, double y, double z){
        if(SdkEnvTool.isEnvServ()) {
            PacketHelper.sendTo(player, new CarCrashPacket(x,y,z));
        }
    }

    public void broadcastEventReload(){
        world.playSound(this, "ww2:tankreload", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        world.broadcastEntityEvent(this, (byte)9);
    }

    public void broadcastEventEmptySound(){
        world.playSound(this, "ww2:tnkfireempty", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        world.broadcastEntityEvent(this, (byte)14);
    }

    public void broadcastEventShellChange(int numer){
        world.broadcastEntityEvent(this, (byte)(numer + 10));
    }

    public void broadcastEventEmptyMGSound(){
        world.playSound(this, "ww2:gunempty", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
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
            createVehicleExplosion();
        } else if (status == 9){
            world.playSound(this, "ww2:tankreload", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        } else if (status >= 10 && status < 14) {
            currentShellE = ShellEnum.values()[status - 10];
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

//    @Override
//    protected void initDataTracker()
//    {
//        dataTracker.startTracking(16, (byte) 0); //onGround
//        dataTracker.startTracking(17, 0); //Yaw
//        dataTracker.startTracking(18, 0); //Fuel
//
//        dataTracker.startTracking(29, 0); //HEALTH
//    }

    /// CLIENT TICK
    public void remoteTick(){
        if(clientInterpolationSteps == 0 || automobile == null){
            return;
        }
        onGround = getOnGround();
        double xt = x + (clientX - x) / clientInterpolationSteps;
        double yt = y + (clientY - y) / 2;
        double zt = z + (clientZ - z) / clientInterpolationSteps;

//        double xt = x + (clientX - x) / ((double) clientInterpolationSteps - 0.5D);
//        double yt = y + (clientY - y) / ((double) clientInterpolationSteps - 2.5D);
//        double zt = z + (clientZ - z) / ((double) clientInterpolationSteps - 0.5D);

        boolean flag1 = true;
        if(getClientSpeed() != 0.0D)
        {
            double d2 = (yaw * 3.1415926535897931D) / 180D;
            double d6 = Math.cos(d2);
            flag1 = -d6 > 0.0D && clientVelocityX > 0.0D || -d6 < 0.0D && clientVelocityX < 0.0D;
        }
        int forwOrBack = flag1 ? 1 : -1;
        /// /
        if(onGround && remoteLastGround)
        {
            if(clientPrevY - clientY > 0.2D)
            {
                pitch = 45 * forwOrBack;
            } else
            if(clientPrevY - clientY < -0.2D)
            {
                pitch = -45 * forwOrBack;
                uphillTicks = 10;
            } else
            {
                if(uphillTicks > 0){
                    if(pitch > 0.0F){
                        pitch -= 5.0F;
                    }
                    if(pitch < 0.0F){
                        pitch += 5.0F;
                    }
                }else{
                    pitch = 0.0F;
                }
            }
        } else
        {
            setRotationPitch(Math.max(Math.min((float)((-90D * clientVelocityY) / getClientSpeed()) * (float)forwOrBack, 90F), -90F) / 2.0F);
        }
        ///
        remoteLastGround = onGround;
        clientPrevY = clientY;

        float merkar2 = getClientYaw();
        float angleYaw = merkar2 % 360.0F;

        double yrd = angleYaw - yaw;
        while (yrd < 180F) yrd += 360F;
        while (yrd > 180.0F) yrd -= 360.0F;
        yaw += (float) (yrd / (clientInterpolationSteps - 2)); /// 0

        tickTurret();
        setPosition(xt, yt, zt);
        setRotation(yaw, pitch);
        clientInterpolationSteps--;

        vehicleFuel = getClientFuel();
        health = dataTracker.getInt(29);
        tickEffects();
    }


    public double getClientSpeed()
    {
        return Math.sqrt(clientVelocityX * clientVelocityX + clientVelocityZ * clientVelocityZ);
    }

    public double getClientTurnSpeedRender()
    {
        return scaleOnClientSpeed((automobile.TURN_SPEED_STOPPED + engineType*0.5D), (automobile.TURN_SPEED_FULL + engineType*0.25D));
    }

    public double scaleOnClientSpeed(double d, double d1)
    {
        return d - (d - d1) * (getClientSpeed() / (automobile.MAX_SPEED + engineType*0.03D));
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

    //YAW
    public void setClientYaw(float age)
    {
        dataTracker.set(17, Float.floatToRawIntBits(age));
    }
    public float getClientYaw()
    {
        return Float.intBitsToFloat(dataTracker.getInt(17));
    }

    //Fuel
    public void setClientFuel(int fuel)
    {
        dataTracker.set(18, fuel);
    }

    public int getClientFuel()
    {
        return dataTracker.getInt(18);
    }


    @Override
    public void broadcastEventReload(Enum<?> type) {

    }

    @Override
    public void broadcastEventAmmoChange(Enum<?> type, int ammoOrdinal) {

    }


    @Override
    public Identifier getHandlerIdentifier() {
        return Identifier.of(mod_Vehicles.MOD_ID, "Tank");
    }

    @Override
    public void readFromMessage(MessagePacket message) {
        /// String []
        if (message.strings != null && message.strings.length > 1) {
            /// Type and box position
            String remoteTankType = message.strings[1];
            automobile = mod_Vehicles.getTankType(remoteTankType);
            setDataFromTank(automobile);
            cargoItems = new ItemStack[inventorySize];
            standingEyeHeight = automobile.autoHeight/2F;
            setBoundingBoxSpacing(automobile.autoWidth, automobile.autoHeight);
            setPosition(this.x, this.y, this.z);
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

//    @Override
//    public void writeToMessage(MessagePacket message) {
////        message.write();
////        checkAmmoPresence();
//    }






    //    @Override //STARY TICK TURRET - który napisałem kiedyś sam
//    public void tickTurret(){
//        if(passenger != null && automobile.hasTurret)
//        {
//            if(automobile.tankDestroyer)
//            {
//                gunYaw = -(180);
//            }else{
//                float passYaw = ((passenger.yaw + 90F) - yaw) % 360.0F;
//                while (gunYaw > 360) gunYaw -= 360F;
//                while (gunYaw < 0) gunYaw += 360F;
//                while (passYaw < 0) passYaw += 360F;
//                float checkYaw = Math.abs(gunYaw-passYaw);
//                if(checkYaw < automobile.turretYawSpeed || checkYaw > (360.0F - automobile.turretYawSpeed)){
//                    gunYaw = passYaw;
//                }else{
//                    if(gunYaw > passYaw){
//                        if(gunYaw-passYaw <= 180F){
//                            gunYaw -= automobile.turretYawSpeed;
//                        }else{
//                            gunYaw += automobile.turretYawSpeed;
//                        }
//                    }
//                    if(gunYaw < passYaw){
//                        if(passYaw-gunYaw >= 180F){
//                            gunYaw -= automobile.turretYawSpeed;
//                        }else{
//                            gunYaw += automobile.turretYawSpeed;
//                        }
//                    }
//                }
//            }
//            float passPitch = passenger.pitch - Math.abs(pitch);
//            if(Math.abs(passPitch - gunPitch) < automobile.turretPitchSpeed){
//                gunPitch = passPitch;
//            }else{
//                if(passPitch > gunPitch){
//                    gunPitch += automobile.turretPitchSpeed;
//                }
//                if(passPitch < gunPitch){
//                    gunPitch -= automobile.turretPitchSpeed;
//                }
//            }
//            if(gunPitch > -automobile.bottomViewLimit) {gunPitch = -automobile.bottomViewLimit;}
//            if(gunPitch < -automobile.topViewLimit) {gunPitch = -automobile.topViewLimit;}
//        }
//    }
}
