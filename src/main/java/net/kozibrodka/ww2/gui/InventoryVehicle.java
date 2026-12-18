package net.kozibrodka.ww2.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.entity.EntityTank;
import net.kozibrodka.ww2.entity.EntityVehicle;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerListener;
import net.minecraft.screen.slot.Slot;

public class InventoryVehicle extends ScreenHandler
{

    public InventoryVehicle(Inventory iinventory, EntityVehicle entityvehicle)
    {
        vehicle = entityvehicle;
        if(vehicle.guiData.vehicleE != VehEnum.CANNON) {
//            addSlot(new Slot(entityvehicle, 0, 8, 53)); /// nie dodaje slota na paliwo dla Cannons
            addSlot(new SlotVehicle(entityvehicle, 0, 8, 53, vehicle.getTypeE(), SlotEnum.FUEL)); /// nie dodaje slota na paliwo dla Cannons
        }
        int i = 1;
        for(int j = 0; j < vehicle.guiData.numCargoSlots; j++)
        {
//            addSlot(new Slot(entityvehicle, i, 80 + j * 18, 18)); /// dodawanie SLOTÓW cargo
            addSlot(new SlotVehicle(entityvehicle, i, 80 + j * 18, 18, vehicle.getTypeE(), SlotEnum.CARGO)); /// dodawanie slotów cargo
            i++;
        }

        for(int k = 0; k < vehicle.guiData.numBulletSlots; k++)
        {
//            addSlot(new SlotBullets(entityvehicle, i, 80 + k * 18, 36)); /// dodawanie slotów bullets
            addSlot(new SlotVehicle(entityvehicle, i, 80 + k * 18, 36, vehicle.getTypeE(), SlotEnum.BULLET)); /// dodawanie slotów bullets
            i++;
        }

        for(int l = 0; l < vehicle.guiData.numShellSlots; l++)
        {
//            addSlot(new SlotShells(entityvehicle, i, 80 + l * 18, 54)); /// dodawanie slotów bombs
            addSlot(new SlotVehicle(entityvehicle, i, 80 + l * 18, 54, vehicle.getTypeE(), SlotEnum.BOMB)); /// dodawanie slotów bombs
            i++;
        }

        for(int i1 = 0; i1 < 3; i1++)
        {
            for(int k1 = 0; k1 < 9; k1++)
            {
                addSlot(new Slot(iinventory, k1 + i1 * 9 + 9, 8 + k1 * 18, 84 + i1 * 18)); /// dodawanie inventory gracza
            }

        }

        for(int j1 = 0; j1 < 9; j1++)
        {
            addSlot(new Slot(iinventory, j1, 8 + j1 * 18, 142)); /// dodawanie hotbar slots gracza
        }

    }

    @Override
    public boolean canUse(PlayerEntity entityplayer)
    {
        return vehicle.canPlayerUse(entityplayer);
    }

    private final EntityVehicle vehicle;

    /// Tutaj kwestia - Pojazd sychronizuje te dane sam z siebie bo addFuel - zawarte w vehicleType.
    /// samo FUel jest dataTrackerze - bo klient musi wiedzieć czy może ograć głos silnika.

//    private int animalFuel;
////    private int fuelDuration;
//
//    @Environment(EnvType.SERVER)
//    @Override
//    public void addListener(ScreenHandlerListener listener) {
//        super.addListener(listener);
//        listener.onPropertyUpdate(this, 0, vehicle.vehicleFuel);
////        listener.onPropertyUpdate(this, 1, vehicle.automobile.vehicleFuelAdd);
//    }
//
//    @Override
//    public void sendContentUpdates() {
//        super.sendContentUpdates();
//
//        for (Object listener : listeners) {
//            ScreenHandlerListener shl = (ScreenHandlerListener) listener;
//            if (this.animalFuel != vehicle.vehicleFuel) shl.onPropertyUpdate(this, 0, vehicle.vehicleFuel);
////            if (this.fuelDuration != vehicle.automobile.vehicleFuelAdd) shl.onPropertyUpdate(this, 1, vehicle.automobile.vehicleFuelAdd);
//        }
//
//        this.animalFuel = vehicle.vehicleFuel;
////        this.fuelDuration = vehicle.automobile.vehicleFuelAdd;
//    }
//
//    @Environment(EnvType.CLIENT)
//    @Override
//    public void setProperty(int id, int value) {
//        if (id == 0) vehicle.vehicleFuel = value;
////        if (id == 1) vehicle.automobile.vehicleFuelAdd = value;
//    }
}
