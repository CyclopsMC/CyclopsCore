package org.cyclops.cyclopscore.infobook;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.apache.logging.log4j.Level;
import org.cyclops.cyclopscore.CyclopsCoreNeoForge;
import org.cyclops.cyclopscore.helper.IModHelpers;
import org.cyclops.cyclopscore.inventory.container.ContainerExtended;
import org.cyclops.cyclopscore.network.packet.RequestPlayerNbtPacket;
import org.lwjgl.glfw.GLFW;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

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

    private static final int TAB_WIDTH = 20;
    private static final int TAB_HEIGHT = 18;
    private static final String BREADCRUMB_SEPARATOR = " > ";
    private static final String TAB_SEPARATOR = " · ";
    // PREVIEW: 0 = icon tabs, 1 = row of text links on the last page, 2 = tabs with rotated text
    public static int PREVIEW_TAB_STYLE = 0;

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

    private final List<HeaderText> headerTexts = Lists.newArrayList();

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

    /**
     * @return The width of a single page in the gui texture. If this differs from {@link #getPageWidth()},
     *         the page is drawn as a nine-slice.
     */
    protected int getTexturePageWidth() {
        return getPageWidth();
    }

    /**
     * @return The height of a page in the gui texture. If this differs from {@link #getGuiHeight()},
     *         the page is drawn as a nine-slice.
     */
    protected int getTexturePageHeight() {
        return getGuiHeight();
    }

    /**
     * @return The left, right, top and bottom edges of the left page in the gui texture that keep their size
     *         when the page is drawn as a nine-slice. The part in between is repeated,
     *         so it should not contain anything that stands out, such as stains.
     */
    protected int[] getPageTextureInsets() {
        return new int[]{16, 16, 16, 16};
    }

    /**
     * @param lineHeight The height of a line.
     * @return The amount of lines that fit on a page.
     */
    protected int getMaxLines(int lineHeight) {
        return (getGuiHeight() - 2 * getPageYOffset() - 5) / lineHeight;
    }

    /**
     * @return The vertical offset of section links, relative to the text.
     */
    protected int getLinkOffsetY() {
        return getPageYOffset() / 2;
    }

    /**
     * @return If the path to the current section is shown at the top of the first page, instead of the parent button.
     */
    protected boolean hasBreadcrumbs() {
        return false;
    }

    protected int getBreadcrumbOffsetY() {
        return 4;
    }

    /**
     * @return The color of text that is less important, such as the current section in the breadcrumbs.
     */
    protected int getSecondaryTextColor() {
        return IModHelpers.get().getBaseHelpers().RGBAToInt(100, 100, 100, 255);
    }

    /**
     * @return The sections that get a tab next to the last page.
     */
    protected List<InfoSection> getTabSections() {
        return Collections.emptyList();
    }

    protected int getTabOffsetY() {
        return 16;
    }

    /**
     * @param active If the tab is for the current section.
     * @return The fill color of a tab.
     */
    protected int getTabColor(boolean active) {
        return active ? 0xFFE6D6AC : 0xFFC4B287;
    }

    protected int getTabBorderColor() {
        return 0xFF13212B;
    }

    /**
     * @param section A section.
     * @return The item that represents the section, or empty if it has none.
     */
    protected ItemStack getSectionIcon(InfoSection section) {
        return ItemStack.EMPTY;
    }

    @Override
    public void init() {
        super.init();

        this.clearWidgets();

        left = (width - getGuiWidth()) / 2;
        top = (height - getGuiHeight()) / 2;
        this.leftPos = left;
        this.topPos = top;

        // The buttons keep their distance to the edges when the pages are larger than the texture.
        int extraWidth = getPageWidth() - getTexturePageWidth();
        int extraHeight = getGuiHeight() - getTexturePageHeight();

        this.addRenderableWidget(this.buttonNextPage = new NextPageButton(left + getPageWidth() + 100 + extraWidth + getPrevNextOffsetX(), top + 156 + extraHeight + getPrevNextOffsetY(), 0, 180, 18, 10, (button) -> {
            InfoSection.Location location = infoBook.getCurrentSection().getNext(infoBook.getCurrentPage() + getPages() - 1, IModHelpers.get().getMinecraftClientHelpers().isShifted());
            goToLastPage = false;
            nextSection = location.getInfoSection();
            nextPage = location.getPage();
            infoBook.getHistory().push(new InfoSection.Location(infoBook.getCurrentPage(), infoBook.getCurrentSection()));
            applyNavigation();
        }, this));
        this.addRenderableWidget(this.buttonPreviousPage = new NextPageButton(left + 23 - getPrevNextOffsetX(), top + 156 + extraHeight + getPrevNextOffsetY(), 0, 193, 18, 10, (button) -> {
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
        this.addRenderableWidget(this.buttonBack = new NextPageButton(left + getPageWidth() + 127 + extraWidth, top + 2, 0, 223, 13, 18, (button) -> {
            InfoSection.Location location = infoBook.getHistory().pop();
            goToLastPage = false;
            nextSection = location.getInfoSection();
            nextPage = location.getPage();
            applyNavigation();
        }, this));
        this.addRenderableWidget(this.buttonExternal = new NextPageButton(left + 130 + extraWidth, top, 26, 203, 11, 11, (button) -> {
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
                this.addRenderableWidget(new TextOverlayButton(link, left + xOffset + link.getX(), top + getLinkOffsetY() + link.getY(),
                        InfoSection.getFontHeight(getFont()), getPageWidth() - getOffsetXTotal() - link.getX(), (button) -> {
                    goToLastPage = false;
                    nextSection = ((TextOverlayButton) button).getLink().getTarget();
                    nextPage = 0;
                    if (nextSection != infoBook.getCurrentSection())
                        infoBook.getHistory().push(new InfoSection.Location(infoBook.getCurrentPage(), infoBook.getCurrentSection()));
                    applyNavigation();
                }, this));
            }
            for (InfoSection.TextLink link : infoBook.getCurrentSection().getTextLinks(innerPage)) {
                int lineHeight = InfoSection.getFontHeight(getFont());
                this.addRenderableWidget(new LabelButton(left + getOffsetXForPageWithWidths(innerPage % getPages()) + link.x(), top + getPageYOffset() + link.line() * lineHeight,
                        link.width(), lineHeight, null, button -> navigateTo(link.target()), this));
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

        this.headerTexts.clear();
        if (hasBreadcrumbs()) {
            addBreadcrumbs();
        }
        addTabs();
    }

    /**
     * Go to the first page of the given section.
     *
     * @param section The section to show.
     */
    protected void navigateTo(InfoSection section) {
        goToLastPage = false;
        nextSection = section;
        nextPage = 0;
        if (nextSection != infoBook.getCurrentSection()) {
            infoBook.getHistory().push(new InfoSection.Location(infoBook.getCurrentPage(), infoBook.getCurrentSection()));
        }
        applyNavigation();
    }

    protected void addBreadcrumbs() {
        InfoSection current = infoBook.getCurrentSection();
        List<InfoSection> path = Lists.newArrayList();
        for (InfoSection section = current; section != null; section = section.getParent()) {
            path.add(0, section);
        }
        // The root is left out if it has a tab.
        if (getTabSections().contains(path.get(0))) {
            path.remove(0);
        }
        if (path.isEmpty()) {
            return;
        }

        Font font = getFont();
        int x = left + getOffsetXForPageWithWidths(0);
        int y = top + getBreadcrumbOffsetY();
        int available = getPageWidth() - getOffsetXTotal();

        // The position of this section among its siblings
        if (!current.isRoot() && current.getParent().getSubSections() > 1) {
            String index = Component.translatable("infobook.cyclopscore.section_index", current.getChildIndex() + 1, current.getParent().getSubSections()).getString();
            int indexWidth = font.width(index);
            headerTexts.add(new HeaderText(index, x + available - indexWidth, y));
            available -= indexWidth + 6;
        }

        // If the path is too long, leave out the current section, which is also in the title, and then the first sections.
        List<String> titles = Lists.newArrayList();
        for (InfoSection section : path) {
            titles.add(ChatFormatting.stripFormatting(section.getLocalizedTitle()));
        }
        int separatorWidth = font.width(BREADCRUMB_SEPARATOR);
        int first = 0;
        int end = path.size();
        if (end > 1 && getBreadcrumbsWidth(titles, first, end, separatorWidth) > available) {
            end--;
        }
        while (first < end - 1 && getBreadcrumbsWidth(titles, first, end, separatorWidth) > available) {
            first++;
        }
        if (first > 0) {
            headerTexts.add(new HeaderText("…" + BREADCRUMB_SEPARATOR, x, y));
            x += font.width("…") + separatorWidth;
        }
        // A path of only the current section would repeat its title.
        for (int i = first; i < end && path.size() > 1; i++) {
            InfoSection section = path.get(i);
            if (i < path.size() - 1) {
                String label = font.plainSubstrByWidth(titles.get(i), Math.max(0, left + getOffsetXForPageWithWidths(0) + available - x));
                int width = font.width(label);
                this.addRenderableWidget(new LabelButton(x, y, width, InfoSection.getFontHeight(font), label, button -> navigateTo(section), this));
                headerTexts.add(new HeaderText(BREADCRUMB_SEPARATOR, x + width, y));
                x += width + separatorWidth;
            } else {
                headerTexts.add(new HeaderText(font.plainSubstrByWidth(titles.get(i), Math.max(0, left + getOffsetXForPageWithWidths(0) + available - x)), x, y));
            }
        }
    }

    private int getBreadcrumbsWidth(List<String> titles, int first, int end, int separatorWidth) {
        int width = first > 0 ? getFont().width("…") + separatorWidth : 0;
        for (int i = first; i < end; i++) {
            width += getFont().width(titles.get(i)) + (i < titles.size() - 1 ? separatorWidth : 0);
        }
        return width;
    }

    protected void addTabs() {
        List<InfoSection> tabSections = getTabSections();
        // The active tab is the last one that contains the current section.
        InfoSection active = null;
        for (InfoSection tabSection : tabSections) {
            for (InfoSection section = infoBook.getCurrentSection(); section != null; section = section.getParent()) {
                if (section == tabSection) {
                    active = tabSection;
                    break;
                }
            }
        }
        if (PREVIEW_TAB_STYLE == 1) {
            addTabRow(tabSections, active);
            return;
        }
        int y = top + getTabOffsetY();
        for (InfoSection tabSection : tabSections) {
            TabButton tab = new TabButton(left + getGuiWidth() - 1, y, tabSection, getSectionIcon(tabSection), getTabLabel(tabSection), PREVIEW_TAB_STYLE == 2, tabSection == active, button -> navigateTo(tabSection), this);
            this.addRenderableWidget(tab);
            y += tab.getHeight() + 2;
        }
    }

    protected String getTabLabel(InfoSection section) {
        return section.isRoot() ? Component.translatable("infobook.cyclopscore.home").getString() : ChatFormatting.stripFormatting(section.getLocalizedTitle());
    }

    protected void addTabRow(List<InfoSection> tabSections, @Nullable InfoSection active) {
        Font font = getFont();
        int available = getPageWidth() - getOffsetXTotal();
        List<InfoSection> sections = Lists.newArrayList(tabSections);
        // If the row is too long, leave out the part the reader is already in.
        if (getTabRowWidth(sections) > available) {
            sections.remove(active);
        }
        int rowWidth = getTabRowWidth(sections);
        if (sections.isEmpty() || rowWidth > available) {
            return;
        }
        int x = left + getOffsetXForPageWithWidths(getPages() - 1) + available - rowWidth;
        int y = top + getBreadcrumbOffsetY();
        for (int i = 0; i < sections.size(); i++) {
            InfoSection section = sections.get(i);
            if (i > 0) {
                headerTexts.add(new HeaderText(TAB_SEPARATOR, x, y));
                x += font.width(TAB_SEPARATOR);
            }
            String label = getTabLabel(section);
            int width = font.width(label);
            if (section == active) {
                headerTexts.add(new HeaderText(label, x, y));
            } else {
                this.addRenderableWidget(new LabelButton(x, y, width, InfoSection.getFontHeight(font), label, button -> navigateTo(section), this));
            }
            x += width;
        }
    }

    private int getTabRowWidth(List<InfoSection> sections) {
        int width = Math.max(0, sections.size() - 1) * getFont().width(TAB_SEPARATOR);
        for (InfoSection section : sections) {
            width += getFont().width(getTabLabel(section));
        }
        return width;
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
        drawPage(guiGraphics, left, top, getPageWidth(), getGuiHeight(), false);
        drawPage(guiGraphics, left + getPageWidth() - 1, top, getPageWidth(), getGuiHeight(), true);
        for (HeaderText headerText : headerTexts) {
            guiGraphics.text(getFont(), headerText.text(), headerText.x(), headerText.y(), getSecondaryTextColor(), false);
        }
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
        for (Object child : this.children()) {
            if (child instanceof TabButton tab && tab.isMouseOver(mouseX, mouseY)) {
                drawTooltip(guiGraphics, mouseX, mouseY, Component.literal(ChatFormatting.stripFormatting(tab.section.getLocalizedTitle())));
            }
        }
    }

    /**
     * Draw the background of a single page.
     *
     * @param guiGraphics The gui graphics object.
     * @param x           The left edge.
     * @param y           The top edge.
     * @param width       The page width.
     * @param height      The page height.
     * @param mirrored    If this is a right page, which mirrors the texture of the left page.
     */
    protected void drawPage(GuiGraphicsExtractor guiGraphics, int x, int y, int width, int height, boolean mirrored) {
        int textureWidth = getTexturePageWidth();
        int textureHeight = getTexturePageHeight();
        if (width == textureWidth && height == textureHeight) {
            if (mirrored) {
                blitMirrored(guiGraphics, RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, width, height, 256, 256, -1);
            } else {
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, width, height, 256, 256);
            }
            return;
        }

        // Nine-slice: the edges keep their size, the parts in between are repeated.
        int[] insets = getPageTextureInsets();
        int[] sourceX = {0, insets[0], textureWidth - insets[1], textureWidth};
        int[] sourceY = {0, insets[2], textureHeight - insets[3], textureHeight};
        int[] targetX = {0, insets[0], width - insets[1], width};
        int[] targetY = {0, insets[2], height - insets[3], height};
        for (int column = 0; column < 3; column++) {
            for (int row = 0; row < 3; row++) {
                drawPageTiles(guiGraphics, x, width, targetX[column], y + targetY[row], targetX[column + 1] - targetX[column], targetY[row + 1] - targetY[row],
                        sourceX[column], sourceY[row], sourceX[column + 1] - sourceX[column], sourceY[row + 1] - sourceY[row], mirrored);
            }
        }
    }

    private void drawPageTiles(GuiGraphicsExtractor guiGraphics, int pageX, int pageWidth, int x, int y, int width, int height, int u, int v, int tileWidth, int tileHeight, boolean mirrored) {
        if (tileWidth <= 0 || tileHeight <= 0) {
            return;
        }
        for (int offsetX = 0; offsetX < width; offsetX += tileWidth) {
            int drawWidth = Math.min(tileWidth, width - offsetX);
            for (int offsetY = 0; offsetY < height; offsetY += tileHeight) {
                int drawHeight = Math.min(tileHeight, height - offsetY);
                if (mirrored) {
                    // The same tile as on a left page, at the opposite side of the page
                    int tileX = pageX + pageWidth - x - offsetX - drawWidth;
                    guiGraphics.blit(texture, tileX, y + offsetY, tileX + drawWidth, y + offsetY + drawHeight,
                            (u + drawWidth) / 256F, u / 256F, v / 256F, (v + drawHeight) / 256F);
                } else {
                    guiGraphics.blit(RenderPipelines.GUI_TEXTURED, texture, pageX + x + offsetX, y + offsetY, u, v, drawWidth, drawHeight, 256, 256);
                }
            }
        }
    }

    /**
     * Draw the title of a section on its first page.
     *
     * @param guiGraphics The gui graphics object.
     * @param section     The section.
     * @param x           The left edge of the page text.
     * @param y           The top edge of the page text.
     * @param width       The width of the page text.
     */
    public void drawSectionTitle(GuiGraphicsExtractor guiGraphics, InfoSection section, int x, int y, int width) {
        drawScaledCenteredString(guiGraphics, section.getLocalizedTitle(), x, y + 10, width, 1.5f, width, getTitleColor());
        drawHorizontalRule(guiGraphics, x + width / 2, y);
        drawHorizontalRule(guiGraphics, x + width / 2, y + 21);
    }

    /**
     * Draw the section name and page number below a page.
     *
     * @param guiGraphics The gui graphics object.
     * @param section     The section.
     * @param x           The left edge of the footnote area.
     * @param y           The vertical center of the footnote.
     * @param width       The width of the footnote area.
     * @param page        The page number, starting from zero.
     */
    public void drawPageFootnote(GuiGraphicsExtractor guiGraphics, InfoSection section, int x, int y, int width, int page) {
        drawScaledCenteredString(guiGraphics, section.getLocalizedTitle() + " - " + (page + 1) + "/" + section.getPages(), x, y, width, 0.6f, (int) (width * 0.75f), IModHelpers.get().getBaseHelpers().RGBAToInt(190, 190, 190, 255));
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

    public int getBannerWidth() {
        return BANNER_WIDTH;
    }

    private void updateGui() {
        int width = getPageWidth() - getOffsetXTotal();
        int lineHeight = InfoSection.getFontHeight(getFont());
        int maxLines = getMaxLines(lineHeight);

        // Bake current and all reachable sections.
        List<InfoSection> infoSectionsToBake = Lists.newLinkedList();
        infoSectionsToBake.add(infoBook.getCurrentSection());
        getPreviousSections(infoSectionsToBake);
        getNextSections(infoSectionsToBake);
        for (InfoSection infoSection : infoSectionsToBake) {
            if (infoSection != null) infoSection.bakeSection(getFont(), width, maxLines, lineHeight, getPageYOffset());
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
        this.buttonParent.visible = !hasBreadcrumbs() && infoBook.getCurrentSection() != null && infoBook.getCurrentSection().getParent() != null;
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
    public boolean keyPressed(KeyEvent event) {
        // Before the default handling, which would move the focus between widgets.
        switch (event.key()) {
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_PAGE_DOWN -> {
                return pressButton(this.buttonNextPage, event);
            }
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_PAGE_UP -> {
                return pressButton(this.buttonPreviousPage, event);
            }
            case GLFW.GLFW_KEY_BACKSPACE -> {
                if (this.buttonBack.visible) {
                    return pressButton(this.buttonBack, event);
                }
                if (infoBook.getCurrentSection().getParent() != null) {
                    playPagesFlipSound(getMinecraft().getSoundManager());
                    navigateTo(infoBook.getCurrentSection().getParent());
                }
                return true;
            }
            default -> {
                return super.keyPressed(event);
            }
        }
    }

    private boolean pressButton(NextPageButton button, KeyEvent event) {
        if (button.visible) {
            button.playDownSound(getMinecraft().getSoundManager());
            button.onPress(event);
        }
        return true;
    }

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

    static class TextOverlayButton extends Button {

        private final ScreenInfoBook guiInfoBook;
        private HyperLink link;
        private List<FormattedCharSequence> lines = Collections.emptyList();

        public TextOverlayButton(HyperLink link, int x, int y, int height, int maxWidth, Button.OnPress onPress,
                                 ScreenInfoBook guiInfoBook) {
            super(x, y, 0, height, Component.literal(InfoSection.formatString(IModHelpers.get().getL10NHelpers().localize(link.getTranslationKey()))), onPress, Button.DEFAULT_NARRATION);
            this.guiInfoBook = guiInfoBook;
            this.link = link;
            Font fontRenderer = Minecraft.getInstance().font;

            // MCP: getStringWidth
            this.width = fontRenderer.width(getMessage().getVisualOrderText());
            if (link.getLines() > 1) {
                // Wrap over the lines that were reserved for this link
                this.lines = fontRenderer.split(getMessage(), maxWidth);
                this.width = this.lines.stream().mapToInt(fontRenderer::width).max().orElse(0);
                this.height = height * this.lines.size();
            } else if (this.width > maxWidth) {
                // Trim string if it is too long
                String originalMessage = getMessage().getString();
                originalMessage = originalMessage.substring(0, (int) (((float) maxWidth) / this.width * originalMessage.length()) - 1);
                originalMessage = originalMessage + "…";
                setMessage(Component.literal(originalMessage));
                this.width = maxWidth;
            }
        }

        @Override
        public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
            if (this.visible) {
                boolean isHover = mouseX >= this.getX() && mouseY >= this.getY() &&
                        mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;
                Minecraft minecraft = Minecraft.getInstance();
                int color = isHover ? IModHelpers.get().getBaseHelpers().RGBAToInt(100, 100, 150, 255) : 0xFF000000 | guiInfoBook.infoBook.getLinkColor();
                if (!this.lines.isEmpty()) {
                    int lineHeight = this.height / this.lines.size();
                    for (int i = 0; i < this.lines.size(); i++) {
                        FormattedCharSequence line = this.lines.get(i);
                        guiGraphics.text(minecraft.font, line, getX(), getY() + i * lineHeight, color, false);
                        if (isHover) {
                            guiGraphics.fill(getX(), getY() + (i + 1) * lineHeight - 1, getX() + minecraft.font.width(line), getY() + (i + 1) * lineHeight, color);
                        }
                    }
                    return;
                }
                MutableComponent msg = ((MutableComponent) getMessage());
                if (isHover) {
                    msg = msg.withStyle(ChatFormatting.UNDERLINE);
                }
                guiGraphics.text(minecraft.font, msg, getX(), getY(), color, false);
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

    /**
     * A line of text in the page header that can not be clicked.
     */
    private record HeaderText(String text, int x, int y) {
    }

    /**
     * A link that underlines on hover. Without a label, it lies over text that is drawn by the page.
     */
    static class LabelButton extends Button {

        private final ScreenInfoBook guiInfoBook;
        @Nullable
        private final String label;

        public LabelButton(int x, int y, int width, int height, @Nullable String label, Button.OnPress onPress, ScreenInfoBook guiInfoBook) {
            super(x, y, width, height, Component.literal(label == null ? "" : label), onPress, Button.DEFAULT_NARRATION);
            this.label = label;
            this.guiInfoBook = guiInfoBook;
        }

        @Override
        public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
            if (this.visible) {
                int color = 0xFF000000 | guiInfoBook.infoBook.getLinkColor();
                if (this.label != null) {
                    guiGraphics.text(guiInfoBook.getFont(), this.label, getX(), getY(), color, false);
                }
                if (isMouseOver(mouseX, mouseY)) {
                    guiGraphics.fill(getX(), getY() + this.height - 1, getX() + this.width, getY() + this.height, color);
                }
            }
        }

        @Override
        public void playDownSound(SoundManager soundHandler) {
            guiInfoBook.playPagesFlipSound(soundHandler);
        }
    }

    /**
     * A tab next to the last page that goes to a section.
     */
    static class TabButton extends Button {

        private final ScreenInfoBook guiInfoBook;
        private final InfoSection section;
        private final ItemStack icon;
        private final boolean active;
        private final boolean rotatedText;

        public TabButton(int x, int y, InfoSection section, ItemStack icon, String label, boolean rotatedText, boolean active, Button.OnPress onPress, ScreenInfoBook guiInfoBook) {
            super(x, y, (rotatedText ? 13 : TAB_WIDTH) + (active ? 2 : 0), rotatedText ? guiInfoBook.getFont().width(label) + 9 : TAB_HEIGHT, Component.literal(label), onPress, Button.DEFAULT_NARRATION);
            this.rotatedText = rotatedText;
            this.guiInfoBook = guiInfoBook;
            this.section = section;
            this.icon = icon;
            this.active = active;
        }

        @Override
        public void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
            if (this.visible) {
                boolean highlighted = this.active || isMouseOver(mouseX, mouseY);
                guiGraphics.fill(getX(), getY(), getX() + this.width, getY() + this.height, guiInfoBook.getTabBorderColor());
                guiGraphics.fill(getX(), getY() + 1, getX() + this.width - 1, getY() + this.height - 1, guiInfoBook.getTabColor(highlighted));
                int iconX = getX() + this.width - 18;
                if (this.rotatedText) {
                    guiGraphics.pose().pushMatrix();
                    guiGraphics.pose().translate(getX() + this.width - 3, getY() + 5);
                    guiGraphics.pose().rotate((float) (Math.PI / 2));
                    guiGraphics.text(guiInfoBook.getFont(), getMessage().getString(), 0, 0, this.active ? guiInfoBook.getSecondaryTextColor() : 0xFF000000 | guiInfoBook.infoBook.getLinkColor(), false);
                    guiGraphics.pose().popMatrix();
                } else if (this.icon.isEmpty()) {
                    String title = getMessage().getString();
                    guiGraphics.centeredText(guiInfoBook.getFont(), title.isEmpty() ? "" : title.substring(0, 1), iconX + 8, getY() + 5, guiInfoBook.getTitleColor());
                } else {
                    guiGraphics.item(this.icon, iconX, getY() + 1);
                }
            }
        }

        @Override
        public void playDownSound(SoundManager soundHandler) {
            guiInfoBook.playPagesFlipSound(soundHandler);
        }
    }

}
