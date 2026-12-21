package net.kozibrodka.ww2.events.glasscfg;

import net.glasslauncher.mods.gcapi3.api.ConfigEntry;

public class ContentCFG {

    @ConfigEntry(name = "Add Classic Tanks", multiplayerSynced = true, requiresRestart = true, description = "")
    public Boolean register_classic_tanks = true;

    @ConfigEntry(name = "Add Old Tanks", multiplayerSynced = true, requiresRestart = true, description = "dsa")
    public Boolean register_old_tanks = true; /// DEV

}
