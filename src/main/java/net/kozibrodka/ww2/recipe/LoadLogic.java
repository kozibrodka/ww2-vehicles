package net.kozibrodka.ww2.recipe;

import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.properties.ContentEnum;
import net.kozibrodka.ww2.properties.NationEnum;

public class LoadLogic {

    public static boolean check_tank(ContentEnum contentE, NationEnum nationE){
        return tankContent(contentE) && checkNation(nationE);
    }

    public static boolean check_plane(ContentEnum contentE, NationEnum nationE){
        return true;
    }

    public static boolean check_car(ContentEnum contentE, NationEnum nationE){
        return true;
    }

    public static boolean check_cannon(ContentEnum contentE, NationEnum nationE){
        return true;
    }


    public static boolean tankContent(ContentEnum contentE){
        return true;
//        return contentE == ContentEnum.CLASSIC && mod_Vehicles.ww2Glass.content.register_classic_tanks ||
//                contentE == ContentEnum.OLD && mod_Vehicles.ww2Glass.content.register_old_tanks;
    }

    public static boolean checkNation(NationEnum nationE){
        return true; ///LOGIC not implemented
    }



}
