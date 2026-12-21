package net.kozibrodka.ww2.entity.bullet;

public enum BombEnum {

    NULL(""),
    SMALL("§6HE"),
    BIG("§6HE+"),
    AP("§9AP"),
    NAPALM("§cNA"),
    NUKE("§aNU"),
    OBS("§5OB");

    public final String hudName;

    BombEnum(String hud) {
        hudName = hud;
    }

}
