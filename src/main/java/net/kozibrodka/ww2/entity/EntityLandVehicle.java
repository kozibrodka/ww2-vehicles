package net.kozibrodka.ww2.entity;

import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.sdk_api.utils.SdkVehicle;
import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.network.CarCrashPacket;
import net.kozibrodka.ww2.properties.LandVehicleType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.network.packet.PacketHelper;
import net.modificationstation.stationapi.api.server.entity.HasTrackingParameters;
import net.modificationstation.stationapi.api.util.TriState;
import net.modificationstation.stationapi.api.util.math.MathHelper;

@HasTrackingParameters(trackingDistance = 160, updatePeriod = 2, sendVelocity = TriState.TRUE)
public abstract class EntityLandVehicle extends EntityVehicle{

    public EntityLandVehicle(World world) {
        super(world);
    }
    public LandVehicleType automobile;

    public int soundLoopTime;
    // do TICKA:
    public float wheelsAngle; // dla obracających się kół, ale zepsute na razie - Tank też
    public int shellDelay;
    public int shootDelay;
    public boolean collPlayerDublet;
    public double lastTurnSpeed;
    public int uphillTicks;
    public float wheelsYaw;
    public boolean spawnedSeats;


    // NOWE dla ticka
    public boolean isAccelerating;
    public boolean isAcceleratingForward;
    public int isMovingForward; /// 1 = forward, -1 backward
    public boolean isCar;


    /// Tick MAIN --------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    @Override
    public void tick()
    {
        super.tick();
        if(world.isRemote){
            remoteTick();
            return;
        }
        prevX = x;
        prevY = y;
        prevZ = z;
        /// Bazowe obliczenia KIERUNKÓW (przód-tył, oraz kąt Yaw przyszłych akceleracji)
        isAccelerating = false;
        isAcceleratingForward = true;
        if(getSpeedXZ() > 0.0D)
        {
            projectMotion((double)yaw - getMotionYaw());
            double yawRad = Math.toRadians(yaw);
            double forwardDot = (-Math.cos(yawRad) * velocityX) + (-Math.sin(yawRad) * velocityZ);  // Wektor przodu pojazdu w MC: (-cos(yaw), -sin(yaw))
            isAcceleratingForward = forwardDot >= 0.0D;
        }else{
            isAcceleratingForward = true;
        }
        isMovingForward = isAcceleratingForward ? 1 : -1;
        isFueled = vehicleFuel > 0;
        ///
//        calculateTrigonometry();
        ///
        tickMovement();
        ///
        move(velocityX, velocityY, velocityZ);
        ///
        handleHills();
        ///
        if(mod_Vehicles.ww2Glass.dev_donfig.debugCarPitch){
            debugDevTick();
        }
        ///
        updateEntityCollisionList();
        ///
        tickCollision();
        ///
        prevMotionX = velocityX;
        prevMotionY = velocityY;
        prevMotionZ = velocityZ;
        ///
        checkForDeadPassenger();
        ///
        ///
        if(isCar){ //TODO!
            calculateTrigonometry(); // Pozycja Po Movemencie, przed Strzelaniem oraz UpdatemPass na początku następnego ticka. WAŻNE!
        }else{
            tickTurret(); /// Turret, Cannon Yaw/Pitch
            calculateTrigonometryGun(); // Pozycja Po Movemencie, przed Strzelaniem oraz UpdatemPass na początku następnego ticka. WAŻNE!
        }
        ///
        if(!isCar) {
            if (shootDelay > 0) {
                shootDelay--;
            }
            if (shellDelay > 0) {
                shellDelay--;
            }
            fireMachineGun(); ///M-G FIRE
        }
        tickFuel();
        ///
        if((automobile.MAX_HEALTH-health) > (4.5 * automobile.MAX_HEALTH) / 5 && random.nextInt(30) == 0)  ///samoniszczenie
        {
            damage(this, 1);
        }
        if(velocityY > 0) { /// Anty-Podskakiwanie
            velocityY = -0.001;
        }
        if(isCar){
            wheelsYaw = Math.max(-10.0F, Math.min(10.0F, wheelsYaw * 0.8F));
        }
        wheelsAngle += (float) getSpeedXZ() / 2F; // Do Obracania kół - zepsute
        if(wheelsAngle > 3600){wheelsAngle = 0;} // Nie działa - później do naprawy
        ///
        tickDataTracking();  /// Server Data-Tracker send
        ///
        if(SdkEnvTool.isEnvClient()){
            tickEffects(); /// Particles + Driving Sound
        }
        ///
        if(isCar && !spawnedSeats){ /// Pass-Seat Spawn
            spawnedSeats = true;
            this.seats = new EntityPassengerSeat[automobile.numPassengers];
            addPassengerSeats();
        }
    }

    /// Tick Rozbity

    public void tickMovement(){
        if (onGround) {
            if (passenger != null && isFueled) {
                handleControls();
            }
            if (!isAccelerating) {
                multiplySpeed(automobile.SPEED_MULT_DECEL);
            }
            if (passenger == null) {
                multiplySpeed(automobile.SPEED_MULT_UNMOUNTED);
            }

            double maxSpeed = automobile.MAX_SPEED + engineType * 0.03D;
            double currentSpeed = getSpeedXZ();
            if (currentSpeed > maxSpeed) {
                multiplySpeed(maxSpeed / currentSpeed);
            }
        }

        if (isSubmergedInWater()) {
            multiplySpeed(automobile.SPEED_MULT_WATER);
        }
        if (!isAccelerating && getSpeedXZ() < automobile.STOP_SPEED) {
            multiplySpeed(0.0D);
        }
        if (uphillTicks > 0) { /// Spowolnienie pod Górke
            uphillTicks--; //TODO add numberOFTicks to _properties.
            multiplySpeed(automobile.UPHILL_SLOWDOWN);
        }
    }

    public void handleControls(){
        /// LEWO-PRAWO
        double turnDelta = 0.0D;
        if (clientLEFT) {
            turnDelta = -getTurnSpeed() * isMovingForward;
            if(isCar){wheelsYaw = (float)((double)wheelsYaw - 0.5D * getTurnSpeed());}
        } else if (clientRIGHT) {
            turnDelta = getTurnSpeed() * isMovingForward;
            if(isCar){wheelsYaw = (float)((double)wheelsYaw + 0.5D * getTurnSpeed());}
        }

        if (turnDelta != 0.0D) {
            if(isCar)
            {
                double rotSpeedM = Math.min(getSpeedXZ() * 2D, 1.0D);
                double carWheelsDelta = turnDelta * rotSpeedM;
                yaw += (float) carWheelsDelta;
                projectMotion(carWheelsDelta);
            }
            else
            {
                yaw += (float) turnDelta;
                if (getSpeedXZ() != 0.0D) {
                    projectMotion(turnDelta);
                }
            }
        }
        lastTurnSpeed = turnDelta * isMovingForward;

        /// PRZÓD-TYŁ
        double accelForce = 0.0D;
        if (clientFORWARD) {
            accelForce = -(isAcceleratingForward ? getAccelForward() : automobile.ACCEL_BRAKE);
            vehicleFuel--;
            isAccelerating = true;
        } else if (clientBACK) {
            accelForce = isAcceleratingForward ? automobile.ACCEL_BRAKE : getAccelBackward();
            isAccelerating = true;
        }

        if (accelForce != 0.0D) {
            double yawRad = Math.toRadians(yaw);
            velocityX += accelForce * Math.cos(yawRad);
            velocityZ += accelForce * Math.sin(yawRad);
        }
    }

    public void handleHills(){
        if(onGround && lastOnGround) {
            double deltaY = prevY - y;
            if (deltaY > 0.01D)
            {
                pitch = 45 * isMovingForward;
            }
            else if (deltaY < -0.01D)
            {
                pitch = -45 * isMovingForward;
                if(isCar){
                    uphillTicks = 4;
                }else{
                    uphillTicks = 10; /// Daje 10 ticksów spowolnienia pod górke
                    multiplySpeed(0.75D); /// Jednorazowe spowolnienie
                }
            }
            else if (uphillTicks > 0) {
                if(isCar){
                    pitch = 0.0F;
                }else{
                    pitch -= Math.max(-5.0F, Math.min(5.0F, pitch)); // płynny powrót pitch na 0, (MAX krok 5.0F na tick)
                }
            }
            else{
                pitch = 0.0F;
            }
            velocityY -= 0.001D;
        } else{
            double speed = getSpeedXZ();
            if (speed > 0.001D) {
                float airPitch = (float) ((-90.0D * velocityY) / speed) * isMovingForward;
                setRotationPitch(Math.max(-90.0F, Math.min(90.0F, airPitch)) / 2.0F);
            }
            velocityY = y - prevY - automobile.FALL_SPEED;
        }
        lastOnGround = onGround;
    }

    public void tickCollision(){
        /**
         *    przy określonej wielkości entity jakieś konsekwencje dla samochodu (dmg, spowolnienie)? DMG przy Crash - maksymalnie tyle samo co w zwykłej na ten moment - lekko dziwny system.
         *     Podbicie Gracza jest pobugowane, czasami wywala w kosmos, czasami za lekko - z tym zawsze były problemy (żyrafa for example)
         */

        /// Collision with living  - Ramming
        double cF = 1.0D;
        if(isCar){cF = 2.0D;}
        if(passenger != null && lastCollidedEntity instanceof LivingEntity){
            double colSpeedF = getSpeedXZ();
            lastCollidedEntity.addVelocity(prevMotionX, prevMotionY + colSpeedF, prevMotionZ);
            if(lastCollidedEntity instanceof PlayerEntity player2 && !collPlayerDublet){
                sendPlayerCrash(player2, prevMotionX, prevMotionY + colSpeedF, prevMotionZ);
            }
            if(colSpeedF >= (0.1D*cF)) {
                lastCollidedEntity.damage(passenger, (int) (automobile.COLLISION_DAMAGE_ENTITY * (colSpeedF * (1.0D*cF))));
                /// damage from passenger - animals aggro
            }
        }
        collPlayerDublet = false;
        /// Spowolnienie na tyle duże, że kwalfikowane jako kolizja - Crash
        if(passenger != null && getPrevSpeedXZ() - getSpeedXZ() > automobile.COLLISION_SPEED_MIN)
        {
            if(lastCollidedEntity != null)
            {
                if(automobile.COLLISION_FLIGHT_ENTITY)
                {
                    if(lastCollidedEntity instanceof SdkVehicle panzer && panzer.getTypeE() == VehEnum.TANK){
                        if(!isCar){
                            lastCollidedEntity.addVelocity(prevMotionX/64, prevMotionY/64 + 0.1D, prevMotionZ/64);
                        }
                    }else {
                        lastCollidedEntity.addVelocity(prevMotionX, prevMotionY + 1.0D, prevMotionZ);
                        if(lastCollidedEntity instanceof PlayerEntity player1){
                            sendPlayerCrash(player1, prevMotionX, prevMotionY + getPrevSpeedXZ(), prevMotionZ);
                            collPlayerDublet = true;
                        }
                    }
                }
                if(automobile.COLLISION_DAMAGE) /// DMG from Crash i Ramming się wyklucza, albo jedno albo drugie się odpala.
                {
                    lastCollidedEntity.damage(this, (int) (automobile.COLLISION_DAMAGE_ENTITY * (getPrevSpeedXZ() * 2.0D))); /// Kolizja z zatrzymaniem
                }
            }
            if(automobile.COLLISION_DAMAGE) /// Jako, że źrodłem obrażeń jest lastCollidedEntity, zderzenie z LivingEntity nie zada obrażeń.
            {
                damage(lastCollidedEntity, (int) (automobile.COLLISION_DAMAGE_SELF * (getPrevSpeedXZ() * 2.0D)));
            }
            if(isCar && automobile.COLLISION_FLIGHT_PLAYER && lastCollidedEntity == null) /// Wypadnięcie jedynie na "drzewie", nigdy na Entity.
            {
                PlayerEntity playerPass = (PlayerEntity)passenger;
                passenger.addVelocity(prevMotionX, prevMotionY + 1.0D, prevMotionZ);
                passenger.setVehicle(null);
                broadcastEventExit();
                sendPlayerCrash(playerPass, prevMotionX, prevMotionY + 1.0D, prevMotionZ);
            }
        }
        lastCollidedEntity = null;
    }

    public void checkForDeadPassenger(){
        if(passenger != null && (passenger.dead || !passenger.isAlive()))
        {
            passenger = null;
            broadcastEventExit();
        }
    }

    public void tickFuel(){
        if (passenger == null) {
            return;
        }
        if (!isFueled && cargoItems[0] != null && cargoItems[0].itemId == ww2Parts.vehicleFuel.id) {
            vehicleFuel = automobile.vehicleFuelAdd;
            removeStack(slots_Fuel, 1);
        }
        if (isFueled) {
            vehicleFuel--;
        }
    }

    public void addPassengerSeats(){

    }


    /// TICKI NIEAKTYWNE
    public void fireMachineGun(){};
    public void tickTurret(){};

    /// KOMENDY NIEAKTYWNE
    public void sendPlayerCrash(PlayerEntity player, double x, double y, double z){
        if(SdkEnvTool.isEnvServ()) {
            PacketHelper.sendTo(player, new CarCrashPacket(x,y,z));
        }
    }

    /// Tick Dodatkowe --------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    public void debugDevTick(){
        /// Dev debug
        if(clientDOWN){
            this.pitch = 45F;
        }if (clientUP){
            this.pitch = -45F;}
    }

    @Override
    public void tickEffects(){
        if(random.nextInt(automobile.MAX_HEALTH) > health * 2) /// Particles
        {
            if(health < automobile.MAX_HEALTH/8)
                spawnParticles("flame", 2, false);
            if(health < automobile.MAX_HEALTH/4)
                spawnParticles("largesmoke", 2, false);
            if(health < automobile.MAX_HEALTH)
                spawnParticles("smoke", 4, false);
        }
        if(passenger != null) /// Dźwięk + Secondary Fire
        {
            if(soundLoopTime <= 0 && isFueled)
            {       //todo atv sound props?
//                world.playSound(x + velocityX * 1.5D, y + (onGround ? 0.0D : velocityY) * 1.5D, z + velocityZ * 1.5D, SOUND_RIDING, 1.0F, 1.0F + (float)(getSpeed() / MAX_SPEED / 4D));
                world.playSound(this, automobile.SOUND_RIDING, 1.0F, 1.0F);
                soundLoopTime = automobile.SOUND_LOOP_TIME_MAX;
            }
            soundLoopTime--;
        } else
        {
            soundLoopTime = 0;
        }
    }

    /// Motion API --------------------------------------------------------------------------------------------------------------------------------------------------------------------------
    public double getMotionYaw()
    {
        return (Math.toDegrees(Math.atan2(velocityZ, velocityX)) + 180.0D) % 360.0D;

    }

    public void projectMotion(double angleDegrees) {
        double angleRad = Math.toRadians(angleDegrees);
        double cos = Math.cos(angleRad);
        double sin = Math.sin(angleRad);

        double rotatedX = cos * velocityX - sin * velocityZ;  // Obrót wektora prędkości o zadany kąt
        double rotatedZ = sin * velocityX + cos * velocityZ;

        velocityX = rotatedX * cos;  // Rzutowanie wektora na nowy kierunek (w oryginale: (speed * cos) / speed = cos)
        velocityZ = rotatedZ * cos;
    }

    public void multiplySpeed(double factor) {
        velocityX *= factor;
        velocityZ *= factor;
    }

    public double getTurnSpeed() {
        return scaleOnSpeed(
                automobile.TURN_SPEED_STOPPED + engineType*0.5D,
                automobile.TURN_SPEED_FULL + engineType*0.25D
        );
    }

    public double getAccelForward() {
        return scaleOnSpeed(
                automobile.ACCEL_FORWARD_STOPPED+ engineType*0.005D,
                automobile.ACCEL_FORWARD_FULL+ engineType*0.001D
        );
    }

    public double getAccelBackward() {
        return scaleOnSpeed(
                automobile.ACCEL_BACKWARD_STOPPED+ engineType*0.0025D,
                automobile.ACCEL_BACKWARD_FULL+ engineType*0.001D
        );
    }

    public double scaleOnSpeed(double stoppedSpeed, double fullSpeed)
    {
        return stoppedSpeed - (stoppedSpeed - fullSpeed) * (getSpeedXZ() / (automobile.MAX_SPEED + engineType*0.03D));
    }

    public void setRotationPitch(float f) /// To jest limiter aby w jednym ticku kąt Pitch nie mógł przeskoczyć o więcej niż "ROTATION_PITCH_DELTA_MAX"
    {
        float maxDelta = (float) automobile.ROTATION_PITCH_DELTA_MAX;
        pitch += MathHelper.clamp(f - pitch, -maxDelta, maxDelta);
    }

    /// Drop Items --------------------------------------------------------------------------------------------------------------------------------------------------------------------------
    @Override
    public void dropVehicleItemAndDissapear(){
        if(automobile.przedmiot != null) {
            dropItem(new ItemStack(automobile.przedmiot, 1, engineType), 1.5F);
        }
        markDead();
    }

    @Override
    public void dropCraftingParts(){
        dropParts(automobile.recipelist, automobile.recipeItem);
    }
    ///

    @Override
    public void checkAmmoPresence() {}
    @Override
    public int getAmmoID(Enum<?> type) {return 0;}
    @Override
    public void broadcastEventReload(Enum<?> type) {}
    @Override
    public void broadcastEventAmmoChange(Enum<?> type, int ammoOrdinal) {}


    /// REMOTE CLIENT -----------------------------------------------------------------------------------------------------------------------------------------------------------

    @Override
    public boolean isRemoteVehicleTypeNull(){
        return  automobile == null;
    }


}
