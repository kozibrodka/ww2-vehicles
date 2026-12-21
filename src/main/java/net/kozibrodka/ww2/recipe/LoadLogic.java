package net.kozibrodka.ww2.recipe;

import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.properties.ContentEnum;
import net.kozibrodka.ww2.properties.NationEnum;

public class LoadLogic {

    public boolean check_tank(ContentEnum contentE, NationEnum nationE){
        return tankContent(contentE) && tankNation(nationE);
    }

    public boolean tankContent(ContentEnum contentE){
        return contentE == ContentEnum.CLASSIC && mod_Vehicles.ww2Glass.content.register_classic_tanks ||
                contentE == ContentEnum.OLD && mod_Vehicles.ww2Glass.content.register_old_tanks;
    }

    public boolean tankNation(NationEnum nationE){
        return true; ///LOGIC not implemented
    }


    public static boolean check_plane(ContentEnum contentE, NationEnum nationE){
        if(nationE == NationEnum.DEV){
            return false;
        }
        return true;
    }
}
