package org.cyclops.cyclopscore.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.cyclops.cyclopscore.helper.IModHelpers;

import java.util.List;

/**
 * @author rubensworks
 */
public class GameTestsItemStackHelpers {

    @GameTest
    public void testSpawnItemStackToPlayerNearby(GameTestHelper helper) {
        // Spawn inside the test's chunk, the only one whose entities are loaded when the test starts.
        Player player = makePlayer(helper, new Vec3(-2.5, 1, 0.5));
        BlockPos pos = helper.absolutePos(new BlockPos(0, 1, 0));

        IModHelpers.get().getItemStackHelpers().spawnItemStackToPlayer(helper.getLevel(), pos, new ItemStack(Items.DIAMOND), player);

        ItemEntity item = findItem(helper, new AABB(pos), Items.DIAMOND);
        helper.assertTrue(item.getDeltaMovement().x < 0, "Item was not thrown towards the player");
        item.discard();
        helper.succeed();
    }

    @GameTest
    public void testSpawnItemStackToPlayerFarAway(GameTestHelper helper) {
        Player player = makePlayer(helper, new Vec3(0.5, 1, 0.5));
        BlockPos pos = player.blockPosition().offset(0, 0, 1000);

        IModHelpers.get().getItemStackHelpers().spawnItemStackToPlayer(helper.getLevel(), pos, new ItemStack(Items.EMERALD), player);

        ItemEntity item = findItem(helper, player.getBoundingBox().inflate(1), Items.EMERALD);
        helper.assertTrue(item.getDeltaMovement().length() < 1, "Item was thrown at " + item.getDeltaMovement());
        item.discard();
        helper.succeed();
    }

    private static Player makePlayer(GameTestHelper helper, Vec3 relativePos) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(helper.absoluteVec(relativePos));
        return player;
    }

    private static ItemEntity findItem(GameTestHelper helper, AABB area, Item item) {
        List<ItemEntity> items = helper.getLevel().getEntitiesOfClass(ItemEntity.class, area, e -> e.getItem().is(item));
        helper.assertTrue(items.size() == 1, "Expected one " + item + " item near the target, found " + items.size());
        return items.get(0);
    }

}
