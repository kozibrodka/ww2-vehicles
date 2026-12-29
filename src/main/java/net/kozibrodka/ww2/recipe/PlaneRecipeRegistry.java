package net.kozibrodka.ww2.recipe;


import net.kozibrodka.ww2.events.mod_Vehicles;
import net.kozibrodka.ww2.events.ww2Parts;
import net.kozibrodka.ww2.properties.NationEnum;
import net.kozibrodka.ww2.properties.PlaneTypeNew;
import net.minecraft.block.Block;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class PlaneRecipeRegistry {

    public void initPlaneRecipe()
    {

        if (mod_Vehicles.ww2Glass.register_PLANE) {
            for (int i = 0; i < PlaneTypeNew.types_plane.size(); i++) {
                PlaneTypeNew planetype = PlaneTypeNew.types_plane.get(i);

                if(planetype.przedmiot == null || !LoadLogic.check_plane(planetype.contentE, planetype.nationE) || (planetype.nationE == NationEnum.DEV && !mod_Vehicles.DEV_ENV)){continue;}

                this.addShapedRecipePlane(new ItemStack(planetype.przedmiot, 1, 1), planetype.recipelist[0], planetype.recipelist[1], planetype.recipelist[2],
                        'S', planetype.recipeItem[0], 'W', planetype.recipeItem[1], 'M', planetype.recipeItem[2], 'T', planetype.recipeItem[3], 'B', planetype.recipeItem[4], 'C', planetype.recipeItem[5], 'E', ww2Parts.smallEngine, 'P', planetype.recipeItem[7]);
                this.addShapedRecipePlane(new ItemStack(planetype.przedmiot, 1, 2), planetype.recipelist[0], planetype.recipelist[1], planetype.recipelist[2],
                        'S', planetype.recipeItem[0], 'W', planetype.recipeItem[1], 'M', planetype.recipeItem[2], 'T', planetype.recipeItem[3], 'B', planetype.recipeItem[4], 'C', planetype.recipeItem[5], 'E', ww2Parts.mediumEngine, 'P', planetype.recipeItem[7]);
                this.addShapedRecipePlane(new ItemStack(planetype.przedmiot, 1, 3), planetype.recipelist[0], planetype.recipelist[1], planetype.recipelist[2],
                        'S', planetype.recipeItem[0], 'W', planetype.recipeItem[1], 'M', planetype.recipeItem[2], 'T', planetype.recipeItem[3], 'B', planetype.recipeItem[4], 'C', planetype.recipeItem[5], 'E', ww2Parts.largeEngine, 'P', planetype.recipeItem[7]);
                this.addShapedRecipePlane(new ItemStack(planetype.przedmiot, 1, 4), planetype.recipelist[0], planetype.recipelist[1], planetype.recipelist[2],
                        'S', planetype.recipeItem[0], 'W', planetype.recipeItem[1], 'M', planetype.recipeItem[2], 'T', planetype.recipeItem[3], 'B', planetype.recipeItem[4], 'C', planetype.recipeItem[5], 'E', ww2Parts.rotaryEngine, 'P', planetype.recipeItem[7]);

            }
        }


    }

    void addShapedRecipePlane(ItemStack arg, Object... objects) {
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

        this.plane_recipes.add(new PlaneShapedRecipe(var5, var6, var14, arg));
    }

    public ItemStack getCraftingOutput(CraftingInventory arg) {
        for(int var2 = 0; var2 < this.plane_recipes.size(); ++var2) {
            PlaneShapedRecipe var3 = (PlaneShapedRecipe)this.plane_recipes.get(var2);
            if (var3.canCraft(arg)) {
                return var3.craft(arg);
            }
        }

        return null;
    }


    private static final PlaneRecipeRegistry INSTANCE = new PlaneRecipeRegistry();
    public static PlaneRecipeRegistry getInstance() {return INSTANCE;}
    private final List<PlaneShapedRecipe> plane_recipes = new ArrayList<>();

    /// for AMI class only
    public ArrayList<PlaneShapedRecipe> getShapedRecipes() {
        return new ArrayList<PlaneShapedRecipe>(plane_recipes);
    }
}
