package org.cyclops.cyclopscore.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.cyclops.cyclopscore.Reference;
import org.cyclops.cyclopscore.helper.IModHelpers;

import java.util.List;

/**
 * @author rubensworks
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public class GameTestsCraftingHelpers {

    @GameTest(template = "empty")
    public void testFindNonSpecialRecipeCachedSkipsSpecialRecipe(GameTestHelper helper) {
        // The special firework rocket recipe also matches this input
        CraftingInput input = CraftingInput.of(2, 1, List.of(new ItemStack(Items.GUNPOWDER), new ItemStack(Items.PAPER)));
        RecipeHolder<CraftingRecipe> recipe = IModHelpers.get().getCraftingHelpers()
                .findNonSpecialRecipeCached(RecipeType.CRAFTING, input, helper.getLevel(), true)
                .orElseThrow();
        helper.assertValueEqual(recipe.id(), ResourceLocation.withDefaultNamespace("firework_rocket_simple"), "Recipe is incorrect");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public void testFindNonSpecialRecipeCachedOnlySpecialRecipe(GameTestHelper helper) {
        CraftingInput input = CraftingInput.of(2, 1, List.of(new ItemStack(Items.LEATHER_HELMET), new ItemStack(Items.RED_DYE)));
        helper.assertTrue(IModHelpers.get().getCraftingHelpers()
                .findRecipeCached(RecipeType.CRAFTING, input, helper.getLevel(), true)
                .isPresent(), "Special recipe was not found");
        helper.assertTrue(IModHelpers.get().getCraftingHelpers()
                .findNonSpecialRecipeCached(RecipeType.CRAFTING, input, helper.getLevel(), true)
                .isEmpty(), "Special recipe was found");
        helper.succeed();
    }

}
