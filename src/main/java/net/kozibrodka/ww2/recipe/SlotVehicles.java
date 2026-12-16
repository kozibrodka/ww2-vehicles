package net.kozibrodka.ww2.recipe;

import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;

public class SlotVehicles extends Slot
{

    public SlotVehicles(Inventory iinventory, int i, int j, int k)
    {
        super(iinventory, i, j, k);
    }

    @Override
    public boolean canInsert(ItemStack itemstack)
    {
        return true;
    }

    @Override
    public ItemStack takeStack(int amount) {
        return null;
    }

    //todo, chyba dla achievementów ewentualnych? onTakeItem()

    /// modyfikacja Container Class (inventory/screenHandler) aby nie wyjmować ze slota - ww2 boxes.
}
