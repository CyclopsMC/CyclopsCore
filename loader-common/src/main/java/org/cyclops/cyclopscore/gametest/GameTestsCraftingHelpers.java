package org.cyclops.cyclopscore.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import org.cyclops.cyclopscore.helper.IModHelpers;

import java.util.List;

/**
 * @author rubensworks
 */
public class GameTestsCraftingHelpers {

    @GameTest
    public void testFindNonSpecialRecipeCachedSkipsSpecialRecipe(GameTestHelper helper) {
        // The special firework rocket recipe also matches this input
        CraftingInput input = CraftingInput.of(2, 1, List.of(new ItemStack(Items.GUNPOWDER), new ItemStack(Items.PAPER)));
        RecipeHolder<CraftingRecipe> recipe = IModHelpers.get().getCraftingHelpers()
                .findNonSpecialRecipeCached(RecipeType.CRAFTING, input, helper.getLevel(), true)
                .orElseThrow();
        helper.assertValueEqual(recipe.id().identifier(), Identifier.withDefaultNamespace("firework_rocket_simple"), "Recipe is incorrect");
        helper.succeed();
    }

    @GameTest
    public void testFindNonSpecialRecipeCachedOnlySpecialRecipe(GameTestHelper helper) {
        // Only the special firework star recipe matches this input
        CraftingInput input = CraftingInput.of(2, 1, List.of(new ItemStack(Items.GUNPOWDER), new ItemStack(Items.DYE.red())));
        helper.assertTrue(IModHelpers.get().getCraftingHelpers()
                .findRecipeCached(RecipeType.CRAFTING, input, helper.getLevel(), true)
                .filter(recipe -> recipe.value().isSpecial())
                .isPresent(), "Special recipe was not found");
        helper.assertTrue(IModHelpers.get().getCraftingHelpers()
                .findNonSpecialRecipeCached(RecipeType.CRAFTING, input, helper.getLevel(), true)
                .isEmpty(), "Special recipe was found");
        helper.succeed();
    }

}
