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
        boolean PLANES = mod_Vehicles.ww2Glass.register_PLANE;
        boolean TANKS = mod_Vehicles.ww2Glass.register_TANK;
        boolean CARS = mod_Vehicles.ww2Glass.register_TRUCK;
        boolean CANNONS = mod_Vehicles.ww2Glass.register_CANNON;


        if(TANKS){
            /// Tank parts
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.mediumTankBody), "III", "IRG", "III", 'G', Block.GLASS, 'I', Item.IRON_INGOT, 'R', ww2Parts.denseredRedstoneCoil);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.tankBarrel), "  I", "III", "  I", 'I', Item.IRON_INGOT);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.mediumTankTurret), "IIB", "II ", "A  ", 'B', ww2Parts.tankBarrel, 'I', Item.IRON_INGOT, 'A', ww2Parts.vehicleSeat);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.trackPiece, 4), " I ", "III", "I I", 'I', Item.IRON_INGOT);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.caterpillarTrack), "III", "IWI", "III", 'W', ww2Parts.largeWheel, 'I', ww2Parts.trackPiece);

            /// Bullets
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.tankBullet, 16), "G", "I", 'I', Item.GUNPOWDER, 'G', Item.IRON_INGOT);

            /// Shells
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.tankShellHE, 2), "GGG", "III", 'G', Item.GUNPOWDER, 'I', Item.IRON_INGOT);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.tankShell, 2), "GGG", "IAI", 'G', Item.GUNPOWDER, 'I', Item.IRON_INGOT, 'A', Item.REDSTONE);
        }

        if(CARS){
            /// Car parts
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.smallCarChassis), "GEE", "IAI", "III", 'G', Block.GLASS, 'I', Item.IRON_INGOT, 'A', ww2Parts.denseredRedstoneCoil, 'E', ww2Parts.vehicleSeat);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.towBar), "I", "A", 'A', Item.IRON_INGOT, 'I', Item.BONE);
        }

        if(CANNONS){
            /// Altilerry parts
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.aaBarrel), "I  ", " I ", "  I", 'I', Item.IRON_INGOT);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.gunShield, 1), "GGG", "GAG", "G G", 'G', Item.IRON_INGOT, 'A', ww2Parts.vehicleSeat);

            /// Shells
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.aaShell, 8), "GG", "II", 'I', Item.IRON_INGOT, 'G', Item.GUNPOWDER);
        }

        if(PLANES){
            CraftingRegistry.addShapedRecipe(new ItemStack(mod_Vehicles.planeWorkbench), "III", "IFI", 'I', Item.IRON_INGOT, 'F', Block.FURNACE);

            /// PALIWO
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.planeFuel, 3), "GIG", " G ", 'I', new ItemStack(Item.DYE, 1, 2), 'G', Item.COAL);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.planeFuel, 9), "GGG", "GIG", "GGG", 'I', new ItemStack(Item.DYE, 1, 2), 'G', Item.COAL);

            /// Plane parts
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.biplaneWing), "###", "X X", "###", '#', Block.PLANKS, 'X', Item.STICK);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.woodenPropeller), " X ", " # ", "X X", '#', Item.IRON_INGOT, 'X', Item.STICK);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.woodenTail), "  #", "###", "  W", '#', Block.PLANKS, 'W', ww2Parts.wheel);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.triplaneWing), "###", "X X", " B ", '#', Block.PLANKS, 'X', Item.STICK, 'B', ww2Parts.biplaneWing);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.woodenCockpit), " B ", "W W", 'B', ww2Parts.vehicleSeat, 'W', ww2Parts.wheel);

            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.passengerBay), "III", "I D", "III", 'I', Item.IRON_INGOT, 'D', Item.IRON_DOOR);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalWing), " II", "I  ", " II", 'I', Item.IRON_INGOT);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalWingMG), "I", "M", 'I', ww2Parts.metalWing, 'M', ww2Parts.machinegun);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalWingPropv4), "I", "E", "M", 'I', ww2Parts.metalWing, 'M', ww2Parts.metalPropeller, 'E', ww2Parts.smallEngine);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalWingPropv6), "I", "E", "M", 'I', ww2Parts.metalWing, 'M', ww2Parts.metalPropeller, 'E', ww2Parts.mediumEngine);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalWingPropv8), "I", "E", "M", 'I', ww2Parts.metalWing, 'M', ww2Parts.metalPropeller, 'E', ww2Parts.largeEngine);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalWingPropRot), "I", "E", "M", 'I', ww2Parts.metalWing, 'M', ww2Parts.metalPropeller, 'E', ww2Parts.rotaryEngine);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalCockpit), " G ", " ME", "WAW", 'G', Block.GLASS, 'W', ww2Parts.wheel, 'A', Item.MINECART, 'M', ww2Parts.vehicleSeat, 'E', ww2Parts.denseredRedstoneCoil);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalTail), "  #", "###", "  W", '#', Item.IRON_INGOT, 'W', ww2Parts.wheel);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.bombBay), "III", "IRI", "I I", 'I', Item.IRON_INGOT, 'R', Item.REDSTONE);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalPropeller), " I ", " I ", "I I", 'I', Item.IRON_INGOT);

            /// Bombs
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.smallBomb), "III", "ITI", " I ", 'I', Item.IRON_INGOT, 'T', Block.TNT);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.largeBomb), "III", "TTT", " I ", 'I', Item.IRON_INGOT, 'T', Block.TNT);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.napalm), "IFI", "IGI", " I ", 'I', Item.IRON_INGOT, 'F', Item.FLINT_AND_STEEL, 'G', Item.GUNPOWDER);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.panzerBomb, 1), " G ", " G ", " I ", 'I', Item.WATER_BUCKET, 'G', Block.TNT);

            /// Bullets
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.bulletAircraft, 16), "G", "I", 'G', Item.GUNPOWDER, 'I', Item.IRON_INGOT);

            /// Rockets
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.rocketAircraft, 4), "GGI", "II ", 'G', Item.IRON_INGOT, 'I', Item.GUNPOWDER);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.rocketAircraftPanzer, 4), "GGA", "II ", 'G', Item.IRON_INGOT, 'I', Item.GUNPOWDER, 'A', Item.REDSTONE);
        }

        /// Współdzielone: Land Vehicles (TANKS + CARS)
        if(TANKS || CARS){
            /// PALIWO
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.vehicleFuel, 1),  "G", 'G', Item.COAL);

            /// Land Vehicle parts
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.largeWheel), "X#X", 'X', Item.LEATHER, '#', ww2Parts.wheel);
        }

        /// Współdzielone: Pojazdy naziemne i działa (TANKS + CARS + CANNONS)
        if(TANKS || CARS || CANNONS){
            CraftingRegistry.addShapedRecipe(new ItemStack(mod_Vehicles.vehicleWorkbench), "IFI", "III", 'I', Item.IRON_INGOT, 'F', Block.FURNACE);
        }

        /// Współdzielone: Pojazdy z silnikiem (TANKS + CARS + PLANES)
        if(TANKS || CARS || PLANES){
            /// SILNIKI
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.piston), "IFI", "I I", 'I', Item.IRON_INGOT, 'F', ww2Parts.redstoneCoil);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.smallEngine), "P P", "PIP", 'P', ww2Parts.piston, 'I', Item.IRON_INGOT);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.mediumEngine), "P P", "PIP", "P P", 'P', ww2Parts.piston, 'I', Item.IRON_INGOT);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.mediumEngine), "P P", " S ", 'P', ww2Parts.piston, 'S', ww2Parts.smallEngine);
            CraftingRegistry.addShapelessRecipe(new ItemStack(ww2Parts.largeEngine), ww2Parts.smallEngine, ww2Parts.smallEngine);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.largeEngine), "P P", " M ", 'P', ww2Parts.piston, 'M', ww2Parts.mediumEngine);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.rotaryEngine), "PPP", "PIP", "PPP", 'P', ww2Parts.piston, 'I', Block.IRON_BLOCK);

            /// Universal parts
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.redstoneCoil, 2), " G ", "GIG", " G ", 'I', Item.FLINT, 'G', Item.REDSTONE);
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.denseredRedstoneCoil, 1), " G ", "GIG", " G ", 'I', Item.GOLD_INGOT, 'G', ww2Parts.redstoneCoil);
        }

        /// Współdzielone: TANKS + PLANES
        if(TANKS || PLANES){
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.machinegun), "###", "X  ", '#', Item.IRON_INGOT, 'X', Block.PLANKS);
        }

        /// Współdzielone: Wszystkie kategorie (TANKS + CARS + CANNONS + PLANES)
        if(TANKS || CARS || CANNONS || PLANES){
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.vehicleSeat, 1), "AI ", " G ", 'G', Item.BOAT, 'I', Item.LEATHER, 'A', new ItemStack(Block.SLAB, 1, 2));
            CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.wheel), " X ", "X#X", " X ", '#', Item.IRON_INGOT, 'X', Item.LEATHER);
        }


//        CraftingRegistry.addShapedRecipe(new ItemStack(mod_Vehicles.planeWorkbench), "III", "IFI", 'I', Item.IRON_INGOT, 'F', Block.FURNACE);
//        CraftingRegistry.addShapedRecipe(new ItemStack(mod_Vehicles.vehicleWorkbench), "IFI", "III", 'I', Item.IRON_INGOT, 'F', Block.FURNACE);
//
//        /// SILNIKI
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.piston), "IFI", "I I", 'I', Item.IRON_INGOT, 'F', ww2Parts.redstoneCoil);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.smallEngine), "P P", "PIP", 'P', ww2Parts.piston, 'I', Item.IRON_INGOT);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.mediumEngine), "P P", "PIP", "P P", 'P', ww2Parts.piston, 'I', Item.IRON_INGOT);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.mediumEngine), "P P", " S ", 'P', ww2Parts.piston, 'S', ww2Parts.smallEngine);
//        CraftingRegistry.addShapelessRecipe(new ItemStack(ww2Parts.largeEngine), ww2Parts.smallEngine, ww2Parts.smallEngine);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.largeEngine), "P P", " M ", 'P', ww2Parts.piston, 'M', ww2Parts.mediumEngine);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.rotaryEngine), "PPP", "PIP", "PPP", 'P', ww2Parts.piston, 'I', Block.IRON_BLOCK);
//
//        /// PALIWO
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.vehicleFuel, 1),  "G", 'G', Item.COAL);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.planeFuel, 3), "GIG", " G ", 'I', new ItemStack(Item.DYE, 1, 2), 'G', Item.COAL);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.planeFuel, 9), "GGG", "GIG", "GGG", 'I', new ItemStack(Item.DYE, 1, 2), 'G', Item.COAL);
//
//        /// Universal parts
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.redstoneCoil, 2), " G ", "GIG", " G ", 'I', Item.FLINT, 'G', Item.REDSTONE);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.denseredRedstoneCoil, 1), " G ", "GIG", " G ", 'I', Item.GOLD_INGOT, 'G', ww2Parts.redstoneCoil);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.machinegun), "###", "X  ", '#', Item.IRON_INGOT, 'X', Block.PLANKS);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.vehicleSeat, 1), "AI ", " G ", 'G', Item.BOAT, 'I', Item.LEATHER, 'A', new ItemStack(Block.SLAB, 1, 2));
//
//        /// Land Vehicle parts
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.largeWheel), "X#X", 'X', Item.LEATHER, '#', ww2Parts.wheel);
//
//        /// Car parts
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.smallCarChassis), "GEE", "IAI", "III", 'G', Block.GLASS, 'I', Item.IRON_INGOT, 'A', ww2Parts.denseredRedstoneCoil, 'E', ww2Parts.vehicleSeat);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.towBar), "I", "A", 'A', Item.IRON_INGOT, 'I', Item.BONE);
//
//        /// Tank parts
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.mediumTankBody), "III", "IRG", "III", 'G', Block.GLASS, 'I', Item.IRON_INGOT, 'R', ww2Parts.denseredRedstoneCoil);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.tankBarrel), "  I", "III", "  I", 'I', Item.IRON_INGOT);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.mediumTankTurret), "IIB", "II ", "A  ", 'B', ww2Parts.tankBarrel, 'I', Item.IRON_INGOT, 'A', ww2Parts.vehicleSeat);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.trackPiece, 4), " I ", "III", "I I", 'I', Item.IRON_INGOT);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.caterpillarTrack), "III", "IWI", "III", 'W', ww2Parts.largeWheel, 'I', ww2Parts.trackPiece);
//
//        /// Altilerry parts
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.aaBarrel), "I  ", " I ", "  I", 'I', Item.IRON_INGOT);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.gunShield, 1), "GGG", "GAG", "G G", 'G', Item.IRON_INGOT, 'A', ww2Parts.vehicleSeat);
//
//        /// Plane parts
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.wheel), " X ", "X#X", " X ", '#', Item.IRON_INGOT, 'X', Item.LEATHER);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.biplaneWing), "###", "X X", "###", '#', Block.PLANKS, 'X', Item.STICK);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.woodenPropeller), " X ", " # ", "X X", '#', Item.IRON_INGOT, 'X', Item.STICK);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.woodenTail), "  #", "###", "  W", '#', Block.PLANKS, 'W', ww2Parts.wheel);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.triplaneWing), "###", "X X", " B ", '#', Block.PLANKS, 'X', Item.STICK, 'B', ww2Parts.biplaneWing);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.woodenCockpit), " B ", "W W", 'B', ww2Parts.vehicleSeat, 'W', ww2Parts.wheel);
//
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.passengerBay), "III", "I D", "III", 'I', Item.IRON_INGOT, 'D', Item.IRON_DOOR);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalWing), " II", "I  ", " II", 'I', Item.IRON_INGOT);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalWingMG), "I", "M", 'I', ww2Parts.metalWing, 'M', ww2Parts.machinegun);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalWingPropv4), "I", "E", "M", 'I', ww2Parts.metalWing, 'M', ww2Parts.metalPropeller, 'E', ww2Parts.smallEngine);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalWingPropv6), "I", "E", "M", 'I', ww2Parts.metalWing, 'M', ww2Parts.metalPropeller, 'E', ww2Parts.mediumEngine);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalWingPropv8), "I", "E", "M", 'I', ww2Parts.metalWing, 'M', ww2Parts.metalPropeller, 'E', ww2Parts.largeEngine);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalWingPropRot), "I", "E", "M", 'I', ww2Parts.metalWing, 'M', ww2Parts.metalPropeller, 'E', ww2Parts.rotaryEngine);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalCockpit), " G ", " ME", "WAW", 'G', Block.GLASS, 'W', ww2Parts.wheel, 'A', Item.MINECART, 'M', ww2Parts.vehicleSeat, 'E', ww2Parts.denseredRedstoneCoil);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalTail), "  #", "###", "  W", '#', Item.IRON_INGOT, 'W', ww2Parts.wheel);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.bombBay), "III", "IRI", "I I", 'I', Item.IRON_INGOT, 'R', Item.REDSTONE);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.metalPropeller), " I ", " I ", "I I", 'I', Item.IRON_INGOT);
//
//        /// Bombs
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.smallBomb), "III", "ITI", " I ", 'I', Item.IRON_INGOT, 'T', Block.TNT);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.largeBomb), "III", "TTT", " I ", 'I', Item.IRON_INGOT, 'T', Block.TNT);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.napalm), "IFI", "IGI", " I ", 'I', Item.IRON_INGOT, 'F', Item.FLINT_AND_STEEL, 'G', Item.GUNPOWDER);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.panzerBomb, 1), " G ", " G ", " I ", 'I', Item.WATER_BUCKET, 'G', Block.TNT);
//
//        /// Bullets
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.bulletAircraft, 16), "G", "I", 'G', Item.GUNPOWDER, 'I', Item.IRON_INGOT);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.tankBullet, 16), "G", "I", 'I', Item.GUNPOWDER, 'G', Item.IRON_INGOT);
//
//        /// Shells, Rockets
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.tankShellHE, 2), "GGG", "III", 'G', Item.GUNPOWDER, 'I', Item.IRON_INGOT);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.tankShell, 2), "GGG", "IAI", 'G', Item.GUNPOWDER, 'I', Item.IRON_INGOT, 'A', Item.REDSTONE);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.aaShell, 8), "GG", "II", 'I', Item.IRON_INGOT, 'G', Item.GUNPOWDER);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.rocketAircraft, 4), "GGI", "II ", 'G', Item.IRON_INGOT, 'I', Item.GUNPOWDER);
//        CraftingRegistry.addShapedRecipe(new ItemStack(ww2Parts.rocketAircraftPanzer, 4), "GGA", "II ", 'G', Item.IRON_INGOT, 'I', Item.GUNPOWDER, 'A', Item.REDSTONE);


    }
}
