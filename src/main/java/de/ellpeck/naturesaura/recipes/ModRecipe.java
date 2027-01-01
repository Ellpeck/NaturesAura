package de.ellpeck.naturesaura.recipes;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

// we don't really use the recipe input system, but we want to use the recipe registry so we use this interface
public abstract class ModRecipe implements Recipe<ModRecipe.DummyRecipeInput> {

    @Override
    public boolean matches(DummyRecipeInput input, Level level) {
        return false;
    }

    @Override
    public ItemStack assemble(DummyRecipeInput input) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    public static class DummyRecipeInput implements RecipeInput {

        private DummyRecipeInput() {}

        @Override
        public ItemStack getItem(int index) {
            return ItemStack.EMPTY;
        }

        @Override
        public int size() {
            return 0;
        }

    }

}
