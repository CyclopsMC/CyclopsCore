package org.cyclops.cyclopscore.infobook.test;

import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.cyclops.cyclopscore.helper.IModHelpers;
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
        return IModHelpers.get().getBaseHelpers().RGBAToInt(70, 70, 150, 255);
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
    protected Identifier constructGuiTexture() {
        return Identifier.withDefaultNamespace("textures/gui/book.png");
    }
}
