package net.kozibrodka.ww2.events.glasscfg;

import net.glasslauncher.mods.gcapi3.api.ConfigEntry;
import net.kozibrodka.ww2.events.glasscfg.enums.InterpEnum;

public class DevCFG {

    @ConfigEntry(name="Interpelation Remote setting", requiresRestart = false)
    public InterpEnum interp_mode = InterpEnum.STANDARD;

    @ConfigEntry(name="Smooth Pitch Interpolation", requiresRestart = false)
    public Boolean smooth_pitch_interp = true;

    @ConfigEntry(name = "Shells Freeze at Start - properties debug helper", requiresRestart = false)
    public Boolean debugShellFreeze = false;

    @ConfigEntry(name = "Render-Debug Passanger Seat", requiresRestart = true)
    public Boolean debugPassSeats = false;

    @ConfigEntry(name = "Shift-Space pitch debug Tank/Car", requiresRestart = false)
    public Boolean debugCarPitch = false;

    @ConfigEntry(name = "Damage debug console info", requiresRestart = false)
    public Boolean debugDamageInfo = false;
}
