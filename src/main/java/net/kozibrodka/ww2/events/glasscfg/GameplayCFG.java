package net.kozibrodka.ww2.events.glasscfg;

import net.glasslauncher.mods.gcapi3.api.ConfigEntry;

public class GameplayCFG {

    @ConfigEntry(name = "Planes Explode", multiplayerSynced = true, requiresRestart = false)
    public Boolean planes_explode = true;

    @ConfigEntry(name = "Vehicle Bullets Enabled", multiplayerSynced = true, requiresRestart = false)
    public Boolean bullets_enabled = true;

    @ConfigEntry(name = "Vehicle Bombs and Shells Enabled", multiplayerSynced = true, requiresRestart = false)
    public Boolean bombs_enabled = true;
}
