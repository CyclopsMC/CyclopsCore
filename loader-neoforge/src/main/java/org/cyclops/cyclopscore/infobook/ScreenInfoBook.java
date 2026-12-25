package org.cyclops.cyclopscore.infobook;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.apache.logging.log4j.Level;
import org.cyclops.cyclopscore.CyclopsCoreNeoForge;
import org.cyclops.cyclopscore.client.gui.image.Images;
import org.cyclops.cyclopscore.helper.AdvancementHelpers;
import org.cyclops.cyclopscore.helper.IModHelpers;
import org.cyclops.cyclopscore.infobook.pageelement.AdvancementRewardsAppendix;
import org.cyclops.cyclopscore.infobook.pageelement.SectionAppendix;
import org.cyclops.cyclopscore.inventory.container.ContainerExtended;
import org.cyclops.cyclopscore.network.packet.RequestPlayerNbtPacket;

import java.util.List;
import java.util.Optional;

/**
 * Base gui for {@link IInfoBook}.
 *
 * @author rubensworks
 */
public abstract class ScreenInfoBook<T extends ContainerExtended> extends AbstractContainerScreen<T> {

    private static final int HR_WIDTH = 88;
    private static final int HR_HEIGHT = 10;
    private static final int BANNER_WIDTH = 91;
    private static final int BANNER_HEIGHT = 12;
    private static final int ARROW_WIDTH = 22;
    private static final int ARROW_HEIGHT = 13;

    private static final int BORDER_CORNER = 4;
    private static final int BORDER_WIDTH = 2;
    private static final int BORDER_X = 0;
    private static final int BORDER_Y = 206;

    protected final IInfoBook infoBook;
    protected final Identifier texture;

    protected NextPageButton buttonNextPage;
    protected NextPageButton buttonPreviousPage;
    protected NextPageButton buttonParent;
    protected NextPageButton buttonBack;
    protected NextPageButton buttonExternal;

    private InfoSection nextSection;
    private int nextPage;
    private boolean goToLastPage;

    private int left, top;

    public ScreenInfoBook(T container, Inventory playerInventory, Component title, IInfoBook infoBook) {
        super(container, playerInventory, title);
        this.infoBook = infoBook;
        this.texture = constructGuiTexture();
        if (infoBook.getCurrentSection() == null) {
            InfoSection root = infoBook.getMod().getRegistryManager().getRegistry(IInfoBookRegistry.class).getRoot(infoBook);
            if (root == null) {
                throw new IllegalStateException("Could not find the root of infobook " + infoBook);
            }
            infoBook.setCurrentSection(root);
            infoBook.setCurrentPage(0);
        }

        // Request an up-to-date persisted player NBT tag to make sure our advancement reward status is synced.
        CyclopsCoreNeoForge._instance.getPacketHandler().sendToServer(new RequestPlayerNbtPacket());
    }

    protected abstract Identifier constructGuiTexture();

    /**
     * @return The amount of pages to show at once.
     */
    protected int getPages() {
        return infoBook.getPagesPerView();
    }

    protected abstract int getGuiWidth();

    protected abstract int getGuiHeight();

    protected abstract int getPageWidth();

    protected int getPageYOffset() {
        return 16;
    }

    protected int getFootnoteOffsetX() {
        return 10;
    }

    protected int getFootnoteOffsetY() {
        return 0;
    }

    protected int getPrevNextOffsetY() {
        return 0;
    }

    protected int getPrevNextOffsetX() {
        return 0;
    }

    public int getTitleColor() {
        return IModHelpers.get().getBaseHelpers().RGBAToInt(120, 20, 30, 255);
    }

    @Override
    public void init() {
        super.init();

        this.clearWidgets();

        left = (width - getGuiWidth()) / 2;
        top = (height - getGuiHeight()) / 2;
        this.leftPos = left;
        this.topPos = top;

        this.addRenderableWidget(this.buttonNextPage = new NextPageButton(left + getGuiWidth() - 41 + getPrevNextOffsetX(), top + getGuiHeight() - 24 + getPrevNextOffsetY(), 0, 180, 18, 10, (button) -> {
            InfoSection.Location location = infoBook.getCurrentSection().getNext(infoBook.getCurrentPage() + getPages() - 1, IModHelpers.get().getMinecraftClientHelpers().isShifted());
            goToLastPage = false;
            nextSection = location.getInfoSection();
            nextPage = location.getPage();
            infoBook.getHistory().push(new InfoSection.Location(infoBook.getCurrentPage(), infoBook.getCurrentSection()));
            applyNavigation();
        }, this));
        this.addRenderableWidget(this.buttonPreviousPage = new NextPageButton(left + 23 - getPrevNextOffsetX(), top + getGuiHeight() - 24 + getPrevNextOffsetY(), 0, 193, 18, 10, (button) -> {
            InfoSection.Location location = infoBook.getCurrentSection().getPrevious(infoBook.getCurrentPage(), IModHelpers.get().getMinecraftClientHelpers().isShifted());
            nextSection = location.getInfoSection();
            nextPage = location.getPage();
            // We can not set the new 'page', because the infoBook.getCurrentSection() hasn't been baked yet and we do not know the last page yet.
            goToLastPage = nextSection != infoBook.getCurrentSection() && !IModHelpers.get().getMinecraftClientHelpers().isShifted();
            infoBook.getHistory().push(new InfoSection.Location(infoBook.getCurrentPage(), infoBook.getCurrentSection()));
            applyNavigation();
        }, this));
        this.addRenderableWidget(this.buttonParent = new NextPageButton(left + 2, top + 2, 36, 180, 8, 8, (button) -> {
            goToLastPage = false;
            if (IModHelpers.get().getMinecraftClientHelpers().isShifted()) {
                nextSection = infoBook.getCurrentSection().getParent();
                while (nextSection.getParent() != null) {
                    nextSection = nextSection.getParent();
                }
            } else {
                nextSection = infoBook.getCurrentSection().getParent();
            }
            nextPage = 0;
            infoBook.getHistory().push(new InfoSection.Location(infoBook.getCurrentPage(), infoBook.getCurrentSection()));
            applyNavigation();
        }, this));
        this.addRenderableWidget(this.buttonBack = new NextPageButton(left + getGuiWidth() - 14, top + 2, 0, 223, 13, 18, (button) -> {
            InfoSection.Location location = infoBook.getHistory().pop();
            goToLastPage = false;
            nextSection = location.getInfoSection();
            nextPage = location.getPage();
            applyNavigation();
        }, this));
        this.addRenderableWidget(this.buttonExternal = new NextPageButton(left + getGuiWidth() / 2 - 11, top, 26, 203, 11, 11, (button) -> {
            IModHelpers.get().getBaseHelpers().openUrl(infoBook.getBaseUrl() + infoBook.getCurrentSection().getRelativeWebPath());
        }, this));
        this.updateGui();

        if (goToLastPage) {
            int page = Math.max(0, infoBook.getCurrentSection().getPages() - getPages());
            page += page % getPages();
            infoBook.setCurrentPage(page);
        }

        int page = infoBook.getCurrentPage();
        for (int innerPage = page; innerPage <= page + getPages() - 1; innerPage++) {
            for (HyperLink link : infoBook.getCurrentSection().getLinks(innerPage)) {
                if (link.getTranslationKey().equals(IModHelpers.get().getL10NHelpers().localize(link.getTranslationKey()))) {
                    CyclopsCoreNeoForge.clog(Level.WARN, "Could not find hyperlink localization for " + link.getTranslationKey());
                }
                int xOffset = getOffsetXForPageWithWidths(innerPage % getPages());
                this.addRenderableWidget(new TextOverlayButton(link, left + xOffset + link.getX(), top + getLinkYOffset() + link.getY(),
                        getLinkHeight(link), getPageWidth() - getOffsetXTotal() - link.getX(), (button) -> {
                    goToLastPage = false;
                    nextSection = ((TextOverlayButton) button).getLink().getTarget();
                    nextPage = 0;
                    if (nextSection != infoBook.getCurrentSection())
                        infoBook.getHistory().push(new InfoSection.Location(infoBook.getCurrentPage(), infoBook.getCurrentSection()));
                    applyNavigation();
                }, this));
            }
            for (AdvancedButton advancedButton : infoBook.getCurrentSection().getAdvancedButtons(innerPage)) {
                advancedButton.setOnPress((button) -> {
                    goToLastPage = false;
                    nextSection = ((AdvancedButton) button).getTarget();
                    nextPage = 0;
                    if (nextSection != infoBook.getCurrentSection())
                        infoBook.getHistory().push(new InfoSection.Location(infoBook.getCurrentPage(), infoBook.getCurrentSection()));
                    applyNavigation();
                });
                this.addRenderableWidget(advancedButton);
            }
        }

        addNextSectionCard(page);
    }

    /**
     * If the last page of the current view is empty, show a card that links to the next section there.
     */
    protected void addNextSectionCard(int page) {
        InfoSection section = infoBook.getCurrentSection();
        int lastPage = page + getPages() - 1;
        // Index pages already list their children, so the next section would be redundant there.
        if (!isShowNextSectionCard() || lastPage < section.getPages() || section.getSubSections() > 0) {
            return;
        }
        InfoSection.Location next = section.getNext(section.getPages() - 1, true);
        if (next == null || next.getInfoSection() == section) {
            return;
        }
        int innerPage = lastPage % getPages();
        int cardWidth = getPageWidth() - getOffsetXTotal();
        int cardHeight = 40;
        int x = left + getOffsetXForPageWithWidths(innerPage);
        int y = top + getPageYOffset() + (getMaxLines(getLineHeight()) * getLineHeight() - cardHeight) / 2;
        this.addRenderableWidget(new NextSectionButton(next.getInfoSection(), x, y, cardWidth, cardHeight, (button) -> {
            goToLastPage = false;
            nextSection = ((NextSectionButton) button).getTarget();
            nextPage = 0;
            infoBook.getHistory().push(new InfoSection.Location(infoBook.getCurrentPage(), infoBook.getCurrentSection()));
            applyNavigation();
        }, this));
    }

    protected abstract int getOffsetXForPageBase(int page);

    protected int getOffsetXForPageWithWidths(int page) {
        return getOffsetXForPageBase(page) + page * getPageWidth();
    }

    protected int getOffsetXTotal() {
        int total = 0;
        for (int i = 0; i < getPages(); i++) {
            total += getOffsetXForPageBase(i);
        }
        return total;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        if (isRenderMenuBackground()) {
            this.extractBackgroundSuper(guiGraphics, mouseX, mouseY, partialTicks);
        } else {
            this.extractBackground(guiGraphics, mouseX, mouseY, partialTicks);
        }

        drawPage(guiGraphics, left, top, getPageWidth(), getGuiHeight(), false);
        drawPage(guiGraphics, left + getPageWidth() - 1, top, getPageWidth(), getGuiHeight(), true);
        int width = getPageWidth() - getOffsetXTotal();
        for (int i = 0; i < getPages(); i++) {
            infoBook.getCurrentSection().constructInfoSectionClient().drawScreen(this, guiGraphics, left + getOffsetXForPageWithWidths(i), top, getPageYOffset(), width, getGuiHeight(), infoBook.getCurrentPage() + i, mouseX, mouseY, getFootnoteOffsetX(), getFootnoteOffsetY());
        }

        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTicks);

        for (int i = 0; i < getPages(); i++) {
            infoBook.getCurrentSection().constructInfoSectionClient().postDrawScreen(this, guiGraphics, left + getOffsetXForPageWithWidths(i), top + getPageYOffset(), width, getGuiHeight(), infoBook.getCurrentPage() + i, mouseX, mouseY);
        }

        if (this.buttonNextPage.visible && IModHelpers.get().getRenderHelpers().isPointInButton(this.buttonNextPage, mouseX, mouseY)) {
            drawTooltip(guiGraphics, mouseX, mouseY, Component.translatable("infobook.cyclopscore.next_page"));
        }
        if (this.buttonPreviousPage.visible && IModHelpers.get().getRenderHelpers().isPointInButton(this.buttonPreviousPage, mouseX, mouseY)) {
            drawTooltip(guiGraphics, mouseX, mouseY, Component.translatable("infobook.cyclopscore.previous_page"));
        }
        if (this.buttonBack.visible && IModHelpers.get().getRenderHelpers().isPointInButton(this.buttonBack, mouseX, mouseY)) {
            drawTooltip(guiGraphics, mouseX, mouseY, Component.translatable("infobook.cyclopscore.last_page"));
        }
        if (this.buttonParent.visible && IModHelpers.get().getRenderHelpers().isPointInButton(this.buttonParent, mouseX, mouseY)) {
            drawTooltip(guiGraphics, mouseX, mouseY, Component.translatable("infobook.cyclopscore.parent_section"));
        }
        if (this.buttonExternal.visible && IModHelpers.get().getRenderHelpers().isPointInButton(this.buttonExternal, mouseX, mouseY)) {
            drawTooltip(guiGraphics, mouseX, mouseY, Component.translatable("infobook.cyclopscore.external"));
        }
    }

    protected void extractBackgroundSuper(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(guiGraphics, mouseX, mouseY, partialTicks);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        // Do nothing
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics, int x, int y) {
        // Do nothing
    }

    public void drawTooltip(GuiGraphicsExtractor guiGraphics, int mx, int my, Component component) {
        guiGraphics.setTooltipForNextFrame(getFont(), component, mx, my);
    }

    public void blitMirrored(GuiGraphicsExtractor guiGraphics, RenderPipeline renderPipeline, Identifier atlasLocation, int x, int y, int u, int v, int width, int height, int textureWidth, int textureHeight, int color) {
        // Use blit with swapped U coordinates to achieve horizontal mirroring
        guiGraphics.blit(atlasLocation, x, y, x + width, y + height,
                (u + width) / (float) textureWidth, u / (float) textureWidth,
                v / (float) textureHeight, (v + height) / (float) textureHeight);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    public Font getFont() {
        return this.font;
    }

    /* ----- Layout and theming hooks. The defaults reproduce the classic look. ----- */

    /**
     * @return If the vanilla blurred menu background should be rendered behind the book.
     */
    protected boolean isRenderMenuBackground() {
        return false;
    }

    /**
     * @return The vertical distance between two text lines.
     */
    public int getLineHeight() {
        return InfoSection.getFontHeight(getFont());
    }

    protected int getMaxLines(int lineHeight) {
        return (getGuiHeight() - 2 * getPageYOffset() - 5) / lineHeight;
    }

    /**
     * @param infoSection A section.
     * @return The number of text lines a link row occupies in the given section's index.
     */
    protected int getLinesPerLink(InfoSection infoSection) {
        return 1;
    }

    protected int getLinkYOffset() {
        return getPageYOffset() / 2;
    }

    protected int getLinkHeight(HyperLink link) {
        return InfoSection.getFontHeight(getFont());
    }

    /**
     * @param link A link.
     * @return The horizontal space reserved after the link text, for example for a progress indicator.
     */
    public int getLinkTrailingWidth(HyperLink link) {
        return 0;
    }

    /**
     * @return If an empty last page should show a card linking to the next section.
     */
    protected boolean isShowNextSectionCard() {
        return false;
    }

    /**
     * Draw the card that links to the next section.
     */
    public void drawNextSectionCard(GuiGraphicsExtractor guiGraphics, InfoSection target, int x, int y, int width, int height, boolean hover) {
        drawAppendixFrame(guiGraphics, x, y, width, height, IModHelpers.get().getL10NHelpers().localize("infobook.cyclopscore.next_section"), x, width, getTitleColor());
        ItemStack icon = target.getIcon();
        int textX = x + 6;
        if (!icon.isEmpty()) {
            guiGraphics.item(icon, x + 6, y + height / 2 - 6);
            textX += 20;
        }
        String title = ChatFormatting.stripFormatting(target.getLocalizedTitle());
        int maxWidth = x + width - 6 - textX;
        if (getFont().width(title) > maxWidth) {
            title = getFont().plainSubstrByWidth(title, maxWidth - getFont().width("…")) + "…";
        }
        MutableComponent text = Component.literal(title);
        if (hover) {
            text = text.withStyle(ChatFormatting.UNDERLINE);
        }
        guiGraphics.text(getFont(), text, textX, y + height / 2 - 2, getTitleColor(), false);
    }

    /**
     * @param link A link.
     * @return The horizontal space reserved before the link text, for example for an icon.
     */
    public int getLinkTextOffset(HyperLink link) {
        return 0;
    }

    /**
     * @return The default color of body text.
     */
    public int getTextColor() {
        return IModHelpers.get().getBaseHelpers().RGBAToInt(0, 0, 0, 255);
    }

    /**
     * Allows formatting colors in body text to be replaced, for example to keep them legible on the page background.
     * @param line A text line.
     * @return The line with remapped colors.
     */
    public FormattedCharSequence remapColors(FormattedCharSequence line) {
        return line;
    }

    /**
     * @return The width of the source page region in the texture.
     */
    protected int getTexturePageWidth() {
        return getPageWidth();
    }

    /**
     * @return The height of the source page region in the texture.
     */
    protected int getTexturePageHeight() {
        return getGuiHeight();
    }

    /**
     * @return The left, right, top and bottom insets of the page texture that are never stretched,
     *         used when the page is rendered at a size different from its texture.
     */
    protected int[] getPageTextureInsets() {
        return new int[]{40, 42, 36, 36};
    }

    /**
     * Draw a single page background, nine-sliced if its size differs from the texture.
     */
    protected void drawPage(GuiGraphicsExtractor guiGraphics, int x, int y, int width, int height, boolean mirrored) {
        int tw = getTexturePageWidth();
        int th = getTexturePageHeight();
        if (width == tw && height == th) {
            if (mirrored) {
                blitMirrored(guiGraphics, RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, width, height, 256, 256, -1);
            } else {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, width, height, 256, 256);
            }
            return;
        }

        int[] insets = getPageTextureInsets();
        int il = insets[0], ir = insets[1], it = insets[2], ib = insets[3];
        // Source columns and rows: corner, center, corner.
        int[] su = {0, il, tw - ir, tw};
        int[] sv = {0, it, th - ib, th};
        // Destination columns, mirrored pages swap the left and right insets.
        int dl = mirrored ? ir : il;
        int dr = mirrored ? il : ir;
        int[] dx = {0, dl, width - dr, width};
        int[] dy = {0, it, height - ib, height};
        for (int col = 0; col < 3; col++) {
            int srcCol = mirrored ? 2 - col : col;
            for (int row = 0; row < 3; row++) {
                tileRegion(guiGraphics, x + dx[col], y + dy[row], dx[col + 1] - dx[col], dy[row + 1] - dy[row],
                        su[srcCol], sv[row], su[srcCol + 1] - su[srcCol], sv[row + 1] - sv[row], mirrored);
            }
        }
    }

    private void tileRegion(GuiGraphicsExtractor guiGraphics, int x, int y, int width, int height, int u, int v, int uWidth, int vHeight, boolean mirrored) {
        if (width <= 0 || height <= 0 || uWidth <= 0 || vHeight <= 0) {
            return;
        }
        for (int ox = 0; ox < width; ox += uWidth) {
            int w = Math.min(uWidth, width - ox);
            for (int oy = 0; oy < height; oy += vHeight) {
                int h = Math.min(vHeight, height - oy);
                float u0 = u / 256F;
                float u1 = (u + w) / 256F;
                guiGraphics.blit(texture, x + ox, y + oy, x + ox + w, y + oy + h,
                        mirrored ? u1 : u0, mirrored ? u0 : u1, v / 256F, (v + h) / 256F);
            }
        }
    }

    /**
     * Draw the title block on the first page of a section.
     */
    public void drawSectionTitle(GuiGraphicsExtractor guiGraphics, InfoSection infoSection, int x, int y, int width) {
        drawScaledCenteredString(guiGraphics, infoSection.getLocalizedTitle(), x, y + 10, width, 1.5f, width, getTitleColor());
        drawHorizontalRule(guiGraphics, x + width / 2, y);
        drawHorizontalRule(guiGraphics, x + width / 2, y + 21);
    }

    /**
     * Draw a header at the top of a page, above the regular content offset.
     */
    public void drawRunningHeader(GuiGraphicsExtractor guiGraphics, InfoSection infoSection, int x, int y, int width, int page) {

    }

    /**
     * Draw the footer of a page.
     */
    public void drawPageFooter(GuiGraphicsExtractor guiGraphics, InfoSection infoSection, int x, int y, int width, int page) {
        drawScaledCenteredString(guiGraphics, infoSection.getLocalizedTitle() + " - " + (page + 1) + "/" + infoSection.getPages(),
                x, y, width, 0.6f, (int) (width * 0.75f), IModHelpers.get().getBaseHelpers().RGBAToInt(190, 190, 190, 255));
    }

    /**
     * Draw a link in an index.
     */
    public void drawLinkButton(GuiGraphicsExtractor guiGraphics, HyperLink link, MutableComponent message, int x, int y, int width, int height, boolean hover) {
        if (hover) {
            message = message.withStyle(ChatFormatting.UNDERLINE);
        }
        guiGraphics.text(getFont(), message, x, y, IModHelpers.get().getBaseHelpers().RGBAToInt(hover ? 100 : 0, hover ? 100 : 0, hover ? 150 : 125, 255), false);
    }

    /**
     * Draw the frame of an appendix, with its title banner.
     */
    public void drawAppendixFrame(GuiGraphicsExtractor guiGraphics, int x, int y, int width, int height, String title, int bannerX, int bannerWidth, int titleColor) {
        drawOuterBorder(guiGraphics, x, y, width, height, 0.5F, 0.5F, 0.5F, 0.4f);
        drawTextBanner(guiGraphics, bannerX + bannerWidth / 2, y - 1);
        drawScaledCenteredString(guiGraphics, title, bannerX, y - 1, bannerWidth, 0.9f, getBannerWidth() - 6, titleColor);
    }

    /**
     * Draw a secondary banner inside an appendix.
     */
    public void drawAppendixSubBanner(GuiGraphicsExtractor guiGraphics, int x, int y, int width, String title, int titleColor) {
        drawTextBanner(guiGraphics, x + width / 2, y);
        drawScaledCenteredString(guiGraphics, title, x, y, width, 0.9f, getBannerWidth() - 6, titleColor);
    }

    /**
     * Draw the status overlay of an advancement reward slot.
     * @param taken If the reward was already collected.
     * @param available If all required advancements are unlocked.
     */
    public void drawRewardStatus(GuiGraphicsExtractor guiGraphics, int x, int y, boolean taken, boolean available) {
        if (taken) {
            Images.OK.draw(guiGraphics, x + 1, y + 2);
        } else if (!available) {
            Images.ERROR.draw(guiGraphics, x + 1, y + 2);
        }
    }

    /**
     * Draw the background of a single item or fluid slot.
     */
    public void drawSlot(GuiGraphicsExtractor guiGraphics, int x, int y, int size) {
        drawOuterBorder(guiGraphics, x, y, size, size, 1, 1, 1, 0.2f);
    }

    /**
     * Draw the hover highlight of an item or fluid slot that links to another section.
     */
    public void drawSlotHighlight(GuiGraphicsExtractor guiGraphics, int x, int y, int size) {
        drawOuterBorder(guiGraphics, x, y, size, size, 0.392f, 0.392f, 0.6f, 0.9f);
    }

    /**
     * Determine the advancement progress of the given section, based on its advancement rewards appendixes.
     * @param infoSection A section.
     * @return Pair of unlocked and total advancements, or empty if the section has no advancements.
     */
    public Optional<int[]> getAdvancementProgress(InfoSection infoSection) {
        Player player = getMinecraft().player;
        int unlocked = 0;
        int total = 0;
        for (SectionAppendix<?> appendix : infoSection.getAppendixes()) {
            if (appendix instanceof AdvancementRewardsAppendix rewardsAppendix) {
                for (Identifier advancement : rewardsAppendix.getAdvancementRewards().getAdvancements()) {
                    total++;
                    if (player != null && AdvancementHelpers.hasAdvancementUnlocked(player, advancement)) {
                        unlocked++;
                    }
                }
            }
        }
        return total == 0 ? Optional.empty() : Optional.of(new int[]{unlocked, total});
    }

    public int getBannerWidth() {
        return BANNER_WIDTH;
    }

    private void updateGui() {
        int width = getPageWidth() - getOffsetXTotal();
        int lineHeight = getLineHeight();
        int maxLines = getMaxLines(lineHeight);

        // Bake current and all reachable sections.
        List<InfoSection> infoSectionsToBake = Lists.newLinkedList();
        infoSectionsToBake.add(infoBook.getCurrentSection());
        getPreviousSections(infoSectionsToBake);
        getNextSections(infoSectionsToBake);
        for (InfoSection infoSection : infoSectionsToBake) {
            if (infoSection != null) infoSection.bakeSection(getFont(), width, maxLines, lineHeight, getPageYOffset(), getLinesPerLink(infoSection));
        }

        updateButtons();
    }

    protected void getPreviousSections(List<InfoSection> sections) {
        InfoSection.Location location = infoBook.getCurrentSection().getPrevious(infoBook.getCurrentPage(), false);
        if (location != null) {
            sections.add(location.getInfoSection());
        }
    }

    protected void getNextSections(List<InfoSection> sections) {
        InfoSection.Location location = infoBook.getCurrentSection().getNext(infoBook.getCurrentPage() + getPages() - 1, false);
        if (location != null) {
            sections.add(location.getInfoSection());
        }
    }

    private void updateButtons() {
        InfoSection.Location current1 = new InfoSection.Location(infoBook.getCurrentPage(), infoBook.getCurrentSection());
        InfoSection.Location current2 = new InfoSection.Location(infoBook.getCurrentPage() + getPages() - 1, infoBook.getCurrentSection());
        InfoSection.Location wouldBeNext = infoBook.getCurrentSection().getNext(infoBook.getCurrentPage() + getPages() - 1, false);
        this.buttonNextPage.visible = !current1.equals(wouldBeNext) && !current2.equals(wouldBeNext);
        this.buttonPreviousPage.visible = !current1.equals(infoBook.getCurrentSection().getPrevious(infoBook.getCurrentPage(), false));
        this.buttonParent.visible = infoBook.getCurrentSection() != null && infoBook.getCurrentSection().getParent() != null;
        this.buttonBack.visible = infoBook.getHistory().currentSize() > 0;
    }

    protected void applyNavigation() {
        if (nextSection != null && (nextSection != infoBook.getCurrentSection() || infoBook.getCurrentPage() != nextPage)) {
            infoBook.setCurrentSection(nextSection);
            nextSection = null;
            infoBook.setCurrentPage(nextPage);
            this.init();
        }
    }

    public void drawScaledCenteredString(GuiGraphicsExtractor guiGraphics, String string, int x, int y, int width, float originalScale, int maxWidth, int color) {
        drawScaledCenteredString(guiGraphics, string, x, y, width, originalScale, maxWidth, color, false);
    }

    public void drawScaledCenteredString(GuiGraphicsExtractor guiGraphics, String string, int x, int y, int width, float originalScale, int maxWidth, int color, boolean shadow) {
        float originalWidth = getFont().width(string) * originalScale;
        float scale = Math.min(originalScale, maxWidth / originalWidth * originalScale);
        drawScaledCenteredString(guiGraphics, string, x, y, width, scale, color, shadow);
    }

    public void drawScaledCenteredString(GuiGraphicsExtractor guiGraphics, String string, int x, int y, int width, float scale, int color) {
        drawScaledCenteredString(guiGraphics, string, x, y, width, scale, color, false);
    }

    public void drawScaledCenteredString(GuiGraphicsExtractor guiGraphics, String string, int x, int y, int width, float scale, int color, boolean shadow) {
        IModHelpers.get().getRenderHelpers().drawScaledCenteredString(guiGraphics, getFont(), string, x, y, width, scale, color, shadow, Font.DisplayMode.NORMAL);
    }

    public void drawHorizontalRule(GuiGraphicsExtractor guiGraphics, int x, int y) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, x - HR_WIDTH / 2, y - HR_HEIGHT / 2, 52, 180, HR_WIDTH, HR_HEIGHT, 256, 256);
    }

    public void drawTextBanner(GuiGraphicsExtractor guiGraphics, int x, int y) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, x - BANNER_WIDTH / 2, y - BANNER_HEIGHT / 2, 52, 191, BANNER_WIDTH, BANNER_HEIGHT, 256, 256);
    }

    public void drawArrowRight(GuiGraphicsExtractor guiGraphics, int x, int y) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 210, ARROW_WIDTH, ARROW_HEIGHT, 256, 256);
    }

    public void drawOuterBorder(GuiGraphicsExtractor guiGraphics, int x, int y, int width, int height) {
        drawOuterBorder(guiGraphics, x, y, width, height, 1, 1, 1, 1);
    }

    public void drawOuterBorder(GuiGraphicsExtractor guiGraphics, int x, int y, int width, int height, float r, float g, float b, float alpha) {
        int z = 0; // Was blitOffset

        // Corners
        IModHelpers.get().getRenderHelpers().blitColored(guiGraphics, texture, x - BORDER_WIDTH, y - BORDER_WIDTH, BORDER_X, BORDER_Y, BORDER_CORNER, BORDER_CORNER, r, g, b, alpha);
        IModHelpers.get().getRenderHelpers().blitColored(guiGraphics, texture, x + width - BORDER_WIDTH, y - BORDER_WIDTH, BORDER_X + BORDER_CORNER, BORDER_Y, BORDER_CORNER, BORDER_CORNER, r, g, b, alpha);
        IModHelpers.get().getRenderHelpers().blitColored(guiGraphics, texture, x - BORDER_WIDTH, y + height - BORDER_WIDTH, BORDER_X + 3 * BORDER_CORNER, BORDER_Y, BORDER_CORNER, BORDER_CORNER, r, g, b, alpha);
        IModHelpers.get().getRenderHelpers().blitColored(guiGraphics, texture, x + width - BORDER_WIDTH, y + height - BORDER_WIDTH, BORDER_X + 2 * BORDER_CORNER, BORDER_Y, BORDER_CORNER, BORDER_CORNER, r, g, b, alpha);

        // Sides
        for (int i = BORDER_WIDTH; i < width - BORDER_WIDTH; i += BORDER_WIDTH) {
            int drawWidth = BORDER_WIDTH;
            if (i + BORDER_WIDTH >= width - BORDER_CORNER) {
                drawWidth -= i - (width - BORDER_CORNER);
            }
            IModHelpers.get().getRenderHelpers().blitColored(guiGraphics, texture, x + i, y - BORDER_WIDTH, BORDER_X + 4 * BORDER_CORNER, BORDER_Y, drawWidth, BORDER_WIDTH, r, g, b, alpha);
            IModHelpers.get().getRenderHelpers().blitColored(guiGraphics, texture, x + i, y + height, BORDER_X + 4 * BORDER_CORNER, BORDER_Y, drawWidth, BORDER_WIDTH, r, g, b, alpha);
        }
        for (int i = BORDER_WIDTH; i < height - BORDER_WIDTH; i += BORDER_WIDTH) {
            int drawHeight = BORDER_WIDTH;
            if (i + BORDER_WIDTH >= height - BORDER_CORNER) {
                drawHeight -= i - (height - BORDER_CORNER);
            }
            if (drawHeight > 0) {
                IModHelpers.get().getRenderHelpers().blitColored(guiGraphics, texture, x - BORDER_WIDTH, y + i, BORDER_X + 4 * BORDER_CORNER, BORDER_Y, BORDER_WIDTH, drawHeight, r, g, b, alpha);
                IModHelpers.get().getRenderHelpers().blitColored(guiGraphics, texture, x + width, y + i, BORDER_X + 4 * BORDER_CORNER, BORDER_Y, BORDER_WIDTH, drawHeight, r, g, b, alpha);
            }
        }
    }

    public void extractTooltip(GuiGraphicsExtractor guiGraphics, ItemStack itemStack, int x, int y) {
        guiGraphics.setTooltipForNextFrame(getFont(), itemStack, x, y);
    }

    public int getTick() {
        return (int) getMinecraft().level.getGameTime();
    }


    @Override
    public void containerTick() {
        super.containerTick();
        if (!this.minecraft.player.isAlive()) {
            this.minecraft.player.closeContainer();
        }
    }

    public abstract void playPageFlipSound(SoundManager soundHandler);

    public abstract void playPagesFlipSound(SoundManager soundHandler);

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double mouseZ, double scrollDelta) {
        if (scrollDelta < 0) {
            this.buttonNextPage.onClick(new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(0, 0)), false);
            return true;
        }
        if (scrollDelta > 0) {
            this.buttonPreviousPage.onClick(new MouseButtonEvent(mouseX, mouseY, new MouseButtonInfo(0, 0)), false);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, mouseZ, scrollDelta);
    }

    static class NextPageButton extends Button {

        private final ScreenInfoBook guiInfoBook;
        private int textureX, textureY;

        public NextPageButton(int x, int y, int textureX, int textureY, int width, int height,
                              Button.OnPress onPress, ScreenInfoBook guiInfoBook) {
            super(x, y, width, height, Component.literal(""), onPress, Button.DEFAULT_NARRATION);
            this.textureX = textureX;
            this.textureY = textureY;
            this.guiInfoBook = guiInfoBook;
        }

        @Override
        public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
            if (this.visible) {
                boolean isHover = mouseX >= this.getX() && mouseY >= this.getY() &&
                        mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;
                int k = textureX;
                int l = textureY;

                if (isHover) {
                    k += width;
                }

                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, guiInfoBook.texture, this.getX(), this.getY(), k, l, width, height, 256, 256);
            }
        }

        @Override
        public void playDownSound(SoundManager soundHandler) {
            guiInfoBook.playPageFlipSound(soundHandler);
        }

    }

    public static class NextSectionButton extends Button {

        private final ScreenInfoBook guiInfoBook;
        private final InfoSection target;

        public NextSectionButton(InfoSection target, int x, int y, int width, int height, Button.OnPress onPress, ScreenInfoBook guiInfoBook) {
            super(x, y, width, height, Component.literal(ChatFormatting.stripFormatting(target.getLocalizedTitle())), onPress, Button.DEFAULT_NARRATION);
            this.guiInfoBook = guiInfoBook;
            this.target = target;
        }

        public InfoSection getTarget() {
            return target;
        }

        @Override
        public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
            guiInfoBook.drawNextSectionCard(guiGraphics, target, getX(), getY(), this.width, this.height, isHovered());
        }

        @Override
        public void playDownSound(SoundManager soundHandler) {
            guiInfoBook.playPagesFlipSound(soundHandler);
        }
    }

    public static class TextOverlayButton extends Button {

        private final ScreenInfoBook guiInfoBook;
        private HyperLink link;

        public TextOverlayButton(HyperLink link, int x, int y, int height, int maxWidth, Button.OnPress onPress,
                                 ScreenInfoBook guiInfoBook) {
            super(x, y, 0, height, Component.literal(InfoSection.formatString(IModHelpers.get().getL10NHelpers().localize(link.getTranslationKey()))), onPress, Button.DEFAULT_NARRATION);
            this.guiInfoBook = guiInfoBook;
            this.link = link;
            Font font = Minecraft.getInstance().font;

            int textOffset = guiInfoBook.getLinkTextOffset(link);
            int maxTextWidth = maxWidth - textOffset - guiInfoBook.getLinkTrailingWidth(link);
            String message = getMessage().getString();
            int textWidth = font.width(message);
            if (textWidth > maxTextWidth) {
                message = font.plainSubstrByWidth(message, maxTextWidth - font.width("…")) + "…";
                setMessage(Component.literal(message));
                textWidth = font.width(message);
            }
            this.width = textOffset + textWidth;
        }

        @Override
        public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
            if (this.visible) {
                boolean isHover = mouseX >= this.getX() && mouseY >= this.getY() &&
                        mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;
                guiInfoBook.drawLinkButton(guiGraphics, link, getMessage().copy(), getX(), getY(), this.width, this.height, isHover);
            }
        }

        @Override
        public void playDownSound(SoundManager soundHandler) {
            guiInfoBook.playPagesFlipSound(soundHandler);
        }

        public HyperLink getLink() {
            return link;
        }
    }

}
