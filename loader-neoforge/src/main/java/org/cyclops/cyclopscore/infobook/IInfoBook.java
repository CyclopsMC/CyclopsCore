package org.cyclops.cyclopscore.infobook;

import org.apache.commons.lang3.tuple.Pair;
import org.cyclops.cyclopscore.datastructure.EvictingStack;
import org.cyclops.cyclopscore.init.ModBaseNeoForge;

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
    public default boolean isFlowLayout() {
        return false;
    }

    /**
     * @return If bold terms that are named after a section or a tagged item become links to that section.
     *         This only applies to books with a flow layout.
     */
    public default boolean isLinkingBoldTerms() {
        return false;
    }

    /**
     * @return The color of links, as RGB.
     */
    public default int getLinkColor() {
        return 0x00007D;
    }

}
