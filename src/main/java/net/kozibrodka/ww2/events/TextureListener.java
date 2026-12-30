package net.kozibrodka.ww2.events;

import net.fabricmc.loader.api.FabricLoader;
import net.kozibrodka.ww2.entity.*;
import net.kozibrodka.ww2.entity.bullet.*;
import net.kozibrodka.ww2.entity.old.EntityAAShell_OLD;
import net.kozibrodka.ww2.entity.old.EntityShell_OLD;
import net.kozibrodka.ww2.render.*;
import net.kozibrodka.ww2.render.bullet.*;
import net.mine_diver.unsafeevents.listener.EventListener;
import net.modificationstation.stationapi.api.client.event.render.entity.EntityRendererRegisterEvent;
import net.modificationstation.stationapi.api.client.event.texture.TextureRegisterEvent;
import net.modificationstation.stationapi.api.client.texture.atlas.Atlases;
import net.modificationstation.stationapi.api.mod.entrypoint.Entrypoint;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.Namespace;
import net.modificationstation.stationapi.api.util.Null;

public class TextureListener {

    @Entrypoint.Namespace
    public static  Namespace MOD_ID = Null.get();

    @EventListener
    public void registerTextures(TextureRegisterEvent event) {
        boolean DEV_ENV = FabricLoader.getInstance().isDevelopmentEnvironment();

        ww2Parts.vehicleFuel.setTexture(Identifier.of(MOD_ID, "item/FuelCan"));
        ww2Parts.tankShell.setTexture(Identifier.of(MOD_ID, "item/TankShell"));
        ww2Parts.tankShellHE.setTexture(Identifier.of(MOD_ID, "item/TankShellHE"));
        ww2Parts.tankBullet.setTexture(Identifier.of(MOD_ID, "item/TankBullet"));
        ww2Parts.aaShellTank.setTexture(Identifier.of(MOD_ID, "item/AAShellTank"));
        ww2Parts.vehicleBlowTorch.setTexture(Identifier.of(MOD_ID, "item/blowtorch"));
        ww2Parts.itemGunMachineGun.setTexture(Identifier.of(MOD_ID, "item/PlaneGun"));
        ww2Parts.aaShell.setTexture(Identifier.of(MOD_ID, "item/AAShell"));

        ww2Parts.bulletAircraft.setTexture(Identifier.of(MOD_ID, "item/Bullet"));
        ww2Parts.aaShell.setTexture(Identifier.of(MOD_ID, "item/AAShell"));
        ww2Parts.rocketAircraft.setTexture(Identifier.of(MOD_ID, "item/RocketAir"));
        ww2Parts.rocketAircraftPanzer.setTexture(Identifier.of(MOD_ID, "item/RocketAirP"));
        ww2Parts.smallBomb.setTexture(Identifier.of(MOD_ID, "item/Bomb"));
        ww2Parts.panzerBomb.setTexture(Identifier.of(MOD_ID, "item/PanzerBomb"));
        ww2Parts.largeBomb.setTexture(Identifier.of(MOD_ID, "item/BigBomb"));
        ww2Parts.napalm.setTexture(Identifier.of(MOD_ID, "item/Napalm"));
        ww2Parts.planeFuel.setTexture(Identifier.of(MOD_ID, "item/FuelCanPlane"));
        ww2Parts.planeBlowTorch.setTexture(Identifier.of(MOD_ID, "item/blowtorchPlane"));
        ww2Parts.itemGunAircraft.setTexture(Identifier.of(MOD_ID, "item/PlaneGun"));
        ww2Parts.itemGunAircraftRocket.setTexture(Identifier.of(MOD_ID, "item/PlaneGun"));
        ww2Parts.itemGunAircraftRocketPanzer.setTexture(Identifier.of(MOD_ID, "item/PlaneGun"));

        if(DEV_ENV) {
            mod_Vehicles.wrenchGoldDebug.setTexture(Identifier.of(MOD_ID, "item/itemWrenchGold"));
        }

        veh_work_top = registerBlockTexture("block/VehicleWorkbenchTop");
        veh_work_bottom = registerBlockTexture("block/WorkSide");
        veh_work_side = registerBlockTexture("block/WorkBot");
        plane_work_top = registerBlockTexture("block/PlaneWorkbenchTop");




            ww2Parts.smallEngine.setTexture(Identifier.of(MOD_ID, "item/part/V4Engine"));
            ww2Parts.mediumEngine.setTexture(Identifier.of(MOD_ID, "item/part/V6Engine"));
            ww2Parts.largeEngine.setTexture(Identifier.of(MOD_ID, "item/part/V8Engine"));
            ww2Parts.rotaryEngine.setTexture(Identifier.of(MOD_ID, "item/part/RotaryEngine"));
            ww2Parts.piston.setTexture(Identifier.of(MOD_ID, "item/part/EnginePiston"));
            ww2Parts.machinegun.setTexture(Identifier.of(MOD_ID, "item/part/Machinegun"));
            ww2Parts.aaBarrel.setTexture(Identifier.of(MOD_ID, "item/part/AABarrel"));
//            ww2Parts.symbolGerman.setTexture(Identifier.of(MOD_ID, "item/part/SymbolGerman"));
//            ww2Parts.symbolAmerican.setTexture(Identifier.of(MOD_ID, "item/part/SymbolAmerican"));
//            ww2Parts.symbolBritish.setTexture(Identifier.of(MOD_ID, "item/part/SymbolBritish"));
//            ww2Parts.symbolRussian.setTexture(Identifier.of(MOD_ID, "item/part/SymbolRussian"));


            ww2Parts.redstoneCoil.setTexture(Identifier.of(MOD_ID, "item/part/RedstoneCoil"));
            ww2Parts.denseredRedstoneCoil.setTexture(Identifier.of(MOD_ID, "item/part/DenseredRedstoneCoil"));
            ww2Parts.largeWheel.setTexture(Identifier.of(MOD_ID, "item/part/LargeWheel"));
            ww2Parts.smallCarChassis.setTexture(Identifier.of(MOD_ID, "item/part/SmallCarChassis"));
            ww2Parts.lightTankBody.setTexture(Identifier.of(MOD_ID, "item/part/LightTankBody"));
            ww2Parts.mediumTankBody.setTexture(Identifier.of(MOD_ID, "item/part/MediumTankBody"));
            ww2Parts.heavyTankBody.setTexture(Identifier.of(MOD_ID, "item/part/HeavyTankBody"));
            ww2Parts.advancedTankBody.setTexture(Identifier.of(MOD_ID, "item/part/AdvancedTankBody"));
            ww2Parts.tankBarrel.setTexture(Identifier.of(MOD_ID, "item/part/TankBarrel"));
            ww2Parts.gunShield.setTexture(Identifier.of(MOD_ID, "item/part/GunShield"));
            ww2Parts.lightTankTurret.setTexture(Identifier.of(MOD_ID, "item/part/LightTankTurret"));
            ww2Parts.mediumTankTurret.setTexture(Identifier.of(MOD_ID, "item/part/MediumTankTurret"));
            ww2Parts.heavyTankTurret.setTexture(Identifier.of(MOD_ID, "item/part/HeavyTankTurret"));
            ww2Parts.trackPiece.setTexture(Identifier.of(MOD_ID, "item/part/TrackPiece"));
            ww2Parts.towBar.setTexture(Identifier.of(MOD_ID, "item/part/Towbar"));
            ww2Parts.caterpillarTrack.setTexture(Identifier.of(MOD_ID, "item/part/CaterpillarTrack"));


            ww2Parts.biplaneWing.setTexture(Identifier.of(MOD_ID, "item/part/BiplaneWing"));
            ww2Parts.woodenTail.setTexture(Identifier.of(MOD_ID, "item/part/WoodenTail"));
            ww2Parts.woodenPropeller.setTexture(Identifier.of(MOD_ID, "item/part/WoodenPropeller"));
            ww2Parts.triplaneWing.setTexture(Identifier.of(MOD_ID, "item/part/TriplaneWing"));
            ww2Parts.woodenCockpit.setTexture(Identifier.of(MOD_ID, "item/part/WoodenCockpit"));
            ww2Parts.wheel.setTexture(Identifier.of(MOD_ID, "item/part/Wheel"));
            ww2Parts.metalWingMG.setTexture(Identifier.of(MOD_ID, "item/part/MetalWingMG"));
            ww2Parts.metalTail.setTexture(Identifier.of(MOD_ID, "item/part/MetalTail"));
            ww2Parts.bombBay.setTexture(Identifier.of(MOD_ID, "item/part/BombBay"));
            ww2Parts.metalNose.setTexture(Identifier.of(MOD_ID, "item/part/MetalNose"));
            ww2Parts.metalWing.setTexture(Identifier.of(MOD_ID, "item/part/MetalWing"));
            ww2Parts.metalWingSection.setTexture(Identifier.of(MOD_ID, "item/part/MetalWingSection"));
            ww2Parts.metalCockpit.setTexture(Identifier.of(MOD_ID, "item/part/MetalCockpit"));
            ww2Parts.advancedMetalCockpit.setTexture(Identifier.of(MOD_ID, "item/part/AdvancedMetalCockpit"));
            ww2Parts.passengerBay.setTexture(Identifier.of(MOD_ID, "item/part/PassengerBay"));
            ww2Parts.metalPropeller.setTexture(Identifier.of(MOD_ID, "item/part/MetalPropeller"));
            ww2Parts.metalWingPropv4.setTexture(Identifier.of(MOD_ID, "item/part/MetalWingProp"));
            ww2Parts.metalWingPropv6.setTexture(Identifier.of(MOD_ID, "item/part/MetalWingProp"));
            ww2Parts.metalWingPropv8.setTexture(Identifier.of(MOD_ID, "item/part/MetalWingProp"));
            ww2Parts.metalWingPropRot.setTexture(Identifier.of(MOD_ID, "item/part/MetalWingProp"));
            ww2Parts.vehicleSeat.setTexture(Identifier.of(MOD_ID, "item/part/vehicleseat"));


        mod_Vehicles.skinBox_FokkerColors.setTexture(Identifier.of(MOD_ID, "item/camo/camoCrateFokker"));
        fokker_camo_red = registerItemTexture("item/camo/Fokker_icon_red");
        fokker_camo_black = registerItemTexture("item/camo/Fokker_icon_black");
        fokker_camo_green = registerItemTexture("item/camo/Fokker_icon_green");
        fokker_camo_brown = registerItemTexture("item/camo/Fokker_icon_brown");
        fokker_camo_blue = registerItemTexture("item/camo/Fokker_icon_blue");
        fokker_camo_purple = registerItemTexture("item/camo/Fokker_icon_purple");
        fokker_camo_cyan = registerItemTexture("item/camo/Fokker_icon_cyan");
        fokker_camo_lightgray = registerItemTexture("item/camo/Fokker_icon_lightgray");
        fokker_camo_gray = registerItemTexture("item/camo/Fokker_icon_gray");
        fokker_camo_pink = registerItemTexture("item/camo/Fokker_icon_pink");
        fokker_camo_lime = registerItemTexture("item/camo/Fokker_icon_lime");
        fokker_camo_yellow = registerItemTexture("item/camo/Fokker_icon_yellow");
        fokker_camo_lightblue = registerItemTexture("item/camo/Fokker_icon_lightblue");
        fokker_camo_magenta = registerItemTexture("item/camo/Fokker_icon_magenta");
        fokker_camo_orange = registerItemTexture("item/camo/Fokker_icon_orange");
        fokker_camo_white = registerItemTexture("item/camo/Fokker_icon_white");

    }

    @EventListener
    public static void registerEntityRenderers(EntityRendererRegisterEvent event) { /// może zawierać outdated klasy
        event.renderers.put(EntityShell_OLD.class, new RenderShell_OLD());
        event.renderers.put(SdkVehicleCannonShell.class, new RenderShell()); //todo, rendery powinny być dla podKlas HE, AP ... itd..
        event.renderers.put(EntityAAShell_OLD.class, new RenderAAShell());
        event.renderers.put(SdkEntityAAShell.class, new RenderAAShell());
        event.renderers.put(ShellAA.class, new RenderAAShell());
        event.renderers.put(BulletTankLMG.class, new RenderBulletTankMG());
        event.renderers.put(EntityTank.class, new RenderTank());
        event.renderers.put(EntityTruck.class, new RenderTruck());
        event.renderers.put(EntityCannon.class, new RenderCannon());

        event.renderers.put(EntityPlaneNew.class, new RenderPlaneNew());
        event.renderers.put(EntityBomb.class, new RenderBomb());
        event.renderers.put(BulletAircraft.class, new RenderBulletAircraft());
        event.renderers.put(BulletAircraftRocket.class, new RenderBulletRocket());

        /// HIDE TO SHOW PASSSEAT DEBUG MODEL
        if(mod_Vehicles.ww2Glass.dev_donfig.debugPassSeats) {
            /// puste ewentualnie wtedy - biały square
//            event.renderers.put(EntityPassengerSeat.class, new RenderTestSeatBoat());
            event.renderers.put(EntityPassengerSeat.class, new RenderTestPassShell());
        }else{
            event.renderers.put(EntityPassengerSeat.class, new RenderPassSeat());
        }
    }

    private int registerBlockTexture(String s) {
        if(s == null) {
            return 0;
        }
        return Atlases.getStationTerrain().addTexture(Identifier.of(MOD_ID, s)).index;
    }

    private int registerItemTexture(String s) {
        if(s == null) {
            return 0;
        }
        return Atlases.getStationGuiItems().addTexture(Identifier.of(MOD_ID, s)).index;
    }

    public static int veh_work_top;
    public static int veh_work_bottom;
    public static int veh_work_side;
    public static int plane_work_top;
    public static int fokker_camo_red, fokker_camo_black, fokker_camo_green, fokker_camo_brown, fokker_camo_blue, fokker_camo_purple, fokker_camo_cyan, fokker_camo_lightgray, fokker_camo_gray, fokker_camo_pink, fokker_camo_lime, fokker_camo_yellow, fokker_camo_lightblue, fokker_camo_magenta, fokker_camo_orange, fokker_camo_white;
}
