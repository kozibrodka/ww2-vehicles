package net.kozibrodka.ww2.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kozibrodka.sdk_api.utils.SdkVehicle;
import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.gui.InventoryVehicle;
import net.kozibrodka.ww2.properties.*;
import net.kozibrodka.ww2.utils.WW2Utils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.gui.screen.container.GuiHelper;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.Namespace;


//TODO ta klasa może implementować SDKVehicle... - wtedy Pass seat będzie miało łatwiej. - stopniowo zwiększać udział tej klasy.
public class EntityVehicle extends Entity implements Inventory, SdkVehicle {

    public EntityVehicle(World world) {
        super(world);
        ignoreFrustumCull = true;
        blocksSameBlockSpawning = true;
    }

    /// Universal Data
    public int health; //todo nie uzywam jeszcze
    public int engineType;

    /// Gui stuff
    public VehicleData guiData;
    public int vehicleFuel;
    public ItemStack[] cargoItems;
    public int inventorySize;
    ///
    public int slots_Fuel = 0;
    public int slots_FirstCargo = 1;
    public int slots_FirstBullet;
    public int slots_FirstShell;
    public int slots_Last;

    /// INIT DATA ------------------------------------------------------------------------------------------------------------------------------
    public void setDataFromTruck(TruckType truckType){
        guiData = new VehicleData(truckType.longName, truckType.numCargoSlots, truckType.numBulletSlots, truckType.numShellSlots, truckType.vehicleFuelAdd, VehEnum.TRUCK);
        slots_FirstBullet = guiData.numCargoSlots + 1;
        slots_FirstShell = guiData.numCargoSlots + guiData.numBulletSlots + 1;
        slots_Last = guiData.numCargoSlots + guiData.numBulletSlots + guiData.numShellSlots + 1;
        inventorySize = slots_Last;
    }

    public void setDataFromTank(TankType tankType){
        guiData = new VehicleData(tankType.longName, tankType.numCargoSlots, tankType.numBulletSlots, tankType.numShellSlots, tankType.vehicleFuelAdd, VehEnum.TANK);
        slots_FirstBullet = guiData.numCargoSlots + 1;
        slots_FirstShell = guiData.numCargoSlots + guiData.numBulletSlots + 1;
        slots_Last = guiData.numCargoSlots + guiData.numBulletSlots + guiData.numShellSlots + 1;
        inventorySize = slots_Last;
    }

    public void setDataFromCannon(CannonType cannonType){
        guiData = new VehicleData(cannonType.longName, cannonType.numCargoSlots, cannonType.numBulletSlots, cannonType.numShellSlots, 1, VehEnum.CANNON);
        slots_FirstBullet = guiData.numCargoSlots + 1;
        slots_FirstShell = guiData.numCargoSlots + guiData.numBulletSlots + 1;
        slots_Last = guiData.numCargoSlots + guiData.numBulletSlots + guiData.numShellSlots + 1;
        inventorySize = slots_Last;
    }

    public void setDataFromPlane(PlaneTypeNew planeType){
        guiData = new VehicleData(planeType.longName, Math.max(planeType.numCargoSlots, planeType.numRocketSlots), planeType.numBulletSlots, planeType.numBombSlots, planeType.planeFuelAdd, VehEnum.PLANE, planeType.numRocketSlots > 0);
        slots_FirstBullet = guiData.numCargoSlots + 1;
        slots_FirstShell = guiData.numCargoSlots + guiData.numBulletSlots + 1;
        slots_Last = guiData.numCargoSlots + guiData.numBulletSlots + guiData.numShellSlots + 1;
        inventorySize = slots_Last;
    }
    /// INVENTORY ------------------------------------------------------------------------------------------------------------------------------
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

    @Override
    public ItemStack removeStack(int i, int j)
    {
        if(cargoItems[i] != null)
        {
            if(cargoItems[i].count <= j)
            {
                ItemStack itemstack = cargoItems[i];
                cargoItems[i] = null;
                checkAmmoPresence();
                return itemstack;
            }
            ItemStack itemstack1 = cargoItems[i].split(j);
            if(cargoItems[i].count == 0)
            {
                cargoItems[i] = null;
            }
            return itemstack1;
        } else
        {
            return null;
        }
    }

    @Override
    public void setStack(int i, ItemStack itemstack)
    {
        cargoItems[i] = itemstack;
        if(itemstack != null && itemstack.count > getMaxCountPerStack())
        {
            itemstack.count = getMaxCountPerStack();
        }
        if(itemstack != null && itemstack.itemId == 263 && i == 0 && passenger != null && (passenger instanceof PlayerEntity))
        {
//            ((PlayerBase)passenger).increaseStat(mod_Planes.startPlane, 1); //TODO: achievementsy - overrite setStack dla poszczególnych, daj super() i dodaj kod achievementa
        }
        if(itemstack != null && !world.isRemote){
            checkAmmoPresence();
        }
    }

    public void checkAmmoPresence(){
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
        return entityplayer.getSquaredDistance(x, y, z) <= 64D;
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
        int r8 = 2;
        float f8 = 1.5F;

        String engineString = "A";
        String[] recipeCharList = WW2Utils.recipeCharList_vehicle;
        if(getTypeE() == VehEnum.PLANE){
            engineString = "E";
            recipeCharList = WW2Utils.recipeCharList_plane;
        }

        int index = 0;
        for(String znak : recipeCharList){
            int ilosc = WW2Utils.countCharInRecipeList(recipelist, znak.charAt(0));
            for (int i = 0; i < ilosc; i++) {
                if(String.valueOf(znak.charAt(0)).equals(engineString)){ /// ENGINE exception
                    dropItem(new ItemStack(WW2Utils.engines[engineType-1].getItem().id,1,0), 1.5F);
                }else{
                    dropItem(new ItemStack(recipeItem[index].getItem().id, 1, recipeItem[index].getDamage()), 1.5F);
                }
            }
            index++;
        }
    }

    /// CLIENT INTERPOLATION ------------------------------------------------------------------------------------------------------------------------------
    @Environment(EnvType.CLIENT)
    protected int clientInterpolationSteps;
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
    protected boolean lastOnClientGround;

    @Override
    @Environment(EnvType.CLIENT)
    public void setPositionAndAnglesAvoidEntities(double x, double y, double z, float pitch, float yaw, int interpolationSteps) {
        clientX = x;
        clientY = y;
        clientZ = z;
        clientYaw = pitch;
        clientPitch = yaw;
        clientInterpolationSteps = interpolationSteps + 1;
    }

    @Override
    @Environment(EnvType.CLIENT)
    public void setVelocityClient(double x, double y, double z) {
        clientVelocityX = x;
        clientVelocityY = y;
        clientVelocityZ = z;
    }
    /// SDK INTERFACE ------------------------------------------------------------------------------------------------------------------------------
    boolean clientFORWARD = false;
    boolean clientBACK = false;
    boolean clientLEFT= false;
    boolean clientRIGHT= false;
    boolean clientUP= false;
    boolean clientDOWN= false;
    boolean clientFIRE= false;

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
    public void reloadKey() {}

    @Override
    public void exitKey(PlayerEntity playerEntity) {}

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

    /// NBT DATA  ------------------------------------------------------------------------------------------------------------------------------
    @Override
    protected void initDataTracker() {}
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


    /// OTHER ------------------------------------------------------------------------------------------------------------------------------

    public void dropVehicleItemAndDissapear(){}

}
