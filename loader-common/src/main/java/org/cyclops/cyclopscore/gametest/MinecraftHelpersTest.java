package org.cyclops.cyclopscore.gametest;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import org.cyclops.cyclopscore.helper.IMinecraftHelpers;
import org.cyclops.cyclopscore.helper.IModHelpers;

/**
 * @author rubensworks
 */
public class MinecraftHelpersTest {

    private static ItemStack createEnchantedStack(GameTestHelper helper) {
        ItemStack itemStack = new ItemStack(Items.DIAMOND_SWORD);
        itemStack.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS), 3);
        return itemStack;
    }

    @GameTest
    public void testValueIoRoundTripHolderGetterProvider(GameTestHelper helper) {
        IMinecraftHelpers helpers = IModHelpers.get().getMinecraftHelpers();
        HolderGetter.Provider provider = helper.getLevel().registryAccess();
        ItemStack itemStack = createEnchantedStack(helper);

        CompoundTag tag = helpers.valueOutputToNbt(output -> output.store("item", ItemStack.OPTIONAL_CODEC, itemStack), provider);
        ItemStack read = helpers.valueInputFromNbt(tag, provider, input -> input.read("item", ItemStack.OPTIONAL_CODEC).orElseThrow());

        helper.assertTrue(ItemStack.matches(itemStack, read), Component.literal("Round-tripped stack differs: " + read));
        helper.succeed();
    }

    @GameTest
    public void testValueIoRoundTripHolderLookupProvider(GameTestHelper helper) {
        IMinecraftHelpers helpers = IModHelpers.get().getMinecraftHelpers();
        HolderLookup.Provider provider = helper.getLevel().registryAccess();
        ItemStack itemStack = createEnchantedStack(helper);

        CompoundTag tag = helpers.valueOutputToNbt(output -> output.store("item", ItemStack.OPTIONAL_CODEC, itemStack), provider);
        ItemStack[] read = new ItemStack[1];
        helpers.valueInputFromNbtVoid(tag, provider, input -> read[0] = input.read("item", ItemStack.OPTIONAL_CODEC).orElseThrow());

        helper.assertTrue(ItemStack.matches(itemStack, read[0]), Component.literal("Round-tripped stack differs: " + read[0]));
        helper.succeed();
    }

}
