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
     * @return If free vertical page space should be distributed between appendixes, otherwise they are stacked from the top.
     */
    public default boolean isDistributeAppendixes() {
        return true;
    }

}
