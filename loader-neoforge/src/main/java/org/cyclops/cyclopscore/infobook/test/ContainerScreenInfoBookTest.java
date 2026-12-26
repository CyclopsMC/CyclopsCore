package org.cyclops.cyclopscore.infobook.test;

import net.minecraft.client.sounds.SoundManager;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import org.cyclops.cyclopscore.helper.Helpers;
import org.cyclops.cyclopscore.infobook.ScreenInfoBook;

/**
 * Gui for the test info book.
 * @author rubensworks
 */
public class ContainerScreenInfoBookTest extends ScreenInfoBook<ContainerInfoBookTest> {

    public ContainerScreenInfoBookTest(ContainerInfoBookTest container, Inventory playerInventory, Component title) {
        super(container, playerInventory, title, InfoBookTest.getInstance());
    }

    @Override
    protected int getGuiWidth() {
        return 283;
    }

    @Override
    protected int getGuiHeight() {
        return 180;
    }

    @Override
    protected int getPageWidth() {
        return 142;
    }

    @Override
    protected int getPageYOffset() {
        return 24;
    }

    @Override
    protected int getMaxLines(int lineHeight) {
        return (getGuiHeight() - getPageYOffset() - 28) / lineHeight;
    }

    @Override
    protected int getLinkOffsetY() {
        return 0;
    }

    @Override
    protected boolean hasBreadcrumbs() {
        return true;
    }

    @Override
    protected int getBreadcrumbOffsetY() {
        return 9;
    }

    @Override
    protected int getFootnoteOffsetX() {
        return 0;
    }

    @Override
    protected int getFootnoteOffsetY() {
        return -17;
    }

    @Override
    protected int getPrevNextOffsetY() {
        return 7;
    }

    @Override
    protected int getPrevNextOffsetX() {
        return 16;
    }

    @Override
    protected int getOffsetXForPageBase(int page) {
        // The book in the vanilla texture starts after 20 transparent pixels
        return page == 0 ? 36 : 8;
    }

    @Override
    public int getTitleColor() {
        return Helpers.RGBToInt(70, 70, 150);
    }

    @Override
    public void playPageFlipSound(SoundManager soundHandler) {
        // Do nothing
    }

    @Override
    public void playPagesFlipSound(SoundManager soundHandler) {
        // Do nothing
    }

    @Override
    protected ResourceLocation constructGuiTexture() {
        return ResourceLocation.withDefaultNamespace("textures/gui/book.png");
    }
}
