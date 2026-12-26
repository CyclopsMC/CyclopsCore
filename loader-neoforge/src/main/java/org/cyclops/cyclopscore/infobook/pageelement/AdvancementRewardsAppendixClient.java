package org.cyclops.cyclopscore.infobook.pageelement;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import org.cyclops.cyclopscore.Reference;
import org.cyclops.cyclopscore.client.gui.image.Image;
import org.cyclops.cyclopscore.client.gui.image.Images;
import org.cyclops.cyclopscore.helper.AdvancementHelpers;
import org.cyclops.cyclopscore.helper.IModHelpers;
import org.cyclops.cyclopscore.infobook.AdvancedButton;
import org.cyclops.cyclopscore.infobook.AdvancedButtonEnum;
import org.cyclops.cyclopscore.infobook.ScreenInfoBook;

import java.util.Map;

/**
 * @author rubensworks
 */
public class AdvancementRewardsAppendixClient extends SectionAppendixClient<AdvancementRewardsAppendix> {

    private static final int CHECKBOX_SIZE = 7;
    private static final int BUTTON_MIN_WIDTH = 58;
    private static final int COLOR_TEXT = 0xFF000000;
    private static final int COLOR_TEXT_DIMMED = 0x90000000;
    private static final int COLOR_COLLECTED = 0xFF1C6E28;
    private static final float REWARD_DIMMED_ALPHA = 0.5F;
    private static final WidgetSprites BUTTON_SPRITES = new WidgetSprites(
            Identifier.withDefaultNamespace("widget/button"),
            Identifier.withDefaultNamespace("widget/button_highlighted"));

    protected AdvancementRewardsAppendixClient(AdvancementRewardsAppendix sectionAppendix) {
        super(sectionAppendix);
    }

    @Override
    public void drawScreen(ScreenInfoBook gui, GuiGraphicsExtractor guiGraphics, int x, int y, int width, int height, int page, int mx, int my, boolean pre) {
        getSectionAppendix().fitToPageWidth(width);
        super.drawScreen(gui, guiGraphics, x, y, width, height, page, mx, my, pre);
    }

    @Override
    protected void drawElement(ScreenInfoBook gui, GuiGraphicsExtractor guiGraphics, int x, int y, int width, int height, int page, int mx, int my) {
        requestAdvancementInfo();

        AdvancementRewardsAppendix appendix = getSectionAppendix();
        AdvancementRewards advancementRewards = appendix.getAdvancementRewards();
        Map<AdvancedButtonEnum, AdvancedButton> renderButtonHolders = appendix.getRenderButtonHolders();
        Font font = gui.getFont();
        gui.drawOuterBorder(guiGraphics, x - 1, y - 1, width + 2, height + 2, 0.5F, 0.5F, 0.5F, 0.4f);
        gui.drawTextBanner(guiGraphics, x + width / 2, y - 2);
        gui.drawScaledCenteredString(guiGraphics, IModHelpers.get().getL10NHelpers().localize("gui." + appendix.getInfoBook().getMod().getModId() + ".rewards"), x, y - 2, width, 0.9f, gui.getBannerWidth() - 6, IModHelpers.get().getBaseHelpers().RGBAToInt(30, 20, 120, 255));

        // Draw advancements
        int padding = AdvancementRewardsAppendix.PADDING;
        int rowHeight = appendix.getRowHeight();
        int offsetY = AdvancementRewardsAppendix.BANNER_HEIGHT;
        boolean allAdvancementsDone = true;
        int checkboxX = x + width - padding - CHECKBOX_SIZE;
        for (int i = 0; i < appendix.getAdvancements().length; i++) {
            Identifier advancementId = advancementRewards.getAdvancements().get(i);
            AdvancementHolder advancement = AdvancementHelpers.getAdvancement(Dist.CLIENT, advancementId);
            DisplayInfo display = advancement == null ? null : advancement.value().display().orElse(null);
            boolean done = advancement != null && AdvancementHelpers.hasAdvancementUnlocked(Minecraft.getInstance().player, advancementId);
            allAdvancementsDone &= done;

            // Icons are drawn at half their size in compact rows
            float iconScale = appendix.isCompact() ? 0.5F : 1;
            int iconSize = (int) (AdvancementRewardsAppendix.SLOT_SIZE * iconScale);
            int iconY = y + offsetY + (appendix.isCompact() ? 1 : 0);
            guiGraphics.pose().pushMatrix();
            guiGraphics.pose().translate(x + padding, iconY);
            guiGraphics.pose().scale(iconScale, iconScale);
            String title;
            if (display == null) {
                Images.LOCKED.draw(guiGraphics, 3, 1);
                title = IModHelpers.get().getL10NHelpers().localize("gui." + Reference.MOD_ID + ".rewards.undiscovered");
            } else {
                RecipeAppendixClient.renderItemForButton(gui, guiGraphics, 0, 0, display.getIcon().create(), mx, my, false, null);
                title = display.getTitle().getString();
            }
            guiGraphics.pose().popMatrix();
            int textX = x + padding + iconSize + 5;
            int textY = y + offsetY + (rowHeight - font.lineHeight) / 2 + 1;
            guiGraphics.text(font, fitText(font, title, checkboxX - 3 - textX), textX, textY, done ? COLOR_TEXT : COLOR_TEXT_DIMMED, false);
            drawCheckbox(guiGraphics, checkboxX, textY, done);

            AdvancedButton button = renderButtonHolders.get(appendix.getAdvancements()[i]);
            // The tooltip is only shown over the icon
            button.update(x + padding, iconY, Component.literal(""), null, gui);
            button.setWidth(iconSize);
            button.setHeight(iconSize);
            offsetY += rowHeight;
        }

        offsetY += 1;
        guiGraphics.fill(x + padding + 3, y + offsetY, x + width - padding - 3, y + offsetY + 1, 0x40000000);
        offsetY += AdvancementRewardsAppendix.DIVIDER_HEIGHT - 1;

        // Draw rewards
        AdvancementRewardsAppendix.RewardRows rewardRows = appendix.getRewardRows();
        boolean taken = advancementRewards.isObtained(Minecraft.getInstance().player);
        for (int i = 0; i < appendix.getRewards().length; i++) {
            IReward reward = advancementRewards.getRewards().get(i);
            int rewardX = x + (width - rewardRows.rowWidths().get(rewardRows.rows()[i])) / 2 + rewardRows.positions()[i].x + 2;
            int rewardY = y + offsetY + rewardRows.positions()[i].y;
            reward.constructRewardClient().drawElementInner(gui, guiGraphics, rewardX, rewardY, width, height, page, mx, my, renderButtonHolders.get(appendix.getRewards()[i]));
            if (!allAdvancementsDone) {
                gui.drawPageOverlay(guiGraphics, rewardX - 2, rewardY - 2, reward.getWidth() + 2, reward.getHeight() + 2, REWARD_DIMMED_ALPHA);
            }
        }
        offsetY += rewardRows.height() + 1;

        drawCollectButton(gui, guiGraphics, x, y + offsetY, width, mx, my, allAdvancementsDone, taken);
    }

    protected void drawCollectButton(ScreenInfoBook gui, GuiGraphicsExtractor guiGraphics, int x, int y, int width, int mx, int my, boolean enabled, boolean taken) {
        Font font = gui.getFont();
        int buttonHeight = AdvancementRewardsAppendix.BUTTON_HEIGHT;
        String prefix = "gui." + getSectionAppendix().getInfoBook().getMod().getModId() + ".rewards.";
        String label = IModHelpers.get().getL10NHelpers().localize(prefix + (taken ? "collected" : "collect"));
        int labelWidth = font.width(label);
        int labelY = y + (buttonHeight - font.lineHeight) / 2 + 1;
        int buttonWidth = Math.max(BUTTON_MIN_WIDTH, labelWidth + 12);
        int buttonX = x + (width - buttonWidth) / 2;

        AdvancedButton button = getSectionAppendix().getRenderButtonHolders().get(AdvancementRewardsAppendix.COLLECT);
        button.update(buttonX, y, Component.literal(""), null, gui);
        button.setWidth(buttonWidth);
        button.setHeight(buttonHeight);

        if (taken) {
            int labelX = x + (width - labelWidth - 9) / 2;
            drawHalfSize(guiGraphics, Images.OK, labelX, labelY);
            guiGraphics.text(font, label, labelX + 9, labelY, COLOR_COLLECTED, false);
            return;
        }

        int labelX = buttonX + (buttonWidth - labelWidth) / 2;
        if (enabled) {
            boolean hovering = mx >= buttonX && mx < buttonX + buttonWidth && my >= y && my < y + buttonHeight;
            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, BUTTON_SPRITES.get(true, hovering), buttonX, y, buttonWidth, buttonHeight);
            guiGraphics.text(font, label, labelX, labelY, 0xFFFFFFFF, true);
        } else {
            drawFrame(guiGraphics, buttonX, y, buttonWidth, buttonHeight, 0x60000000);
            guiGraphics.text(font, label, labelX, labelY, COLOR_TEXT_DIMMED, false);
        }
    }

    protected void drawCheckbox(GuiGraphicsExtractor guiGraphics, int x, int y, boolean checked) {
        drawFrame(guiGraphics, x, y, CHECKBOX_SIZE, CHECKBOX_SIZE, COLOR_TEXT_DIMMED);
        if (checked) {
            drawHalfSize(guiGraphics, Images.OK, x, y);
        }
    }

    protected static void drawFrame(GuiGraphicsExtractor guiGraphics, int x, int y, int width, int height, int color) {
        guiGraphics.fill(x, y, x + width, y + 1, color);
        guiGraphics.fill(x, y + height - 1, x + width, y + height, color);
        guiGraphics.fill(x, y + 1, x + 1, y + height - 1, color);
        guiGraphics.fill(x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    protected static void drawHalfSize(GuiGraphicsExtractor guiGraphics, Image image, int x, int y) {
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().translate(x, y);
        guiGraphics.pose().scale(0.5F, 0.5F);
        image.draw(guiGraphics, 0, 0);
        guiGraphics.pose().popMatrix();
    }

    protected static String fitText(Font font, String text, int width) {
        if (font.width(text) <= width) {
            return text;
        }
        return font.plainSubstrByWidth(text, width - font.width("…")) + "…";
    }

    @Override
    protected void postDrawElement(ScreenInfoBook gui, GuiGraphicsExtractor guiGraphics, int x, int y, int width, int height, int page, int mx, int my) {
        renderToolTips(gui, guiGraphics, mx, my);
    }

    protected void requestAdvancementInfo() {
        if (Minecraft.getInstance().level.getGameTime() - getSectionAppendix().lastAdvancementInfoRequest > AdvancementRewardsAppendix.ADVANCEMENT_INFO_REQUEST_TIMEOUT) {
            getSectionAppendix().getAdvancementRewards().getAdvancements().forEach(AdvancementHelpers::requestAdvancementUnlockInfo);
            getSectionAppendix().lastAdvancementInfoRequest = Minecraft.getInstance().level.getGameTime();
        }
    }

    protected void renderToolTips(ScreenInfoBook gui, GuiGraphicsExtractor guiGraphics, int mx, int my) {
        for(AdvancedButton button : getSectionAppendix().getRenderButtonHolders().values()) {
            button.renderTooltip(guiGraphics, gui.getFont(), mx, my);
        }
    }
}
