package net.kozibrodka.ww2.compat.ami;

import net.glasslauncher.mods.alwaysmoreitems.api.gui.AMIDrawable;
import net.glasslauncher.mods.alwaysmoreitems.api.gui.GuiItemStackGroup;
import net.glasslauncher.mods.alwaysmoreitems.api.gui.RecipeLayout;
import net.glasslauncher.mods.alwaysmoreitems.api.recipe.RecipeCategory;
import net.glasslauncher.mods.alwaysmoreitems.api.recipe.RecipeWrapper;
import net.glasslauncher.mods.alwaysmoreitems.gui.DrawableHelper;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.NotNull;

public class PlaneShapedRecipeCategory implements RecipeCategory {

    @NotNull
    private final AMIDrawable background = DrawableHelper.createDrawable("/assets/ww2/stationapi/textures/gui/planeCrafting_AMI.png", 8, 16, 160, 85);

    @NotNull
    @Override
    public String getUid() {
        return "plane_shaped";
    }

    @NotNull
    @Override
    public String getTitle() {
        return "Plane Crafting";
    }

    @NotNull
    @Override
    public AMIDrawable getBackground() {
        return background;
    }

    @Override
    public void drawExtras(Minecraft minecraft) {
    }

    @Override
    public void drawAnimations(Minecraft minecraft) {

    }

    @Override
    public void setRecipe(@NotNull RecipeLayout recipeLayout, @NotNull RecipeWrapper recipeWrapper) {

        PlaneShapedRecipeWrapper wrapper = (PlaneShapedRecipeWrapper) recipeWrapper;
        GuiItemStackGroup guiItemStacks = recipeLayout.getItemStacks();

        guiItemStacks.init(craftOutputSlot, false, 125, 19);
        guiItemStacks.setFromRecipe(craftOutputSlot, recipeWrapper.getOutputs().get(0));

        int xOffset = 17;
        int yOffset = 1;

        for (int y = 0; y < wrapper.recipe.getHeight(); ++y) {
            for (int x = 0; x < wrapper.recipe.getWidth(); ++x) {
                int index = x + (y * wrapper.recipe.getWidth());
                guiItemStacks.init(index + 1, true, x * 18 + xOffset, y * 18 + yOffset);
                guiItemStacks.setFromRecipe(index + 1, recipeWrapper.getInputs().get(index));
            }
        }
    }
    private static final int craftOutputSlot = 0;
}
