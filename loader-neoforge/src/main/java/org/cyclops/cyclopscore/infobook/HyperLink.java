package org.cyclops.cyclopscore.infobook;

/**
 * A link wrapper targeted at other sections.
 *
 * @author rubensworks
 */
public class HyperLink {

    private int x, y;
    private InfoSection target;
    private String translationKey;
    private int lines = 1;

    public HyperLink(int x, int y, InfoSection target, String translationKey) {
        this.x = x;
        this.y = y;
        this.target = target;
        this.translationKey = translationKey;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public InfoSection getTarget() {
        return this.target;
    }

    public String getTranslationKey() {
        return this.translationKey;
    }

    /**
     * @return The amount of lines this link may take up.
     */
    public int getLines() {
        return this.lines;
    }

    public void setLines(int lines) {
        this.lines = lines;
    }
}
