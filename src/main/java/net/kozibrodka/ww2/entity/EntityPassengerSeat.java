package net.kozibrodka.ww2.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kozibrodka.sdk_api.utils.*;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.properties.LandVehicleType;
import net.kozibrodka.ww2.properties.PassengerSeatData;
import net.kozibrodka.ww2.utils.WW2Utils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.world.ClientWorld;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.network.packet.MessagePacket;
import net.modificationstation.stationapi.api.server.entity.EntitySpawnDataProvider;
import net.modificationstation.stationapi.api.server.entity.HasTrackingParameters;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.TriState;
import net.modificationstation.stationapi.api.util.math.Vec3d;

import java.util.Arrays;



@HasTrackingParameters(trackingDistance = 240, updatePeriod = Integer.MAX_VALUE, sendVelocity = TriState.TRUE)
public class EntityPassengerSeat extends Entity implements SdkVehicle, EntitySpawnDataProvider
{

    public EntityVehicle mother;
    public SeatEnum seatTypeE = SeatEnum.NULL;

    public int seatNumber;
    public double relativeX;
    public double relativeY;
    public double relativeZ;
    public double playerYOffset;
    public boolean remoteCheckedData = false;

    public EntityPassengerSeat(World world)
    {
        super(world);
        blocksSameBlockSpawning = true;
        setBoundingBoxSpacing(0.7F, 0.5F);
        standingEyeHeight = height/2.0F;
    }

    public EntityPassengerSeat(World world, double d, double d1, double d2)
    {
        this(world);
        setPosition(d, d1 + (double)standingEyeHeight, d2); ///??
        prevX = d;
        prevY = d1;
        prevZ = d2;
    }

    public EntityPassengerSeat(World world, EntityVehicle motherEntity, PassengerSeatData passData)
    {
        this(world);
        mother = motherEntity;
        seatNumber = passData.number;
        relativeX = passData.offSetX;
        relativeY = passData.offSetY;
        relativeZ = passData.offSetZ;
        seatTypeE = passData.seatEnum;
//        setPosition(mother.x, mother.y + (double)standingEyeHeight, mother.z);
        setPosition(mother.x, mother.boundingBox.minY + (double)standingEyeHeight, mother.z);
    }



    @Override
    public boolean damage(Entity entitySource, int i)
    {
        if(entitySource != null){
            mother.damage(entitySource, i);
        }
        return true;
    }


    @Override
    public void addVelocity(double x, double y, double z) {
        if(mother != null){ /// Gdy następuje Zderzenie (o obrażeniami), addVelo przekierowane jest na Mother Vehicle
            mother.velocityX += x;
            mother.velocityY += y;
            mother.velocityZ += z;
        }
    }

    @Override
    public void onCollision(Entity otherEntity) { /// tutaj mogę wpisać pszesuwanie mnie oraz entity z którym mam kolizje
        /// ALPHA - czy tak to powinno działać?
//        if(mother != null && !(otherEntity instanceof LivingEntity)) {
//            System.out.println("przekazuje KOlizje");
//            mother.onCollision(otherEntity);
//        }
        if(mother != null){
            mother.onCollision(otherEntity);
        }
        /// Na razie wyłączam to, trzeba przemyśleć chyba...
    }

    @Override
    public Box getCollisionAgainstShape(Entity entity1) /// W przypadku kolizji co mam zrobić z hitboxem przeciwnika, mogę go zmodyfikowac lub zignorować. Mogę osobiście dla mnie powiększyć kurczaka 10x naprzykład i będę i każdego chickena się obijał jakby był wielki
    {
        return entity1.boundingBox;
    }

    @Override
    public Box getBoundingBox() /// Kolizja przy chodzeniu/poruszaniu sie
    {
        return boundingBox;
//        return null; ///brak kolizji z Pojazdem, ale cały czas bierze go pod uwagę - czyli może aktywować "hasCollided"
    }

    @Override
    public boolean isPushable() /// Czy będzie pchanie -> aktywacja on onCollision
    {
//        return false;
        return true; /// Zostawiam true - aby wybiórczo w onCollision() dać kolizje na pojazd matkę.
    }

    @Override
    public boolean isCollidable() /// Czy mogę kliknąć prawym myszy.
    {
        return !dead;
    }

//    @Override
//    public double getPassengerRidingHeight()
//    {
//        return 0.0D;
//        if(passenger instanceof PlayerEntity){ /// Analiza tego, to chyba dopiero może być problem jak wprowadzony zostały by rotacje bodyPitch/ROll
//            return 0.025D;
//        }else{
//            return 0.3D;
//        }
//    }

    @Override
    public float getEyeHeight() {

        return 0.0F; ///ustawianie na inaczej niż zero pierdoli debug na podglądzie F3.
//        return this.standingEyeHeight; /// ??? - //todo może w przyszłości PAssSeat będzie miał różne wielkości w zależności od Gunsa podpiętego???
    }


    /**
     * : {@link EntityVehicle#notatka()} ///Logika pozycji pasażerów.
     */


    public double getUniquePassenerHeight(SeatEnum seatE, Entity passEntity){
        if(seatE == SeatEnum.PLANE){
            return 0.5D;
        }
        return 0D;
    }

    public double getUniquePassenerHeight(SeatEnum seatE, PlayerEntity passPlayer){
        if(seatE == SeatEnum.LAND_VEHICLE){ /// To może być potem w passData na razie jest jeden wariant Car i Plane...
            return -0.86D;
        }else if(seatE == SeatEnum.PLANE){
            return -0.25D;
        }
        return 0D;
    }

    @Override
    public double getPassengerRidingHeight() {
        if(passenger instanceof PlayerEntity player){
            return 0.5D + getUniquePassenerHeight(seatTypeE, player); /// bo chuj głupi nadpisuje getStandingEyeHeight()
        }else{
            return 0.0D + getUniquePassenerHeight(seatTypeE, passenger);
        }
    }

    @Override
    public void updatePassengerPosition() { /// Nadpisuje aby miec kontrole.
        this.passenger.setPosition(x, boundingBox.minY + passenger.getStandingEyeHeight() + getPassengerRidingHeight(), z);
    }

    public void updateFromVehiclePosition(){

        if(seatTypeE == SeatEnum.LAND_VEHICLE){
            Vec3d ved3d = mother.getModelPoint(relativeX, relativeY, relativeZ);
            setRotation(mother.yaw, mother.pitch);
            setPosition(ved3d.x, ved3d.y + getStandingEyeHeight(), ved3d.z);

        }else if(seatTypeE == SeatEnum.PLANE){
            Vec3d ved3d = mother.getModelPointRoll(relativeX, relativeY, relativeZ);
            setRotation(mother.yaw, mother.pitch);
            setPosition(ved3d.x, ved3d.y + getStandingEyeHeight(), ved3d.z);

        }else if(seatTypeE == SeatEnum.TANK_TURRET){
            return;
        }
        /// Ewentualnie tłumienie pozycji jak w Truck ??? - co wtedy z renderem MG w przyszłości (raczej słabo)
//        return;

//        double dX = relativeX;
//        double dY = relativeY;
//        double dZ = relativeZ;
//
//        double cosP = Math.cos(Math.toRadians(mother.pitch));
//        double sinP = Math.sin(Math.toRadians(mother.pitch)); // tłumienie przód-tył (bez zmian)
//        double cosY = Math.cos(Math.toRadians(-mother.yaw));
//        double sinY = Math.sin(Math.toRadians(-mother.yaw));
//
//        // lokalny X (siedzenie po pitchu + lean 0.4 do przodu po pitchu), przed obrotem yaw
//        double localX = dX * cosP - dY * sinP + 0.4 * cosP;
//
//        setRotation(mother.yaw, mother.pitch);
//        setPosition(
//                mother.x + localX * cosY + dZ * sinY,
//                mother.y + dX * sinP + dY * cosP,
//                mother.z - localX * sinY + dZ * cosY
//        );
        /// Pozostaje nierozwiązania kwestia Renderu passSeat przy pitch!=0,  jakby rotationPoint (PivotPoint) był błędny>
        /// Czy dało by się ustawić punkt Rotacji dla Renderu Pass seat, dokładnie ten sam co dla renderu Całego Auta???
    }

    @Override
    public void markDead()
    {
        scheduleVelocityUpdate();
        if(passenger != null)
        {
            passenger.setVehicle(this);
        }
        super.markDead();
    }

    @Override
    public void animateHurt()
    {
    }

    @Override
    public void tick()
    {
        super.tick();
        if(world.isRemote){ //&& passenger != null
            remoteTick();
            return;
        }else{
            if(mother == null || mother.dead){
                markDead();
            }
            if(passenger != null && (passenger.dead || !passenger.isAlive()))
            {
                if(passenger instanceof PlayerEntity player && mother instanceof EntityTruck truck){
                    truck.exitWithPupils(player);
                }
                passenger = null;
                broadcastEventExit();
            }
        }
        if(mother == null){
            return;
        }
        /// client też updatuje
        updateFromVehiclePosition();
        if(!world.isRemote){
            ///
            tickDataTracking();  /// Server Data-Tracker send
            ///
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbttagcompound)
    {
    }

    @Override
    protected void readNbt(NbtCompound nbttagcompound)
    {
        if(mother == null){
            markDead();
        }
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
        if(passenger != null && passenger != entityplayer)
        {
            return true;
        }
        if(passenger == null)
        {
            SdkItemCustomUseDelay.doNotUseThisTick = world.getTime();
            entityplayer.setVehicle(this);
            if(mother instanceof EntityTruck truck){
                truck.occupySeatsWithPupils(entityplayer);
            }
            SdkMountTool.broadcastEntityMounted(this, entityplayer);
        }
        return true;
    }


    @Override
    public void exitKey(PlayerEntity playerEntity) {
        if(playerEntity == passenger){
            passenger.setVehicle(this);
        }
        broadcastEventExit();
        mother.exitWithPupils(playerEntity);
    }

//    public void alternateExit(PlayerEntity playerEntity){
//        playerEntity.vehiclePitchDelta = 0.0F;
//        playerEntity.vehicleYawDelta = 0.0F;
//        if (playerEntity.vehicle != null) {
//            double extraY = 0.15D;
//            playerEntity.setPositionAndAnglesKeepPrevAngles(playerEntity.x, playerEntity.vehicle.boundingBox.minY + (double)playerEntity.vehicle.height + extraY, playerEntity.z, playerEntity.yaw, playerEntity.pitch);
//            playerEntity.vehicle.passenger = null;
//        }
//        playerEntity.vehicle = null;
//    }

    @Override
    public int getPercentHealth() {
        return mother.getPercentHealth();
    }

    @Override
    public float getArmorFactor() {
        return mother.getArmorFactor();
    }

    @Override
    public float getDmgReduce() {
        return mother.getDmgReduce();
    }

    @Override
    public float getDmgBroken() {
        return mother.getDmgBroken();
    }

    @Override
    public String getAmmoName() {
        return "";
    }

    @Override
    public String getBombName() {
        return "";
    }

    @Override
    public boolean canPassengerUseGun() {
        return true;
    }

    @Override
    public VehEnum getTypeE() {
        return VehEnum.PASS_SEAT;
    }

    public void broadcastEventExit(){
        world.broadcastEntityEvent(this, (byte)6);
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void processServerEntityStatus(byte status) {
        if (status == 6) {
            passenger = null;
        } else{
            super.processServerEntityStatus(status);
        }
    }

    @Override
    public void setControls(boolean b, boolean b1, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6) {}
    @Override
    public void setMouseDXY(int i, int i1, int i2, int i3) {}
    @Override
    public void reloadKey() {}
    @Override
    public void reloadKey2() {}
    @Override
    public void inventoryKey(PlayerEntity playerEntity) {}
    @Override
    public void bombKey() {}
    @Override
    public void rocketKey() {}
    @Override
    public void emergencyKey(PlayerEntity playerEntity) {}

    @Override
    public void writeToMessage(MessagePacket message) {
        /// String []
        int stringExtraData = message.strings.length; // zawsze 1 - vanilla
        message.strings = Arrays.copyOf(message.strings, stringExtraData + 1); /// + ile dodatkowych danych potrzebuje
        String pilotName = "";
        if(passenger instanceof PlayerEntity playerOwner){
            pilotName = playerOwner.name;
        }
        message.strings[stringExtraData] = pilotName;  /// [1] : Pilot/Driver Name (player)

        /// Int []
        int intExtraData = message.ints.length;  // (indeksy 0-4 zajmuje StationAPI) lenght = 5
        message.ints = Arrays.copyOf(message.ints, intExtraData + 2); /// + ile dodatkowych danych potrzebuje
        message.ints[intExtraData] = (passenger != null) ? passenger.id : -1; /// [5] : Pilot/Driver ID (entity)
        message.ints[intExtraData + 1] = (mother != null) ? mother.id : -1; /// [6] : Mother ID;

        /// Short []
        message.shorts = new short[] { (short) seatNumber }; // shorts vanilla zapełnia jeżeli mob ma interface HasOwner (0-2)
//        int shortExtraData = message.shorts.length; // Indeksy 0-2 to Vanilla (velocityXYZ)
//        message.shorts = Arrays.copyOf(message.shorts, shortExtraData + 1); /// + ile potrzebowych danych potrzebuje
//        message.shorts[shortExtraData] = (short) seatNumber; /// index numer passSeat
    }

    @Override
    public void readFromMessage(MessagePacket message) {
        /// String []
        if (message.strings != null && message.strings.length > 1) {
            /// Passenger (player)
            remotePassName = message.strings[1];
        }

        if (message.ints != null && message.ints.length > 5) {
            /// Passenger (entity) + Mother ID
            remotePassID = message.ints[5];
            remoteMotherID = message.ints[6];
        }

        if (message.shorts != null && message.shorts.length > 0) {
            /// Seat index number
            seatNumber = message.shorts[0];
        }
    }

    public String remotePassName = "";
    public int remotePassID;
    public int remoteMotherID;

    public void checkRemotePassExistenceAndFindMother() { /// Odpalane tylko w 1 ticku remote
        /// Szukam potencjalnego pasażera
        PlayerEntity remotePassP = world.getPlayer(remotePassName);
        if(remotePassP != null){
            remotePassP.setVehicle(this);
        }else{
            Entity remotePassE = ((ClientWorld)world).getEntity(remotePassID);
            if(remotePassE != null){
                remotePassE.setVehicle(this);
            }
        }
        /// Szukam Pojazdu Mother
        Entity remoteMother = ((ClientWorld)world).getEntity(remoteMotherID);
        if(remoteMother instanceof EntityVehicle remoteVehicle){
            mother = remoteVehicle;
            VehEnum remoteVehE = remoteVehicle.getTypeE();
            switch (remoteVehE){
                case TRUCK -> {
                    LandVehicleType remoteTypeC = mod_Vehicles.getTruckType(mother.remoteTypeName);
                    if(remoteTypeC != null){
                        setRemoteSeatDataFromVehicle(remoteTypeC.passengerSeats[seatNumber]);
                    }
                }
            }
        }
    }

    protected void setRemoteSeatDataFromVehicle(PassengerSeatData passData){
        relativeX = passData.offSetX;
        relativeY = passData.offSetY;
        relativeZ = passData.offSetZ;
        seatTypeE = passData.seatEnum;
    }

    @Override
    protected void initDataTracker(){ //fixme narazie DISABLED
//        dataTracker.startTracking(18, 0); /// GunnerYaw/Roll, GunnerPitch
    }

    public void tickDataTracking(){
//        if(passenger != null) {
//            dataTracker.set(18, packRemoteFullAngles(passenger.yaw, passenger.pitch));
//        }
    }

    public void remoteTick(){
        if(!remoteCheckedData){
            checkRemotePassExistenceAndFindMother();
            remoteCheckedData = true;
        }

//        if(passenger != null && !(passenger instanceof PlayerEntity remotePlPass && SdkToolsRender.isPlayerClient(remotePlPass))){
//            passenger.yaw = getRemoteGunnerYaw();
//            passenger.pitch = getRemoteGunnerPitch();
//        }


        if(mother == null){return;}
        updateFromVehiclePosition();
    }

    protected float getRemoteGunnerYaw(){
        return unpackAngle16Bits(dataTracker.getInt(18) >>> 16);
    }

    protected float getRemoteGunnerPitch(){
        return unpackAngle16BitsMinus(dataTracker.getInt(18));
    }

    @Override
    public Identifier getHandlerIdentifier() {
        return Identifier.of(mod_Vehicles.MOD_ID, "PassSeatVehicle");
    }


    private static float unpackAngle16Bits(int packedShort) { /// konwersja 16 bitów [0..65535] -> kąt [0, 360]
        return ((packedShort & 0xFFFF) / 65535.0F) * 360.0F;
    }

    private static float unpackAngle16BitsMinus(int packedShort) { /// konwersja 16 bitów [0..65535] -> kąt [-180, 180]
        float angle = unpackAngle16Bits(packedShort);
        return (angle >= 180.0F) ? (angle - 360.0F) : angle;
    }

    public static int packRemoteFullAngles(float angle1, float angle2){ /// 2 kąty w jeden int [0, 360] zakres
        return (packAngle16Bits(angle1) << 16) | (packAngle16Bits(angle2));
    }

    private static int packAngle16Bits(float angle) { /// pakowanie kąta na 16 bitów -> zawsze w [0, 360]
        float normalized = ((angle % 360.0F) + 360.0F) % 360.0F;
        return Math.round((normalized / 360.0F) * 65535.0F) & 0xFFFF;
    }
}
