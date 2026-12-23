package net.kozibrodka.ww2.gui;

import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.utils.WW2Utils;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

public class SlotVehicle extends Slot {
    public SlotVehicle(Inventory inventory, int index, int x, int y, VehEnum vehEnum, SlotEnum slotEnum) {
        super(inventory, index, x, y);
        vehicleE = vehEnum;
        slotE = slotEnum;
    }

    @Override
    public boolean canInsert(ItemStack itemstack)
    {
        int itemID = itemstack.getItem().id;
        switch (slotE){

            case FUEL ->
            {
               if(vehicleE == VehEnum.PLANE){
                   return itemID == ww2Parts.planeFuel.id;
               }else{
                   return itemID == ww2Parts.vehicleFuel.id;
               }
            }

            case CARGO ->
            {
                return true;
            }

            case ROCKET ->
            {
                return WW2Utils.PLANE_ROCKET_LIST.contains(itemID);
            }

            case BULLET ->
            {
                switch (vehicleE){
                    case PLANE -> {
                        return WW2Utils.PLANE_BULLET_LIST.contains(itemID);
                    }
                    case TANK -> {
                        return WW2Utils.TANK_BULLET_LIST.contains(itemID);
                    }
                    case TRUCK -> {
                        return WW2Utils.CAR_BULLET_LIST.contains(itemID);
                    }
                }
            }

            case BOMB ->
            {
                if(vehicleE == VehEnum.PLANE){
                    return WW2Utils.PLANE_BOMB_LIST.contains(itemID);
                }else if(vehicleE == VehEnum.TANK){
                    return WW2Utils.TANK_SHELL_LIST.contains(itemID);
                }else if(vehicleE == VehEnum.CANNON){
                    return WW2Utils.CANNON_SHELL_LIST.contains(itemID);
                }
            }
        }

        return false;
    }


    public VehEnum vehicleE;
    public SlotEnum slotE;


}
