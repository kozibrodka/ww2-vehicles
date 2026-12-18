package net.kozibrodka.ww2.utils;

import net.kozibrodka.sdk_api.utils.VehEnum;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class WW2Utils {

    public static int countCharInRecipeList(String[] recipelist, char target) {
        int totalCount = 0;

        // 1. Sprawdź, czy tablica w ogóle istnieje
        if (recipelist == null) {
            return 0;
        }

        // 2. Przejdź pętlą przez każdy tekst (przepis) w tablicy
        for (String recipe : recipelist) {
            // 3. Zabezpiecz kod na wypadek, gdyby komórka tablicy była pusta (null)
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
