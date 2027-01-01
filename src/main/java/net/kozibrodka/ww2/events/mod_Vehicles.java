package net.kozibrodka.ww2.events;

import net.fabricmc.loader.api.FabricLoader;
import net.glasslauncher.mods.gcapi3.api.ConfigRoot;
import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.block.BlockPlaneWorkbench;
import net.kozibrodka.ww2.events.glasscfg.WW2CFG;
import net.kozibrodka.ww2.events.json.ItemModelRegistry;
import net.kozibrodka.ww2.item.*;
import net.kozibrodka.ww2.item.camo.CamoBoxFokkerColors;
import net.kozibrodka.ww2.item.camo.FokkerCamo;
import net.kozibrodka.ww2.properties.*;
import net.kozibrodka.ww2.properties.cannon.Properties_Bofors;
import net.kozibrodka.ww2.properties.cannon.Properties_Flakvierling;
import net.kozibrodka.ww2.properties.car.PropertiesClassic_Jeep;
import net.kozibrodka.ww2.properties.car.PropertiesClassic_Kubelwagen;
import net.kozibrodka.ww2.properties.plane.*;
import net.kozibrodka.ww2.properties.tank.PropertiesClassic_Panzer;
import net.kozibrodka.ww2.properties.tank.PropertiesClassic_Sherman;
import net.kozibrodka.ww2.block.BlockVehicleWorkbench;
import net.kozibrodka.ww2.recipe.PlaneRecipeRegistry;
import net.kozibrodka.ww2.recipe.VehicleRecipeRegistry;
import net.mine_diver.unsafeevents.listener.EventListener;
import net.mine_diver.unsafeevents.listener.ListenerPriority;
import net.minecraft.achievement.Achievement;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.modificationstation.stationapi.api.event.achievement.AchievementRegisterEvent;
import net.modificationstation.stationapi.api.event.recipe.RecipeRegisterEvent;
import net.modificationstation.stationapi.api.event.registry.BlockRegistryEvent;
import net.modificationstation.stationapi.api.event.registry.ItemRegistryEvent;
import net.modificationstation.stationapi.api.mod.entrypoint.Entrypoint;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.Namespace;
import net.modificationstation.stationapi.api.util.Null;

import java.util.HashMap;
import java.util.Map;

public class mod_Vehicles {

    @ConfigRoot(value = "WW2CFG", visibleName = "WW2 Config")
    public static final WW2CFG ww2Glass = new WW2CFG();

    @Entrypoint.Namespace
    public static  Namespace MOD_ID = Null.get();

    public static boolean DEV_ENV;

    @EventListener
    public void registerItems(ItemRegistryEvent event) {

        DEV_ENV = FabricLoader.getInstance().isDevelopmentEnvironment();
        boolean PLANES = mod_Vehicles.ww2Glass.register_PLANE;
        boolean TANKS = mod_Vehicles.ww2Glass.register_TANK;
        boolean CARS = mod_Vehicles.ww2Glass.register_TRUCK;
        boolean CANNONS = mod_Vehicles.ww2Glass.register_CANNON;

        if(DEV_ENV){
            Thread timerFix = new Thread(() -> {
                try {
                    Thread.sleep(Long.MAX_VALUE);
                } catch (InterruptedException ignored) {}
            }, "Windows-Timer-1ms-Fix");
            timerFix.setDaemon(true);
            timerFix.start();
        }

        /// Classic
        //tank
        new LandVehicleType(new PropertiesClassic_Sherman());
        new LandVehicleType(new PropertiesClassic_Panzer());
        //truck
        new LandVehicleType(new PropertiesClassic_Jeep());
        new LandVehicleType(new PropertiesClassic_Kubelwagen());
        //cannon
//        new CannonType(new Properties_Pak40());
        new CannonType(new Properties_Bofors());
        new CannonType(new Properties_Flakvierling());
        //plane

        new PlaneType(new Properties_Biplane());
        new PlaneType(new Properties_TwoSeaterBiplane());
        new PlaneType(new Properties_Camel());
        new PlaneType(new Properties_Fokker());
        new PlaneType(new Properties_Mustang());
        new PlaneType(new Properties_Spitfire());
        new PlaneType(new Properties_BF109());
        new PlaneType(new PropertiesClassic_DevFokker());

        /// OLD
//        if(true) {
//            new TankType(new PropertiesOld_M41());
//            new TankType(new PropertiesOld_T34());
//            new TankType(new PropertiesOld_Panzer4G());
//            new TankType(new PropertiesOld_Panzer4H());
//            new TankType(new PropertiesOld_Hummel());
//            new TankType(new PropertiesOld_Flakpanzer4());
//        }
//
//        if(true) {
//            new TankType(new Properties_Tiger1());
//            new TankType(new Properties_Tiger2()); /// TIGER-2 PSUJE RECIPE - bo dodaje pustą
//
//            new TruckType(new Properties_WillyJeep());
//            new TruckType(new Properties_VWType82());
//        }

        /// UPDATE! - dodajemy Itemy, ale ukrywamy w AMI + nie dodajemy recipes.
        /// Chyba że jedynie te itemyVehicles będą znikać - aby nie było spawnienia z ukrytych itemów dziwnych pojazdów?..?..?

        /// Register Tanks
        for (int i = 0; i < LandVehicleType.types_tank.size(); i++) {
            LandVehicleType tankType = (LandVehicleType) LandVehicleType.types_tank.get(i);
            if(TANKS){
                System.out.println("mod_WW2 added tank: " + tankType.longName);
            }

            tankMapping.put(tankType.name, tankType);
            if(tankType.nationE != NationEnum.DEV || DEV_ENV) {
                tankType.przedmiot = new ItemTank(Identifier.of(MOD_ID, tankType.name), tankType.name).setTranslationKey(MOD_ID, tankType.name).setMaxCount(1);
                ItemModelRegistry.registerJsonVehicleIcons(Identifier.of(MOD_ID, tankType.name), Identifier.of(MOD_ID, "item/icon/tank/"+tankType.name));
            }
        }

        /// Register Trucks
        for (int i = 0; i < LandVehicleType.types_car.size(); i++) {
            LandVehicleType truckType = (LandVehicleType) LandVehicleType.types_car.get(i);
            if(CARS){
                System.out.println("mod_WW2 added truck: " + truckType.longName);
            }

            truckMapping.put(truckType.name, truckType);
            if(truckType.nationE != NationEnum.DEV || DEV_ENV) {
                truckType.przedmiot = new ItemCar(Identifier.of(MOD_ID, truckType.name), truckType.name).setTranslationKey(MOD_ID, truckType.name).setMaxCount(1);
                ItemModelRegistry.registerJsonVehicleIcons(Identifier.of(MOD_ID, truckType.name), Identifier.of(MOD_ID, "item/icon/car/"+truckType.name));
            }
        }

        /// Register Cannons
        for (int i = 0; i < CannonType.types_cannon.size(); i++) {
            CannonType cannonType = (CannonType) CannonType.types_cannon.get(i);
            if(CANNONS){
                System.out.println("mod_WW2 added cannon: " + cannonType.longName);
            }

            cannonMapping.put(cannonType.name, cannonType);
            if(cannonType.nationE != NationEnum.DEV || DEV_ENV) {
                cannonType.przedmiot = new ItemCannon(Identifier.of(MOD_ID, cannonType.name), cannonType.name).setTranslationKey(MOD_ID, cannonType.name).setMaxCount(1);
                ItemModelRegistry.registerJsonVehicleIcons(Identifier.of(MOD_ID, cannonType.name), Identifier.of(MOD_ID, "item/icon/cannon/"+cannonType.name));
            }
        }

        /// Register Planes
        for (int i = 0; i < PlaneType.types_plane.size(); i++) {
            PlaneType planetypenew = (PlaneType) PlaneType.types_plane.get(i);
            if(PLANES){
                System.out.println("mod_WW2 added plane : " + planetypenew.longName);
            }

            planeMappingNew.put(planetypenew.name, planetypenew);
            if(planetypenew.nationE != NationEnum.DEV || DEV_ENV) {
                planetypenew.przedmiot = new ItemPlaneNew(Identifier.of(MOD_ID, planetypenew.name), planetypenew.name).setTranslationKey(MOD_ID, planetypenew.name).setMaxCount(1);
                ItemModelRegistry.registerJsonVehicleIcons(Identifier.of(MOD_ID, planetypenew.name), Identifier.of(MOD_ID, "item/icon/plane/"+planetypenew.name));
            }
        }

        if(DEV_ENV) {
            wrenchGoldDebug = new GoldWrenchDev(Identifier.of(MOD_ID, "wrenchGoldDebug")).setTranslationKey(MOD_ID, "wrenchGoldDebug");
        }


        camo_Fokker_colors = new FokkerCamo(
                Identifier.of(MOD_ID, "camoFokker_colors"),
                VehEnum.PLANE,
                "Fokker Dr.1",
                0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15
        ).setTranslationKey(MOD_ID, "camoFokker_colors");

//        camoFokker_colors = new ItemVehicleCamo(
//                Identifier.of(MOD_ID, "camo_sherman"),
//                new VehEnum[]{VehEnum.TANK},
//                new String[]{"Sherman"},
//                1, 2, 3
//        );

        skinBox_FokkerColors = new CamoBoxFokkerColors(Identifier.of(MOD_ID, "crateCamoFokker_colors")).setTranslationKey(MOD_ID, "crateCamoFokker_colors");


    }

    @EventListener
    public void registerBlocks(BlockRegistryEvent samolotAddEvent) {
        vehicleWorkbench = new BlockVehicleWorkbench(Identifier.of(MOD_ID, "vehicleWorkbench")).setTranslationKey(MOD_ID, "vehicleWorkbench").setHardness(5F).setResistance(10F).setSoundGroup(Block.METAL_SOUND_GROUP);
        planeWorkbench = new BlockPlaneWorkbench(Identifier.of(MOD_ID, "planeWorkbench")).setTranslationKey(MOD_ID, "planeWorkbench").setHardness(5F).setResistance(10F).setSoundGroup(Block.METAL_SOUND_GROUP);
    }

    @EventListener
    public void registerRecipes(RecipeRegisterEvent event){
        VehicleRecipeRegistry.getInstance().initVehicleRecipe();
        PlaneRecipeRegistry.getInstance().initPlaneRecipe();
    }

    public static LandVehicleType getTankType(String s) {
        return (LandVehicleType) tankMapping.get(s);
    }
    public static LandVehicleType getTruckType(String s) {
        return (LandVehicleType) truckMapping.get(s);
    }
    public static CannonType getCannonType(String s) {return (CannonType) cannonMapping.get(s);}
    public static PlaneType getPlaneTypeNew(String s) {return (PlaneType) planeMappingNew.get(s);} //todo Rename all "new" later also "machineproperties to plane"

    private static final Map<String, LandVehicleType> tankMapping = new HashMap<>();
    private static final Map<String, LandVehicleType> truckMapping = new HashMap<>();
    private static final Map<String, CannonType> cannonMapping = new HashMap<>();
    private static final Map<String, PlaneType> planeMappingNew = new HashMap<>();

    public static Achievement craftPlane;
    public static Achievement startPlane;
    public static Achievement shootGhast;
    public static Achievement maxSpeed;
    public static Achievement dropNapalm;

    @EventListener(priority = ListenerPriority.HIGH) //highest
    public void registerAchievements(AchievementRegisterEvent event) { ///  TemplateAchievement ?????
//        craftPlane = new Achievement(230, MOD_ID.id("craftPlane").toString(), -5, 4, ww2Parts.woodenPropeller, Achievements.ACQUIRE_IRON).addStat();
//        startPlane = new Achievement(231, MOD_ID.id("startPlane").toString(), -7, 4, ww2Parts.smallEngine, craftPlane).addStat();
//        shootGhast = new Achievement(232, MOD_ID.id("shootGhast").toString(), -9, 4, ww2Parts.bullet, startPlane).addStat();
//        maxSpeed = new Achievement(233, MOD_ID.id("maxSpeed").toString(), -7, 2, ww2Parts.metalPropeller, startPlane).addStat();
//        dropNapalm = new Achievement(234, MOD_ID.id("dropNapalm").toString(), -7, 6, ww2Parts.napalm, startPlane).addStat();
    }


    public static Block vehicleWorkbench;
    public static Block planeWorkbench;
    public static Item wrenchGoldDebug;
    public static Item devGunDebug;
    public static Item camo_Fokker_colors;
    public static Item skinBox_FokkerColors;

    /// Itemsy Pojazdów

    public static Item tankClassic_Sherman; //todo rename all - jaki schemat? vehicleType_name_starość
    public static Item tankClassic_Panzer;
    public static Item tankClassic_WillysJeep;
    public static Item tankClassic_Kubelwagen;

    public static Item cannonClassic_Bofors;
    public static Item cannonClassic_Flakvierling;
    public static Item cannonClassic_Pak40; // UNUSED

    public static Item planeClassic_Fokker;
    public static Item planeClassic_BF109;
    public static Item planeClassic_Mustang;
    public static Item planeClassic_Camel;
    public static Item planeClassic_Spitfire;
    public static Item planeClassic_Biplane;
    public static Item planeClassic_TwoSeaterBiplane;



    public static Item planeClassic_DevFokker;

    /// śmieci
    public static Item vehicleOld_M41;
    public static Item vehicleOld_Panzer4G;
    public static Item vehicleOld_Panzer4H;
    public static Item vehicleOld_T34;
    public static Item vehicleOld_Hummel;
    public static Item vehicleOld_Flakpanzer4;
    public static Item vehicle_VWType82;
    public static Item vehicle_WillyJeep;
    public static Item vehicle_Tiger1;
    public static Item vehicle_Tiger2;
    /// śmieci

}
