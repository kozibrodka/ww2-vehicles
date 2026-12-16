package net.kozibrodka.ww2.block;

import net.fabricmc.loader.api.FabricLoader;
import net.kozibrodka.ww2.events.GuiListener;
import net.kozibrodka.ww2.events.TextureListener;
import net.kozibrodka.ww2.gui.CraftingInventoryPlane;
import net.kozibrodka.ww2.gui.CraftingInventoryVehicle;
import net.kozibrodka.ww2.gui.GuiPlaneCrafting;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;
import net.modificationstation.stationapi.api.gui.screen.container.GuiHelper;
import net.modificationstation.stationapi.api.template.block.TemplateBlock;
import net.modificationstation.stationapi.api.util.Identifier;

public class BlockPlaneWorkbench extends TemplateBlock
{

    public BlockPlaneWorkbench(Identifier i)
    {
        super(i, Material.METAL);
    }

    @Override
    public boolean onUse(World world, int x, int y, int z, PlayerEntity entityplayer)
    {
        GuiListener.craftingX = x;
        GuiListener.craftingY = y;
        GuiListener.craftingZ = z;
        GuiHelper.openGUI(entityplayer, Identifier.of(GuiListener.MOD_ID, "openCraftingPlane"), entityplayer.inventory, new CraftingInventoryPlane(entityplayer.inventory, world, x, y, z));
        return true;
    }

    @Override
    public int getTexture(int i)
    {
        if(i == 1)
        {
            return TextureListener.plane_work_top;
        }else
        if(i == 0)
        {
            return TextureListener.veh_work_side;
        }else
        {
            return TextureListener.veh_work_bottom;
        }
    }

}
