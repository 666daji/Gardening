package org.gardening.registry;

import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.gardening.Gardening;
import org.gardening.recipe.PotteryRecipe;

public class ModRecipeTypes {
    public static final RecipeType<PotteryRecipe> POTTERY = register("pottery");

    static <T extends Recipe<?>> RecipeType<T> register(String id) {
        return Registry.register(Registries.RECIPE_TYPE, new Identifier(Gardening.MOD_ID, id), new RecipeType<T>() {
            public String toString() {
                return id;
            }
        });
    }

    public static void registerAll() {
        ModRecipeSerializers.registerAll();
    }
}
