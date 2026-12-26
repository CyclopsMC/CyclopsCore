package org.cyclops.cyclopscore.infobook;

import lombok.Getter;
import lombok.Setter;

/**
 * A link wrapper targeted at other sections.
 * @author rubensworks
 */
public class HyperLink {

    @Getter private int x, y;
    @Getter private InfoSection target;
    // The amount of lines this link may take up.
    @Getter @Setter private int lines = 1;
    @Getter private String translationKey;

    public HyperLink(int x, int y, InfoSection target, String translationKey) {
        this.x = x;
        this.y = y;
        this.target = target;
        this.translationKey = translationKey;
    }

}
