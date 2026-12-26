package org.cyclops.cyclopscore.infobook.pageelement;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.cyclops.cyclopscore.infobook.AdvancedButton;
import org.cyclops.cyclopscore.infobook.AdvancedButtonEnum;
import org.cyclops.cyclopscore.infobook.IInfoBook;
import org.cyclops.cyclopscore.infobook.InfoBookParser;
import org.cyclops.cyclopscore.infobook.InfoSection;
import org.cyclops.cyclopscore.init.ModBaseNeoForge;

import java.awt.Point;
import java.util.List;
import java.util.Map;

/**
 * An advancement rewards appendix.
 * It lists the advancements that are required, followed by the rewards and a button to collect them.
 * @author rubensworks
 */
public class AdvancementRewardsAppendix extends SectionAppendix<AdvancementRewardsAppendixClient> {

    public static final int SLOT_SIZE = 16;
    public static final int SLOT_PADDING = 2;
    public static final int MAX_WIDTH = 80;
    public static final long ADVANCEMENT_INFO_REQUEST_TIMEOUT = 60;
    static final int PREFERRED_WIDTH = 160;
    static final int PADDING = 5;
    static final int BANNER_HEIGHT = 9;
    static final int ROW_HEIGHT = SLOT_SIZE + 2;
    static final int ROW_HEIGHT_COMPACT = 10;
    static final int DIVIDER_HEIGHT = 5;
    static final int BUTTON_HEIGHT = 16;

    public static final AdvancedButtonEnum COLLECT = AdvancedButtonEnum.create();
    private final AdvancedButtonEnum[] rewards;
    private final AdvancedButtonEnum[] advancements;
    private final RewardRows rewardRows;

    private final AdvancementRewards advancementRewards;
    private final boolean enableRewards;

    private int width = PREFERRED_WIDTH;
    // If advancements are shown with small icons, for pages that are too small for the regular rows
    private boolean compact = false;
    public boolean errored = false;
    public long lastAdvancementInfoRequest = -1;

    /**
     * This map holds advanced buttons that have a unique identifier.
     * The map has to be populated in the baking of this appendix.
     * The map values can be updated on each render tick.
     */
    protected Map<AdvancedButtonEnum, AdvancedButton> renderButtonHolders = Maps.newHashMap();

    public AdvancementRewardsAppendix(IInfoBook infoBook, AdvancementRewards advancementRewards) throws InfoBookParser.InvalidAppendixException {
        super(infoBook);
        this.advancementRewards = advancementRewards;
        rewards = new AdvancedButtonEnum[advancementRewards.getRewards().size()];
        advancements = new AdvancedButtonEnum[advancementRewards.getAdvancements().size()];
        for (int i = 0; i < rewards.length; i++) {
            rewards[i] = AdvancedButtonEnum.create();
        }
        for (int i = 0; i < advancements.length; i++) {
            advancements[i] = AdvancedButtonEnum.create();
        }
        rewardRows = RewardRows.of(advancementRewards.getRewards(), MAX_WIDTH);

        this.enableRewards = infoBook.getMod().getReferenceValue(ModBaseNeoForge.REFKEY_INFOBOOK_REWARDS);
    }

    public AdvancedButtonEnum[] getRewards() {
        return rewards;
    }

    public AdvancedButtonEnum[] getAdvancements() {
        return advancements;
    }

    public Point[] getRewardPositions() {
        return rewardRows.positions();
    }

    public RewardRows getRewardRows() {
        return rewardRows;
    }

    public AdvancementRewards getAdvancementRewards() {
        return advancementRewards;
    }

    public Map<AdvancedButtonEnum, AdvancedButton> getRenderButtonHolders() {
        return renderButtonHolders;
    }

    @Override
    protected int getOffsetY() {
        return 0;
    }

    @Override
    protected int getWidth() {
        return width;
    }

    /**
     * @param pageWidth The width of the page, as pages of small books are narrower than the preferred width.
     */
    protected void fitToPageWidth(int pageWidth) {
        this.width = Math.min(PREFERRED_WIDTH, pageWidth);
    }

    @Override
    protected int getHeight() {
        return getHeight(getRowHeight());
    }

    protected int getHeight(int rowHeight) {
        return BANNER_HEIGHT + advancements.length * rowHeight + DIVIDER_HEIGHT + rewardRows.height() + 1 + BUTTON_HEIGHT + 3;
    }

    protected int getRowHeight() {
        return compact ? ROW_HEIGHT_COMPACT : ROW_HEIGHT;
    }

    protected boolean isCompact() {
        return compact;
    }

    @Override
    public void fitToPage(int maxHeight) {
        compact = getHeight(ROW_HEIGHT) > maxHeight;
    }

    @Override
    public AdvancementRewardsAppendixClient constructSectionAppendixClient() {
        return new AdvancementRewardsAppendixClient(this);
    }

    @Override
    public void preBakeElement(InfoSection infoSection) {
        renderButtonHolders.clear();
    }

    @Override
    public void bakeElement(InfoSection infoSection) {
        renderButtonHolders.put(COLLECT, new AchievementCollectButton(advancementRewards, getInfoBook()));
        for (int i = 0; i < advancementRewards.getRewards().size(); i++) {
            renderButtonHolders.put(rewards[i], advancementRewards.getRewards().get(i).constructRewardClient().createButton(getInfoBook()));
        }
        for (int i = 0; i < advancementRewards.getAdvancements().size(); i++) {
            renderButtonHolders.put(advancements[i], new AdvancementButton(advancementRewards.getAdvancements().get(i)));
        }
        infoSection.addAdvancedButtons(getPage(), renderButtonHolders.values());
    }

    /**
     * The rewards, divided over rows.
     *
     * @param positions The position of each reward, relative to the start of its row and the top of the first row.
     * @param rows      The row of each reward.
     * @param rowWidths The width of each row.
     * @param height    The height of all rows.
     */
    public record RewardRows(Point[] positions, int[] rows, List<Integer> rowWidths, int height) {
        public static RewardRows of(List<IReward> rewards, int maxWidth) {
            Point[] positions = new Point[rewards.size()];
            int[] rows = new int[rewards.size()];
            List<Integer> rowWidths = Lists.newArrayList();
            int x = 0;
            int y = 0;
            int rowHeight = 0;
            for (int i = 0; i < rewards.size(); i++) {
                IReward reward = rewards.get(i);
                if (x > 0 && x + reward.getWidth() > maxWidth) {
                    rowWidths.add(x);
                    y += rowHeight;
                    x = 0;
                    rowHeight = 0;
                }
                positions[i] = new Point(x, y);
                rows[i] = rowWidths.size();
                x += reward.getWidth();
                rowHeight = Math.max(rowHeight, reward.getHeight());
            }
            rowWidths.add(x);
            return new RewardRows(positions, rows, rowWidths, y + rowHeight);
        }
    }

}
