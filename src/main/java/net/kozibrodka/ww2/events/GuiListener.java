package net.kozibrodka.ww2.events;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.kozibrodka.ww2.entity.EntityVehicle;
import net.kozibrodka.ww2.gui.GuiPlaneCrafting;
import net.kozibrodka.ww2.gui.GuiVehicle;
import net.kozibrodka.ww2.gui.GuiVehicleCrafting;
import net.mine_diver.unsafeevents.listener.EventListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.modificationstation.stationapi.api.client.gui.screen.GuiHandler;
import net.modificationstation.stationapi.api.client.registry.GuiHandlerRegistry;
import net.modificationstation.stationapi.api.event.registry.GuiHandlerRegistryEvent;
import net.modificationstation.stationapi.api.mod.entrypoint.Entrypoint;
import net.modificationstation.stationapi.api.util.Namespace;
import net.modificationstation.stationapi.api.util.Null;

public class GuiListener {

    @Entrypoint.Namespace
    public static Namespace MOD_ID = Null.get();

    @Environment(EnvType.CLIENT)
    @EventListener
    public void registerGuiHandlers(GuiHandlerRegistryEvent event) {
        GuiHandlerRegistry registry = event.registry;

        event.register(MOD_ID.id("openVehicle"), new GuiHandler((GuiHandler.ScreenFactoryNoMessage) this::openVehicle, () -> null));
        event.register(MOD_ID.id("openCraftingVehicle"), new GuiHandler((GuiHandler.ScreenFactoryNoMessage) this::openCraftingVehicle, () -> null));
        event.register(MOD_ID.id("openCraftingPlane"), new GuiHandler((GuiHandler.ScreenFactoryNoMessage) this::openCraftingPlane, () -> null));
    }

    @Environment(EnvType.CLIENT)
    public Screen openVehicle(PlayerEntity player, Inventory inventoryBase) {
        return new GuiVehicle(player.inventory, (EntityVehicle) player.vehicle);
    }

    @Environment(EnvType.CLIENT)
    public Screen openCraftingVehicle(PlayerEntity player, Inventory inventoryBase) {
        return new GuiVehicleCrafting(player.inventory, player.world, craftingX, craftingY, craftingZ);
    }

    @Environment(EnvType.CLIENT)
    public Screen openCraftingPlane(PlayerEntity player, Inventory inventoryBase) {
        return new GuiPlaneCrafting(player.inventory, player.world, craftingX, craftingY, craftingZ);
    }

    public static int craftingX;
    public static int craftingY;
    public static int craftingZ;
}
