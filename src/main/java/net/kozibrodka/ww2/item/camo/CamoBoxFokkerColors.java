package net.kozibrodka.ww2.item.camo;

import net.kozibrodka.ww2.events.mod_Vehicles;
import net.minecraft.block.Block;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.template.item.TemplateItem;
import net.modificationstation.stationapi.api.util.Identifier;

import java.util.Arrays;

public class CamoBoxFokkerColors extends TemplateItem {

    public CamoBoxFokkerColors(Identifier identifier) {
        super(identifier);
        setMaxCount(1);
    }

    @Override
    public ItemStack use(ItemStack stack, World world, PlayerEntity player) {
        if(world.isRemote) {return stack;}

        if(stack.getDamage() != 15){return stack;}

        int randomColor = world.random.nextInt(15) + 1;
        ItemStack camoStack = new ItemStack(mod_Vehicles.camo_Fokker_colors, 1, randomColor);
        ItemEntity camoItem = new ItemEntity(world, player.x, player.y, player.z, camoStack);
        camoItem.pickupDelay = 0;
        world.spawnEntity(camoItem);

        if (--stack.count <= 0) {
            player.inventory.setStack(player.inventory.selectedSlot, null);
        }

        return stack;
    }

    @Override
    public boolean useOnBlock(ItemStack stack, PlayerEntity user, World world, int x, int y, int z, int side) {
        if(world.getBlockId(x, y, z) == Block.GOLD_BLOCK.id && side == 1 && mod_Vehicles.DEV_ENV && Arrays.asList(FokkerCamo.ADMIN_NAMES).contains(user.name)){
            stack.setDamage(15); /// Dev Debug Able to Open
            return true;
        }
        return false;
    }

}
