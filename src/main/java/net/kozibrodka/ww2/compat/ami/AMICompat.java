package net.kozibrodka.ww2.compat.ami;

import net.fabricmc.loader.api.FabricLoader;
import net.glasslauncher.mods.alwaysmoreitems.api.*;
import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.properties.CannonType;
import net.kozibrodka.ww2.properties.LandVehicleType;
import net.kozibrodka.ww2.properties.NationEnum;
import net.kozibrodka.ww2.properties.PlaneType;
import net.kozibrodka.ww2.recipe.PlaneRecipeRegistry;
import net.kozibrodka.ww2.recipe.VehicleRecipeRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.modificationstation.stationapi.api.util.Identifier;

public class AMICompat implements ModPluginProvider {

    @Override
    public String getName() {
        return "WW2 Mod";
    }

    @Override
    public Identifier getId() {
        return mod_Vehicles.MOD_ID.id("ww2");
    }

    @Override
    public void onAMIHelpersAvailable(AMIHelpers amiHelpers) {

    }

    @Override
    public void onItemRegistryAvailable(ItemRegistry itemRegistry) {
//        itemRegistry.getItemListForModId("ww2").remove(mod_Vehicles.camo_Fokker_colors);
    }

    @Override
    public void register(ModRegistry registry) {
//        registry.addDescription(new ItemStack(ItemListener.hemp), "description.wolves.hemp");

        registry.addRecipeCategories(new VehiclelShapedRecipeCategory());
        registry.addRecipeHandlers(new VehicleShapedRecipeHandler());
        registry.addRecipes(VehicleRecipeRegistry.getInstance().getShapedRecipes());

        registry.addRecipeCategories(new PlaneShapedRecipeCategory());
        registry.addRecipeHandlers(new PlaneShapedRecipeHandler());
        registry.addRecipes(PlaneRecipeRegistry.getInstance().getShapedRecipes());


    }

    @Override
    public void onRecipeRegistryAvailable(RecipeRegistry recipeRegistry) {

    }

    @Override
    public SyncableRecipe deserializeRecipe(NbtCompound recipe) {
        return null;
    }

    @Override
    public void updateBlacklist(AMIHelpers amiHelpers) {

        boolean DEV_ENV = FabricLoader.getInstance().isDevelopmentEnvironment();
        boolean PLANES = mod_Vehicles.ww2Glass.register_PLANE;
        boolean TANKS = mod_Vehicles.ww2Glass.register_TANK;
        boolean CARS = mod_Vehicles.ww2Glass.register_TRUCK;
        boolean CANNONS = mod_Vehicles.ww2Glass.register_CANNON;

        /// ALWAYS HIDDEN
        amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.itemGunMachineGun));
        amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.itemGunAircraft));
        amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.itemGunAircraftRocket));
        amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.itemGunAircraftRocketPanzer));

        if (!DEV_ENV) {
            /// camos
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(mod_Vehicles.camo_Fokker_colors));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(mod_Vehicles.skinBox_FokkerColors));

            /// niezaimplementowane czesci
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.planeBlowTorch));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.vehicleBlowTorch));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.aaShellTank));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.advancedTankBody));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.heavyTankBody));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.lightTankBody));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.heavyTankTurret));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.lightTankTurret));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.metalWingSection));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.metalNose));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.advancedMetalCockpit));

            /// dev stuff - wypierdoli crasha poza dev_env
//            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(mod_Vehicles.camo_Fokker_colors));
//            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(mod_Vehicles.skinBox_FokkerColors));
//            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(mod_Vehicles.devGunDebug));
//            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(mod_Vehicles.wrenchGoldDebug));
        }

        if (!TANKS) {
            for (int i = 0; i < LandVehicleType.types_tank.size(); i++) {
                LandVehicleType tankType = (LandVehicleType) LandVehicleType.types_tank.get(i);
                amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(tankType.przedmiot));
            }

            /// Tank parts
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.trackPiece));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.caterpillarTrack));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.lightTankBody));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.mediumTankBody));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.heavyTankBody));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.advancedTankBody));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.tankBarrel));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.lightTankTurret));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.mediumTankTurret));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.heavyTankTurret));

            /// Tank Ammo
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.tankShellHE));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.tankShell));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.aaShellTank));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.tankBullet));
        }

        if (!CARS) {
            for (int i = 0; i < LandVehicleType.types_car.size(); i++) {
                LandVehicleType truckType = (LandVehicleType) LandVehicleType.types_car.get(i);
                amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(truckType.przedmiot));
            }

            /// Car parts
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.smallCarChassis));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.towBar));
        }

        if (!CANNONS) {
            for (int i = 0; i < CannonType.types_cannon.size(); i++) {
                CannonType cannonType = (CannonType) CannonType.types_cannon.get(i);
                amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(cannonType.przedmiot));
            }

            /// Artillery parts & ammo
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.aaBarrel));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.gunShield));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.aaShell));
        }

        if (!PLANES) {
            for (int i = 0; i < PlaneType.types_plane.size(); i++) {
                PlaneType planetypenew = (PlaneType) PlaneType.types_plane.get(i);
                if(planetypenew.nationE != NationEnum.DEV){
                    amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(planetypenew.przedmiot));
                }
            }

            /// Plane fuel & tools
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.planeFuel));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.planeBlowTorch));

            /// Plane parts
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.biplaneWing));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.woodenPropeller));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.woodenTail));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.triplaneWing));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.woodenCockpit));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.metalTail));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.passengerBay));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.bombBay));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.metalCockpit));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.advancedMetalCockpit));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.metalNose));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.metalPropeller));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.metalWingSection));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.metalWing));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.metalWingMG));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.metalWingPropv4));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.metalWingPropv6));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.metalWingPropv8));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.metalWingPropRot));

            /// Plane ammo & bombs
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.rocketAircraft));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.rocketAircraftPanzer));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.bulletAircraft));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.smallBomb));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.largeBomb));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.napalm));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.panzerBomb));
        }

        /// Współdzielone: Land Vehicles (TANKS + CARS)
        if (!TANKS && !CARS) {
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.largeWheel));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.vehicleFuel));
        }

        /// Współdzielone: Pojazdy naziemne i działa (TANKS + CARS + CANNONS)
        if (!TANKS && !CARS && !CANNONS) {
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(mod_Vehicles.vehicleWorkbench));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.vehicleBlowTorch));
        }

        /// Współdzielone: Pojazdy z silnikiem (TANKS + CARS + PLANES)
        if (!TANKS && !CARS && !PLANES) {
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.piston));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.smallEngine));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.mediumEngine));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.largeEngine));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.rotaryEngine));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.redstoneCoil));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.denseredRedstoneCoil));
        }

        /// Współdzielone: TANKS + PLANES
        if (!TANKS && !PLANES) {
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.machinegun));
        }

        /// Współdzielone: Wszystkie kategorie (TANKS + CARS + CANNONS + PLANES)
        if (!TANKS && !CARS && !CANNONS && !PLANES) {
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.vehicleSeat));
            amiHelpers.getItemBlacklist().addItemToBlacklist(new ItemStack(ww2Parts.wheel));
        }
    }

    // TODO poustawiać zaleznosci... + recipe zwykłe też brak.
}
