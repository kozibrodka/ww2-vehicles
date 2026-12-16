package net.kozibrodka.ww2.compat.ami;

import net.glasslauncher.mods.alwaysmoreitems.api.recipe.RecipeHandler;
import net.glasslauncher.mods.alwaysmoreitems.api.recipe.RecipeWrapper;
import net.kozibrodka.ww2.recipe.PlaneShapedRecipe;
import net.kozibrodka.ww2.recipe.VehicleShapedRecipe;
import org.jetbrains.annotations.NotNull;

public class PlaneShapedRecipeHandler implements RecipeHandler<PlaneShapedRecipe> {
    @NotNull
    @Override
    public Class<PlaneShapedRecipe> getRecipeClass() {
        return PlaneShapedRecipe.class;
    }

    @NotNull
    @Override
    public String getRecipeCategoryUid() {
        return "plane_shaped";
    }

    @NotNull
    @Override
    public RecipeWrapper getRecipeWrapper(@NotNull PlaneShapedRecipe recipe) {
        return new PlaneShapedRecipeWrapper(recipe);
    }

    @Override
    public boolean isRecipeValid(@NotNull PlaneShapedRecipe recipe) {
        return true;
    }
}
