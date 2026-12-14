package net.kozibrodka.ww2.gui;

import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

public class SlotShells extends Slot {

    public SlotShells(Inventory inventory, int index, int x, int y) {
        super(inventory, index, x, y);
    }

    @Override
    public boolean canInsert(ItemStack itemstack) //todo, for planes albo dodać tu bomby albo dać innego slota.
    {
        int id = itemstack.getItem().id;
        return id == ww2Parts.aaShellTank.id || id == ww2Parts.tankShellHE.id || id == ww2Parts.tankShell.id || id == ww2Parts.aaShell.id;
    }
}
