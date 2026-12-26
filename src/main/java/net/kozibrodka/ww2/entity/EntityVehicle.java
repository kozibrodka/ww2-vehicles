package net.kozibrodka.ww2.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kozibrodka.sdk_api.particle.SdkParticleFactory;
import net.kozibrodka.sdk_api.utils.*;
import net.kozibrodka.ww2.events.glasscfg.enums.InterpEnum;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.gui.InventoryVehicle;
import net.kozibrodka.ww2.network.PassengerEnterPacket;
import net.kozibrodka.ww2.network.PassengerLivingEnterPacket;
import net.kozibrodka.ww2.properties.*;
import net.kozibrodka.ww2.utils.WW2Utils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Monster;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.ClientWorld;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.gui.screen.container.GuiHelper;
import net.modificationstation.stationapi.api.network.packet.MessagePacket;
import net.modificationstation.stationapi.api.network.packet.PacketHelper;
import net.modificationstation.stationapi.api.server.entity.EntitySpawnDataProvider;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.Namespace;
import net.modificationstation.stationapi.api.util.math.Vec3d;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public abstract class EntityVehicle extends Entity implements Inventory, SdkVehicle, EntitySpawnDataProvider {

    public EntityVehicle(World world) {
        super(world);
        ignoreFrustumCull = true;
        blocksSameBlockSpawning = true;
    }

    /// Universal Data
    public int health; //todo nie uzywam jeszcze
    public int engineType;
    public int camoIndex;
    /// Common Data
    public float rotationRoll;
    public float gunYaw;
    public float gunPitch;
    public Entity lastCollidedEntity;
    public int numberOfSeats = 0;
    public EntityPassengerSeat seats[];
    public float renderYHeight;
    public boolean isFueled;
    /// Gui stuff
    public VehicleData guiData;
    public int vehicleFuel;
    public ItemStack[] cargoItems;
    public int inventorySize;
    /// Slots indexes
    public int slots_Fuel = 0;
    public int slots_FirstCargo = 1;
    public int slots_FirstBullet;
    public int slots_FirstShell;
    public int slots_Last;
    /// Remote Spawn Packet Data
    public String remoteTypeName = "";
    public String remotePassName = "";
    public int remotePassID;
    public boolean remoteCheckedPassExistence;

    /// INIT DATA ----------------------------------------------------------------------------------------------------------------------------------------------------------------
    public void setDataFromTruck(LandVehicleType truckType){
        guiData = new VehicleData(truckType.longName, truckType.numCargoSlots, truckType.numBulletSlots, truckType.numShellSlots, truckType.vehicleFuelAdd, VehEnum.TRUCK);
        slots_FirstBullet = guiData.numCargoSlots + 1;
        slots_FirstShell = guiData.numCargoSlots + guiData.numBulletSlots + 1;
        slots_Last = guiData.numCargoSlots + guiData.numBulletSlots + guiData.numShellSlots + 1;
        inventorySize = slots_Last;
        numberOfSeats = truckType.numPassengers;
        renderYHeight = truckType.renderYoffset;
        remoteTypeName = truckType.name;
    }

    public void setDataFromTank(LandVehicleType tankType){
        guiData = new VehicleData(tankType.longName, tankType.numCargoSlots, tankType.numBulletSlots, tankType.numShellSlots, tankType.vehicleFuelAdd, VehEnum.TANK);
        slots_FirstBullet = guiData.numCargoSlots + 1;
        slots_FirstShell = guiData.numCargoSlots + guiData.numBulletSlots + 1;
        slots_Last = guiData.numCargoSlots + guiData.numBulletSlots + guiData.numShellSlots + 1;
        inventorySize = slots_Last;
//        numberOfSeats = tankType.numPassengers;
        renderYHeight = tankType.renderYoffset;
        remoteTypeName = tankType.name;
    }

    public void setDataFromCannon(CannonType cannonType){
        guiData = new VehicleData(cannonType.longName, cannonType.numCargoSlots, cannonType.numBulletSlots, cannonType.numShellSlots, 1, VehEnum.CANNON);
        slots_FirstBullet = guiData.numCargoSlots + 1;
        slots_FirstShell = guiData.numCargoSlots + guiData.numBulletSlots + 1;
        slots_Last = guiData.numCargoSlots + guiData.numBulletSlots + guiData.numShellSlots + 1;
        inventorySize = slots_Last;
//        renderYHeight = cannonType.renderYoffset; //todo
        remoteTypeName = cannonType.name;
    }

    public void setDataFromPlane(PlaneTypeNew planeType){
        guiData = new VehicleData(planeType.longName, Math.max(planeType.numCargoSlots, planeType.numRocketSlots), planeType.numBulletSlots, planeType.numBombSlots, planeType.planeFuelAdd, VehEnum.PLANE, planeType.numRocketSlots > 0);
        slots_FirstBullet = guiData.numCargoSlots + 1;
        slots_FirstShell = guiData.numCargoSlots + guiData.numBulletSlots + 1;
        slots_Last = guiData.numCargoSlots + guiData.numBulletSlots + guiData.numShellSlots + 1;
        inventorySize = slots_Last;
        numberOfSeats = planeType.numPassengers;
        renderYHeight = planeType.renderYoffset;
        remoteTypeName = planeType.name;
    }
    /// INVENTORY ----------------------------------------------------------------------------------------------------------------------------------------------------------------
    public int getBurnTimeRemainingScaled(int i)
    {
        return (vehicleFuel * i) / guiData.vehicleFuelAdd;
    }

    public boolean isFuelled()
    {
        return vehicleFuel > 0;
    }

    @Override
    public int size()
    {
        return inventorySize;
    }

    @Override
    public ItemStack getStack(int i)
    {
        return cargoItems[i];
    }

/// wyczyszczone do testu najpierw - żeby nie było faila jakiegoś.
    @Override
    public ItemStack removeStack(int slot, int amount) {
        ItemStack currentStack = cargoItems[slot];
        if (currentStack == null) {
            return null;
        }

        if (currentStack.count <= amount) {
            cargoItems[slot] = null;
            System.out.println("usuwam Stack");
            checkAmmoPresence();
            return currentStack;
        }

        return currentStack.split(amount);
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        cargoItems[slot] = stack;
        if (stack == null) {
            return;
        }

        if (stack.count > getMaxCountPerStack()) {
            stack.count = getMaxCountPerStack();
        }

        if (slot == 0 && stack.itemId == 263 && passenger instanceof PlayerEntity player) {
            /// cargo slots paliwko za 1wszym razem, 263 to pewnie węgiel.
            // TODO: achievementsy - override setStack dla poszczególnych, daj super() i dodaj kod achievementa
            // player.increaseStat(mod_Planes.startPlane, 1);
        }

        if (!world.isRemote) {
            checkAmmoPresence();
        }
    }

    @Override
    public String getName()
    {
        return guiData.longName;
    }

    @Override
    public int getMaxCountPerStack()
    {
        return 64;
    }

    @Override
    public void markDirty()
    {
    }

    @Override
    public boolean canPlayerUse(PlayerEntity entityplayer)
    {
        return !dead && entityplayer.getSquaredDistance(x, y, z) <= 64D;
    }

    public int getStackIndexFromCargoSlots(int searchedItemID){ /// CARGO or ROCKETS
        for(int index = 1; index < slots_FirstBullet; index++)
        {
            if(cargoItems[index] != null && cargoItems[index].itemId == searchedItemID)
            {
                return index;
            }
        }
        return 0;
    }

    public int getStackIndexFromBulletSlots(int searchedItemID){ /// BULLETS
        for(int index = slots_FirstBullet; index < slots_FirstShell; index++)
        {
            if(cargoItems[index] != null && cargoItems[index].itemId == searchedItemID)
            {
                return index;
            }
        }
        return 0;
    }

    public int getStackIndexFromBombSlots(int searchedItemID){ /// BOMBS or SHELLS
        for(int index = slots_FirstShell; index < slots_Last; index++)
        {
            if(cargoItems[index] != null && cargoItems[index].itemId == searchedItemID)
            {
                return index;
            }
        }
        return 0;
    }

    public void dropCargoItems(){
        if (!world.isRemote) {
            for (int i = 0; i < size(); i++) {
                ItemStack stack = getStack(i);
                if (stack == null) {
                    continue;
                }

                float offsetX = random.nextFloat() * 0.8F + 0.1F; //TODO w przyszłości Kod dostosowany do wielkości Pojazdu, tak samo w dropParts.
                float offsetY = random.nextFloat() * 0.8F + 0.1F;
                float offsetZ = random.nextFloat() * 0.8F + 0.1F;

                while (stack.count > 0) {
                    int dropCount = Math.min(random.nextInt(21) + 10, stack.count);

                    // Zamiast ręcznego odejmowania i new ItemStack(), metoda split() , dzieli stos i zachowuje ewentualne dane NBT ze StationAPI
                    ItemStack dropStack = stack.split(dropCount);

                    ItemEntity itemEntity = new ItemEntity(world, x + offsetX, y + offsetY, z + offsetZ, dropStack);
                    float spread = 0.05F;
                    itemEntity.velocityX = (float) random.nextGaussian() * spread;
                    itemEntity.velocityY = (float) random.nextGaussian() * spread + 0.2F;
                    itemEntity.velocityZ = (float) random.nextGaussian() * spread;

                    world.spawnEntity(itemEntity);
                }
            }
        }
    }

    public void dropParts(String[] recipelist, ItemStack[] recipeItem){
        int r8 = 2; //todo drop Luck ? wielkość pojazdu uwzględnić?
        float f8 = 1.5F;

        String engineString = "A";
        String[] recipeCharList = WW2Utils.recipeCharList_vehicle;
        if(getTypeE() == VehEnum.PLANE){
            engineString = "E";
            recipeCharList = WW2Utils.recipeCharList_plane;
        }
        boolean isCannon = getTypeE() == VehEnum.CANNON;

        int index = 0;
        for(String znak : recipeCharList){
            int ilosc = WW2Utils.countCharInRecipeList(recipelist, znak.charAt(0));
            for (int i = 0; i < ilosc; i++) {
                if(String.valueOf(znak.charAt(0)).equals(engineString) && !isCannon){ /// ENGINE exception
                    dropItem(new ItemStack(WW2Utils.engines[engineType-1].getItem().id,1,0), 1.5F);
                }else{
                    dropItem(new ItemStack(recipeItem[index].getItem().id, 1, recipeItem[index].getDamage()), 1.5F);
                }
            }
            index++;
        }
    }

    /// VANILLA INTERPOLATION ----------------------------------------------------------------------------------------------------------------------------------------------------------------
    @Environment(EnvType.CLIENT)
    protected int clientInterpolationSteps; //TODO ustawić w jednej linii
    @Environment(EnvType.CLIENT)
    protected double clientX;
    @Environment(EnvType.CLIENT)
    protected double clientY;
    @Environment(EnvType.CLIENT)
    protected double clientZ;
    @Environment(EnvType.CLIENT)
    protected double clientYaw;
    @Environment(EnvType.CLIENT)
    protected double clientPitch;
    @Environment(EnvType.CLIENT)
    protected double clientPrevY;
    @Environment(EnvType.CLIENT)
    protected double clientVelocityX;
    @Environment(EnvType.CLIENT)
    protected double clientVelocityY;
    @Environment(EnvType.CLIENT)
    protected double clientVelocityZ;

    @Override
    @Environment(EnvType.CLIENT)
    public void setPositionAndAnglesAvoidEntities(double x, double y, double z, float pitch, float yaw, int interpolationSteps) {
        clientX = x;
        clientY = y;
        clientZ = z;
        clientYaw = pitch;
        clientPitch = yaw;
        clientInterpolationSteps = interpolationSteps + 1; /// Samo interpolationSteps = 3
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void setVelocityClient(double x, double y, double z) {
        clientVelocityX = x;
        clientVelocityY = y;
        clientVelocityZ = z;
    }
    /// SDK INTERFACE ----------------------------------------------------------------------------------------------------------------------------------------------------------------
    protected boolean clientFORWARD, clientBACK, clientLEFT, clientRIGHT, clientUP, clientDOWN, clientFIRE = false;
    int mouseLEFT = 0;
    int mouseRIGHT = 0;
    int mouseUP = 0;
    int mouseDOWN = 0;

    @Override
    public void setControls(boolean forward, boolean back, boolean left, boolean right, boolean up, boolean down, boolean fire) {
        clientFORWARD = forward;
        clientBACK = back;
        clientLEFT= left;
        clientRIGHT= right;
        clientUP= up;
        clientDOWN= down;
        clientFIRE= fire;
    }

    @Override
    public void setMouseDXY(int rollLeft, int rollRight, int up, int down){
        mouseLEFT = rollLeft;
        mouseRIGHT = rollRight;
        mouseUP = up;
        mouseDOWN = down;
    }

    @Override
    public void reloadKey() {}

    @Override
    public void reloadKey2() {}

    @Override
    public void exitKey(PlayerEntity playerEntity) {
        passenger.setVehicle(null);
        broadcastEventExit();
        exitWithPupils(playerEntity);
    }

    public void broadcastEventExit(){
        world.broadcastEntityEvent(this, (byte)6);
    }

    @Override
    public void inventoryKey(PlayerEntity playerEntity) {
        GuiHelper.openGUI(
                playerEntity,
                Identifier.of(Namespace.of("ww2"), "openVehicle"),
                this,
                new InventoryVehicle(playerEntity.inventory, this)
        );
    }

    @Override
    public void bombKey() {}
    @Override
    public void rocketKey() {}
    @Override
    public int getPercentHealth() {return 0;}
    @Override
    public float getArmorFactor() {return 0;}
    @Override
    public float getDmgReduce() {return 0;}
    @Override
    public float getDmgBroken() {return 0;}
    @Override
    public String getAmmoName() {return "";}
    @Override
    public String getBombName() {return "";}
    @Override
    public boolean canPassengerUseGun() {return false;}
    @Override
    public VehEnum getTypeE() {
        return null;
    }

    /// NBT DATA  ----------------------------------------------------------------------------------------------------------------------------------------------------------------

    @Override
    protected void readNbt(NbtCompound nbt) { //TODO więcej uniwersalnych można wpisać do NBt: vehicleFuel, health, engineType.
        NbtList nbttaglist = nbt.getList("Items");
        cargoItems = new ItemStack[size()];
        for(int i = 0; i < nbttaglist.size(); i++)
        {
            NbtCompound nbttagcompound1 = (NbtCompound)nbttaglist.get(i);
            int k = nbttagcompound1.getByte("Slot") & 0xff;
            if(k >= 0 && k < cargoItems.length)
            {
                cargoItems[k] = new ItemStack(nbttagcompound1);
            }
        }
        health = nbt.getInt("Health");
        vehicleFuel = nbt.getInt("Fuel");
        engineType = nbt.getInt("Engine");
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        NbtList nbttaglist = new NbtList();
        for(int i = 0; i < cargoItems.length; i++)
        {
            if(cargoItems[i] != null)
            {
                NbtCompound nbttagcompound1 = new NbtCompound();
                nbttagcompound1.putByte("Slot", (byte)i);
                cargoItems[i].writeNbt(nbttagcompound1);
                nbttaglist.add(nbttagcompound1);
            }
        }
        nbt.put("Items", nbttaglist);
        nbt.putInt("Health", health);
        nbt.putInt("Engine", engineType);
        nbt.putInt("Fuel", vehicleFuel);
    }

    /// INTERACT ,  HEAL  ----------------------------------------------------------------------------------------------------------------------------------------------------------------

    public abstract void dropVehicleItemAndDissapear();

    public void checkAmmoBeforeBeingMounted() { /// for Ammo checks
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
            checkAmmoBeforeBeingMounted();
            entityplayer.setVehicle(this);
            occupySeatsWithPupils(entityplayer);
            if(SdkEnvTool.isEnvServ()) {
                PacketHelper.sendToAllTracking(this, new PassengerEnterPacket(this.id, entityplayer.name));
            }
        }
        return true;
    }

    /// DAMAGE, EXPLOSION  ----------------------------------------------------------------------------------------------------------------------------------------------------------------

    @Override
    public boolean damage(Entity attacker, int amount)
    {
        if (health <= 0) {return false;}
        if (attacker instanceof LivingEntity && !(attacker instanceof Monster)) {return false;} ///  Ignore Living entities (not monsters)
        int finalDamage = (attacker instanceof Monster) ? (amount / 5) : amount;

        performHurtAnimation(amount);
        health -= finalDamage;
        playHurtSound();
        System.out.println(getTypeE() + "DAMAGED from: " + attacker + " DMG: " + finalDamage);

        if (health <= 0) {
            killVehicle();
            broadcastEventExplode();
        }
        return true;
    }

    public void broadcastEventExplode(){world.broadcastEntityEvent(this, (byte)8);}

    public void performHurtAnimation(int damage){}

    public void playHurtSound(){
        world.playSound(this, "ww2:mechhurt", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        world.broadcastEntityEvent(this, (byte)7);
    }

    public void killVehicle(){
        createVehicleExplosion();
        if(!world.isRemote){
            dropCraftingParts();
            dropCargoItems();
            markDead();
        }
    }

    public void dropCraftingParts(){}

    public void createVehicleExplosion(){
        float power = 0.0F;
        float fireLuck = 0.0F;
        /// ALPHA code - maybe add proper Data
        switch (getTypeE()){
            case TANK -> {
                power = 2.5F;
                fireLuck = 0.2F;
            }
            case PLANE -> {
                power = 5F * (float)Math.sqrt(velocityX * velocityX + velocityY * velocityY + velocityZ * velocityZ);
                fireLuck = 0.2F;
            }
            case TRUCK, CANNON -> {
                power = 1.5F;
                fireLuck = 0.25F;
            }
        }
        ///
        boolean flagW = isSubmergedInWater();
        SdkExplosion explosion = new SdkExplosion(world, null, x, y, z, power, true, false, "random.explode", flagW);
        explosion.setVolume(6.0F);
        explosion.fireChance = fireLuck;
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
    }

    public void spawnParticles(String s, int i, boolean flag)
    {
        for(int j = 0; j < i; j++)
        {
            double d = (x + random.nextDouble() * (double)width * 1.5D) - (double)width * 0.75D;
            double d1 = ((y + random.nextDouble() * (double)height) - (double)height * 0.5D) + this.height/2 + renderYHeight; //+1.5D
            double d2 = (z + random.nextDouble() * (double)width) - (double)width * 0.5D;
            double d3 = flag ? random.nextDouble() - 0.5D : 0.0D;
            double d4 = flag ? random.nextDouble() - 0.5D : 0.0D;
            double d5 = flag ? random.nextDouble() - 0.5D : 0.0D;
            SdkParticleFactory.addVanillaParticle(world, s, d, d1, d2, d3, d4, d5);
        }
    }

    /// ENUM AMMO LOGIC -----------------------------------------------------------------------------------------------------------------------------------------------------------------

    public abstract void checkAmmoPresence();

    public abstract int getAmmoID(Enum<?> type);

    public abstract void broadcastEventReload(Enum<?> type);

    public abstract void broadcastEventAmmoChange(Enum<?> type, int ammoOrdinal);

    public boolean doesAmmoFitVehicle(Enum<?> type){
        /// przykładowy kod tylko
//        if(type instanceof EntityCannon.ArtShellType artShellType){
//            if(artShellType.isAA){
//                return true;
//            }
//        }
        return true;
    }

    public <AmmoType extends Enum<AmmoType>> AmmoType changeAmmo(AmmoType type) {
        AmmoType[] wartosci = type.getDeclaringClass().getEnumConstants();
        AmmoType swappedType = type;
        AmmoType currentType = type;

        for (int i = 0; i < wartosci.length; i++) {
            swappedType = getNextAmmo(swappedType);
            if (isAmmoPresent(swappedType)) {
                currentType = swappedType;
            }

            if (currentType != type) {
                broadcastEventReload(type);
                broadcastEventAmmoChange(type, currentType.ordinal());
                break;
            }
        }

        return currentType;
    }


    public <AmmoType extends Enum<AmmoType>> AmmoType getNextAmmo(AmmoType current) {
        AmmoType[] wartosci = current.getDeclaringClass().getEnumConstants();
        int next = (current.ordinal() + 1) % wartosci.length;
        if (next == 0) {
            next = 1;
        }
        return wartosci[next];
    }

    public <AmmoType extends Enum<AmmoType>> boolean isAmmoPresent(AmmoType type) {
        if(type.ordinal() == 0 || !doesAmmoFitVehicle(type)){return false;} ///lekka zmiana logiki w porównaniu do Cannon - test
        int targetAmmoId = getAmmoID(type);
        for (int j1 = 1; j1 < slots_Last; j1++) {
            if (cargoItems[j1] != null && cargoItems[j1].itemId == targetAmmoId) {
                return true;
            }
        }
        return false;
    }

    public <AmmoType extends Enum<AmmoType>> AmmoType getFirstAmmo(AmmoType current) {
        AmmoType[] values = current.getDeclaringClass().getEnumConstants();
        AmmoType defaultNull = values[0]; // domyślnie index 0 (NULL)

        for (int j1 = 1; j1 < slots_Last; j1++) {
            if (cargoItems[j1] != null) {
                for (int a = 1; a < values.length; a++) { // sprawdzanie od indeksu 1, pomijając index 0 (NULL)
                    if (cargoItems[j1].itemId == getAmmoID(values[a]) && doesAmmoFitVehicle(values[a])) {
                        return values[a];
                    }
                }
            }
        }

        return defaultNull;
    }

    public <AmmoType extends Enum<AmmoType>> AmmoType checkIfRemoved(AmmoType type) {
        if (!isAmmoPresent(type)) {
            AmmoType first = getFirstAmmo(type);
            if (first != type) {
                broadcastEventAmmoChange(type, first.ordinal());
            }
            return first;
        }
        return type;
    }

    /// TRIGONOMETRY -----------------------------------------------------------------------------------------------------------------------------------------------------------------

    /// Pola pomocnicze do cache'owania trygonometrii
    private double cachedYaw, cachedPitch, cachedRoll, cachedGunYaw, cachedGunPitch;
    public double cosR = 1.0D, sinR, cosP = 1.0D, sinP, cosY = 1.0D, sinY, cosGY = -1.0D, sinGY, cosGP = 1.0D, sinGP;

    public void calculateTrigonometryRoll(){
        if (yaw != cachedYaw || pitch != cachedPitch || rotationRoll != cachedRoll) {
            cachedYaw = yaw;
            cachedPitch = pitch;
            cachedRoll = rotationRoll;

            double radRoll = Math.toRadians(-rotationRoll);  /// minus być może tylko dla classic_plane
            double radPitch = Math.toRadians(pitch);
            double radYaw = Math.toRadians(-yaw);

            cosR = Math.cos(radRoll);
            sinR = Math.sin(radRoll);
            cosP = Math.cos(radPitch);
            sinP = Math.sin(radPitch);
            cosY = Math.cos(radYaw);
            sinY = Math.sin(radYaw);
        }
    }

    public void calculateTrigonometry() {
        if (yaw != cachedYaw || pitch != cachedPitch) {
            cachedYaw = yaw;
            cachedPitch = pitch;

            double radPitch = Math.toRadians(pitch);
            double radYaw = Math.toRadians(-yaw);

            cosP = Math.cos(radPitch);
            sinP = Math.sin(radPitch);
            cosY = Math.cos(radYaw);
            sinY = Math.sin(radYaw);
        }
    }

    public void calculateTrigonometryGun() {
        if (yaw != cachedYaw || pitch != cachedPitch || cachedGunYaw != gunYaw || cachedGunPitch != gunPitch) {
            cachedYaw = yaw;
            cachedPitch = pitch;
            cachedGunYaw = gunYaw;
            cachedGunPitch = gunPitch;

            double radPitch = Math.toRadians(pitch);
            double radYaw = Math.toRadians(-yaw);
            double radGunYaw = Math.toRadians(gunYaw - 180.0F);
            double radGunPitch = Math.toRadians(gunPitch);

            cosP = Math.cos(radPitch);
            sinP = Math.sin(radPitch);
            cosY = Math.cos(radYaw);
            sinY = Math.sin(radYaw);
            cosGY = Math.cos(radGunYaw);
            sinGY = Math.sin(radGunYaw);
            cosGP = Math.cos(radGunPitch);
            sinGP = Math.sin(radGunPitch);
        }
    }

    public Vec3d getModelPointRoll(double modelX, double modelY, double modelZ) {

        /// 1. Obrót ROLL (wokół lokalnej osi X - przechylenie na skrzydła)
        double dY = modelY * cosR - modelZ * sinR;
        double dZ = modelY * sinR + modelZ * cosR;

        /// 2. Obrót PITCH (wokół lokalnej osi Z - dziób góra/dół)
        double afterPitchX = modelX * cosP - dY * sinP;
        double afterPitchY = modelX * sinP + dY * cosP;

        /// 3. Obrót YAW (wokół globalnej osi Y - kurs lewo/prawo)
        double worldX = this.x + afterPitchX * cosY + dZ * sinY;
        double worldY = this.y + afterPitchY;
        double worldZ = this.z - afterPitchX * sinY + dZ * cosY;

        return new Vec3d(worldX, worldY, worldZ);
    }

    public Vec3d getModelPoint(double modelX, double modelY, double modelZ) {
        /// 1. Obrót PITCH (wokół lokalnej osi Z - dziób góra/dół)
        double afterPitchX = modelX * cosP - modelY * sinP;
        double afterPitchY = modelX * sinP + modelY * cosP;

        /// 2. Obrót YAW (wokół globalnej osi Y - kurs lewo/prawo)
        double worldX = this.x + afterPitchX * cosY + modelZ * sinY;
        double worldY = this.y + afterPitchY;
        double worldZ = this.z - afterPitchX * sinY + modelZ * cosY;

        return new Vec3d(worldX, worldY, worldZ);
    }

    public Vec3d getModelPointTurret(double modelX, double modelY, double modelZ) {
        /// 1. Obrót z wieżyczką (gunYaw)
        double sX1 = modelX * cosGY - modelZ * sinGY;
        double sZ1 = modelX * sinGY + modelZ * cosGY;

        /// 2. Pochylenie z kadłubem (pitch)
        double sX2 = sX1 * cosP - modelY * sinP;
        double sY2 = sX1 * sinP + modelY * cosP;

        /// 3. Obrót z kadłubem czołgu (yaw)
        double worldX = this.x + sX2 * cosY + sZ1 * sinY;
        double worldY = this.y + sY2; //TODO modelPoint
        double worldZ = this.z - sX2 * sinY + sZ1 * cosY;

        return new Vec3d(worldX, worldY, worldZ);
    }

    public Vec3d getModelDirectionTurret(double modelX, double modelY, double modelZ) {
        /// 1. Obrót z wieżyczką (gunYaw)
        double sX1 = modelX * cosGY - modelZ * sinGY;
        double sZ1 = modelX * sinGY + modelZ * cosGY;

        /// 2. Pochylenie z kadłubem (pitch)
        double sX2 = sX1 * cosP - modelY * sinP;
        double worldY = sX1 * sinP + modelY * cosP;

        /// 3. Obrót z kadłubem czołgu (yaw)
        double worldX = sX2 * cosY + sZ1 * sinY;
        double worldZ = -sX2 * sinY + sZ1 * cosY;

        return new Vec3d(worldX, worldY, worldZ);
    }

    /// COLLISIONS -----------------------------------------------------------------------------------------------------------------------------------------------------------------------------
    @Override
    public Box getCollisionAgainstShape(Entity entity) {
        return entity.boundingBox;
    } /// to można modyfikować
    @Override
    public boolean isCollidable() {return !dead;}
    @Override
    public Box getBoundingBox() {return boundingBox;}
    @Override
    public boolean isPushable()
    {
        return true;
    }

    public void updateEntityCollisionList(){ /// Handling Collisions
        List list = world.getEntities(this, boundingBox.expand(0.2D, 0.0D, 0.2D));
        if(list != null && !list.isEmpty()) {
            for (Object o : list) {
                Entity entity = (Entity) o;
                if (entity != passenger && entity.isPushable()) {
                    handleCollision(entity);
                }
            }
        }
    }

    /// Co robię z entity którego wykryłem w pętli world.getEntities(this, myBox+);
    public void handleCollision(Entity otherEntity){
        // this.passenger, this - nigdy nie wchodzą jako otherEntity.

        if(otherEntity instanceof EntityPassengerSeat seat && seat.mother == this || otherEntity.vehicle instanceof EntityPassengerSeat seat2 && seat2.mother == this){
            return; /// wstępne wykluczenie własnych seats oraz ich pasażerów.
        }
        lastCollidedEntity = otherEntity; // do wyliczeń Kraksy (nagłe zmniejszenie prędkości, potrącenie lub kolizja)

        if(otherEntity instanceof LivingEntity){
            return; /// Tutaj zapogiegam odpalania onCollision w otherEntity (ono odpali onCollision u siebie i przesunie mnie)
        }
        otherEntity.onCollision(this);
    }

    @Override
    public void onCollision(Entity otherEntity) {
        if (!shouldCollideWith(otherEntity)) {return;} /// wykluczenia ogólne
        double deltaX = otherEntity.x - this.x;
        double deltaZ = otherEntity.z - this.z;
        double maxAxisDistance = MathHelper.absMax(deltaX, deltaZ);

        if (maxAxisDistance >= 0.01D) {
            double sqrtDistance = MathHelper.sqrt(maxAxisDistance); // Normalizacja wektora względem pierwiastka z maksymalnej osi (specyfika fizyki MC Beta)
            double pushX = deltaX / sqrtDistance;
            double pushZ = deltaZ / sqrtDistance;

            double distanceMultiplier = 1.0D / sqrtDistance; // Skalowanie siły odpychania (im bliżej środków bytów, tym mocniejsze odbicie, max 1.0)
            if (distanceMultiplier > 1.0D) {
                distanceMultiplier = 1.0D;
            }
            pushX *= distanceMultiplier;
            pushZ *= distanceMultiplier;

            pushX *= 0.05F; // Bazowa siła odpychania i opór pojazdu
            pushZ *= 0.05F;
            pushX *= 1.0F - this.pushSpeedReduction;
            pushZ *= 1.0F - this.pushSpeedReduction;

            if (!(otherEntity instanceof LivingEntity)) { /// Lista kto NIE może przesuwać Pojazdu. np. Gracz nie przesunie Pojazdu
                this.addVelocity(-pushX, 0.0F, -pushZ);
            }
            if (!(otherEntity instanceof SdkVehicle sdkVehicle && sdkVehicle.getTypeE() == VehEnum.TANK)) { /// Lista czego pojazd nie przesunie. czołg niepopychalny.
                otherEntity.addVelocity(pushX, 0.0F, pushZ);
            }
            /// NA TEN MOMENT BRAK LIST - possible future add
        }
    }

    public boolean shouldCollideWith(Entity otherEntity){
        if(otherEntity.vehicle == this || otherEntity instanceof EntityPassengerSeat || otherEntity.vehicle instanceof EntityPassengerSeat){
            return false; /// Aktualnie CAŁKOWITE wykluczenie passSeats (być może będą potrzebne zmiany po wprowadzeniu collisionBoxes - na wzór handleCollision dokładniejszego sprawdzania)
        }else{
            return true;
        }
    }

    /// PASSENGER SEATS --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    public void occupySeatsWithPupils(PlayerEntity player){
        if(numberOfSeats == 0){return;}
        Box searchBox = Box.createCached(x, y, z, x, y, z).expand(16.0D, 4.0D, 16.0D);
        List<WolfEntity> wolves = world.collectEntitiesByClass(WolfEntity.class, searchBox);
        for (WolfEntity entitywolf : wolves) {

            if (entitywolf.isTamed() && !entitywolf.isInSittingPose() && player.name.equals(entitywolf.getOwnerName())) {
                boolean seatFound = false;

                for (int j = 0; j < numberOfSeats; j++) {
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

    public void exitWithPupils(PlayerEntity player){
        if(numberOfSeats == 0){return;}
        int j = 0;
        while(j < numberOfSeats)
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

    /// MOTION API UNIVERSAL --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    public double getSpeedXZ() {
        return Math.sqrt(velocityX * velocityX + velocityZ * velocityZ);
    }

    /// CLIENT REMOTE logic  --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    @Override
    protected void initDataTracker(){
        dataTracker.startTracking(16, (byte) 0); /// onGround
        dataTracker.startTracking(17, 0); /// Fuel
        dataTracker.startTracking(29, 0); /// Health
        // 18: Yaw, Pitch
    }

    @Override
    public boolean syncTrackerAtSpawn() {
        return true;
    }

    @Override
    public void writeToMessage(MessagePacket message) {
        /// String []
        int stringExtraData = message.strings.length; // zawsze 1 - vanilla
        message.strings = Arrays.copyOf(message.strings, stringExtraData + 2); /// + ile dodatkowych danych potrzebuje
        message.strings[stringExtraData] = remoteTypeName;    /// [1] : Name Type (zmapowana)
        String pilotName = "";
        if(passenger instanceof PlayerEntity playerOwner){
            pilotName = playerOwner.name;
        }
        message.strings[stringExtraData + 1] = pilotName;  /// [2] : Pilot/Driver Name (player)

        /// Int []
        int intExtraData = message.ints.length;  // (indeksy 0-4 zajmuje StationAPI) lenght = 5
        message.ints = Arrays.copyOf(message.ints, intExtraData + 3); /// + ile dodatkowych danych potrzebuje
        int passID = 0;
        if(passenger != null){
            passID = passenger.id;
        }
        message.ints[intExtraData] = (passenger != null) ? passenger.id : -1; /// [5] : Pilot/Driver ID (entity)
        message.ints[intExtraData + 1] = engineType; /// [6] : EngineTier
        message.ints[intExtraData + 2] = camoIndex; /// [7] : Camo Index

        if(getTypeE() == VehEnum.TANK || getTypeE() == VehEnum.CANNON){
            /// Float []
            message.floats = new float[2];
            message.floats[0] = gunYaw;
            message.floats[1] = gunPitch;
        }
    }

    /// Data-Tracker getters, setters -----------------
    //TODO popakować do BAJTÓW
    public int getRemoteHealth(){
        return dataTracker.getInt(29);
    }

    public void setRemoteHealth(){
        dataTracker.set(29, health);
    }

    public boolean getRemoteOnGround()
    {
        return (dataTracker.getByte(16) & 1) != 0;
    }

    public void setRemoteOnGround()
    {
        dataTracker.set(16, onGround ? (byte) 1 : (byte) 0);
    }

    public int getRemoteFuel()
    {
        return dataTracker.getInt(17);
    }

    public void setRemoteFuel()
    {
        dataTracker.set(17, vehicleFuel);
    }
    public void setClientYaw(float age)
    {
        dataTracker.set(18, Float.floatToRawIntBits(age));
    }
    public float getClientYaw()
    {
        return Float.intBitsToFloat(dataTracker.getInt(18));
    }

    public void setClientPitch(float age)
    {
        dataTracker.set(19, Float.floatToRawIntBits(age));
    }
    public float getClientPitch()
    {
        return Float.intBitsToFloat(dataTracker.getInt(19));
    }

    /// Remote zmienne do interpolacji --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
    protected double remoteMagicUniversal, remoteDivisorPos, remoteDivisorAngle, remoteInterpX, remoteInterpY, remoteInterpZ, remoteSpeedXZ;
    protected float remoteInterpYaw, remoteInterpPitch;
    protected boolean remoteLastGround;
    protected int remoteAcceleratingForward;

    /// Remote INTERPOLATION --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    public boolean isRemoteVehicleTypeNull(){
        return false;
    }

    public void tickEffects(){}

    public void checkRemotePassExistence(){
        PlayerEntity remotePassP = world.getPlayer(remotePassName);
        if(remotePassP != null){
            remotePassP.setVehicle(this);
        }else{
            Entity remotePassE = ((ClientWorld)world).getEntity(remotePassID);
            if(remotePassE != null){
                remotePassE.setVehicle(this);
            }
        }
    }

    public void calcucateRemoteTrigonometry(){}

    public void remoteTick(){
        if(clientInterpolationSteps == 0 || isRemoteVehicleTypeNull()){return;}

        if(!remoteCheckedPassExistence){
            checkRemotePassExistence();
            remoteCheckedPassExistence = true;
        }

        prevX = x;
        prevY = y;
        prevZ = z;
        prevYaw = yaw;
        prevPitch = pitch;
        remoteLastGround = onGround;

        onGround = getRemoteOnGround();
        vehicleFuel = getRemoteFuel();
        health = getRemoteHealth();
        isFueled = vehicleFuel > 0;
        calcucateRemoteTrigonometry();

        if(mod_Vehicles.ww2Glass.dev_donfig.interp_mode == InterpEnum.HIGH_LATENCY){
            remoteMagicUniversal = 0.5D;
        }else{
            remoteMagicUniversal = 1.5D;
        }

        /// 1. Interpolacja pozycji (X, Y, Z)
        remoteDivisorPos = Math.max(0.5D, clientInterpolationSteps - remoteMagicUniversal);
        remoteDivisorAngle = Math.max(1.0D, clientInterpolationSteps - remoteMagicUniversal);

        remoteInterpX = x + (clientX - x) / (remoteDivisorPos);
        remoteInterpY = y + (clientY - y) / (remoteDivisorPos); // UŻYWAM 2.5D przy (updatePeriod = 2)
        remoteInterpZ = z + (clientZ - z) / (remoteDivisorPos);
        remoteInterpYaw = getClientYaw();
        remoteInterpPitch = 0.0F;

        /// New logic
        velocityX = remoteInterpX - x;
        velocityY = remoteInterpY - y;
        velocityZ = remoteInterpZ - z;

        /// 2. Kierunek jazdy (przód / tył)
        remoteAcceleratingForward = 1;
        remoteSpeedXZ = getSpeedXZ();
        if (remoteSpeedXZ > 0.001D) { ///
            double yawRad = Math.toRadians(yaw);
            double forwardDot = (-Math.cos(yawRad) * velocityX) + (-Math.sin(yawRad) * velocityZ);
            remoteAcceleratingForward = forwardDot >= 0.0D ? 1 : -1;
        }
        /// 3. Pitch
        remoteTickPitch();

        /// 4. Interpolacja obrotu Yaw najkrótszą drogą
        double yawDiff = (remoteInterpYaw - yaw) % 360.0D;
        if (yawDiff > 180.0D) yawDiff -= 360.0D; /// Zamiast pętli while — natychmiastowe zawinięcie różnicy do [-180, 180]
        if (yawDiff < -180.0D) yawDiff += 360.0D;
        yaw += (float) (yawDiff / remoteDivisorAngle);

        setPosition(remoteInterpX, remoteInterpY, remoteInterpZ);
        setRotation(yaw, pitch);

        /// Ochrona interpolacji klatek w OpenGL przed przeskokiem 360°
        while (this.yaw - this.prevYaw < -180.0F) this.prevYaw -= 360.0F;
        while (this.yaw - this.prevYaw >= 180.0F) this.prevYaw += 360.0F;

        clientInterpolationSteps--;
        remoteTickExtra();
        tickEffects();
    }

    public void remoteTickPitch(){
        remoteInterpPitch = getClientPitch();
        pitch += (float) ((remoteInterpPitch - pitch) / remoteDivisorAngle);
    }

    public void remoteTickExtra(){

    }
}
