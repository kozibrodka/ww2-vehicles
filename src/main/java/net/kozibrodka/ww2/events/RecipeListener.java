package net.kozibrodka.ww2.events;

import net.mine_diver.unsafeevents.listener.EventListener;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.modificationstation.stationapi.api.event.recipe.RecipeRegisterEvent;
import net.modificationstation.stationapi.api.mod.entrypoint.Entrypoint;
import net.modificationstation.stationapi.api.recipe.CraftingRegistry;
import net.modificationstation.stationapi.api.util.Namespace;
import net.modificationstation.stationapi.api.util.Null;

public class RecipeListener {

    @Entrypoint.Namespace
    public static Namespace MOD_ID = Null.get();

    @EventListener
    public void registerRecipes(RecipeRegisterEvent event) {
        addPartsRecipes(event);
    }

    public void addPartsRecipes(RecipeRegisterEvent event)
    {
        CraftingRegistry.addShapedRecipe(new ItemStack(mod_Vehicles.planeWorkbench), "III", "IFI", 'I', Item.IRON_INGOT, 'F', Block.FURNACE);

        // TODO, rózne Ifsy ze wglęzdu na opcje + bullet enabled, vehilles itd...
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.largeWheel), " X ", "X#X", " X ", '#', Item.IRON_INGOT, 'X', Item.LEATHER);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.machinegun), "###", "X  ", '#', Item.IRON_INGOT, 'X', Block.PLANKS);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.tankBullet, 16), "G", "I", 'G', Item.GUNPOWDER, 'I', Item.IRON_INGOT);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.piston), "IFI", "I I", 'I', Item.IRON_INGOT, 'F', Item.FLINT_AND_STEEL);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.smallEngine), "P P", "PIP", 'P', ww2Parts.piston, 'I', Item.IRON_INGOT);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.mediumEngine), "P P", "PIP", "P P", 'P', ww2Parts.piston, 'I', Item.IRON_INGOT);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.mediumEngine), "P P", " S ", 'P', ww2Parts.piston, 'S', ww2Parts.smallEngine);
        CraftingRegistry.addShapelessRecipe(new ItemStack(ww2Parts.largeEngine), ww2Parts.smallEngine, ww2Parts.smallEngine);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.largeEngine), "P P", " M ", 'P', ww2Parts.piston, 'M', ww2Parts.mediumEngine);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.smallCarChassis), "G  ", "III", "III", 'G', Block.GLASS, 'I', Item.IRON_INGOT);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.tankBarrel), "  I", "III", "  I", 'I', Item.IRON_INGOT);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.mediumTankTurret), "IIB", "II ", 'B', ww2Parts.tankBarrel, 'I', Item.IRON_INGOT);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.mediumTankBody), "III", "IRG", "III", 'G', Block.GLASS, 'I', Item.IRON_INGOT, 'R', Item.REDSTONE);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.trackPiece, 4), " I ", "III", "I I", 'I', Item.IRON_INGOT);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.caterpillarTrack), "III", "IWI", "III", 'W', ww2Parts.largeWheel, 'I', ww2Parts.trackPiece);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.tankShell), "GGG", "III", 'G', Item.GUNPOWDER, 'I', Item.IRON_INGOT);

        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.biplaneWing), "###", "X X", "###", '#', Block.PLANKS, 'X', Item.STICK);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.woodenPropeller), " X ", " # ", "X X", '#', Item.IRON_INGOT, 'X', Item.STICK);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.woodenTail), "  #", "###", "  W", '#', Block.PLANKS, 'W', ww2Parts.wheel);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.wheel), " X ", "X#X", " X ", '#', Item.IRON_INGOT, 'X', Item.LEATHER);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.triplaneWing), "###", "X X", " B ", '#', Block.PLANKS, 'X', Item.STICK, 'B', ww2Parts.biplaneWing);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.woodenCockpit), " B ", "W W", 'B', Item.BOAT, 'W', ww2Parts.wheel);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.machinegun), "###", "X  ", '#', Item.IRON_INGOT, 'X', Block.PLANKS);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.bullet, 16), "G", "I", 'G', Item.GUNPOWDER, 'I', Item.IRON_INGOT);

        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalWing), " II", "I  ", " II", 'I', Item.IRON_INGOT);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalWingMG), "I", "M", 'I', ww2Parts.metalWing, 'M', ww2Parts.machinegun);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalWingPropv4), "I", "E", "M", 'I', ww2Parts.metalWing, 'M', ww2Parts.metalPropeller, 'E', ww2Parts.smallEngine);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalWingPropv6), "I", "E", "M", 'I', ww2Parts.metalWing, 'M', ww2Parts.metalPropeller, 'E', ww2Parts.mediumEngine);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalWingPropv8), "I", "E", "M", 'I', ww2Parts.metalWing, 'M', ww2Parts.metalPropeller, 'E', ww2Parts.largeEngine);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalWingPropRot), "I", "E", "M", 'I', ww2Parts.metalWing, 'M', ww2Parts.metalPropeller, 'E', ww2Parts.rotaryEngine);

        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.bombBay), "III", "IRI", "I I", 'I', Item.IRON_INGOT, 'R', Item.REDSTONE);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.passengerBay), "III", "I D", "III", 'I', Item.IRON_INGOT, 'D', Item.IRON_DOOR);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.smallBomb), "III", "ITI", " I ", 'I', Item.IRON_INGOT, 'T', Block.TNT);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.largeBomb), "III", "TTT", " I ", 'I', Item.IRON_INGOT, 'T', Block.TNT);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.napalm), "IFI", "IGI", " I ", 'I', Item.IRON_INGOT, 'F', Item.FLINT_AND_STEEL, 'G', Item.GUNPOWDER);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalCockpit), " G ", " M ", "W W", 'G', Block.GLASS, 'W', ww2Parts.wheel, 'M', Item.MINECART);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalTail), "  #", "###", "  W", '#', Item.IRON_INGOT, 'W', ww2Parts.wheel);

        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.piston), "IFI", "I I", 'I', Item.IRON_INGOT, 'F', Item.FLINT_AND_STEEL);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.smallEngine), "P P", "PIP", 'P', ww2Parts.piston, 'I', Item.IRON_INGOT);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.mediumEngine), "P P", "PIP", "P P", 'P', ww2Parts.piston, 'I', Item.IRON_INGOT);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.mediumEngine), "P P", " S ", 'P', ww2Parts.piston, 'S', ww2Parts.smallEngine);
        CraftingRegistry.addShapelessRecipe(new ItemStack(ww2Parts.largeEngine), ww2Parts.smallEngine, ww2Parts.smallEngine);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.largeEngine), "P P", " M ", 'P', ww2Parts.piston, 'M', ww2Parts.mediumEngine);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.rotaryEngine), "PPP", "PIP", "PPP", 'P', ww2Parts.piston, 'I', Block.IRON_BLOCK);

        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalPropeller), " I ", " I ", "I I", 'I', Item.IRON_INGOT);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.aaBarrel), "I  ", " I ", "  I", 'I', Item.IRON_INGOT);
        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.aaShell, 8), "GG", "II", 'I', Item.IRON_INGOT, 'G', Item.GUNPOWDER);
    }
}
