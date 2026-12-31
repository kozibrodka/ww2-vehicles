package net.kozibrodka.ww2.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kozibrodka.sdk_api.particle.SdkParticleFactory;
import net.kozibrodka.sdk_api.utils.*;
import net.kozibrodka.ww2.events.glasscfg.enums.InterpEnum;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.gui.InventoryVehicle;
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
import net.modificationstation.stationapi.api.server.entity.EntitySpawnDataProvider;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.Namespace;
import net.modificationstation.stationapi.api.util.math.Vec3d;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static net.modificationstation.stationapi.api.util.math.MathHelper.clamp;

public abstract class EntityVehicle extends Entity implements Inventory, SdkVehicle, EntitySpawnDataProvider {

    public EntityVehicle(World world) {
        super(world);
        ignoreFrustumCull = true;
        blocksSameBlockSpawning = true;
    }

    public EntityVehicle(World world, double d, double d1, double d2)
    {
        this(world);
        setPosition(d, d1 + (double)standingEyeHeight, d2); /// i tak zero na tym etapie (standingEyeHeight)
        prevX = d;
        prevY = d1;
        prevZ = d2;
    }

    /// Universal Data
    public int health; //todo nie uzywam jeszcze
    public int engineType;
    public int camoIndex;
    public String keysPassword = "";
    /// Common Data
    public float rotationRoll;
    public float prevRotationRoll;
    public float gunYaw;
    public float gunPitch;
    public Entity lastCollidedEntity;
    public int numberOfSeats = 0;
    public EntityPassengerSeat[] seats;
    public boolean isFueled;
    public boolean lastOnGround;
    public double prevMotionX;
    public double prevMotionY;
    public double prevMotionZ;
    public short numberOfCamos;
    /// Render
    public float renderPivotY;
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
        cargoItems = new ItemStack[inventorySize];
        numberOfSeats = truckType.numPassengers;
        renderPivotY = truckType.renderPivotY;
        remoteTypeName = truckType.name;
        numberOfCamos = truckType.numCamos;
    }

    public void setDataFromTank(LandVehicleType tankType){
        guiData = new VehicleData(tankType.longName, tankType.numCargoSlots, tankType.numBulletSlots, tankType.numShellSlots, tankType.vehicleFuelAdd, VehEnum.TANK);
        slots_FirstBullet = guiData.numCargoSlots + 1;
        slots_FirstShell = guiData.numCargoSlots + guiData.numBulletSlots + 1;
        slots_Last = guiData.numCargoSlots + guiData.numBulletSlots + guiData.numShellSlots + 1;
        inventorySize = slots_Last;
        cargoItems = new ItemStack[inventorySize];
//        numberOfSeats = tankType.numPassengers;
        renderPivotY = tankType.renderPivotY;
        remoteTypeName = tankType.name;
        numberOfCamos = tankType.numCamos;
    }

    public void setDataFromCannon(CannonType cannonType){
        guiData = new VehicleData(cannonType.longName, cannonType.numCargoSlots, cannonType.numBulletSlots, cannonType.numShellSlots, 1, VehEnum.CANNON);
        slots_FirstBullet = guiData.numCargoSlots + 1;
        slots_FirstShell = guiData.numCargoSlots + guiData.numBulletSlots + 1;
        slots_Last = guiData.numCargoSlots + guiData.numBulletSlots + guiData.numShellSlots + 1;
        inventorySize = slots_Last;
        cargoItems = new ItemStack[inventorySize];
        renderPivotY = cannonType.renderPivotY;
        remoteTypeName = cannonType.name;
        numberOfCamos = cannonType.numCamos;
    }

    public void setDataFromPlane(PlaneTypeNew planeType){
        guiData = new VehicleData(planeType.longName, Math.max(planeType.numCargoSlots, planeType.numRocketSlots), planeType.numBulletSlots, planeType.numBombSlots, planeType.planeFuelAdd, VehEnum.PLANE, planeType.numRocketSlots > 0);
        slots_FirstBullet = guiData.numCargoSlots + 1;
        slots_FirstShell = guiData.numCargoSlots + guiData.numBulletSlots + 1;
        slots_Last = guiData.numCargoSlots + guiData.numBulletSlots + guiData.numShellSlots + 1;
        inventorySize = slots_Last;
        cargoItems = new ItemStack[inventorySize];
        numberOfSeats = planeType.numPassengers;
        renderPivotY = planeType.renderPivotY;
        remoteTypeName = planeType.name;
        numberOfCamos = planeType.numCamos;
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
//            System.out.println("usuwam Stack");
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
    protected boolean holdServerY = false;
    protected double cachedServerY;

    @Override
    @Environment(EnvType.CLIENT)
    public void setPositionAndAnglesAvoidEntities(double x, double y, double z, float pitch, float yaw, int interpolationSteps) {
        if(holdServerY && cachedServerY != y){
            holdServerY = false;
        }
        clientX = x;
        clientZ = z;

        if (onGround) {
            double minY = y - standingEyeHeight;
            double nearestStep = Math.round(minY * 16.0D) / 16.0D; /// Dokładność do 1/16 bloku (nawet na śniegu będzie stać ok)
            double diff = nearestStep - minY;
            if (diff > 0.0D && diff <= 0.032D) {
                clientY = nearestStep + standingEyeHeight;
            } else {
                clientY = y;
            }
        } else if(!holdServerY){
            clientY = y;
        }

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
        if(playerEntity == passenger){
            passenger.setVehicle(this);
        }
        broadcastEventExit();
        exitWithPupils(playerEntity);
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
    public void emergencyKey(PlayerEntity playerEntity) {
        if(mod_Vehicles.DEV_ENV){
            System.out.println("emergency");
        }
    }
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
        nbt.putShort("Health", (short) health);
        nbt.putByte("Engine", (byte) engineType);
        nbt.putShort("Fuel", (short) vehicleFuel);
        nbt.putByte("Camo", (byte) camoIndex);
        nbt.putString("Password", keysPassword);
    }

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
        health = nbt.getShort("Health");
        vehicleFuel = nbt.getShort("Fuel");
        engineType = nbt.getByte("Engine");
        camoIndex = nbt.getByte("Camo");
        keysPassword = nbt.getString("Password");
    }

    /// INTERACT ,  HEAL  ----------------------------------------------------------------------------------------------------------------------------------------------------------------

    //    public boolean shouldRenderAtDistance(double d) {
//        return true;
//    } //todo?

    public abstract void dropVehicleItemAndDissapear();

    public void checkAmmoBeforeBeingMounted() { /// for Ammo checks
        //TODO imo wysyła jedynie przy świeżej ARMACIE, jak zapamiętała swój nabój to nie wyśle!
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
            SdkMountTool.broadcastEntityMounted(this, entityplayer);
        }
        return true;
    }

    @Override
    public float getEyeHeight()
    {
//        return this.renderPivotY; /// środek ciężkości modelu   PIERDOLI MI DEBUG...
        return 0.0F;
    }

    public void checkForDeadPassenger(){
        if(passenger != null && (passenger.dead || !passenger.isAlive()))
        {
            clientFIRE = false;
            passenger = null;
            broadcastEventExit();
        }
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
        broadcastEventHurt();
        if(mod_Vehicles.DEV_ENV && mod_Vehicles.ww2Glass.dev_donfig.debugDamageInfo){
            System.out.println(getTypeE() + " DAMAGED from: " + attacker + " DMG: " + finalDamage);
        }

        if (health <= 0) {
            killVehicle();
            broadcastEventExplode();
        }
        return true;
    }

    public void performHurtAnimation(int damage){}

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
        explosion.setFireChance(fireLuck);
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

    public void spawnParticles(String particleName, int count, boolean randomVelocity) {
        for (int i = 0; i < count; i++) {
            double px = this.x + (random.nextDouble() - 0.5D) * (double) this.width * 1.5D;
            double py = this.boundingBox.minY + random.nextDouble() * (double) this.height;
            double pz = this.z + (random.nextDouble() - 0.5D) * (double) this.width;
            double vx = randomVelocity ? random.nextDouble() - 0.5D : 0.0D;
            double vy = randomVelocity ? random.nextDouble() - 0.5D : 0.0D;
            double vz = randomVelocity ? random.nextDouble() - 0.5D : 0.0D;
            SdkParticleFactory.addVanillaParticle(world, particleName, px, py, pz, vx, vy, vz);
        }
    }

    public void spawnParticlesSetVelo(String particleName, int count, double vx, double vy, double vz) {
        for (int i = 0; i < count; i++) {
            double px = this.x + (random.nextDouble() - 0.5D) * (double) this.width * 1.5D;
            double py = this.boundingBox.minY + random.nextDouble() * (double) this.height;
            double pz = this.z + (random.nextDouble() - 0.5D) * (double) this.width;
            SdkParticleFactory.addVanillaParticle(world, particleName, px, py, pz, vx, vy, vz);
        }
    }

    /// ENUM AMMO LOGIC -----------------------------------------------------------------------------------------------------------------------------------------------------------------

    public abstract void checkAmmoPresence(); //TODO remove abstract

    public abstract int getAmmoID(Enum<?> type);

    public boolean doesAmmoFitVehicle(Enum<?> type){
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

    /// TRIGONOMETRY , MODEL POINTS -----------------------------------------------------------------------------------------------------------------------------------------------------------------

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
        /// 1. Przesunięcie wejściowego modelY (liczonego od minY) względem osi obrotu modelu
        double localY = modelY - renderPivotY;

        /// 2. Obrót ROLL (wokół lokalnej osi X - przechylenie na skrzydła)
        double dY = localY * cosR - modelZ * sinR;
        double dZ = localY * sinR + modelZ * cosR;

        /// 3. Obrót PITCH (wokół lokalnej osi Z - dziób góra/dół)
        double afterPitchX = modelX * cosP - dY * sinP;
        double afterPitchY = modelX * sinP + dY * cosP;

        /// 4. Obrót YAW (wokół globalnej osi Y - kurs lewo/prawo) + powrót z pivotu do świata
        double worldX = this.x + afterPitchX * cosY + dZ * sinY;
        double worldY = boundingBox.minY + renderPivotY + afterPitchY;
        double worldZ = this.z - afterPitchX * sinY + dZ * cosY;

        return new Vec3d(worldX, worldY, worldZ);
    }


    public Vec3d getModelPoint(double modelX, double modelY, double modelZ) {
        /// 1. Przesunięcie wejściowego modelY (liczonego od minY) względem osi obrotu modelu
        double localY = modelY - renderPivotY;

        /// 1. Obrót PITCH (wokół lokalnej osi Z - dziób góra/dół)
        double afterPitchX = modelX * cosP - localY * sinP;
        double afterPitchY = modelX * sinP + localY * cosP;

        /// 2. Obrót YAW (wokół globalnej osi Y - kurs lewo/prawo) + powrót z pivotu do świata
        double worldX = this.x + afterPitchX * cosY + modelZ * sinY;
        double worldY = boundingBox.minY + renderPivotY  + afterPitchY;
        double worldZ = this.z - afterPitchX * sinY + modelZ * cosY;

        return new Vec3d(worldX, worldY, worldZ);
    }

    public Vec3d getModelPointTurret(double modelX, double modelY, double modelZ) {
        /// 1. Przesunięcie wejściowego modelY (liczonego od minY) względem osi obrotu modelu
        double localY = modelY - renderPivotY;

        /// 1. Obrót z wieżyczką (gunYaw)
        double sX1 = modelX * cosGY - modelZ * sinGY;
        double sZ1 = modelX * sinGY + modelZ * cosGY;

        /// 2. Pochylenie z kadłubem (pitch) względem pivotu modelu
        double sX2 = sX1 * cosP - localY * sinP;
        double sY2 = sX1 * sinP + localY * cosP;

        /// 3. Obrót z kadłubem czołgu (yaw) + powrót z pivotu do świata
        double worldX = this.x + sX2 * cosY + sZ1 * sinY;
        double worldY = boundingBox.minY + renderPivotY + sY2;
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

    @Override
    public double getPassengerRidingHeight() {
        if(passenger instanceof PlayerEntity){
            return 0.5D; /// bo chuj głupi nadpisuje getStandingEyeHeight()
        }else{
            return 0.0D;
        }
    }

    public void notatka(){};
    /**
     * dzięki obecnej logice (DECELOWA pod ["§dDebug REAL PASSENGER POSITION (gdyby model się obracał)"]:
     * Pasażer Vehicle przy playerYoffSet == 0 : Zawsze pass.box.minY == vehicle.box.minY
     * relativeY = 0: zarówno passSear i entityOnPassSear : box.minY == vehicle.box.minY
     * Pasażer PassSeat jeżeli nie zastosowane zostanie dodatkowe (getPassengerRidingHeight albo inna zmienna) też zawsze: Zawsze passEntity.box.minY == passSeat.box.minY
     * czyli passData.relativeY ustawia w [cm] odległość box.minY (pasażera i passSeatEntity) od mother.minY (czyli od "ziemi")
     * mogę bezkarnie ustawić passSearData.width/height dla każdego osobnego siedziska
     */

    /**
     * Obecna logika:
     * Obracam punkt oczu gracza. - Same oczy są tam gdzie powinny, za to ciało przy akrobacjach wylatuje z kabiny kompletnie.
     * Gdy pojazd stoi w miejscu na ziemi nadal:  passPlayer.box.minY == vehicle.box.minY, dla  playerYoffSet == 0
     * Ogólnie dla stacjonarnego pojazdu plOffSetsXYZ : działają tak samo
     */

    // OLD MODEL POINT METHODS (dla obliczania od this.Y - stary system

//    public Vec3d getModelPointRoll_OLD(double modelX, double modelY, double modelZ) { /// dla liczenia od Y (nie od box.minY)
//    /// 1. Obrót ROLL (wokół lokalnej osi X - przechylenie na skrzydła)
//        double dY = modelY * cosR - modelZ * sinR;
//        double dZ = modelY * sinR + modelZ * cosR;
//
//        /// 2. Obrót PITCH (wokół lokalnej osi Z - dziób góra/dół)
//        double afterPitchX = modelX * cosP - dY * sinP;
//        double afterPitchY = modelX * sinP + dY * cosP;
//
//        /// 3. Obrót YAW (wokół globalnej osi Y - kurs lewo/prawo)
//        double worldX = this.x + afterPitchX * cosY + dZ * sinY;
//        double worldY = this.y + afterPitchY;
//        double worldZ = this.z - afterPitchX * sinY + dZ * cosY;
//
//        return new Vec3d(worldX, worldY, worldZ);
//    }

//    public Vec3d getModelPoint_OLD(double modelX, double modelY, double modelZ) {
//        /// 1. Obrót PITCH (wokół lokalnej osi Z - dziób góra/dół)
//        double afterPitchX = modelX * cosP - modelY * sinP;
//        double afterPitchY = modelX * sinP + modelY * cosP;
//
//        /// 2. Obrót YAW (wokół globalnej osi Y - kurs lewo/prawo)
//        double worldX = this.x + afterPitchX * cosY + modelZ * sinY;
//        double worldY = boundingBox.minY + afterPitchY;
//        double worldZ = this.z - afterPitchX * sinY + modelZ * cosY;
//
//        return new Vec3d(worldX, worldY, worldZ);
//    }

//    public Vec3d getModelPointTurret_OLD(double modelX, double modelY, double modelZ) {
//        /// 1. Obrót z wieżyczką (gunYaw)
//        double sX1 = modelX * cosGY - modelZ * sinGY;
//        double sZ1 = modelX * sinGY + modelZ * cosGY;
//
//        /// 2. Pochylenie z kadłubem (pitch)
//        double sX2 = sX1 * cosP - modelY * sinP;
//        double sY2 = sX1 * sinP + modelY * cosP;
//
//        /// 3. Obrót z kadłubem czołgu (yaw)
//        double worldX = this.x + sX2 * cosY + sZ1 * sinY;
//        double worldY = boundingBox.minY + sY2;
//        double worldZ = this.z - sX2 * sinY + sZ1 * cosY;
//
//        return new Vec3d(worldX, worldY, worldZ);
//    }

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
                        SdkMountTool.broadcastEntityMounted(seats[j], entitywolf);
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

    public double getPrevSpeedXZ() {
        return Math.sqrt(prevMotionX * prevMotionX + prevMotionZ * prevMotionZ);
    }

    /// CLIENT REMOTE logic  --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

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

    /// Data-Tracker getters, setters ---------------------------------------------------------------------------------------------------------------------------------------------------------

    @Override
    protected void initDataTracker(){
        dataTracker.startTracking(16, 0); /// onGround, Health, Fuel
        dataTracker.startTracking(17, 0); /// Yaw, Pitch
//        dataTracker.startTracking(18, 0); /// GunnerYaw/Roll, GunnerPitch
//        dataTracker.startTracking(19, 0); /// wheelsYaw, FlapsYaw, FlapsPitchLeft, FlapsPitchRight
    }

    public void tickDataTracking(){
        packRemoteHealthFuelGround();
        dataTracker.set(17, packRemoteFullAngles(yaw, pitch));
//        dataTracker.set(18, packRemoteFullAngles(passenger.yaw, passenger.pitch));
//        dataTracker.set(18, packRemoteFullAngles(rotationRoll, 0));
//        dataTracker.set(19, packRemoteNarrowAngles(0, 0, 0, 0));
    }

    @Override
    public boolean syncTrackerAtSpawn() {
        return true;
    }

    public void packRemoteHealthFuelGround(){
        int packetHFG = ((clamp(health, 0, 32767) & 0x7FFF) << 17) /// 15 bitów
                | ((clamp(vehicleFuel, 0, 32767) & 0x7FFF) << 2) /// 15 bitów
                |  ((clamp(onGround ? 1:0, 0, 1) & 0x1) << 1); /// 1 bit
        dataTracker.set(16, packetHFG);
    }

    public static int packRemoteNarrowAngles(float wheels_yaw, float flaps_yaw, float flaps_pitchL, float flaps_pitchR) { /// 4 kąty w jeden int (32 bity) [-15,15] zakres
        return (packAngle8Bits(wheels_yaw) << 24)
                | (packAngle8Bits(flaps_yaw) << 16)
                | (packAngle8Bits(flaps_pitchL) << 8)
                |  (packAngle8Bits(flaps_pitchR));
    }

    public static int packRemoteFullAngles(float angle1, float angle2){ /// 2 kąty w jeden int [0, 360] zakres
        return (packAngle16Bits(angle1) << 16) | (packAngle16Bits(angle2));
    }

    public static int packRemateFullAndNarrowAngles(float angle360, float angle30) {
        int packed360 = packAngle16Bits(angle360); /// full (0..65535)
        int packed30 = packAngle8BitsZero(angle30); /// [0, 30]

        return (packed360 << 16) | packed30;
    }

    protected int getRemoteHealth() {
        return (dataTracker.getInt(16) >>> 17) & 0x7FFF;
    }

    protected int getRemoteFuel() {
        return (dataTracker.getInt(16) >>> 2) & 0x7FFF;
    }

    protected boolean getRemoteOnGround() {
        return ((dataTracker.getInt(16) >>> 1) & 0x1) == 1;
    }

    private static final float ANGLE_MIN = -15.0F;
    private static final float ANGLE_MAX = 15.0F;
    private static final int ANGLE_STEPS = 254;

    private static int packAngle8Bits(float angle) { /// Konwersja 1 kąta [-15, 15] -> 8 bitów (0..254)
        float clamped = Math.max(ANGLE_MIN, Math.min(ANGLE_MAX, angle));
        return Math.round(((clamped - ANGLE_MIN) / (ANGLE_MAX - ANGLE_MIN)) * ANGLE_STEPS) & 0xFF;
    }

    private static float unpackAngle8Bits(int packedByte) { /// Konwersja 8 bitów (0..254) -> kąt [-15, 15]
        int val = Math.min(ANGLE_STEPS, packedByte & 0xFF);
        return ANGLE_MIN + (val / (float) ANGLE_STEPS) * (ANGLE_MAX - ANGLE_MIN);
    }

    private static int packAngle8BitsZero(float angle) { /// Konwersja 1 kąta [0, 30] -> 8 bitów (0..254)
        float clamped30 = Math.max(0.0F, Math.min(30.0F, angle));
        return Math.round((clamped30 / 30.0F) * 65535.0F) & 0xFFFF;
    }

    protected float unpackAngle8BitsZero(int packedByte) { /// [0, 30]
        int packed30 = packedByte & 0xFFFF;
        return (packed30 / 65535.0F) * 30.0F;
    }

    private static int packAngle16Bits(float angle) { /// pakowanie kąta na 16 bitów -> zawsze w [0, 360]
        float normalized = ((angle % 360.0F) + 360.0F) % 360.0F;
        return Math.round((normalized / 360.0F) * 65535.0F) & 0xFFFF;
    }

    private static float unpackAngle16Bits(int packedShort) { /// konwersja 16 bitów [0..65535] -> kąt [0, 360]
        return ((packedShort & 0xFFFF) / 65535.0F) * 360.0F;
    }

    private static float unpackAngle16BitsMinus(int packedShort) { /// konwersja 16 bitów [0..65535] -> kąt [-180, 180]
        float angle = unpackAngle16Bits(packedShort);
        return (angle >= 180.0F) ? (angle - 360.0F) : angle;
    }

    protected float getRemoteYaw(){
        return unpackAngle16Bits(dataTracker.getInt(17) >>> 16);
    }

    protected float getRemotePitch(){
        return unpackAngle16BitsMinus(dataTracker.getInt(17));
    }

    protected float getRemoteGunnerYaw(){
        return unpackAngle16Bits(dataTracker.getInt(18) >>> 16);
    }

    protected float getRemoteRoll(){
        return unpackAngle16BitsMinus(dataTracker.getInt(18) >>> 16);
    }

    protected float getRemotePropellerSpeed(){
        return unpackAngle8BitsZero(dataTracker.getInt(18));
    }

    protected float getRemoteGunnerPitch(){
        return unpackAngle16BitsMinus(dataTracker.getInt(18));
    }

    protected float getRemoteWheelsYaw(){
        return unpackAngle8Bits(dataTracker.getInt(19) >>> 24);
    }

    protected float getRemoteFlapsYaw(){
        return unpackAngle8Bits(dataTracker.getInt(19) >>> 16);
    }

    protected float getRemoteFlapsPitchLeft(){
        return unpackAngle8Bits(dataTracker.getInt(19) >>> 8);
    }

    protected float getRemoteFlapsPitchRight(){
        return unpackAngle8Bits(dataTracker.getInt(19));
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

    public void checkRemotePassExistenceAndSnapY(){ /// Odpalane tylko w 1 ticku remote
        PlayerEntity remotePassP = world.getPlayer(remotePassName);
        if(remotePassP != null){
            remotePassP.setVehicle(this);
        }else{
            Entity remotePassE = ((ClientWorld)world).getEntity(remotePassID);
            if(remotePassE != null){
                remotePassE.setVehicle(this);
            }
        }
        /// Snap odpalam zawsze bo przy przelogowaniu onRemoteGround w pierwszym ticku jest jeszcze false
        double minY = y - standingEyeHeight;
        double nearestStep = Math.round(minY * 16.0D) / 16.0D;
        double diff = nearestStep - minY;
        if (diff > 0.0D && diff <= 0.032D) {
              clientY = nearestStep + standingEyeHeight;
              holdServerY = true;
              cachedServerY = y; /// ta niepoprawna wartość
        }
    }

    public void calcucateRemoteTrigonometry(){}

    public void remoteTick(){
        if(clientInterpolationSteps == 0 || isRemoteVehicleTypeNull()){return;}

        if(!remoteCheckedPassExistence){
            checkRemotePassExistenceAndSnapY();
            remoteCheckedPassExistence = true;
        }

        prevX = x;
        prevY = y;
        prevZ = z;
        prevYaw = yaw;
        prevPitch = pitch;
        prevRotationRoll = rotationRoll;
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
        remoteInterpYaw = getRemoteYaw();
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
        /// to samo dla Roll
        while (this.rotationRoll - this.prevRotationRoll < -180.0F) this.prevRotationRoll -= 360.0F;
        while (this.rotationRoll - this.prevRotationRoll >= 180.0F) this.prevRotationRoll += 360.0F;

        clientInterpolationSteps--;
        remoteTickExtra();
        tickEffects();
    }

    public void remoteTickPitch(){
        remoteInterpPitch = getRemotePitch();
        pitch += (float) ((remoteInterpPitch - pitch) / remoteDivisorAngle);
    }

    public void remoteTickExtra(){

    }

    /// BROADCAST ENTITY EVENTS --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    @Override
    @Environment(EnvType.CLIENT)
    public void processServerEntityStatus(byte status) {
        if (status == 4) { /// EXIT
            passenger = null;
        } else if (status == 5){ /// EXPLOSION
            createVehicleExplosion();
        } else if (status == 6){ /// HURT SOUND
            world.playSound(this, "ww2:mechhurt", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        } else if (status == 7){ /// HEAL SOUND 1
            System.out.println("incomming_heal1");
        } else if (status == 8){ /// HEAL SOUND 2
            System.out.println("incomming_heal2");
        } else if (status == 9){ /// HEAL SOUND 3
            System.out.println("incomming_heal3");
        } else if (status <= -10 && status >= -127){
            camoIndex = (-status) - 10;
        } else {
            super.processServerEntityStatus(status);
        }
        /// od 10 niech same klasy sobie obsługują
    }

    public void broadcastEventExit(){
        world.broadcastEntityEvent(this, (byte)4);
    }

    public void broadcastEventExplode(){
        world.broadcastEntityEvent(this, (byte)5);
    }

    public void broadcastEventHurt(){
        world.playSound(this, "ww2:mechhurt", 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
        world.broadcastEntityEvent(this, (byte)6);
    }

    public void broadcastEventCamoChange(short index){
        world.broadcastEntityEvent(this, (byte)(-10 - index));
    }

    public boolean isCamoInsideRange(short index){
        return index < numberOfCamos;
    }

    public void setVehicleCamo(short index){
        camoIndex = index;
        broadcastEventCamoChange(index);
    }

    public abstract void broadcastEventReload(Enum<?> type);

    public abstract void broadcastEventAmmoChange(Enum<?> type, int ammoOrdinal);

}
