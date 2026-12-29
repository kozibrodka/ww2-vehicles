package net.kozibrodka.ww2.recipe;

import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.properties.CannonType;
import net.kozibrodka.ww2.properties.LandVehicleType;
import net.kozibrodka.ww2.properties.NationEnum;
import net.minecraft.block.Block;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class VehicleRecipeRegistry {

    String chuj = "#####";

    public void initVehicleRecipe()
    {
        initTankRecipe();
        initTruckRecipe();
        initArtilleryRecipe();
    }

    public void initTankRecipe() {
        if (mod_Vehicles.ww2Glass.register_TANK) {
            for (int i = 0; i < LandVehicleType.types_tank.size(); i++) {
                LandVehicleType tankType = (LandVehicleType) LandVehicleType.types_tank.get(i);

                if(tankType.przedmiot == null || !LoadLogic.check_tank(tankType.contentE, tankType.nationE) || (tankType.nationE == NationEnum.DEV && !mod_Vehicles.DEV_ENV)){continue;}

                this.addShapedRecipeVehicle(new ItemStack(tankType.przedmiot, 1, 1), tankType.recipelist[0], tankType.recipelist[1], tankType.recipelist[2], tankType.recipelist[3],
                        'Q', tankType.recipeItem[0], 'W', tankType.recipeItem[1], 'E', tankType.recipeItem[2], 'A', ww2Parts.smallEngine, 'S', tankType.recipeItem[4], 'D', tankType.recipeItem[5], 'X', tankType.recipeItem[6], 'C', tankType.recipeItem[7]);
                this.addShapedRecipeVehicle(new ItemStack(tankType.przedmiot, 1, 2), tankType.recipelist[0], tankType.recipelist[1], tankType.recipelist[2], tankType.recipelist[3],
                        'Q', tankType.recipeItem[0], 'W', tankType.recipeItem[1], 'E', tankType.recipeItem[2], 'A', ww2Parts.mediumEngine, 'S', tankType.recipeItem[4], 'D', tankType.recipeItem[5], 'X', tankType.recipeItem[6], 'C', tankType.recipeItem[7]);
                this.addShapedRecipeVehicle(new ItemStack(tankType.przedmiot, 1, 3), tankType.recipelist[0], tankType.recipelist[1], tankType.recipelist[2], tankType.recipelist[3],
                        'Q', tankType.recipeItem[0], 'W', tankType.recipeItem[1], 'E', tankType.recipeItem[2], 'A', ww2Parts.largeEngine, 'S', tankType.recipeItem[4], 'D', tankType.recipeItem[5], 'X', tankType.recipeItem[6], 'C', tankType.recipeItem[7]);
            }
        }
    }

    public void initTruckRecipe(){
        if (mod_Vehicles.ww2Glass.register_TRUCK) {
            for (int i = 0; i < LandVehicleType.types_car.size(); i++) {
                LandVehicleType truckType = (LandVehicleType) LandVehicleType.types_car.get(i);

                if(truckType.przedmiot == null || !LoadLogic.check_car(truckType.contentE, truckType.nationE) || (truckType.nationE == NationEnum.DEV && !mod_Vehicles.DEV_ENV)){continue;}

                this.addShapedRecipeVehicle(new ItemStack(truckType.przedmiot, 1, 1), truckType.recipelist[0], truckType.recipelist[1], truckType.recipelist[2], truckType.recipelist[3],
                        'Q', truckType.recipeItem[0], 'W', truckType.recipeItem[1], 'E', truckType.recipeItem[2], 'A', ww2Parts.smallEngine, 'S', truckType.recipeItem[4], 'D', truckType.recipeItem[5], 'X', truckType.recipeItem[6], 'C', truckType.recipeItem[7]);
                this.addShapedRecipeVehicle(new ItemStack(truckType.przedmiot, 1, 2), truckType.recipelist[0], truckType.recipelist[1], truckType.recipelist[2], truckType.recipelist[3],
                        'Q', truckType.recipeItem[0], 'W', truckType.recipeItem[1], 'E', truckType.recipeItem[2], 'A', ww2Parts.mediumEngine, 'S', truckType.recipeItem[4], 'D', truckType.recipeItem[5], 'X', truckType.recipeItem[6], 'C', truckType.recipeItem[7]);
                this.addShapedRecipeVehicle(new ItemStack(truckType.przedmiot, 1, 3), truckType.recipelist[0], truckType.recipelist[1], truckType.recipelist[2], truckType.recipelist[3],
                        'Q', truckType.recipeItem[0], 'W', truckType.recipeItem[1], 'E', truckType.recipeItem[2], 'A', ww2Parts.largeEngine, 'S', truckType.recipeItem[4], 'D', truckType.recipeItem[5], 'X', truckType.recipeItem[6], 'C', truckType.recipeItem[7]);
            }
        }
    }

    public void initArtilleryRecipe(){
        if (mod_Vehicles.ww2Glass.register_CANNON) {
            for (int i = 0; i < CannonType.types_cannon.size(); i++) {
                CannonType canType = (CannonType) CannonType.types_cannon.get(i);

                if(canType.przedmiot == null || !LoadLogic.check_cannon(canType.contentE, canType.nationE) || (canType.nationE == NationEnum.DEV && !mod_Vehicles.DEV_ENV)){continue;}

                this.addShapedRecipeVehicle(new ItemStack(canType.przedmiot, 1, 1), canType.recipelist[0], canType.recipelist[1], canType.recipelist[2], canType.recipelist[3],
                        'Q', canType.recipeItem[0], 'W', canType.recipeItem[1], 'E', canType.recipeItem[2], 'A', canType.recipeItem[3], 'S', canType.recipeItem[4], 'D', canType.recipeItem[5], 'X', canType.recipeItem[6], 'C', canType.recipeItem[7]);
            }
        }
    }


    void addShapedRecipeVehicle(ItemStack arg, Object... objects) {
        String var3 = "";
        int var4 = 0;
        int var5 = 0;
        int var6 = 0;
        if (objects[var4] instanceof String[]) {
            String[] var11 = (String[])((String[])objects[var4++]);

            for(int var8 = 0; var8 < var11.length; ++var8) {
                String var9 = var11[var8];
                ++var6;
                var5 = var9.length();
                var3 = var3 + var9;
            }
        } else {
            while(objects[var4] instanceof String) {
                String var7 = (String)objects[var4++];
                ++var6;
                var5 = var7.length();
                var3 = var3 + var7;
            }
        }

        HashMap var12;
        for(var12 = new HashMap(); var4 < objects.length; var4 += 2) {
            Character var13 = (Character)objects[var4];
            ItemStack var15 = null;
            if (objects[var4 + 1] instanceof Item) {
                var15 = new ItemStack((Item)objects[var4 + 1]);
            } else if (objects[var4 + 1] instanceof Block) {
                var15 = new ItemStack((Block)objects[var4 + 1], 1, -1);
            } else if (objects[var4 + 1] instanceof ItemStack) {
                var15 = (ItemStack)objects[var4 + 1];
            }

            var12.put(var13, var15);
        }

        ItemStack[] var14 = new ItemStack[var5 * var6];

        for(int var16 = 0; var16 < var5 * var6; ++var16) {
            char var10 = var3.charAt(var16);
            if (var12.containsKey(var10)) {
                var14[var16] = ((ItemStack)var12.get(var10)).copy();
            } else {
                var14[var16] = null;
            }
        }

        this.vehicle_recipes.add(new VehicleShapedRecipe(var5, var6, var14, arg));
    }

    public ItemStack getCraftingOutput(CraftingInventory arg) {
        for(int var2 = 0; var2 < this.vehicle_recipes.size(); ++var2) {
            VehicleShapedRecipe var3 = (VehicleShapedRecipe)this.vehicle_recipes.get(var2);
            if (var3.canCraft(arg)) {
                return var3.craft(arg);
            }
        }

        return null;
    }

    private static final VehicleRecipeRegistry INSTANCE = new VehicleRecipeRegistry();
    public static VehicleRecipeRegistry getInstance() {
        return INSTANCE;
    }
    private final List<VehicleShapedRecipe> vehicle_recipes = new ArrayList<>();

    /// for AMI class only
    public ArrayList<VehicleShapedRecipe> getShapedRecipes() {
        return new ArrayList<VehicleShapedRecipe>(vehicle_recipes);
    }
}
