package net.kozibrodka.ww2.events.glasscfg;

import net.glasslauncher.mods.gcapi3.api.ConfigEntry;
import net.kozibrodka.ww2.events.glasscfg.enums.InterpEnum;

public class DevCFG {


    @ConfigEntry(name = "§bFREEZE AMMO 1 TICK", requiresRestart = false)
    public Boolean debugShellFreeze = false;

    @ConfigEntry(name = "§ePitch, Yaw DEBUG (controls)", requiresRestart = false)
    public Boolean debugCarPitch = false;

    @ConfigEntry(name = "§6Render Debug Passanger Seat", requiresRestart = true)
    public Boolean debugPassSeats = false;

    @ConfigEntry(name = "§2Shell spawn PIVOT", requiresRestart = false)
    public Boolean debugShellPivot = false;

    @ConfigEntry(name = "§cDamage Debug console info", requiresRestart = false)
    public Boolean debugDamageInfo = false;

    @ConfigEntry(name = "§dDebug REAL PASSENGER POSITION (gdyby model sie obracal)", requiresRestart = false)
    public Boolean debugRealRotation = false;

    @ConfigEntry(name="Smooth Pitch Interpolation", requiresRestart = false)
    public Boolean smooth_pitch_interp = true;

    @ConfigEntry(name="Interpelation Remote setting", requiresRestart = false)
    public InterpEnum interp_mode = InterpEnum.STANDARD;
}
