package net.kozibrodka.ww2.gui;

import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.entity.EntityVehicle;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import org.lwjgl.opengl.GL11;

public class GuiVehicle extends HandledScreen
{

    public GuiVehicle(PlayerInventory inventoryplayer, EntityVehicle entityvehicle)
    {
        super(new InventoryVehicle(inventoryplayer, entityvehicle));
        vehicle = entityvehicle;
    }

    @Override
    protected void drawForeground()
    {
        textRenderer.draw(vehicle.guiData.longName, 60, 6, 0x404040);
        textRenderer.draw("Inventory", 8, (backgroundHeight - 96) + 2, 0x404040);
        if(vehicle.guiData.numCargoSlots > 0)
        {
            String nameC = "Cargo:";
            if(vehicle.guiData.vehicleE == VehEnum.PLANE && vehicle.guiData.hasRockets){
                nameC = "Rockets:";
            }
            textRenderer.draw(nameC, 36, 22, 0x404040);
        }
        if(vehicle.guiData.numBulletSlots > 0)
        {
            textRenderer.draw("Bullets:", 36, 40, 0x404040);
        }
        if(vehicle.guiData.numShellSlots > 0)
        {
            String nameS = "Shells:";
            if(vehicle.guiData.vehicleE == VehEnum.PLANE){
                nameS = "Bombs:";
            }
            textRenderer.draw(nameS, 36, 58, 0x404040);
        }
    }

    @Override
    protected void drawBackground(float f)
    {
        int i = minecraft.textureManager.getTextureId("/assets/ww2/stationapi/textures/gui/vehicle.png");
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        minecraft.textureManager.bindTexture(i);
        int j = (width - backgroundWidth) / 2;
        int k = (height - backgroundHeight) / 2;
        drawTexture(j, k, 0, 0, backgroundWidth, backgroundHeight);
        if(vehicle.isFuelled())
        {
            int l = vehicle.getBurnTimeRemainingScaled(12);
            drawTexture(j + 8, (k + 36 + 12) - l, 176, 12 - l, 14, l + 2); ///rysowanie ognia
        }
        for(int i1 = vehicle.guiData.numCargoSlots; i1 < 5; i1++)
        {
            drawTexture(j + 79 + 18 * i1, k + 17, 190, 0, 18, 18); ///zasłanianie nieistniejących cargoSlots
        }

        for(int j1 = vehicle.guiData.numBulletSlots; j1 < 5; j1++)
        {
            drawTexture(j + 79 + 18 * j1, k + 35, 190, 0, 18, 18); ///zasłanianie nieistniejących bulletSlots
        }

        for(int k1 = vehicle.guiData.numShellSlots; k1 < 5; k1++)
        {
            drawTexture(j + 79 + 18 * k1, k + 53, 190, 0, 18, 18); ///zasłanianie nieistniejących shellSlots
        }
        if(vehicle.guiData.vehicleE == VehEnum.CANNON){
            drawTexture(j + 79 + 18 * -4, k + 52, 190, 0, 18, 18); ///zasłanianie paliwa
            drawTexture(j + 79 + 18 * -4, k + 35, 190, 0, 18, 18); ///zasłanianie ognia
        }

    }

    private final EntityVehicle vehicle;
}
