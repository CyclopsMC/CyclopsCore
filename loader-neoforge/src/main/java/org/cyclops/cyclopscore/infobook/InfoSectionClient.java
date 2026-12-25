package org.cyclops.cyclopscore.infobook;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;
import org.cyclops.cyclopscore.infobook.pageelement.SectionAppendix;

import java.util.List;

/**
 * @author rubensworks
 */
public class InfoSectionClient {

    private final InfoSection infoSection;

    public InfoSectionClient(InfoSection infoSection) {
        this.infoSection = infoSection;
    }

    /**
     * Draw the screen for a given page.
     *
     * @param gui             The gui.
     * @param guiGraphics     The gui graphics object
     * @param mouseX          X.
     * @param mouseY          Y.
     * @param yOffset         The y offset.
     * @param width           The width of the page.
     * @param height          The height of the page.
     * @param page            The page to render.
     * @param mx              Mouse X.
     * @param my              Mouse Y.
     * @param footnoteOffsetX Footnote offset x
     * @param footnoteOffsetY Footnote offset y
     */
    public void drawScreen(ScreenInfoBook gui, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, int yOffset, int width, int height, int page, int mx, int my, int footnoteOffsetX, int footnoteOffsetY) {
        if (page < this.infoSection.getPages()) {
            Font fontRenderer = gui.getFont();
            int lineHeight = this.infoSection.getLineHeight();

            // Draw text content
            List<FormattedCharSequence> lines = this.infoSection.getLocalizedPageLines(page);
            int l = 0;
            if (lines != null) {
                for (FormattedCharSequence line : lines) {
                    guiGraphics.text(fontRenderer, gui.remapColors(line), mouseX, mouseY + yOffset + l * lineHeight, gui.getTextColor(), false);
                    l++;
                }
            }

            // Draw title if on first page
            if (this.infoSection.isTitlePage(page)) {
                gui.drawSectionTitle(guiGraphics, this.infoSection, mouseX, mouseY + yOffset, width);
            }

            gui.drawRunningHeader(guiGraphics, this.infoSection, mouseX, mouseY, width, page);
            gui.drawPageFooter(guiGraphics, this.infoSection, mouseX + (((page % 2 == 0) ? 1 : -1) * footnoteOffsetX), mouseY + height + footnoteOffsetY, width, page);

            // Draw appendixes
            for (SectionAppendix appendix : this.infoSection.getAppendixes()) {
                if (appendix.getPage() == page) {
                    appendix.getSectionAppendixClient().drawScreen(gui, guiGraphics, mouseX, mouseY + yOffset + this.infoSection.getAppendixOffsetLine(fontRenderer, appendix),
                            width, height, page, mx, my, true);
                }
            }
        }
    }

    /**
     * Draw the overlays for the given page, for tooltips and such.
     *
     * @param gui         The gui.
     * @param guiGraphics The gui graphics object.
     * @param mouseX      X.
     * @param mouseY      Y.
     * @param width       The width of the page.
     * @param height      The height of the page.
     * @param page        The page to render.
     * @param mx          Mouse X.
     * @param my          Mouse Y.
     */
    public void postDrawScreen(ScreenInfoBook gui, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, int width, int height, int page, int mx, int my) {
        if (page < this.infoSection.getPages()) {
            Font fontRenderer = gui.getFont();
            // Post draw appendixes
            for (SectionAppendix appendix : this.infoSection.getAppendixes()) {
                if (appendix.getPage() == page) {
                    appendix.getSectionAppendixClient().drawScreen(gui, guiGraphics, mouseX, mouseY + this.infoSection.getAppendixOffsetLine(fontRenderer, appendix),
                            width, height, page, mx, my, false);
                }
            }
        }
    }

}
