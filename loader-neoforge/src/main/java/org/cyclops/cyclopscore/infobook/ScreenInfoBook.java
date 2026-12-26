package org.cyclops.cyclopscore.infobook;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import lombok.Getter;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.apache.logging.log4j.Level;
import org.cyclops.cyclopscore.CyclopsCore;
import org.cyclops.cyclopscore.helper.Helpers;
import org.cyclops.cyclopscore.helper.L10NHelpers;
import org.cyclops.cyclopscore.helper.MinecraftHelpers;
import org.cyclops.cyclopscore.helper.RenderHelpers;
import org.cyclops.cyclopscore.inventory.container.ContainerExtended;
import org.cyclops.cyclopscore.network.packet.RequestPlayerNbtPacket;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

/**
 * Base gui for {@link IInfoBook}.
 * @author rubensworks
 */
public abstract class ScreenInfoBook<T extends ContainerExtended> extends AbstractContainerScreen<T> {

    private static final float FOOTNOTE_SCALE = 0.75F;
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

    private static final String BREADCRUMB_SEPARATOR = " > ";

    protected final IInfoBook infoBook;
    protected final ResourceLocation texture;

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
        if(infoBook.getCurrentSection() == null) {
            InfoSection root = infoBook.getMod().getRegistryManager().getRegistry(IInfoBookRegistry.class).getRoot(infoBook);
            if (root == null) {
                throw new IllegalStateException("Could not find the root of infobook " + infoBook);
            }
            infoBook.setCurrentSection(root);
            infoBook.setCurrentPage(0);
        }

        // Request an up-to-date persisted player NBT tag to make sure our advancement reward status is synced.
        CyclopsCore._instance.getPacketHandler().sendToServer(new RequestPlayerNbtPacket());
    }

    protected abstract ResourceLocation constructGuiTexture();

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
        return Helpers.RGBToInt(120, 20, 30);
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
    protected int getMaxLines(int lineHeight) { // TODO: change default together with the flow layout in next major
        return (getGuiHeight() - 2 * getPageYOffset() - 5) / lineHeight;
    }

    /**
     * @return The vertical offset of section links, relative to the text.
     */
    protected int getLinkOffsetY() { // TODO: change default together with the flow layout in next major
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
        return Helpers.RGBToInt(100, 100, 100);
    }

    @Override
    public void init() {
        // Other mods place their overlays around these bounds
        imageWidth = getGuiWidth();
        imageHeight = getGuiHeight();
        super.init();

        this.clearWidgets();

        left = (width - getGuiWidth()) / 2;
        top = (height - getGuiHeight()) / 2;

        // The buttons keep their distance to the edges when the pages are larger than the texture.
        int extraWidth = getPageWidth() - getTexturePageWidth();
        int extraHeight = getGuiHeight() - getTexturePageHeight();

        this.addRenderableWidget(this.buttonNextPage = new NextPageButton(left + getPageWidth() + 100 + extraWidth + getPrevNextOffsetX(), top + 156 + extraHeight + getPrevNextOffsetY(), 0, 180, 18, 10, (button) -> {
            InfoSection.Location location = infoBook.getCurrentSection().getNext(infoBook.getCurrentPage() + getPages() - 1, MinecraftHelpers.isShifted());
            goToLastPage = false;
            nextSection = location.getInfoSection();
            nextPage = location.getPage();
            infoBook.getHistory().push(new InfoSection.Location(infoBook.getCurrentPage(), infoBook.getCurrentSection()));
            applyNavigation();
        }, this));
        this.addRenderableWidget(this.buttonPreviousPage = new NextPageButton(left + 23 - getPrevNextOffsetX(), top + 156 + extraHeight + getPrevNextOffsetY(), 0, 193, 18, 10, (button) -> {
            InfoSection.Location location = infoBook.getCurrentSection().getPrevious(infoBook.getCurrentPage(), MinecraftHelpers.isShifted());
            nextSection = location.getInfoSection();
            nextPage = location.getPage();
            // We can not set the new 'page', because the infoBook.getCurrentSection() hasn't been baked yet and we do not know the last page yet.
            goToLastPage = nextSection != infoBook.getCurrentSection() && !MinecraftHelpers.isShifted();
            infoBook.getHistory().push(new InfoSection.Location(infoBook.getCurrentPage(), infoBook.getCurrentSection()));
            applyNavigation();
        }, this));
        this.addRenderableWidget(this.buttonParent = new NextPageButton(left + 2, top + 2, 36, 180, 8, 8, (button) -> {
            goToLastPage = false;
            if(MinecraftHelpers.isShifted()) {
                nextSection = infoBook.getCurrentSection().getParent();
                while(nextSection.getParent() != null) {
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
            Helpers.openUrl(infoBook.getBaseUrl() + infoBook.getCurrentSection().getRelativeWebPath());
        }, this));
        this.updateGui();

        if (goToLastPage) {
            int page = Math.max(0, infoBook.getCurrentSection().getPages() - getPages());
            page += page % getPages();
            infoBook.setCurrentPage(page);
        }

        int page = infoBook.getCurrentPage();
        for(int innerPage = page; innerPage <= page + getPages() - 1; innerPage++) {
            for (HyperLink link : infoBook.getCurrentSection().getLinks(innerPage)) {
                if (link.getTranslationKey().equals(L10NHelpers.localize(link.getTranslationKey()))) {
                    CyclopsCore.clog(Level.WARN, "Could not find hyperlink localization for " + link.getTranslationKey());
                }
                int xOffset = getOffsetXForPageWithWidths(innerPage % getPages());
                this.addRenderableWidget(new TextOverlayButton(link, left + xOffset + link.getX(), top + getLinkOffsetY() + link.getY(),
                        InfoSection.getFontHeight(getFont()), getPageWidth() - getOffsetXTotal() - link.getX(), (button) -> {
                    goToLastPage = false;
                    nextSection = ((TextOverlayButton) button).getLink().getTarget();
                    nextPage = 0;
                    if(nextSection != infoBook.getCurrentSection()) infoBook.getHistory().push(new InfoSection.Location(infoBook.getCurrentPage(), infoBook.getCurrentSection()));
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
                    if (((AdvancedButton) button).getTarget() == null) {
                        return;
                    }
                    goToLastPage = false;
                    nextSection = ((AdvancedButton) button).getTarget();
                    nextPage = 0;
                    if(nextSection != infoBook.getCurrentSection()) infoBook.getHistory().push(new InfoSection.Location(infoBook.getCurrentPage(), infoBook.getCurrentSection()));
                    applyNavigation();
                });
                this.addRenderableWidget(advancedButton);
            }
        }

        this.headerTexts.clear();
        if (hasBreadcrumbs()) {
            addBreadcrumbs();
        }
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
        Font font = getFont();
        int x = left + getOffsetXForPageWithWidths(0);
        int y = top + getBreadcrumbOffsetY();
        int available = getPageWidth() - getOffsetXTotal();

        // The position of this section among its siblings
        String index = null;
        if (!current.isRoot() && current.getParent().getSubSections() > 1) {
            index = Component.translatable("infobook.cyclopscore.section_index", current.getChildIndex() + 1, current.getParent().getSubSections()).getString();
        }

        List<String> titles = Lists.newArrayList();
        for (InfoSection section : path) {
            // The title of the book is too long for a path
            titles.add(section.isRoot() ? Component.translatable("infobook.cyclopscore.home").getString() : ChatFormatting.stripFormatting(section.getLocalizedTitle()));
        }
        int separatorWidth = font.width(BREADCRUMB_SEPARATOR);
        InfoBookBreadcrumbs.Layout layout = InfoBookBreadcrumbs.fit(titles.stream().mapToInt(font::width).toArray(), separatorWidth, font.width("…"),
                index == null ? 0 : font.width(index) + 6, available);
        if (index != null && layout.index()) {
            int indexWidth = font.width(index);
            headerTexts.add(new HeaderText(index, x + available - indexWidth, y));
            available -= indexWidth + 6;
        }

        // The first page of the book has no path.
        int maxX = x + available;
        boolean first = true;
        for (int i = 0; i < path.size() && path.size() > 1; i++) {
            if (!InfoBookBreadcrumbs.isShown(i, path.size(), layout)) {
                continue;
            }
            if (!first) {
                headerTexts.add(new HeaderText(BREADCRUMB_SEPARATOR, x, y));
                x += separatorWidth;
            }
            first = false;
            InfoSection section = path.get(i);
            String label = font.plainSubstrByWidth(titles.get(i), Math.max(0, maxX - x));
            int width = font.width(label);
            if (i < path.size() - 1) {
                this.addRenderableWidget(new LabelButton(x, y, width, InfoSection.getFontHeight(font), label, button -> navigateTo(section), this));
            } else {
                headerTexts.add(new HeaderText(label, x, y));
            }
            x += width;
            if (i == 0 && layout.hidden() > 0) {
                headerTexts.add(new HeaderText(BREADCRUMB_SEPARATOR + "…", x, y));
                x += separatorWidth + font.width("…");
            }
        }
    }

    protected abstract int getOffsetXForPageBase(int page);

    protected int getOffsetXForPageWithWidths(int page) {
        return getOffsetXForPageBase(page) + page * getPageWidth();
    }

    protected int getOffsetXTotal() {
        int total = 0;
        for(int i = 0; i < getPages(); i++) {
            total += getOffsetXForPageBase(i);
        }
        return total;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTicks);

        drawPage(guiGraphics, left, top, getPageWidth(), getGuiHeight(), false);
        drawPage(guiGraphics, left + getPageWidth() - 1, top, getPageWidth(), getGuiHeight(), true);
        for (HeaderText headerText : headerTexts) {
            guiGraphics.drawString(getFont(), headerText.text(), headerText.x(), headerText.y(), getSecondaryTextColor(), false);
        }
        int width = getPageWidth() - getOffsetXTotal();
        for(int i = 0; i < getPages(); i++) {
            infoBook.getCurrentSection().drawScreen(this, guiGraphics, left + getOffsetXForPageWithWidths(i), top, getPageYOffset(), width, getGuiHeight(), infoBook.getCurrentPage() + i, mouseX, mouseY, getFootnoteOffsetX(), getFootnoteOffsetY());
        }

        super.render(guiGraphics, mouseX, mouseY, partialTicks);

        for(int i = 0; i < getPages(); i++) {
            infoBook.getCurrentSection().postDrawScreen(this, guiGraphics, left + getOffsetXForPageWithWidths(i), top + getPageYOffset(), width, getGuiHeight(), infoBook.getCurrentPage() + i, mouseX, mouseY);
        }

        if (this.buttonNextPage.visible && RenderHelpers.isPointInButton(this.buttonNextPage, mouseX, mouseY)) {
            drawTooltip(guiGraphics, mouseX, mouseY, Component.translatable("infobook.cyclopscore.next_page"));
        }
        if (this.buttonPreviousPage.visible && RenderHelpers.isPointInButton(this.buttonPreviousPage, mouseX, mouseY)) {
            drawTooltip(guiGraphics, mouseX, mouseY, Component.translatable("infobook.cyclopscore.previous_page"));
        }
        if (this.buttonBack.visible && RenderHelpers.isPointInButton(this.buttonBack, mouseX, mouseY)) {
            drawTooltip(guiGraphics, mouseX, mouseY, Component.translatable("infobook.cyclopscore.last_page"));
        }
        if (this.buttonParent.visible && RenderHelpers.isPointInButton(this.buttonParent, mouseX, mouseY)) {
            drawTooltip(guiGraphics, mouseX, mouseY, Component.translatable("infobook.cyclopscore.parent_section"));
        }
        if (this.buttonExternal.visible && RenderHelpers.isPointInButton(this.buttonExternal, mouseX, mouseY)) {
            drawTooltip(guiGraphics, mouseX, mouseY, Component.translatable("infobook.cyclopscore.external"));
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
    protected void drawPage(GuiGraphics guiGraphics, int x, int y, int width, int height, boolean mirrored) {
        int textureWidth = getTexturePageWidth();
        int textureHeight = getTexturePageHeight();
        if (width == textureWidth && height == textureHeight) {
            if (mirrored) {
                blitMirrored(x, y, 0, 0, width, height);
            } else {
                guiGraphics.blit(texture, x, y, 0, 0, width, height);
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

    private void drawPageTiles(GuiGraphics guiGraphics, int pageX, int pageWidth, int x, int y, int width, int height, int u, int v, int tileWidth, int tileHeight, boolean mirrored) {
        if (tileWidth <= 0 || tileHeight <= 0) {
            return;
        }
        for (int offsetX = 0; offsetX < width; offsetX += tileWidth) {
            int drawWidth = Math.min(tileWidth, width - offsetX);
            for (int offsetY = 0; offsetY < height; offsetY += tileHeight) {
                int drawHeight = Math.min(tileHeight, height - offsetY);
                if (mirrored) {
                    // The same tile as on a left page, at the opposite side of the page
                    blitMirrored(pageX + pageWidth - x - offsetX - drawWidth, y + offsetY, u, v, drawWidth, drawHeight);
                } else {
                    guiGraphics.blit(texture, pageX + x + offsetX, y + offsetY, u, v, drawWidth, drawHeight);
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
    public void drawSectionTitle(GuiGraphics guiGraphics, InfoSection section, int x, int y, int width) {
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
    public void drawPageFootnote(GuiGraphics guiGraphics, InfoSection section, int x, int y, int width, int page) {
        if (!infoBook.isFlowLayout()) {
            drawScaledCenteredString(guiGraphics, section.getLocalizedTitle() + " - " + (page + 1) + "/" + section.getPages(), x, y, width, 0.6f, (int) (width * 0.75f), Helpers.RGBToInt(190, 190, 190));
            return;
        }
        String title = ChatFormatting.stripFormatting(section.getLocalizedTitle());
        String pageNumber = " · " + (page + 1) + " / " + section.getPages();
        int maxWidth = (int) (width / FOOTNOTE_SCALE);
        if (font.width(title + pageNumber) > maxWidth) {
            title = font.plainSubstrByWidth(title, maxWidth - font.width("…" + pageNumber)) + "…";
        }
        // The title of the book itself is already on its cover.
        String footnote = section.isRoot() ? (page + 1) + " / " + section.getPages() : title + pageNumber;
        drawScaledCenteredString(guiGraphics, footnote, x, y, width, FOOTNOTE_SCALE, getSecondaryTextColor());
    }

    protected void renderBackgroundSuper(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTicks);
    }

    @Override
    public void renderBackground(GuiGraphics p_295206_, int p_295457_, int p_294596_, float p_296351_) {
        // Do nothing
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTicks, int mouseX, int mouseY) {
        // Do nothing
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int x, int y) {
        // Do nothing
    }

    public void drawTooltip(GuiGraphics guiGraphics, int mx, int my, Component lines) {
        guiGraphics.pose().pushPose();
        guiGraphics.renderTooltip(getFont(), lines, mx, my);
        guiGraphics.pose().popPose();

        GlStateManager._enableBlend();
        GlStateManager._blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }

    public void blitMirrored(int x, int y, int u, int v, int width, int height) {
        float f = 0.00390625F;
        float f1 = 0.00390625F;
        Tesselator tessellator = Tesselator.getInstance();
        BufferBuilder worldRenderer = tessellator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        int z = 0;
        worldRenderer.addVertex(x + 0, y + height, z).setUv(((float) (u + width) * f), ((float) (v + height) * f1));
        worldRenderer.addVertex(x + width, y + height, z).setUv(((float) (u + 0) * f), ((float) (v + height) * f1));
        worldRenderer.addVertex(x + width, y + 0, z).setUv(((float) (u + 0) * f), ((float) (v + 0) * f1));
        worldRenderer.addVertex(x + 0, y + 0, z).setUv(((float) (u + width) * f), ((float) (v + 0) * f1));
        BufferUploader.drawWithShader(worldRenderer.buildOrThrow());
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
        for(InfoSection infoSection : infoSectionsToBake) {
            if(infoSection != null) infoSection.bakeSection(getFont(), width, maxLines, lineHeight, getPageYOffset());
        }

        updateButtons();
    }

    protected void getPreviousSections(List<InfoSection> sections) {
        InfoSection.Location location = infoBook.getCurrentSection().getPrevious(infoBook.getCurrentPage(), false);
        if(location != null) {
            sections.add(location.getInfoSection());
        }
    }

    protected void getNextSections(List<InfoSection> sections) {
        InfoSection.Location location = infoBook.getCurrentSection().getNext(infoBook.getCurrentPage() + getPages() - 1, false);
        if(location != null) {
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
        if(nextSection != null && (nextSection != infoBook.getCurrentSection() || infoBook.getCurrentPage() != nextPage)) {
            infoBook.setCurrentSection(nextSection);
            nextSection = null;
            infoBook.setCurrentPage(nextPage);
            this.init();
        }
    }

    public void drawScaledCenteredString(GuiGraphics guiGraphics, String string, int x, int y, int width, float originalScale, int maxWidth, int color) {
        drawScaledCenteredString(guiGraphics, string, x, y, width, originalScale, maxWidth, color, false);
    }

    public void drawScaledCenteredString(GuiGraphics guiGraphics, String string, int x, int y, int width, float originalScale, int maxWidth, int color, boolean shadow) {
        float originalWidth = getFont().width(string) * originalScale;
        float scale = Math.min(originalScale, maxWidth / originalWidth * originalScale);
        drawScaledCenteredString(guiGraphics, string, x, y, width, scale, color, shadow);
    }

    public void drawScaledCenteredString(GuiGraphics guiGraphics, String string, int x, int y, int width, float scale, int color) {
        drawScaledCenteredString(guiGraphics, string, x, y, width, scale, color, false);
    }

    public void drawScaledCenteredString(GuiGraphics guiGraphics, String string, int x, int y, int width, float scale, int color, boolean shadow) {
        PoseStack matrixStack = guiGraphics.pose();
        matrixStack.pushPose();
        matrixStack.scale(scale, scale, 1.0f);
        int titleLength = font.width(string);
        int titleHeight = font.lineHeight;
        if (shadow) {
            font.drawInBatch(string, Math.round((x + width / 2) / scale - titleLength / 2), Math.round(y / scale - titleHeight / 2), color, false,
                    guiGraphics.pose().last().pose(), guiGraphics.bufferSource(), Font.DisplayMode.NORMAL, 0, 15728880);
        } else {
            font.drawInBatch(string, Math.round((x + width / 2) / scale - titleLength / 2), Math.round(y / scale - titleHeight / 2), color, false,
                    guiGraphics.pose().last().pose(), guiGraphics.bufferSource(), Font.DisplayMode.NORMAL, 0, 15728880);
        }
        matrixStack.popPose();
    }

    public void drawHorizontalRule(GuiGraphics guiGraphics, int x, int y) {
        GlStateManager._enableBlend();
        GlStateManager._blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        guiGraphics.blit(texture, x - HR_WIDTH / 2, y - HR_HEIGHT / 2, 52, 180, HR_WIDTH, HR_HEIGHT);
        GlStateManager._disableBlend();
    }

    public void drawTextBanner(GuiGraphics guiGraphics, int x, int y) {
        GlStateManager._enableBlend();
        GlStateManager._blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        guiGraphics.blit(texture, x - BANNER_WIDTH / 2, y - BANNER_HEIGHT / 2, 52, 191, BANNER_WIDTH, BANNER_HEIGHT);
        GlStateManager._disableBlend();
    }

    public void drawArrowRight(GuiGraphics guiGraphics, int x, int y) {
        GlStateManager._enableBlend();
        GlStateManager._blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        guiGraphics.blit(texture, x, y, 0, 210, ARROW_WIDTH, ARROW_HEIGHT);
        GlStateManager._disableBlend();
    }

    public void drawOuterBorder(GuiGraphics guiGraphics, int x, int y, int width, int height) {
        drawOuterBorder(guiGraphics, x, y, width, height, 1, 1, 1, 1);
    }

    public void drawOuterBorder(GuiGraphics guiGraphics, int x, int y, int width, int height, float r, float g, float b, float alpha) {
        GlStateManager._enableBlend();
        GlStateManager._blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        RenderHelpers.bindTexture(texture);
        int z = 0; // Was blitOffset

        // Corners
        RenderHelpers.blitColored(guiGraphics, x - BORDER_WIDTH, y - BORDER_WIDTH, z, BORDER_X, BORDER_Y, BORDER_CORNER, BORDER_CORNER, r, g, b, alpha);
        RenderHelpers.blitColored(guiGraphics, x + width - BORDER_WIDTH, y - BORDER_WIDTH, z, BORDER_X + BORDER_CORNER, BORDER_Y, BORDER_CORNER, BORDER_CORNER, r, g, b, alpha);
        RenderHelpers.blitColored(guiGraphics, x - BORDER_WIDTH, y + height - BORDER_WIDTH, z, BORDER_X + 3 * BORDER_CORNER, BORDER_Y, BORDER_CORNER, BORDER_CORNER, r, g, b, alpha);
        RenderHelpers.blitColored(guiGraphics, x + width - BORDER_WIDTH, y + height - BORDER_WIDTH, z, BORDER_X + 2 * BORDER_CORNER, BORDER_Y, BORDER_CORNER, BORDER_CORNER, r, g, b, alpha);

        // Sides
        for(int i = BORDER_WIDTH; i < width - BORDER_WIDTH; i+=BORDER_WIDTH) {
            int drawWidth = BORDER_WIDTH;
            if(i + BORDER_WIDTH >= width - BORDER_CORNER) {
                drawWidth -= i - (width - BORDER_CORNER);
            }
            RenderHelpers.blitColored(guiGraphics, x + i, y - BORDER_WIDTH, z, BORDER_X + 4 * BORDER_CORNER, BORDER_Y, drawWidth, BORDER_WIDTH, r, g, b, alpha);
            RenderHelpers.blitColored(guiGraphics, x + i, y + height, z, BORDER_X + 4 * BORDER_CORNER, BORDER_Y, drawWidth, BORDER_WIDTH, r, g, b, alpha);
        }
        for(int i = BORDER_WIDTH; i < height - BORDER_WIDTH; i+=BORDER_WIDTH) {
            int drawHeight = BORDER_WIDTH;
            if(i + BORDER_WIDTH >= height - BORDER_CORNER) {
                drawHeight -= i - (height - BORDER_CORNER);
            }
            if(drawHeight > 0) {
                RenderHelpers.blitColored(guiGraphics, x - BORDER_WIDTH, y + i, z, BORDER_X + 4 * BORDER_CORNER, BORDER_Y, BORDER_WIDTH, drawHeight, r, g, b, alpha);
                RenderHelpers.blitColored(guiGraphics, x + width, y + i, z, BORDER_X + 4 * BORDER_CORNER, BORDER_Y, BORDER_WIDTH, drawHeight, r, g, b, alpha);
            }
        }
    }

    public void renderTooltip(GuiGraphics guiGraphics, ItemStack itemStack, int x, int y) {
        guiGraphics.renderTooltip(getFont(), itemStack, x, y);
    }

    public int getTick() {
        return (int) getMinecraft().level.getGameTime();
    }


    @Override
    public void containerTick() {
        super.containerTick();
        if(!this.minecraft.player.isAlive()) {
            this.minecraft.player.closeContainer();
        }
    }

    public abstract void playPageFlipSound(SoundManager soundHandler);
    public abstract void playPagesFlipSound(SoundManager soundHandler);

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        // Before the default handling, which would move the focus between widgets.
        switch (keyCode) {
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_PAGE_DOWN -> {
                return pressButton(this.buttonNextPage);
            }
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_PAGE_UP -> {
                return pressButton(this.buttonPreviousPage);
            }
            case GLFW.GLFW_KEY_BACKSPACE -> {
                if (this.buttonBack.visible) {
                    return pressButton(this.buttonBack);
                }
                if (infoBook.getCurrentSection().getParent() != null) {
                    playPagesFlipSound(getMinecraft().getSoundManager());
                    navigateTo(infoBook.getCurrentSection().getParent());
                }
                return true;
            }
            default -> {
                return super.keyPressed(keyCode, scanCode, modifiers);
            }
        }
    }

    private boolean pressButton(NextPageButton button) {
        if (button.visible) {
            button.playDownSound(getMinecraft().getSoundManager());
            button.onPress();
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double mouseZ, double scrollDelta) {
        if (scrollDelta < 0) {
            this.buttonNextPage.onClick(mouseX, mouseY);
            return true;
        }
        if (scrollDelta > 0) {
            this.buttonPreviousPage.onClick(mouseX, mouseY);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, mouseZ, scrollDelta);
    }

    @OnlyIn(Dist.CLIENT)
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
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
            if (this.visible) {
                boolean isHover = mouseX >= this.getX() && mouseY >= this.getY() &&
                               mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;
                int k = textureX;
                int l = textureY;

                if (isHover) {
                    k += width;
                }

                GlStateManager._enableBlend();
                GlStateManager._blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                guiGraphics.blit(guiInfoBook.texture, this.getX(), this.getY(), k, l, width, height);
                GlStateManager._disableBlend();
            }
        }

        @Override
        public void playDownSound(SoundManager soundHandler) {
            guiInfoBook.playPageFlipSound(soundHandler);
        }

    }

    @OnlyIn(Dist.CLIENT)
    static class TextOverlayButton extends Button {

        private final ScreenInfoBook guiInfoBook;
        @Getter private HyperLink link;
        private List<FormattedCharSequence> lines = Collections.emptyList();

        public TextOverlayButton(HyperLink link, int x, int y, int height, int maxWidth, Button.OnPress onPress,
                                 ScreenInfoBook guiInfoBook) {
            super(x, y, 0, height, Component.literal(InfoSection.formatString(L10NHelpers.localize(link.getTranslationKey()))), onPress, Button.DEFAULT_NARRATION);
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
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
            if (this.visible) {
                boolean isHover = mouseX >= this.getX() && mouseY >= this.getY() &&
                        mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;
                Minecraft minecraft = Minecraft.getInstance();
                int color = isHover ? Helpers.RGBToInt(100, 100, 150) : guiInfoBook.infoBook.getLinkColor();
                if (!this.lines.isEmpty()) {
                    int lineHeight = this.height / this.lines.size();
                    for (int i = 0; i < this.lines.size(); i++) {
                        FormattedCharSequence line = this.lines.get(i);
                        guiGraphics.drawString(minecraft.font, line, getX(), getY() + i * lineHeight, color, false);
                        if (isHover) {
                            guiGraphics.fill(getX(), getY() + (i + 1) * lineHeight - 1, getX() + minecraft.font.width(line), getY() + (i + 1) * lineHeight, 0xFF000000 | color);
                        }
                    }
                    return;
                }
                MutableComponent msg = ((MutableComponent) getMessage());
                if (isHover) {
                    msg = msg.withStyle(ChatFormatting.UNDERLINE);
                }
                // MCP: drawString
                minecraft.font.drawInBatch(msg, getX(), getY(), color, false,
                        guiGraphics.pose().last().pose(), guiGraphics.bufferSource(), Font.DisplayMode.NORMAL, 0, 15728880);
            }
        }

        @Override
        public void playDownSound(SoundManager soundHandler) {
            guiInfoBook.playPagesFlipSound(soundHandler);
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
        public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
            if (this.visible) {
                int color = 0xFF000000 | guiInfoBook.infoBook.getLinkColor();
                if (this.label != null) {
                    guiGraphics.drawString(guiInfoBook.getFont(), this.label, getX(), getY(), color, false);
                }
                if (isMouseOver(mouseX, mouseY)) {
                    if (this.label == null && guiInfoBook.infoBook.isLinkUnderlined()) {
                        guiGraphics.fill(getX() - 1, getY() - 1, getX() + this.width, getY() + this.height, 0x30FFFFFF & color);
                    } else {
                        guiGraphics.fill(getX(), getY() + this.height - 1, getX() + this.width, getY() + this.height, color);
                    }
                }
            }
        }

        @Override
        public void playDownSound(SoundManager soundHandler) {
            guiInfoBook.playPagesFlipSound(soundHandler);
        }
    }

}
