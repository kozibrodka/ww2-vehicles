
package net.kozibrodka.ww2.gui;

import net.kozibrodka.sdk_api.events.KeyBindingListener;
import net.kozibrodka.sdk_api.network.MouseDXYPakcet;
import net.kozibrodka.sdk_api.utils.PlaneControlGui;
import net.kozibrodka.ww2.entity.EntityPlaneNew;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.player.PlayerEntity;
import net.modificationstation.stationapi.api.network.packet.PacketHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import net.kozibrodka.sdk_api.ingame.mod_SdkGuns;



public class GuiPlaneController extends Screen implements PlaneControlGui
{

    private final EntityPlaneNew plane;
    private final PlayerEntity playerPass;

    public GuiPlaneController(EntityPlaneNew entityplane, PlayerEntity playerPassanger)
    {
        plane = entityplane;
        playerPass = playerPassanger;
        passEvents = true;
        playerPassanger.prevYaw = playerPassanger.yaw;
        playerPassanger.prevPitch = playerPassanger.pitch;
        playerPassanger.setRotation(plane.yaw + 90F, plane.pitch);
//                passenger.setRotation(yaw + 90F, pitch);
//        ModLoader.getMinecraftInstance().setIngameFocus();
//        if(!ModLoader.getMinecraftInstance().statFileWriter.hasAchievementUnlocked(mod_Planes.startPlane))
//        {
//            ModLoader.getMinecraftInstance().ingameGUI.addChatMessage((new StringBuilder()).append("Press ").append(mod_Planes.inventory).append(" to open the inventory").toString());
//            ModLoader.getMinecraftInstance().ingameGUI.addChatMessage((new StringBuilder()).append("Press ").append(mod_Planes.exit).append(" to get out").toString());
//            ModLoader.getMinecraftInstance().ingameGUI.addChatMessage("Don't forget to add some fuel");
//        }
    }

    @Override
    public void removed()
    {
        minecraft.unlockMouse();
        minecraft.mouse.unlockCursor();
    }

    @Override
    protected void mouseReleased(int i, int j, int k)
    {
        playerPass.setRotation(plane.yaw + 90F, plane.pitch);

        int mouseRollLeft = 0;
        int mouseRollRight = 0;
        int mouseUp = 0;
        int mouseDown = 0;

        int mouseDX = Mouse.getDX();
        int mouseDY = Mouse.getDY();

        if(mouseDX > 5){
            mouseDX = 5;
        }
        if(mouseDX < -5){
            mouseDX = -5;
        }

        if(mouseDY > 5){
            mouseDY = 5;
        }
        if(mouseDY < -5){
            mouseDY = -5;
        }


        if(mouseDX > 2)
        {
            mouseRollRight = mouseDX;

        }
        if(mouseDX < -2)
        {
            mouseRollLeft = -mouseDX;

        }
        if(mouseDY > 2)
        {
            mouseUp = mouseDY;

        }
        if(mouseDY < -2)
        {
            mouseDown = -mouseDY;

        }

//        System.out.println(mouseDX + " " + mouseRollLeft + " " + mouseRollRight);

        if(mouseRollLeft != 0 || mouseRollRight != 0 || mouseUp != 0 || mouseDown != 0){
            PacketHelper.send(new MouseDXYPakcet(mouseRollLeft, mouseRollRight, mouseUp, mouseDown));
        }

    }

    @Override
    protected void keyPressed(char character, int keyCode)
    {
        if(keyCode == 1)
        {
            minecraft.setScreen(null);
            minecraft.pauseGame();
        }
//        if(keyCode == 59)
//        {
//            minecraft.options.hideHud = !minecraft.options.hideHud;
//        }
//        if(keyCode == 61)
//        {
//            minecraft.options.debugHud = !minecraft.options.debugHud;
//        }

        if(keyCode == 63)//63
        {
            minecraft.options.thirdPerson = !minecraft.options.thirdPerson;
        }
//        if(keyCode == 66)
//        {
//            minecraft.options.cinematicMode = !minecraft.options.cinematicMode;
//        }
        if(keyCode == minecraft.options.inventoryKey.code)
        {
            minecraft.setScreen(new InventoryScreen(minecraft.player));
        }
        if(keyCode == minecraft.options.dropKey.code)
        {
            minecraft.player.dropSelectedItem();
        }
        if(minecraft.isWorldRemote() && keyCode == minecraft.options.chatKey.code)
        {
            minecraft.setScreen(new ChatScreen());
        }
    }

    @Override
    public void tickInput()
    {
        if(!Mouse.isGrabbed())
        {
            minecraft.mouse.lockCursor();
        }
        /// co ro robi nie wiem.
//        for(; Mouse.next(); onMouseEvent()) { }
//        for(; Keyboard.next(); onKeyboardEvent()) { }
    }

    @Override
    public void renderBackgroundTexture(int i)
    {
    }

    @Override
    public boolean shouldPause()
    {
        return false;
    }


}
