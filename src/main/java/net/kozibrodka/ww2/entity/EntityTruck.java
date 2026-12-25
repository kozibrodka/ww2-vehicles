package net.kozibrodka.ww2.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.kozibrodka.sdk_api.utils.*;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.network.*;
import net.kozibrodka.ww2.properties.LandVehicleType;
import net.kozibrodka.ww2.utils.WW2Utils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Box;
import net.minecraft.world.ClientWorld;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.network.packet.MessagePacket;
import net.modificationstation.stationapi.api.network.packet.PacketHelper;
import net.modificationstation.stationapi.api.server.entity.EntitySpawnDataProvider;
import net.modificationstation.stationapi.api.server.entity.HasTrackingParameters;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.TriState;
import net.modificationstation.stationapi.api.util.math.Vec3d;

import java.util.List;

public class EntityTruck extends EntityLandVehicle implements WW2Truck {

    public EntityTruck(World world)
    {
        super(world);
        lastOnGround = true;
        stepHeight = 1.0F; //stepHeight
        renderDistanceMultiplier = 2; //jakos to dostosoawac
        isCar = true;
    }


    public EntityTruck(World world, double d, double d1, double d2)
    {
        this(world);
        setPosition(d, d1 + (double)standingEyeHeight, d2); //tood? standiEye chyba niewiadoma na tym etapie
        prevX = d;
        prevY = d1;
        prevZ = d2;
    }

    public EntityTruck(World world, double d, double d1, double d2,
                       PlayerEntity entityplayer, int engineTier, LandVehicleType carType)
    {
        this(world);
        automobile = carType;
        setDataFromTruck(automobile);
        standingEyeHeight = automobile.autoHeight / 2F;
        setBoundingBoxSpacing(automobile.autoWidth, automobile.autoHeight);
        setPosition(d, d1 + (double)standingEyeHeight, d2);
        prevX = d;
        prevY = d1;
        prevZ = d2;
        cargoItems = new ItemStack[inventorySize];
        health = automobile.MAX_HEALTH;
        engineType = WW2Utils.verifyEngineTier(engineTier, VehEnum.TRUCK);
    }

    @Override
    public void addPassengerSeats()
    {
        for(int i = 0; i < automobile.numPassengers; i++)
        {
            seats[i] = new EntityPassengerSeat(world, this, automobile.passengerSeats[i]);
            world.spawnEntity(seats[i]);
        }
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
    public void dropCraftingParts(){
        dropParts(automobile.recipelist, automobile.recipeItem);
    }

    @Override
    protected void onLanding(float fallDistance) {
        int fallDMG = (int)Math.ceil(fallDistance - 3.0F) * 4;
        if (fallDMG > 0) {
            damage(null, fallDMG);
        }
        if (passenger instanceof LivingEntity living1) {
            living1.onLanding(fallDistance);
        }
        for (EntityPassengerSeat seat : seats) {
            if (seat.passenger instanceof LivingEntity passLiving) {
                passLiving.onLanding(fallDistance);
            }
        }
    }

    @Override
    public float getShadowRadius()
    {
        return 0.0F; //TODO, czemu zero daje cień?
//        return this.width / 1.0F;
    }

    @Override
    public boolean interact(PlayerEntity entityplayer){
        /// BlowTorch w interaction do wyjanbania do klasy Itema //todo
        if(FabricLoader.getInstance().isDevelopmentEnvironment()) {
            if(entityplayer.getHand() != null && entityplayer.getHand().itemId == ww2Parts.vehicleBlowTorch.id)
            {
                if(health > 0 && health < automobile.MAX_HEALTH)
                {
                    world.playSound(this, "ww2:wrench", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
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

//    @Override
//    public float getEyeHeight()
//    {
//        return 0.7F;
//    }

    @Override
    public void writeNbt(NbtCompound nbttagcompound)
    {
        super.writeNbt(nbttagcompound);
        nbttagcompound.putString("Type", automobile.name);

    }

    @Override
    public void readNbt(NbtCompound nbttagcompound)
    {
        automobile = mod_Vehicles.getTruckType(nbttagcompound.getString("Type"));
        setDataFromTruck(automobile);
//        standingEyeHeight = automobile.standingOko;
        standingEyeHeight = automobile.autoHeight/2F;
        setBoundingBoxSpacing(automobile.autoWidth, automobile.autoHeight);
        setPosition(x, y, z);
        super.readNbt(nbttagcompound);
    }

    @Override
    public double getPassengerRidingHeight() {
        return 0.0D;
    }

    @Override
    public void updatePassengerPosition() {  /// optymalization - claudeAI

//        Vec3d vec3d = getModelPoint(automobile.playerXOffset / 16.0, automobile.playerYOffset / 16.0, automobile.playerZOffset / 16.0);
//        /// standardowe przesunięcie z API. - rzuca jak skurwysyn - ale w teorii kamera gracza w lepszym miejscu?
//        passenger.setPosition(vec3d.x, vec3d.y, vec3d.z);
        //---------------------------------------------------------------------------------------

        double dX = automobile.playerXOffset;
        double dY = automobile.playerYOffset + passenger.getStandingEyeHeight() + getPassengerRidingHeight();
        double dZ = automobile.playerZOffset;

        double silentSinP = 0.5D;
        double sinPC = sinP * silentSinP; /// sztuczne wytłumienie przesunięcia przód-tył i góra/dół, ponieważ PlayerEntity nie ma rotacji, przez co przy prawidłowym goemetrycznym ustawieniu, wygląda jakby był przesunięty za mocno

        double silentCosP = 0.4D;
        double localX = dX * cosP - dY * sinPC + silentCosP * cosP; /// CopP mnożony *0.4 dopiero w localX aby nie wplywał na wysokość, sprawia że na GÓRKACH spada moc przesunięcia przód-tył.

        passenger.setPosition(
                x + localX * cosY + dZ * sinY,
                y + dX * sinPC + dY * cosP,
                z - localX * sinY + dZ * cosY
        );

    }

    public void updateTowedPosition() /// Zupełnie nie wiadomo co jescze...
    {
        if(towingEntity == null)
        {
            return;
        }
        if(getSquaredDistance(towingEntity) > 36D)
        {
            towEntity(towingEntity);
        } else
        {
            double d = -1 * 2;  //-blockCheck (Integer) * 2
            double d1 = 0.0D;
            double d2 = 0.0D;
            double d3 = -Math.cos(((double)(-yaw) / 180D) * 3.1415926535897931D);
            double d4 = -Math.sin(((double)(-yaw) / 180D) * 3.1415926535897931D);
            double d5 = Math.cos(((double)pitch / 180D) * 3.1415926535897931D);
            double d6 = Math.sin(((double)pitch / 180D) * 3.1415926535897931D);
            double d7 = Math.cos(((double)(yaw) * 3.1415926535897931D) / 180D) * 0.4D * d5;
            double d8 = Math.sin(((double)(yaw) * 3.1415926535897931D) / 180D) * 0.4D * d5;
            double d9 = (d * d5 - d1 * d6) * d3 + d2 * d4;
            double d10 = d * d6 + d1 * d5;
            double d11 = (d1 * d6 - d * d5) * d4 + d2 * d3;
            double d12 = (x + d7 + d9) - towingEntity.x;
            double d13 = (y + d10) - towingEntity.y;
            double d14 = (z + d8 + d11) - towingEntity.z;
            towingEntity.move(d12, d13, d14);
        }
    }

    public boolean towEntity(Entity entity)
    {
        if(towingEntity != null && towingEntity == entity)
        {
            towingEntity = null;
            return true;
        }
        if(towingEntity == null)
        {
            towingEntity = entity;
            return true;
        }else{
            towingEntity = null;
            return true;
        }
    }

    /// Do przetestowania na dłuższych dystansach...
//    public boolean shouldRenderAtDistance(double d) { ///
//        return true;
//    }

    @Override
    public void exitKey(PlayerEntity playerEntity) {
        alternateExit(playerEntity);
        broadcastEventExit();
        exitWithPupils(playerEntity);
    }

    public void alternateExit(PlayerEntity playerEntity){
        playerEntity.vehiclePitchDelta = 0.0F;
        playerEntity.vehicleYawDelta = 0.0F;
        if (playerEntity.vehicle != null) {
            double extraY = 0.15D;
            playerEntity.setPositionAndAnglesKeepPrevAngles(playerEntity.x, playerEntity.vehicle.boundingBox.minY + (double)playerEntity.vehicle.height + extraY, playerEntity.z, playerEntity.yaw, playerEntity.pitch);
            playerEntity.vehicle.passenger = null;
        }
        playerEntity.vehicle = null;
    }

    @Override
    public void rocketKey() {
        boolean COMPLETELY_OVERHAULD_THIS_LOGIC = true; /// after release - not that impotant
        if(COMPLETELY_OVERHAULD_THIS_LOGIC){
            return;
        }
        if(towingEntity == null)
        {
            List list = world.getEntities(this, boundingBox.expand(0.1D, 0.0D, 0.1D));
            if(list != null && list.size() > 0)
            {
                for(int j2 = 0; j2 < list.size(); j2++)
                {
                    Entity entity = (Entity)list.get(j2);

                    if(entity instanceof WW2Cannon && towingEntity == null) //todo TOwing powinno być obsługiwane w klasie Cannon imo.
                    {
                        towEntity(entity);
                    }else
                    {
                        entity.onCollision(this);
                    }
                }
            }
        }else{
            towEntity(towingEntity);
        }
    }

    @Override
    public int getPercentHealth() {
        return (int) (((double)health/(double)automobile.MAX_HEALTH)*100D);
    }

    @Override
    public float getArmorFactor() {
        return 1.0F;
    }

    @Override
    public float getDmgReduce() {
        return 0.5F;
    }

    @Override
    public float getDmgBroken() {
        return 1.0F;
    }

    @Override
    public VehEnum getTypeE() {
        return VehEnum.TRUCK;
    }

    @Override
    public Identifier getHandlerIdentifier() {
        return Identifier.of(mod_Vehicles.MOD_ID, "Truck");
    }

    public Entity towingEntity;
    public RotatedAxes axes;

    public void sendPlayerCrash(PlayerEntity player, double x, double y, double z){
        if(SdkEnvTool.isEnvServ()) {
            PacketHelper.sendTo(player, new CarCrashPacket(x,y,z));
        }
    }


    @Override
    public void readFromMessage(MessagePacket message) {
        /// String []
        if (message.strings != null && message.strings.length > 1) {
            /// Type and box position
            String remoteTruckType = message.strings[1];
            automobile = mod_Vehicles.getTruckType(remoteTruckType);
            setDataFromTruck(automobile);
            cargoItems = new ItemStack[inventorySize]; //todo czy to potrzebne?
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

    @Override
    @Environment(EnvType.CLIENT)
    public void processServerEntityStatus(byte status) {
        if (status == 6) {
            passenger = null;
        } else if (status == 7) {
            world.playSound(this, "ww2:mechhurt", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        } else if (status == 8) {
//            destroyVehicle(); createBehicleEsxplosion raczej
        }  else if (status == 9){
//            world.playSound(this, "sdk:wrench", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        } else if (status == 110){
            System.out.println("TESTOWY EVENT 110");
//            this.passenger = null;
        }else{
            super.processServerEntityStatus(status);
        }
    }

    public void remoteTick2(){
        if(clientInterpolationSteps == 0 || automobile == null){
            return;
        }
        onGround = getRemoteOnGround();
        calculateTrigonometry();
//        double xt = x + (clientX - x) / clientInterpolationSteps;
//        double yt = y + (clientY - y) / 2;
//        double zt = z + (clientZ - z) / clientInterpolationSteps;

//        double xt = x + (clientX - x) / ((double) clientInterpolationSteps - 0.5D);
//        double yt = y + (clientY - y) / ((double) clientInterpolationSteps - 1.5D);
//        double zt = z + (clientZ - z) / ((double) clientInterpolationSteps - 0.5D);

        double xt = x + (clientX - x) / ((double) clientInterpolationSteps - 0.5D);
        double yt = y + (clientY - y) / ((double) clientInterpolationSteps - 2.5D);
        double zt = z + (clientZ - z) / ((double) clientInterpolationSteps - 0.5D);

        boolean flag1 = true;
        if(getClientSpeed() != 0.0D)
        {
            double d2 = (yaw * 3.1415926535897931D) / 180D;
            double d6 = Math.cos(d2);
            flag1 = -d6 > 0.0D && clientVelocityX > 0.0D || -d6 < 0.0D && clientVelocityX < 0.0D;
        }
        int forwOrBack = flag1 ? 1 : -1;
        if(onGround && lastOnClientGround)
        {
            if(clientPrevY - clientY > 0.2D)
            {
                pitch = 45 * forwOrBack;
            } else
            if(clientPrevY - clientY < -0.2D)
            {
                pitch = -45 * forwOrBack;
            } else
            {
                pitch = 0.0F;
            }
        } else
        {
            setRotationPitch(Math.max(Math.min((float)((-90D * clientVelocityY) / getClientSpeed()) * (float)forwOrBack, 90F), -90F) / 2.0F);
        }
        lastOnClientGround = onGround;
        clientPrevY = clientY;

        float merkar2 = getClientYaw();
        float angleYaw = merkar2 % 360.0F;

        float prevRYaw = yaw;
        double yrd = angleYaw - yaw;
        while (yrd < 180F) yrd += 360F;
        while (yrd > 180.0F) yrd -= 360.0F;
        yaw += (float) (yrd / (clientInterpolationSteps - 2)); /// 0

        double pyrd1 = yaw - prevRYaw; //
        setPosition(xt, yt, zt);
        setRotation(yaw, pitch);
        clientInterpolationSteps--;

        if(pyrd1 == 0.0D){
        }
        if(pyrd1 < 0.0D){ /// lewo-prawo??
            wheelsYaw = (float)((double)wheelsYaw - 0.5D * getClientTurnSpeedRender() * forwOrBack);
        }
        if(pyrd1 > 0.0D){ // yrd
            wheelsYaw = (float)((double)wheelsYaw + 0.5D * getClientTurnSpeedRender() * forwOrBack);
        }
        this.wheelsYaw *= 0.8F;
        if(this.wheelsYaw > 10.0F) {
            this.wheelsYaw = 10.0F;
        }

        if(this.wheelsYaw < -10.0F) {
            this.wheelsYaw = -10.0F;
        }
        vehicleFuel = getRemoteFuel();
        health = dataTracker.getInt(29);
        tickEffects();
    }

//    public double getClientSpeed()
//    {
//        return Math.sqrt(clientVelocityX * clientVelocityX + clientVelocityZ * clientVelocityZ);
//    }
//
//    public double getClientTurnSpeedRender()
//    {
//        return scaleOnClientSpeed((automobile.TURN_SPEED_STOPPED + engineType*0.5D), (automobile.TURN_SPEED_FULL + engineType*0.25D));
//    }
//
//    public double scaleOnClientSpeed(double d, double d1)
//    {
//        return d - (d - d1) * (getClientSpeed() / (automobile.MAX_SPEED + engineType*0.03D));
//    }

    //GROUND

}
