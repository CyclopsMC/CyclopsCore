package org.cyclops.cyclopscore.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.cyclops.cyclopscore.Reference;
import org.cyclops.cyclopscore.helper.ItemStackHelpers;

import java.util.List;

/**
 * @author rubensworks
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public class GameTestsItemStackHelpers {

    @GameTest(template = "empty")
    public void testSpawnItemStackToPlayerNearby(GameTestHelper helper) {
        Player player = makePlayer(helper);
        BlockPos pos = helper.absolutePos(new BlockPos(3, 1, 0));

        ItemStackHelpers.spawnItemStackToPlayer(helper.getLevel(), pos, new ItemStack(Items.DIAMOND), player);

        ItemEntity item = findItem(helper, new AABB(pos), Items.DIAMOND);
        helper.assertTrue(item.getDeltaMovement().x < 0, "Item was not thrown towards the player");
        item.discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public void testSpawnItemStackToPlayerFarAway(GameTestHelper helper) {
        Player player = makePlayer(helper);
        BlockPos pos = player.blockPosition().offset(0, 0, 1000);

        ItemStackHelpers.spawnItemStackToPlayer(helper.getLevel(), pos, new ItemStack(Items.EMERALD), player);

        ItemEntity item = findItem(helper, player.getBoundingBox().inflate(1), Items.EMERALD);
        helper.assertTrue(item.getDeltaMovement().length() < 1, "Item was thrown at " + item.getDeltaMovement());
        item.discard();
        helper.succeed();
    }

    private static Player makePlayer(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(helper.absoluteVec(new Vec3(0.5, 1, 0.5)));
        return player;
    }

    private static ItemEntity findItem(GameTestHelper helper, AABB area, Item item) {
        List<ItemEntity> items = helper.getLevel().getEntitiesOfClass(ItemEntity.class, area, e -> e.getItem().is(item));
        helper.assertTrue(items.size() == 1, "Expected one " + item + " item near the target, found " + items.size());
        return items.get(0);
    }

}
