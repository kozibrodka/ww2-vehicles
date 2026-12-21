package net.kozibrodka.ww2.entity.bullet;

public enum RocketEnum {

    NULL(""),
    HE("§6HE"),
    AP("§9AP");

    public final String hudName;

    RocketEnum(String hud){
        hudName = hud;
    }

}
