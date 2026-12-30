package net.kozibrodka.ww2.events;

import net.kozibrodka.ww2.item.gun.SdkItemGunAircraft;
import net.kozibrodka.ww2.item.gun.SdkItemGunAircraftRocket;
import net.kozibrodka.ww2.item.gun.SdkItemGunAircraftRocketPanzer;
import net.kozibrodka.ww2.item.gun.SdkItemGunMachineGun;
import net.kozibrodka.ww2.utils.WW2Utils;
import net.mine_diver.unsafeevents.listener.EventListener;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.modificationstation.stationapi.api.event.registry.ItemRegistryEvent;
import net.modificationstation.stationapi.api.mod.entrypoint.Entrypoint;
import net.modificationstation.stationapi.api.template.item.TemplateItem;
import net.modificationstation.stationapi.api.util.Identifier;
import net.modificationstation.stationapi.api.util.Namespace;
import net.modificationstation.stationapi.api.util.Null;

public class ww2Parts {
    @Entrypoint.Namespace
    public static Namespace MOD_ID = Null.get();

//    @EventListener(priority = ListenerPriority.HIGHEST)
    @EventListener
    public void registerItems(ItemRegistryEvent event) {

        //todo podzielić to sensownie, bo logiki ładowania nie będzie - ukrywanie w AMI jedynie oraz recept. przeniose wszystkie itemy do ww2Parts oprócz pojazdów.

        /// SILNIKI - universalne również
        piston =  new TemplateItem(Identifier.of(MOD_ID, "piston")).setTranslationKey(MOD_ID, "piston").setMaxCount(16);
        smallEngine =  new TemplateItem(Identifier.of(MOD_ID, "smallEngine")).setTranslationKey(MOD_ID, "smallEngine").setMaxCount(4);
        mediumEngine =  new TemplateItem(Identifier.of(MOD_ID, "mediumEngine")).setTranslationKey(MOD_ID, "mediumEngine").setMaxCount(4);
        largeEngine =  new TemplateItem(Identifier.of(MOD_ID, "largeEngine")).setTranslationKey(MOD_ID, "largeEngine").setMaxCount(4);
        rotaryEngine =  new TemplateItem(Identifier.of(MOD_ID, "rotaryEngine")).setTranslationKey(MOD_ID, "rotaryEngine").setMaxCount(4);

        /// PALIWO
        vehicleFuel =  new TemplateItem(Identifier.of(MOD_ID, "vehicleFuel")).setTranslationKey(MOD_ID, "vehicleFuel");
        planeFuel = new TemplateItem(Identifier.of(MOD_ID, "planeFuel")).setTranslationKey(MOD_ID, "planeFuel");
        vehicleBlowTorch = new TemplateItem(Identifier.of(MOD_ID, "vehicleBlowTorch")).setTranslationKey(MOD_ID, "vehicleBlowTorch").setMaxCount(1).setMaxDamage(64);
        planeBlowTorch = new TemplateItem(Identifier.of(MOD_ID, "planeBlowTorch")).setTranslationKey(MOD_ID, "planeBlowTorch").setMaxCount(1).setMaxDamage(64);

        /// Universal parts
        redstoneCoil =  new TemplateItem(Identifier.of(MOD_ID, "redstoneCoil")).setTranslationKey(MOD_ID, "redstoneCoil").setMaxCount(16);
        denseredRedstoneCoil =  new TemplateItem(Identifier.of(MOD_ID, "denseredRedstoneCoil")).setTranslationKey(MOD_ID, "denseredRedstoneCoil").setMaxCount(16);
        vehicleSeat =  new TemplateItem(Identifier.of(MOD_ID, "vehicleSeat")).setTranslationKey(MOD_ID, "vehicleSeat").setMaxCount(8);

        /// Land Vehicle parts
        largeWheel =  new TemplateItem(Identifier.of(MOD_ID, "largeWheel")).setTranslationKey(MOD_ID, "largeWheel").setMaxCount(4);

        /// Car parts
        smallCarChassis =  new TemplateItem(Identifier.of(MOD_ID, "smallCarChassis")).setTranslationKey(MOD_ID, "smallCarChassis").setMaxCount(4);
        towBar =  new TemplateItem(Identifier.of(MOD_ID, "towBar")).setTranslationKey(MOD_ID, "towBar").setMaxCount(4);

        /// Tank parts
        trackPiece =  new TemplateItem(Identifier.of(MOD_ID, "trackPiece")).setTranslationKey(MOD_ID, "trackPiece").setMaxCount(32);
        caterpillarTrack =  new TemplateItem(Identifier.of(MOD_ID, "caterpillarTrack")).setTranslationKey(MOD_ID, "caterpillarTrack").setMaxCount(8);
        lightTankBody =  new TemplateItem(Identifier.of(MOD_ID, "lightTankBody")).setTranslationKey(MOD_ID, "lightTankBody").setMaxCount(4);
        mediumTankBody =  new TemplateItem(Identifier.of(MOD_ID, "mediumTankBody")).setTranslationKey(MOD_ID, "mediumTankBody").setMaxCount(4);
        heavyTankBody =  new TemplateItem(Identifier.of(MOD_ID, "heavyTankBody")).setTranslationKey(MOD_ID, "heavyTankBody").setMaxCount(4);
        advancedTankBody =  new TemplateItem(Identifier.of(MOD_ID, "advancedTankBody")).setTranslationKey(MOD_ID, "advancedTankBody").setMaxCount(4);
        tankBarrel =  new TemplateItem(Identifier.of(MOD_ID, "tankBarrel")).setTranslationKey(MOD_ID, "tankBarrel").setMaxCount(4);
        lightTankTurret =  new TemplateItem(Identifier.of(MOD_ID, "lightTankTurret")).setTranslationKey(MOD_ID, "lightTankTurret").setMaxCount(4);
        mediumTankTurret =  new TemplateItem(Identifier.of(MOD_ID, "mediumTankTurret")).setTranslationKey(MOD_ID, "mediumTankTurret").setMaxCount(4);
        heavyTankTurret =  new TemplateItem(Identifier.of(MOD_ID, "heavyTankTurret")).setTranslationKey(MOD_ID, "heavyTankTurret").setMaxCount(4);

        /// Altilerry parts
        gunShield =  new TemplateItem(Identifier.of(MOD_ID, "gunShield")).setTranslationKey(MOD_ID, "gunShield").setMaxCount(4);
        aaBarrel = new TemplateItem(Identifier.of(MOD_ID, "aaBarrel")).setTranslationKey(MOD_ID, "aaBarrel").setMaxCount(4);

        /// Plane parts
        wheel =  new TemplateItem(Identifier.of(MOD_ID, "wheel")).setTranslationKey(MOD_ID, "wheel").setMaxCount(12);
        biplaneWing = new TemplateItem(Identifier.of(MOD_ID, "biplaneWing")).setTranslationKey(MOD_ID, "biplaneWing").setMaxCount(8);
        woodenPropeller =  new TemplateItem(Identifier.of(MOD_ID, "woodenPropeller")).setTranslationKey(MOD_ID, "woodenPropeller").setMaxCount(4);
        woodenTail =  new TemplateItem(Identifier.of(MOD_ID, "woodenTail")).setTranslationKey(MOD_ID, "woodenTail").setMaxCount(4);
        triplaneWing =  new TemplateItem(Identifier.of(MOD_ID, "triplaneWing")).setTranslationKey(MOD_ID, "triplaneWing").setMaxCount(8);
        woodenCockpit =  new TemplateItem(Identifier.of(MOD_ID, "woodenCockpit")).setTranslationKey(MOD_ID, "woodenCockpit").setMaxCount(4);

        metalTail =  new TemplateItem(Identifier.of(MOD_ID, "metalTail")).setTranslationKey(MOD_ID, "metalTail").setMaxCount(4);
        passengerBay =  new TemplateItem(Identifier.of(MOD_ID, "passengerBay")).setTranslationKey(MOD_ID, "passengerBay").setMaxCount(4);
        bombBay =  new TemplateItem(Identifier.of(MOD_ID, "bombBay")).setTranslationKey(MOD_ID, "bombBay").setMaxCount(4);
        metalCockpit =  new TemplateItem(Identifier.of(MOD_ID, "metalCockpit")).setTranslationKey(MOD_ID, "metalCockpit").setMaxCount(4);
        advancedMetalCockpit =  new TemplateItem(Identifier.of(MOD_ID, "advancedMetalCockpit")).setTranslationKey(MOD_ID, "advancedMetalCockpit").setMaxCount(2);
        metalNose =  new TemplateItem(Identifier.of(MOD_ID, "metalNose")).setTranslationKey(MOD_ID, "metalNose").setMaxCount(4);
        metalPropeller =  new TemplateItem(Identifier.of(MOD_ID, "metalPropeller")).setTranslationKey(MOD_ID, "metalPropeller").setMaxCount(4);
        metalWingSection =  new TemplateItem(Identifier.of(MOD_ID, "metalWingSection")).setTranslationKey(MOD_ID, "metalWingSection").setMaxCount(8);
        metalWing =  new TemplateItem(Identifier.of(MOD_ID, "metalWing")).setTranslationKey(MOD_ID, "metalWing").setMaxCount(8);
        metalWingMG =  new TemplateItem(Identifier.of(MOD_ID, "metalWingMG")).setTranslationKey(MOD_ID, "metalWingMG").setMaxCount(8);
        metalWingPropv4 =  new TemplateItem(Identifier.of(MOD_ID, "metalWingpPropv4")).setTranslationKey(MOD_ID, "metalWingpPropv4").setMaxCount(8);
        metalWingPropv6 =  new TemplateItem(Identifier.of(MOD_ID, "metalWingpPropv6")).setTranslationKey(MOD_ID, "metalWingpPropv6").setMaxCount(8);
        metalWingPropv8 =  new TemplateItem(Identifier.of(MOD_ID, "metalWingpPropv8")).setTranslationKey(MOD_ID, "metalWingpPropv8").setMaxCount(8);
        metalWingPropRot =  new TemplateItem(Identifier.of(MOD_ID, "metalWingpPropRot")).setTranslationKey(MOD_ID, "metalWingpPropRot").setMaxCount(8);

        /// Gun - tank lub plane loaded
        machinegun =  new TemplateItem(Identifier.of(MOD_ID, "machinegun")).setTranslationKey(MOD_ID, "machinegun").setMaxCount(8);

        /// Shells, Rockets
        tankShellHE = new TemplateItem(Identifier.of(MOD_ID, "tankShellHE")).setTranslationKey(MOD_ID, "tankShellHE").setMaxCount(16);
        tankShell = new TemplateItem(Identifier.of(MOD_ID, "tankShell")).setTranslationKey(MOD_ID, "tankShell").setMaxCount(16);
        aaShell = new TemplateItem(Identifier.of(MOD_ID, "aaShell")).setTranslationKey(MOD_ID, "aaShell");
        aaShellTank = new TemplateItem(Identifier.of(MOD_ID, "aaShellTank")).setTranslationKey(MOD_ID, "aaShellTank");
        rocketAircraft = new TemplateItem(Identifier.of(MOD_ID, "rocketAircraft")).setTranslationKey(MOD_ID, "rocketAircraft").setMaxCount(2);
        rocketAircraftPanzer = new TemplateItem(Identifier.of(MOD_ID, "rocketAircraftPanzer")).setTranslationKey(MOD_ID, "rocketAircraftPanzer").setMaxCount(3);

        /// Bullets
        bulletAircraft = new TemplateItem(Identifier.of(MOD_ID, "bullet")).setTranslationKey(MOD_ID, "bullet");
        tankBullet = new TemplateItem(Identifier.of(MOD_ID, "tankBullet")).setTranslationKey(MOD_ID, "tankBullet");

        /// Bombs
        smallBomb = new TemplateItem(Identifier.of(MOD_ID, "smallBomb")).setTranslationKey(MOD_ID, "smallBomb").setMaxCount(2);
        largeBomb = new TemplateItem(Identifier.of(MOD_ID, "largeBomb")).setTranslationKey(MOD_ID, "largeBomb").setMaxCount(1);
        napalm = new TemplateItem(Identifier.of(MOD_ID, "napalm")).setTranslationKey(MOD_ID, "napalm").setMaxCount(2);
        panzerBomb = new TemplateItem(Identifier.of(MOD_ID, "panzerBomb")).setTranslationKey(MOD_ID, "panzerBomb").setMaxCount(2);



        /// Vehicle Guns
        itemGunMachineGun = new SdkItemGunMachineGun(Identifier.of(MOD_ID, "itemGunMachineGun")).setTranslationKey(MOD_ID, "itemGunMachineGun");
        itemGunAircraft = new SdkItemGunAircraft(Identifier.of(MOD_ID, "itemGunAircraft")).setTranslationKey(MOD_ID, "itemGunAircraft");
        itemGunAircraftRocket = new SdkItemGunAircraftRocket(Identifier.of(MOD_ID, "itemGunAircraftRocket")).setTranslationKey(MOD_ID, "itemGunAircraftRocket");
        itemGunAircraftRocketPanzer = new SdkItemGunAircraftRocketPanzer(Identifier.of(MOD_ID, "itemGunAircraftRocketPanzer")).setTranslationKey(MOD_ID, "itemGunAircraftRocketPanzer");

//            symbolGerman =  new TemplateItem(Identifier.of(MOD_ID, "symbolGerman")).setTranslationKey(MOD_ID, "symbolGerman");
//            symbolAmerican =  new TemplateItem(Identifier.of(MOD_ID, "symbolAmerican")).setTranslationKey(MOD_ID, "symbolAmerican");
//            symbolBritish =  new TemplateItem(Identifier.of(MOD_ID, "symbolBritish")).setTranslationKey(MOD_ID, "symbolBritish");
//            symbolRussian =  new TemplateItem(Identifier.of(MOD_ID, "symbolRussian")).setTranslationKey(MOD_ID, "symbolRussian");





        WW2Utils.engines[0] = new ItemStack(smallEngine);
        WW2Utils.engines[1] = new ItemStack(mediumEngine);
        WW2Utils.engines[2] = new ItemStack(largeEngine);
        WW2Utils.engines[3] = new ItemStack(rotaryEngine);

        WW2Utils.PLANE_BOMB_LIST.add(smallBomb.id);
        WW2Utils.PLANE_BOMB_LIST.add(largeBomb.id);
        WW2Utils.PLANE_BOMB_LIST.add(panzerBomb.id);
        WW2Utils.PLANE_BOMB_LIST.add(napalm.id);
        WW2Utils.PLANE_ROCKET_LIST.add(rocketAircraft.id);
        WW2Utils.PLANE_ROCKET_LIST.add(rocketAircraftPanzer.id);
        WW2Utils.PLANE_BULLET_LIST.add(bulletAircraft.id);

        WW2Utils.TANK_SHELL_LIST.add(tankShell.id);
        WW2Utils.TANK_SHELL_LIST.add(tankShellHE.id);
        WW2Utils.TANK_SHELL_LIST.add(aaShellTank.id);
        WW2Utils.TANK_BULLET_LIST.add(tankBullet.id);

        WW2Utils.CANNON_SHELL_LIST.add(tankShell.id);
        WW2Utils.CANNON_SHELL_LIST.add(tankShellHE.id);
        WW2Utils.CANNON_SHELL_LIST.add(aaShell.id);
    }

    public static Item biplaneWing;
    public static Item woodenTail;
    public static Item woodenPropeller;
    public static Item triplaneWing;
    public static Item woodenCockpit;
    public static Item wheel;
    public static Item metalWingMG;
    public static Item metalTail;
    public static Item bombBay;
    public static Item machinegun;
    public static Item metalWing;
    public static Item metalWingSection;
    public static Item metalNose;
    public static Item metalCockpit;
    public static Item advancedMetalCockpit;
    public static Item smallEngine;
    public static Item mediumEngine;
    public static Item largeEngine;
    public static Item rotaryEngine;
    public static Item piston;
    public static Item passengerBay;
    public static Item metalPropeller;
    public static Item metalWingPropv4;
    public static Item metalWingPropv6;
    public static Item metalWingPropv8;
    public static Item metalWingPropRot;
    public static Item vehicleSeat;
    public static Item redstoneCoil;
    public static Item denseredRedstoneCoil;
    public static Item largeWheel;
    public static Item smallCarChassis;
    public static Item lightTankBody;
    public static Item mediumTankBody;
    public static Item heavyTankBody;
    public static Item advancedTankBody;
    public static Item tankBarrel;
    public static Item gunShield;
    public static Item lightTankTurret;
    public static Item mediumTankTurret;
    public static Item heavyTankTurret;
    public static Item trackPiece;
    public static Item towBar;
    public static Item caterpillarTrack;
    public static Item aaBarrel;
    public static Item symbolGerman;
    public static Item symbolAmerican;
    public static Item symbolBritish;
    public static Item symbolRussian;
    public static Item vehicleFuel;
    public static Item tankShell;
    public static Item tankShellHE;
    public static Item tankBullet;
    public static Item aaShellTank;
    public static Item vehicleBlowTorch;
    public static Item itemGunMachineGun;
    public static Item aaShell;

    public static Item smallBomb;
    public static Item largeBomb;
    public static Item napalm;
    public static Item panzerBomb;
    public static Item bulletAircraft; //todo rename.
    public static Item rocketAircraft;
    public static Item rocketAircraftPanzer;
    public static Item planeFuel;
    public static Item planeBlowTorch;
    public static Item itemGunAircraft;
    public static Item itemGunAircraftRocket;
    public static Item itemGunAircraftRocketPanzer;
}
