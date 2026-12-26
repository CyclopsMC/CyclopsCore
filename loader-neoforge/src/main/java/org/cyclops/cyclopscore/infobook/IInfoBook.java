package org.cyclops.cyclopscore.infobook;

import net.minecraft.ChatFormatting;
import org.apache.commons.lang3.tuple.Pair;
import org.cyclops.cyclopscore.datastructure.EvictingStack;
import org.cyclops.cyclopscore.init.ModBaseNeoForge;

import javax.annotation.Nullable;
import java.util.Map;

/**
 * Instances of this can be used with the {@link InfoBookRegistry} to create in-game manuals.
 * @author rubensworks
 */
public interface IInfoBook {

    public ModBaseNeoForge<?> getMod();
    public int getPagesPerView();
    public String getBaseUrl();

    public void setCurrentPage(int page);
    public void setCurrentSection(InfoSection section);
    public int getCurrentPage();
    public InfoSection getCurrentSection();
    public void addSection(String sectionName, InfoSection section);
    public InfoSection getSection(String sectionName);

    public Map<String, Pair<InfoSection, Integer>> getConfigLinks();
    public void setConfigLinks(Map<String, Pair<InfoSection, Integer>> configLinks);
    public InfoSectionTagIndex getTagIndex();
    public void putIndex(InfoSectionTagIndex tagIndex);

    public EvictingStack<InfoSection.Location> getHistory();

    /**
     * @return If sections place their paragraphs and appendixes in the order of the book file,
     *         directly below each other. Otherwise, appendixes are spread over the pages after all text.
     */
    public default boolean isFlowLayout() { // TODO: make default in next major, and rm the classic layout in InfoSection
        return false;
    }

    /**
     * @return The formatting, such as bold or a color, of terms in the text that become links
     *         if they are named after a section or a tagged item. Null to not link terms.
     *         This only applies to books with a flow layout.
     */
    @Nullable
    public default ChatFormatting getTermFormatting() {
        return null;
    }

    /**
     * @return The color of links, as RGB.
     */
    public default int getLinkColor() {
        return 0x00007D;
    }

    /**
     * @return If links inside text are underlined, for books in which terms that are no link have a color as well.
     */
    public default boolean isLinkUnderlined() {
        return false;
    }

}
