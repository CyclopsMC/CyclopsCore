package org.cyclops.cyclopscore.infobook.pageelement;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import org.cyclops.cyclopscore.infobook.AdvancedButton;
import org.cyclops.cyclopscore.infobook.IInfoBook;
import org.cyclops.cyclopscore.infobook.ScreenInfoBook;
import org.cyclops.cyclopscore.infobook.pageelement.AdvancementRewardsAppendix.RewardRows;
import org.junit.Test;

import java.awt.Point;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

/**
 * @author rubensworks
 */
public class TestAdvancementRewardsAppendixRewardRows {

    private static IReward reward(int width, int height) {
        return new IReward() {
            @Override
            public boolean canObtain(Player player) {
                return true;
            }

            @Override
            public void obtain(Player player) {

            }

            @Override
            public int getWidth() {
                return width;
            }

            @Override
            public int getHeight() {
                return height;
            }

            @Override
            public AdvancedButton createButton(IInfoBook infoBook) {
                return null;
            }

            @Override
            public void drawElementInner(ScreenInfoBook gui, GuiGraphics guiGraphics, int x, int y, int width, int height, int page, int mx, int my, AdvancedButton button) {

            }
        };
    }

    @Test
    public void testNoRewards() {
        RewardRows rows = RewardRows.of(Collections.emptyList(), 80);
        assertEquals(List.of(0), rows.rowWidths());
        assertEquals(0, rows.height());
    }

    @Test
    public void testSingleRow() {
        RewardRows rows = RewardRows.of(List.of(reward(20, 20), reward(20, 20), reward(20, 20)), 80);
        assertArrayEquals(new Point[]{new Point(0, 0), new Point(20, 0), new Point(40, 0)}, rows.positions());
        assertArrayEquals(new int[]{0, 0, 0}, rows.rows());
        assertEquals(List.of(60), rows.rowWidths());
        assertEquals(20, rows.height());
    }

    @Test
    public void testRowIsFilledExactly() {
        RewardRows rows = RewardRows.of(List.of(reward(20, 20), reward(20, 20), reward(20, 20), reward(20, 20)), 80);
        assertArrayEquals(new int[]{0, 0, 0, 0}, rows.rows());
        assertEquals(List.of(80), rows.rowWidths());
        assertEquals(20, rows.height());
    }

    @Test
    public void testWrapsToNextRow() {
        RewardRows rows = RewardRows.of(List.of(reward(20, 20), reward(20, 20), reward(20, 20), reward(20, 20), reward(20, 20), reward(20, 20)), 80);
        assertArrayEquals(new Point[]{new Point(0, 0), new Point(20, 0), new Point(40, 0), new Point(60, 0), new Point(0, 20), new Point(20, 20)}, rows.positions());
        assertArrayEquals(new int[]{0, 0, 0, 0, 1, 1}, rows.rows());
        assertEquals(List.of(80, 40), rows.rowWidths());
        assertEquals(40, rows.height());
    }

    @Test
    public void testRowTakesHeightOfHighestReward() {
        RewardRows rows = RewardRows.of(List.of(reward(40, 20), reward(40, 30), reward(40, 10)), 80);
        assertArrayEquals(new Point[]{new Point(0, 0), new Point(40, 0), new Point(0, 30)}, rows.positions());
        assertEquals(List.of(80, 40), rows.rowWidths());
        assertEquals(40, rows.height());
    }

    @Test
    public void testRewardWiderThanRow() {
        RewardRows rows = RewardRows.of(List.of(reward(100, 20), reward(20, 20)), 80);
        assertArrayEquals(new Point[]{new Point(0, 0), new Point(0, 20)}, rows.positions());
        assertEquals(List.of(100, 20), rows.rowWidths());
        assertEquals(40, rows.height());
    }

}
