package org.gardening.registry;

import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.gardening.Gardening;
import org.gardening.recipe.serializer.PotteryRecipeSerializer;

public class ModRecipeSerializers {
    public static final RecipeSerializer<?> POTTERY = register("pottery", new PotteryRecipeSerializer());

    private static <S extends RecipeSerializer<?>> S register(String id, S serializer) {
        return Registry.register(Registries.RECIPE_SERIALIZER, new Identifier(Gardening.MOD_ID, id), serializer);
    }

    public static void registerAll() {}
}
