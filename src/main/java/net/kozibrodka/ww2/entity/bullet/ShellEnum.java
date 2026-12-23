package net.kozibrodka.ww2.entity.bullet;

public enum ShellEnum {

    NULL("", false),
    AP("§9AP", false),
    HE("§6HE", false),
    OBS("§5OB", false),
    AA("§bAA", true);
//    VEH_AA("§bAA", true);

    public final String hudName;
    public final boolean isAntiAir;

    ShellEnum(String hud, boolean flagAA) {
        hudName = hud;
        isAntiAir = flagAA;
    }

}
