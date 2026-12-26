package net.kozibrodka.ww2.entity;

import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.sdk_api.utils.WW2Tank;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.properties.LandVehicleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.ClientWorld;
import net.minecraft.world.World;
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
    public double prevMotionX; /// -> do Vehicle klasy???
    public double prevMotionY;
    public double prevMotionZ;
    // do TICKA:
    public float wheelsAngle; // dla obracających się kół, ale zepsute na razie - Tank też
    public int shellDelay;
    public int shootDelay;
    public boolean lastOnGround;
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
            uphillTicks--;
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
        if(passenger != null && getPrevSpeed() - getSpeedXZ() > automobile.COLLISION_SPEED_MIN)
        {
            if(lastCollidedEntity != null)
            {
                if(automobile.COLLISION_FLIGHT_ENTITY)
                {
                    if(lastCollidedEntity instanceof WW2Tank){
                        if(!isCar){
                            lastCollidedEntity.addVelocity(prevMotionX/64, prevMotionY/64 + 0.1D, prevMotionZ/64);
                        }
                    }else {
                        lastCollidedEntity.addVelocity(prevMotionX, prevMotionY + 1.0D, prevMotionZ);
                        if(lastCollidedEntity instanceof PlayerEntity player1){
                            sendPlayerCrash(player1, prevMotionX, prevMotionY + getPrevSpeed(), prevMotionZ);
                            collPlayerDublet = true;
                        }
                    }
                }
                if(automobile.COLLISION_DAMAGE) /// DMG from Crash i Ramming się wyklucza, albo jedno albo drugie się odpala.
                {
                    lastCollidedEntity.damage(this, (int) (automobile.COLLISION_DAMAGE_ENTITY * (getPrevSpeed() * 2.0D))); /// Kolizja z zatrzymaniem
                }
            }
            if(automobile.COLLISION_DAMAGE) /// Jako, że źrodłem obrażeń jest lastCollidedEntity, zderzenie z LivingEntity nie zada obrażeń.
            {
                damage(lastCollidedEntity, (int) (automobile.COLLISION_DAMAGE_SELF * (getPrevSpeed() * 2.0D)));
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
    public void sendPlayerCrash(PlayerEntity player, double x, double y, double z){}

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

    public double getSpeedXZ() {
        return Math.sqrt(velocityX * velocityX + velocityZ * velocityZ);
    }

    public double getPrevSpeed() {
        return Math.sqrt(prevMotionX * prevMotionX + prevMotionZ * prevMotionZ);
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
    protected void initDataTracker() {
        super.initDataTracker();
        dataTracker.startTracking(18, 0); //YAW
        dataTracker.startTracking(19, 0); //PITCH
    }

    public void tickDataTracking(){
        setRemoteHealth();
        setRemoteOnGround();
        setRemoteFuel();

        setClientYaw(yaw);
        setClientPitch(pitch);
    }

    //TODO... zobaczymy...
//    public void setClientYaw(float age)
//    {
//        dataTracker.set(18, Float.floatToRawIntBits(age));
//    }
//    public float getClientYaw()
//    {
//        return Float.intBitsToFloat(dataTracker.getInt(18));
//    }
//
//    public void setClientPitch(float age)
//    {
//        dataTracker.set(19, Float.floatToRawIntBits(age));
//    }
//    public float getClientPitch()
//    {
//        return Float.intBitsToFloat(dataTracker.getInt(19));
//    }

//    public void checkRemotePassExistence(){
//        PlayerEntity remotePassP = world.getPlayer(remotePassName);
//        if(remotePassP != null){
//            remotePassP.setVehicle(this);
//        }else{
//            Entity remotePassE = ((ClientWorld)world).getEntity(remotePassID);
//            if(remotePassE != null){
//                remotePassE.setVehicle(this);
//            }
//        }
//    }

    @Override
    public void calcucateRemoteTrigonometry(){
        calculateTrigonometry();
    }

    @Override
    public boolean isRemoteVehicleTypeNull(){
        return  automobile == null;
    }


//    public void remoteTick(){
//        if(clientInterpolationSteps == 0 || automobile == null){return;}
//
//        if(!remoteCheckedPassExistence){
//            checkRemotePassExistence();
//            remoteCheckedPassExistence = true;
//        }
//
//        prevX = x;
//        prevY = y;
//        prevZ = z;
//        prevYaw = yaw;
//        prevPitch = pitch;
//        remoteLastGround = onGround;
//
//
//        onGround = getRemoteOnGround();
//        vehicleFuel = getRemoteFuel();
//        health = getRemoteHealth();
//        isFueled = vehicleFuel > 0;
//        calculateTrigonometry();
//
////        ///
//        double magicX = 0;
//        double magicY = 0;
//        double magicZ = 0;
//        double magicYaw = 0;
//        double magicPitch = 0;
//        boolean SMOOTH_PITCH_INTERP = false;
//        if(mod_Vehicles.ww2Glass.dev_donfig.smooth_pitch_interp){
//            SMOOTH_PITCH_INTERP = true;
//        }
////        if(mod_Vehicles.ww2Glass.dev_donfig.interp_mode == InterpEnum.OLD_P2){
////            magicX = 0.5D; // przy (updatePeriod:3) wiadomo będzie przycinać kompletnie bo zeruje wartości
////            magicY = 2.5D; // (period:2) Yaw troche tnie
////            magicZ = 0.5D;
////            magicYaw = 2.0D;
////        }else if(mod_Vehicles.ww2Glass.dev_donfig.interp_mode == InterpEnum.HIGH_LATENCY){ //TODO to będzie preset High Ping.
////            magicX = 0.5D; // W miare gładka jazda nawet z dużą prędkością (period 2), Yaw też nieźle (czasami na mikrosekunde zeruje Yaw modelu)
////            magicY = 1.5D; // (period:3) Czuć mocno to przyspieszenie/spowalnianie ciągle
////            magicZ = 0.5D;
////            magicYaw = 0.5D; // vs 1.5D  (0.5D wygrywa) (period:2)
////        }else if(mod_Vehicles.ww2Glass.dev_donfig.interp_mode == InterpEnum.HIGH_LATENCY2){
////            magicX = 1.0D; // (period:3) Szarpie mocno i model znika na milisekundy co chwile
////            magicY = 1.0D;  // (period:2) Płynnie ogólnie
////            magicZ = 1.0D;
////            magicYaw = 1.0D;
////        }else if(mod_Vehicles.ww2Glass.dev_donfig.interp_mode == InterpEnum.STANDARD){
////            magicX = 1.5D; // (period:2) Nie mam specjalnych zastrzeżeń, wydaje się płynnie. Nigdy Yaw modelu się nie zbuguje
////            magicY = 1.5D;
////            magicZ = 1.5D;
////            magicYaw = 1.5D;
////        }
//        /// config glasscfg sie pierdoli (nie zapisuje sie w srodowisku dev cos teraz) wiec zostawiam tylko default
//        magicX = 1.5D;
//        magicY = 1.5D;
//        magicZ = 1.5D;
//        magicYaw = 1.5D;
//        magicPitch = 1.5D; ///2
//
//
//        ///
//        /// 1. Interpolacja pozycji (X, Y, Z)
//        double divisorX = Math.max(0.5D, clientInterpolationSteps - magicX);
//        double divisorY = Math.max(0.5D, clientInterpolationSteps - magicY);
//        double divisorZ = Math.max(0.5D, clientInterpolationSteps - magicZ);
//        double divisorPitch = Math.max(0.5D, clientInterpolationSteps - magicPitch);
//        double divisorYaw = Math.max(0.5D, clientInterpolationSteps - magicYaw);
//
//
//        double interpX = x + (clientX - x) / (divisorX);
//        double interpY = y + (clientY - y) / (divisorY); // UŻYWAM 2.5D przy (updatePeriod = 2)
//        double interpZ = z + (clientZ - z) / (divisorZ);
//        float interpYaw = getClientYaw();
//        float interpPitch = 0.0F;
//
//        /// New logic
//        velocityX = interpX - x;
//        velocityY = interpY - y;
//        velocityZ = interpZ - z;
//
//        /// 2. Kierunek jazdy (przód / tył)
//        int acceleratingForward = 1;
//        double clientSpeed = getSpeedXZ();
//        if (clientSpeed > 0.001D) { ///
//            double yawRad = Math.toRadians(yaw);
//            double forwardDot = (-Math.cos(yawRad) * velocityX) + (-Math.sin(yawRad) * velocityZ);
//            acceleratingForward = forwardDot >= 0.0D ? 1 : -1;
//        }
//        /// 3. Pitch - exclusive dla LandVehicle
//        boolean ignoreSmooth = false;
//        if (onGround && remoteLastGround) {
//            double deltaY = y - interpY;
//            if (deltaY > 0.2D) {
//                interpPitch = 45.0F * acceleratingForward;
//            } else if (deltaY < -0.2D) {
//                interpPitch = -45.0F * acceleratingForward;
//            } else {
//                interpPitch = 0.0F;
//                ignoreSmooth = true;
//                pitch = 0.0F;
//            }
//            if(!SMOOTH_PITCH_INTERP){
//                pitch = interpPitch;
//            }
//        } else if(clientSpeed > 0.001D){
//            interpPitch = getClientPitch();
//            if(!SMOOTH_PITCH_INTERP){
//                pitch += (float) ((interpPitch - pitch) / divisorPitch);
//            }
//        }
//
//        if(SMOOTH_PITCH_INTERP && !ignoreSmooth){
//            /// Płynna interpolacja pitcha - zawsze
//            pitch += (float) ((interpPitch - pitch) / divisorPitch);
//        }
//
////        remoteLastGround = onGround;
//
//        /// 3. Interpolacja obrotu (yaw) najkrótszą drogą
//
//        double yawDiff = (interpYaw - yaw) % 360.0D;
//        if (yawDiff > 180.0D) yawDiff -= 360.0D; /// Zamiast pętli while — natychmiastowe zawinięcie różnicy do [-180, 180]
//        if (yawDiff < -180.0D) yawDiff += 360.0D;
//
//
//        yaw += (float) (yawDiff / divisorYaw);
//
////        prevYaw2 = yaw;
//
//
//        setPosition(interpX, interpY, interpZ);
//        setRotation(yaw, pitch);
//
//        /// Ochrona interpolacji klatek w OpenGL przed przeskokiem 360°
//        while (this.yaw - this.prevYaw < -180.0F) this.prevYaw -= 360.0F;
//        while (this.yaw - this.prevYaw >= 180.0F) this.prevYaw += 360.0F;
//
//        clientInterpolationSteps--;
//
//
//        /// 4. Animacja skrętu przednich kół (wheelsYaw)
////        if (clientLEFT) {
////            if(isCar){wheelsYaw = (float)((double)wheelsYaw - 0.5D * getTurnSpeed());}
////        } else if (clientRIGHT) {
////            if(isCar){wheelsYaw = (float)((double)wheelsYaw + 0.5D * getTurnSpeed());}
////        }
//
//        if (yawDiff != 0.0D) {
//            double turnSign = (yawDiff > 0.0D) ? 1.0D : -1.0D;
//            wheelsYaw += (float) (turnSign * 0.5D * getTurnSpeed() * acceleratingForward);
//        }
//        wheelsYaw = Math.max(-10.0F, Math.min(10.0F, wheelsYaw * 0.8F));
//
//        tickEffects();
//
//    }

    @Override
    public void remoteTickPitch(){
        boolean SMOOTH_PITCH_INTERP = mod_Vehicles.ww2Glass.dev_donfig.smooth_pitch_interp;
        boolean ignoreSmooth = false;
        if (onGround && remoteLastGround) {
            double deltaY = y - remoteInterpY;
            if (deltaY > 0.2D) {
                remoteInterpPitch = 45.0F * remoteAcceleratingForward;
            } else if (deltaY < -0.2D) {
                remoteInterpPitch = -45.0F * remoteAcceleratingForward;
            } else {
                remoteInterpPitch = 0.0F;
                ignoreSmooth = true;
                pitch = 0.0F;
            }
            if(!SMOOTH_PITCH_INTERP){
                pitch = remoteInterpPitch;
            }
        } else if(remoteSpeedXZ > 0.001D){
            remoteInterpPitch = getClientPitch();
            if(!SMOOTH_PITCH_INTERP){
                pitch += (float) ((remoteInterpPitch - pitch) / remoteDivisorAngle);
            }
        }

        if(SMOOTH_PITCH_INTERP && !ignoreSmooth){
            /// Płynna interpolacja pitcha - zawsze
            pitch += (float) ((remoteInterpPitch - pitch) / remoteDivisorAngle);
        }
    }

    @Override
    public void remoteTickExtra(){
//        if (1 != 0.0D) {
////            double turnSign = (yaw > 0.0D) ? 1.0D : -1.0D;
//            double turnSign = random.nextInt(2) == 0 ? 1.0D : -1.0D;
//            wheelsYaw += (float) (turnSign * 0.5D * getTurnSpeed() * remoteAcceleratingForward);
//        }
//        wheelsYaw = Math.max(-10.0F, Math.min(10.0F, wheelsYaw * 0.8F));
    }

}
