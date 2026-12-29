package net.kozibrodka.ww2.events.glasscfg;


import net.glasslauncher.mods.gcapi3.api.ConfigCategory;
import net.glasslauncher.mods.gcapi3.api.ConfigEntry;

public class VehiclesCFG {



    @ConfigCategory(name="§5Dev Settings", hidden = false)
    public DevCFG dev_donfig = new DevCFG();

    @ConfigCategory(name="§aGameplay", multiplayerSynced = true)
    public GameplayCFG gameplay = new GameplayCFG();

//    @ConfigCategory(name="§aContent", multiplayerSynced = true)
//    public ContentCFG content = new ContentCFG();

    @ConfigEntry(name = "Add Tanks", multiplayerSynced = true, requiresRestart = true)
    public Boolean register_TANK = true;

    @ConfigEntry(name = "Add Trucks", multiplayerSynced = true, requiresRestart = true)
    public Boolean register_TRUCK = true;

    @ConfigEntry(name = "Add Artillery", multiplayerSynced = true, requiresRestart = true)
    public Boolean register_CANNON = true;

    @ConfigEntry(name = "Add Planes", multiplayerSynced = true, requiresRestart = true)
    public Boolean register_PLANE = true;

    @ConfigEntry(name = "Add Guns", multiplayerSynced = true, requiresRestart = true)
    public Boolean register_GUNS = true;



}
