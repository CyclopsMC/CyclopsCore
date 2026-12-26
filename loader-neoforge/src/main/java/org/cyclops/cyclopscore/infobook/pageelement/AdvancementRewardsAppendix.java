package org.cyclops.cyclopscore.infobook.pageelement;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.cyclops.cyclopscore.Reference;
import org.cyclops.cyclopscore.client.gui.image.Image;
import org.cyclops.cyclopscore.client.gui.image.Images;
import org.cyclops.cyclopscore.helper.AdvancementHelpers;
import org.cyclops.cyclopscore.helper.Helpers;
import org.cyclops.cyclopscore.helper.L10NHelpers;
import org.cyclops.cyclopscore.infobook.AdvancedButton;
import org.cyclops.cyclopscore.infobook.AdvancedButtonEnum;
import org.cyclops.cyclopscore.infobook.IInfoBook;
import org.cyclops.cyclopscore.infobook.InfoSection;
import org.cyclops.cyclopscore.infobook.ScreenInfoBook;
import org.cyclops.cyclopscore.init.ModBase;

import java.awt.Point;
import java.util.List;
import java.util.Map;

/**
 * An advancement rewards appendix.
 * It lists the advancements that are required, followed by the rewards and a button to collect them.
 * @author rubensworks
 */
public class AdvancementRewardsAppendix extends SectionAppendix {

    public static final int SLOT_SIZE = 16;
    public static final int MAX_WIDTH = 80;
    private static final int PREFERRED_WIDTH = 160;
    private static final int PADDING = 5;
    private static final int BANNER_HEIGHT = 9;
    private static final int ROW_HEIGHT = SLOT_SIZE + 2;
    private static final int ROW_HEIGHT_COMPACT = 10;
    private static final int DIVIDER_HEIGHT = 5;
    private static final int CHECKBOX_SIZE = 7;
    private static final int BUTTON_HEIGHT = 16;
    private static final int BUTTON_MIN_WIDTH = 58;
    private static final int COLOR_TEXT = 0xFF000000;
    private static final int COLOR_TEXT_DIMMED = 0x90000000;
    private static final int COLOR_COLLECTED = 0xFF1C6E28;
    private static final int COLOR_REWARD_DIMMED = 0x80FFFFFF;
    private static final long ADVANCEMENT_INFO_REQUEST_TIMEOUT = 60;
    private static final WidgetSprites BUTTON_SPRITES = new WidgetSprites(
            ResourceLocation.withDefaultNamespace("widget/button"),
            ResourceLocation.withDefaultNamespace("widget/button_highlighted"));

    private static final AdvancedButtonEnum COLLECT = AdvancedButtonEnum.create();
    private final AdvancedButtonEnum[] rewards;
    private final AdvancedButtonEnum[] advancements;
    private final RewardRows rewardRows;

    private final AdvancementRewards advancementRewards;
    private final boolean enableRewards;

    private int width = PREFERRED_WIDTH;
    // If advancements are shown with small icons, for pages that are too small for the regular rows
    private boolean compact = false;
    private boolean errored = false;
    private long lastAdvancementInfoRequest = -1;

    /**
     * This map holds advanced buttons that have a unique identifier.
     * The map has to be populated in the baking of this appendix.
     * The map values can be updated on each render tick.
     */
    protected Map<AdvancedButtonEnum, AdvancedButton> renderButtonHolders = Maps.newHashMap();

    public AdvancementRewardsAppendix(IInfoBook infoBook, AdvancementRewards advancementRewards) {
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

        this.enableRewards = infoBook.getMod().getReferenceValue(ModBase.REFKEY_INFOBOOK_REWARDS);
    }

    @Override
    protected int getOffsetY() {
        return 0;
    }

    @Override
    protected int getWidth() {
        return width;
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

    @Override
    public void fitToPage(int maxHeight) {
        compact = getHeight(ROW_HEIGHT) > maxHeight;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void drawScreen(ScreenInfoBook gui, GuiGraphics guiGraphics, int x, int y, int width, int height, int page, int mx, int my, boolean pre) {
        // Pages of small books are narrower than the preferred width
        this.width = Math.min(PREFERRED_WIDTH, width);
        super.drawScreen(gui, guiGraphics, x, y, width, height, page, mx, my, pre);
    }

    protected void requestAdvancementInfo() {
        if (Minecraft.getInstance().level.getGameTime() - lastAdvancementInfoRequest > ADVANCEMENT_INFO_REQUEST_TIMEOUT) {
            advancementRewards.getAdvancements().forEach(AdvancementHelpers::requestAdvancementUnlockInfo);
            lastAdvancementInfoRequest = Minecraft.getInstance().level.getGameTime();
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    protected void drawElement(ScreenInfoBook gui, GuiGraphics guiGraphics, int x, int y, int width, int height, int page, int mx, int my) {
        requestAdvancementInfo();

        Font font = gui.getFont();
        gui.drawOuterBorder(guiGraphics, x - 1, y - 1, width + 2, height + 2, 0.5F, 0.5F, 0.5F, 0.4f);
        gui.drawTextBanner(guiGraphics, x + width / 2, y - 2);
        gui.drawScaledCenteredString(guiGraphics, L10NHelpers.localize("gui." + getInfoBook().getMod().getModId() + ".rewards"), x, y - 2, width, 0.9f, gui.getBannerWidth() - 6, Helpers.RGBToInt(30, 20, 120));

        // Draw advancements
        int offsetY = BANNER_HEIGHT;
        boolean allAdvancementsDone = true;
        int checkboxX = x + width - PADDING - CHECKBOX_SIZE;
        for (int i = 0; i < advancements.length; i++) {
            ResourceLocation advancementId = advancementRewards.getAdvancements().get(i);
            AdvancementHolder advancement = AdvancementHelpers.getAdvancement(Dist.CLIENT, advancementId);
            DisplayInfo display = advancement == null ? null : advancement.value().display().orElse(null);
            boolean done = advancement != null && AdvancementHelpers.hasAdvancementUnlocked(Minecraft.getInstance().player, advancementId);
            allAdvancementsDone &= done;

            // Icons are drawn at half their size in compact rows
            float iconScale = compact ? 0.5F : 1;
            int iconSize = (int) (SLOT_SIZE * iconScale);
            int iconY = y + offsetY + (compact ? 1 : 0);
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(x + PADDING, iconY, 0);
            guiGraphics.pose().scale(iconScale, iconScale, 1);
            String title;
            if (display == null) {
                Images.LOCKED.draw(guiGraphics, 3, 1);
                title = L10NHelpers.localize("gui." + Reference.MOD_ID + ".rewards.undiscovered");
            } else {
                RecipeAppendix.renderItemForButton(gui, guiGraphics, 0, 0, display.getIcon(), mx, my, false, null);
                title = display.getTitle().getString();
            }
            guiGraphics.pose().popPose();
            int textX = x + PADDING + iconSize + 5;
            int textY = y + offsetY + (getRowHeight() - font.lineHeight) / 2 + 1;
            guiGraphics.drawString(font, fitText(font, title, checkboxX - 3 - textX), textX, textY, done ? COLOR_TEXT : COLOR_TEXT_DIMMED, false);
            drawCheckbox(guiGraphics, checkboxX, textY, done);

            AdvancedButton button = renderButtonHolders.get(advancements[i]);
            // The tooltip is only shown over the icon
            button.update(x + PADDING, iconY, Component.literal(""), null, gui);
            button.setWidth(iconSize);
            button.setHeight(iconSize);
            offsetY += getRowHeight();
        }

        offsetY += 1;
        guiGraphics.fill(x + PADDING + 3, y + offsetY, x + width - PADDING - 3, y + offsetY + 1, 0x40000000);
        offsetY += DIVIDER_HEIGHT - 1;

        // Draw rewards
        boolean taken = advancementRewards.isObtained(Minecraft.getInstance().player);
        for (int i = 0; i < rewards.length; i++) {
            IReward reward = advancementRewards.getRewards().get(i);
            int rewardX = x + (width - rewardRows.rowWidths().get(rewardRows.rows()[i])) / 2 + rewardRows.positions()[i].x + 2;
            int rewardY = y + offsetY + rewardRows.positions()[i].y;
            reward.drawElementInner(gui, guiGraphics, rewardX, rewardY, width, height, page, mx, my, renderButtonHolders.get(rewards[i]));
            if (!allAdvancementsDone) {
                // Only covers what has been drawn in front of the page
                guiGraphics.fill(RenderType.guiGhostRecipeOverlay(), rewardX - 2, rewardY - 2, rewardX + reward.getWidth(), rewardY + reward.getHeight(), COLOR_REWARD_DIMMED);
            }
        }
        offsetY += rewardRows.height() + 1;

        drawCollectButton(gui, guiGraphics, x, y + offsetY, width, mx, my, allAdvancementsDone, taken);
    }

    @OnlyIn(Dist.CLIENT)
    protected void drawCollectButton(ScreenInfoBook gui, GuiGraphics guiGraphics, int x, int y, int width, int mx, int my, boolean enabled, boolean taken) {
        Font font = gui.getFont();
        String prefix = "gui." + getInfoBook().getMod().getModId() + ".rewards.";
        String label = L10NHelpers.localize(prefix + (taken ? "collected" : "collect"));
        int labelWidth = font.width(label);
        int labelY = y + (BUTTON_HEIGHT - font.lineHeight) / 2 + 1;
        int buttonWidth = Math.max(BUTTON_MIN_WIDTH, labelWidth + 12);
        int buttonX = x + (width - buttonWidth) / 2;

        AdvancedButton button = renderButtonHolders.get(COLLECT);
        button.update(buttonX, y, Component.literal(""), null, gui);
        button.setWidth(buttonWidth);
        button.setHeight(BUTTON_HEIGHT);

        if (taken) {
            int labelX = x + (width - labelWidth - 9) / 2;
            drawHalfSize(guiGraphics, Images.OK, labelX, labelY);
            guiGraphics.drawString(font, label, labelX + 9, labelY, COLOR_COLLECTED, false);
            return;
        }

        int labelX = buttonX + (buttonWidth - labelWidth) / 2;
        if (enabled) {
            boolean hovering = mx >= buttonX && mx < buttonX + buttonWidth && my >= y && my < y + BUTTON_HEIGHT;
            guiGraphics.blitSprite(BUTTON_SPRITES.get(true, hovering), buttonX, y, buttonWidth, BUTTON_HEIGHT);
            guiGraphics.drawString(font, label, labelX, labelY, 0xFFFFFFFF, true);
        } else {
            drawFrame(guiGraphics, buttonX, y, buttonWidth, BUTTON_HEIGHT, 0x60000000);
            guiGraphics.drawString(font, label, labelX, labelY, COLOR_TEXT_DIMMED, false);
        }
    }

    @OnlyIn(Dist.CLIENT)
    protected void drawCheckbox(GuiGraphics guiGraphics, int x, int y, boolean checked) {
        drawFrame(guiGraphics, x, y, CHECKBOX_SIZE, CHECKBOX_SIZE, COLOR_TEXT_DIMMED);
        if (checked) {
            drawHalfSize(guiGraphics, Images.OK, x, y);
        }
    }

    @OnlyIn(Dist.CLIENT)
    protected static void drawFrame(GuiGraphics guiGraphics, int x, int y, int width, int height, int color) {
        guiGraphics.fill(x, y, x + width, y + 1, color);
        guiGraphics.fill(x, y + height - 1, x + width, y + height, color);
        guiGraphics.fill(x, y + 1, x + 1, y + height - 1, color);
        guiGraphics.fill(x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    @OnlyIn(Dist.CLIENT)
    protected static void drawHalfSize(GuiGraphics guiGraphics, Image image, int x, int y) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(x, y, 0);
        guiGraphics.pose().scale(0.5F, 0.5F, 1);
        image.draw(guiGraphics, 0, 0);
        guiGraphics.pose().popPose();
    }

    @OnlyIn(Dist.CLIENT)
    protected static String fitText(Font font, String text, int width) {
        if (font.width(text) <= width) {
            return text;
        }
        return font.plainSubstrByWidth(text, width - font.width("…")) + "…";
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    protected void postDrawElement(ScreenInfoBook gui, GuiGraphics guiGraphics, int x, int y, int width, int height, int page, int mx, int my) {
        renderToolTips(gui, guiGraphics, mx, my);
    }

    @OnlyIn(Dist.CLIENT)
    protected void renderToolTips(ScreenInfoBook gui, GuiGraphics guiGraphics, int mx, int my) {
        for(AdvancedButton button : renderButtonHolders.values()) {
            button.renderTooltip(guiGraphics, gui.getFont(), mx, my);
        }
    }

    @Override
    public void preBakeElement(InfoSection infoSection) {
        renderButtonHolders.clear();
    }

    @Override
    public void bakeElement(InfoSection infoSection) {
        renderButtonHolders.put(COLLECT, new AchievementCollectButton(advancementRewards, getInfoBook()));
        for (int i = 0; i < advancementRewards.getRewards().size(); i++) {
            renderButtonHolders.put(rewards[i], advancementRewards.getRewards().get(i).createButton(getInfoBook()));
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
