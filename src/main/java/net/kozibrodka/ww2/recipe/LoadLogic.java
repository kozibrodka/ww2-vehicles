package net.kozibrodka.ww2.recipe;

import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.properties.ContentEnum;
import net.kozibrodka.ww2.properties.NationEnum;

public class LoadLogic {

    public boolean check_tank(ContentEnum contentEnum, NationEnum nationEnum){
        return tankContent(contentEnum) && tankNation(nationEnum);
    }

    public boolean tankContent(ContentEnum contentEnum){
        return contentEnum == ContentEnum.CLASSIC && mod_Vehicles.ww2Glass.content.register_classic_tanks ||
                contentEnum == ContentEnum.OLD && mod_Vehicles.ww2Glass.content.register_old_tanks;
    }

    public boolean tankNation(NationEnum nationEnum){
        return true; ///LOGIC not implemented
    }


    public static boolean check_plane(ContentEnum contentEnum, NationEnum nationEnum){
        return true;
    }
}
