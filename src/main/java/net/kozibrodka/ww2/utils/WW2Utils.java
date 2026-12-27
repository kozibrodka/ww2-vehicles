package net.kozibrodka.ww2.utils;

import net.kozibrodka.sdk_api.utils.SdkEnvTool;
import net.kozibrodka.sdk_api.utils.VehEnum;
import net.kozibrodka.ww2.network.PassengerEnterPacket;
import net.kozibrodka.ww2.network.PassengerLivingEnterPacket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.modificationstation.stationapi.api.network.packet.PacketHelper;

import java.util.ArrayList;
import java.util.List;

public class WW2Utils {


    public static void broadcastEntityMounted(Entity entityVehicle, Entity entityPassenger){
        if(!SdkEnvTool.isEnvServ()){return;}
        if(entityVehicle == null || entityPassenger == null){return;}

        if(entityPassenger instanceof PlayerEntity playerPass){
            PacketHelper.sendToAllTracking(entityVehicle, new PassengerEnterPacket(entityVehicle.id, playerPass.name));
        }else{
            PacketHelper.sendToAllTracking(entityVehicle, new PassengerLivingEnterPacket(entityVehicle.id, entityPassenger.id));
        }



    }


    public static int countCharInRecipeList(String[] recipelist, char target) {
        int totalCount = 0;

        if (recipelist == null) {
            return 0;
        }

        // 2. Przejdź pętlą przez każdy tekst (przepis) w tablicy
        for (String recipe : recipelist) {

            if (recipe != null) {
                // 4. Przejdź przez każdy znak w danym przepisie
                for (int i = 0; i < recipe.length(); i++) {
                    if (recipe.charAt(i) == target) {
                        totalCount++;
                    }
                }
            }
        }

        return totalCount;
    }

    public static int verifyEngineTier(int cyfra, VehEnum vehicleE){
        if(vehicleE == VehEnum.PLANE){
            if(cyfra < 1) {return 1;} else
                return Math.min(cyfra, 4);
        }else{
            if(cyfra < 1) {return 1;} else
                return Math.min(cyfra, 3);
        }
    }


    public static String[] recipeCharList_vehicle = new String[]{"Q", "W", "E", "A", "S", "D", "X", "C"};
    public static String[] recipeCharList_plane = new String[]{"S", "W", "M", "T", "B", "C", "E", "P"};
    public static ItemStack[] engines = new ItemStack[4];

    public static List<Integer> PLANE_ROCKET_LIST = new ArrayList<>(); /// Contains item IDs
    public static List<Integer> PLANE_BULLET_LIST = new ArrayList<>(); /// Contains item IDs
    public static List<Integer> PLANE_BOMB_LIST = new ArrayList<>(); /// Contains item IDs

    public static List<Integer> TANK_SHELL_LIST = new ArrayList<>(); /// Contains item IDs
    public static List<Integer> TANK_BULLET_LIST = new ArrayList<>(); /// Contains item IDs

    public static List<Integer> CAR_BULLET_LIST = new ArrayList<>(); /// Contains item IDs

    public static List<Integer> CANNON_SHELL_LIST = new ArrayList<>(); /// Contains item IDs
}
