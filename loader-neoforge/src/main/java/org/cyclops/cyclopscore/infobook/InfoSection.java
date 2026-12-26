package org.cyclops.cyclopscore.infobook;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.apache.commons.lang3.tuple.Pair;
import org.cyclops.cyclopscore.helper.IModHelpers;
import org.cyclops.cyclopscore.infobook.pageelement.SectionAppendix;
import org.cyclops.cyclopscore.init.ModBaseNeoForge;

import javax.annotation.Nullable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Section of the info book.
 * Can have child sections.
 *
 * @author rubensworks
 */
public class InfoSection {

    //public static final int Y_OFFSET = 16;
    private static final int TITLE_LINES = 4;
    private static final int APPENDIX_OFFSET_LINE = 1;
    // In the flow layout, the room above an appendix for its banner, and below it for its border.
    private static final int APPENDIX_FLOW_PADDING_TOP = 5;
    private static final int APPENDIX_FLOW_PADDING_BOTTOM = 6;
    private static final int LINK_INDENT = 8;

    private final IInfoBook infoBook;
    @Nullable
    private final ModBaseNeoForge<?> mod;
    private InfoSection parent;
    private int childIndex;
    private String translationKey;
    private List<InfoSection> sections = Lists.newLinkedList();
    private List<List<HyperLink>> links = Lists.newLinkedList();
    private List<SectionAppendix> appendixes;
    protected List<String> paragraphs;
    private ArrayList<String> tagList;
    private int pages;
    private List<List<FormattedCharSequence>> localizedPages;
    private Map<Integer, List<AdvancedButton>> advancedButtons = Maps.newHashMap();
    private Map<Integer, List<TextLink>> textLinks = Maps.newHashMap();
    // Only set on the root section
    private Map<String, InfoSection> termLinks;
    private Language termLinksLanguage;

    public InfoSection(IInfoBook infoBook, InfoSection parent, int childIndex, String translationKey,
                       List<String> paragraphs, List<SectionAppendix> appendixes, ArrayList<String> tagList, ModBaseNeoForge<?> mod) {
        this.infoBook = infoBook;
        this.mod = mod;
        this.parent = parent;
        this.childIndex = childIndex;
        this.translationKey = translationKey;
        this.paragraphs = paragraphs;
        this.appendixes = appendixes;
        this.tagList = tagList;
    }

    public List<SectionAppendix> getAppendixes() {
        return appendixes;
    }

    public String getRelativeWebPath() {
        if (isRoot()) {
            return "";
        } else {
            StringBuilder sb = new StringBuilder();
            sb = sb.append(getParent().getRelativeWebPath());
            sb = sb.append(getTranslationKey().substring(getTranslationKey().lastIndexOf('.') + 1));
            if (getMod() != null && getParent().getMod() != getMod()) {
                // Go in a subfolder when we are handling a different mod
                sb = sb.append("/" + getMod().getModId());
            }
            sb = sb.append(getSubSections() > 0 ? "/" : ".html");
            return sb.toString();
        }
    }

    /**
     * Add all links from the given map to this section, starting from page 0.
     *
     * @param maxLines   The maximum amount of lines per page.
     * @param lineHeight The line height.
     * @param yOffset    The y gui offset.
     * @param softLinks  The map of links.
     */
    protected void addLinks(int maxLines, int lineHeight, int yOffset, Map<String, Pair<InfoSection, Integer>> softLinks) {
        int linesOnPage = 0;
        if (isTitlePage(0)) {
            linesOnPage += TITLE_LINES;
        }
        List<HyperLink> pageLinks = Lists.newArrayListWithCapacity(maxLines);
        StringBuilder lines = new StringBuilder();
        for (Map.Entry<String, Pair<InfoSection, Integer>> entry : softLinks.entrySet()) {
            lines.append(" \n");
            linesOnPage++;
            if (linesOnPage >= maxLines) {
                linesOnPage = 0;
                links.add(pageLinks);
                pageLinks = Lists.newArrayListWithCapacity(maxLines);
            }
            pageLinks.add(new HyperLink(entry.getValue().getRight(), yOffset + (linesOnPage - 1) * lineHeight, entry.getValue().getLeft(), entry.getKey()));
        }
        paragraphs.add(lines.toString());
        links.add(pageLinks);
    }

    protected boolean shouldAddIndex() {
        return true;
    }

    /**
     * @return The links to show when this section has no paragraphs, by translation key.
     *         The values are the link target and its indent.
     */
    protected Map<String, Pair<InfoSection, Integer>> getIndexLinks() {
        // linkedmap to make sure the contents are sorted by insertion order.
        Map<String, Pair<InfoSection, Integer>> softLinks = Maps.newLinkedHashMap();
        if (shouldAddIndex()) {
            constructAllLinks(this, softLinks, 0, 2);
        }
        return softLinks;
    }

    protected static void constructAllLinks(InfoSection root, Map<String, Pair<InfoSection, Integer>> softLinks, int indent, int maxDepth) {
        for (InfoSection section : root.sections) {
            softLinks.put(section.getTranslationKey(), Pair.of(section, indent));
            if (maxDepth - 1 > 0) {
                constructAllLinks(section, softLinks, indent + LINK_INDENT, maxDepth - 1);
            }
        }
    }

    /**
     * Will make a localized version of this section with a variable amount of paragraphs.
     * Must be called once before the section will be drawn.
     *
     * @param fontRenderer The font renderer.
     * @param width        Section width
     * @param maxLines     The maximum amount of lines per page.
     * @param lineHeight   The line height.
     * @param yOffset      The y gui offset.
     */
    public void bakeSection(Font fontRenderer, int width, int maxLines, int lineHeight, int yOffset) {
        int appendixPadding = getInfoBook().isFlowLayout() ? APPENDIX_FLOW_PADDING_TOP + APPENDIX_FLOW_PADDING_BOTTOM : 0;
        for (SectionAppendix appendix : appendixes) {
            appendix.fitToPage(maxLines * lineHeight - appendixPadding);
        }
        if (getInfoBook().isFlowLayout()) {
            bakeSectionFlow(fontRenderer, width, maxLines, lineHeight, yOffset);
            return;
        }

        if (paragraphs.size() == 0 && shouldAddIndex()) {
            addLinks(maxLines, lineHeight, yOffset, getIndexLinks());
        }

        // Localize paragraphs and fit them into materialized paragraphs.
        String contents = "";
        for (Iterator<String> it = paragraphs.iterator(); it.hasNext(); ) {
            String paragraph = it.next();
            contents += formatString(IModHelpers.get().getL10NHelpers().localize(paragraph)) + (it.hasNext() ? "\n\n" : "");
        }

        // Wrap the text into pages.
        List<FormattedCharSequence> allLines = trimStringToWidth(fontRenderer, FormattedText.of(contents), width);
        localizedPages = Lists.newLinkedList();
        int linesOnPage = 0;
        List<FormattedCharSequence> currentPage = Lists.newArrayList();
        if (isTitlePage(0)) {
            for (int i = 1; i < TITLE_LINES; i++)
                currentPage.add(FormattedCharSequence.forward("", Style.EMPTY)); // Make a blank space for the section title.
            linesOnPage += TITLE_LINES;
        }
        pages = 1;
        for (FormattedCharSequence line : allLines) {
            if (linesOnPage >= maxLines) {
                linesOnPage = 0;
                pages++;
                localizedPages.add(currentPage);
                currentPage = Lists.newArrayList();
            }
            linesOnPage++;
            currentPage.add(line);
        }
        localizedPages.add(currentPage);

        linesOnPage += APPENDIX_OFFSET_LINE;

        // Distribute appendixes among pages.
        Map<Integer, List<SectionAppendix>> appendixesPerPage = Maps.newHashMap();
        List<SectionAppendix> appendixCurrentPage = Lists.newLinkedList();
        int appendixPageStart = pages - 1;
        int appendixLineStart = linesOnPage;
        for (SectionAppendix appendix : appendixes) {
            int lines = getAppendixLineHeight(appendix, fontRenderer);
            if (linesOnPage + lines > maxLines) {
                appendixesPerPage.put(pages - 1, appendixCurrentPage);
                pages++;
                linesOnPage = 0;
                appendixCurrentPage = Lists.newLinkedList();
            }
            // Start line will be set in a later iteration.
            //appendix.setLineStart(linesOnPage);
            appendixCurrentPage.add(appendix);
            appendix.setPage(pages - 1);
            linesOnPage += lines + APPENDIX_OFFSET_LINE;
        }
        appendixesPerPage.put(pages - 1, appendixCurrentPage);

        // Loop over each page to determine optimal vertical float positioning of appendixes.
        for (Map.Entry<Integer, List<SectionAppendix>> entry : appendixesPerPage.entrySet()) {
            int freeLines = maxLines;
            int lineStart = 0;

            // Special case if appendixes occurs on a page that still has text content, so this needs an offset.
            if (entry.getKey() == appendixPageStart) {
                lineStart = appendixLineStart;
                freeLines -= appendixLineStart;
            }

            // Count total lines that are free.
            for (SectionAppendix appendix : entry.getValue()) {
                freeLines -= getAppendixLineHeight(appendix, fontRenderer);
            }

            // Distribute the free lines among all appendixes on this page.
            int linesOffset = freeLines / (entry.getValue().size() + 1);
            int linesOffsetMod = freeLines % (entry.getValue().size() + 1);
            lineStart += linesOffset;
            for (SectionAppendix appendix : entry.getValue()) {
                appendix.setLineStart(lineStart);
                lineStart += linesOffset + getAppendixLineHeight(appendix, fontRenderer) + (linesOffsetMod > 0 ? linesOffsetMod-- : 0);
            }
        }

        // Bake appendix contents
        advancedButtons.clear();
        for (SectionAppendix appendix : appendixes) {
            appendix.preBakeElement(this);
            appendix.bakeElement(this);
        }
    }

    /**
     * Place all paragraphs, links and appendixes below each other, in the order of the book file.
     *
     * @param fontRenderer The font renderer.
     * @param width        Section width
     * @param maxLines     The maximum amount of lines per page.
     * @param lineHeight   The line height.
     * @param yOffset      The y gui offset.
     */
    protected void bakeSectionFlow(Font fontRenderer, int width, int maxLines, int lineHeight, int yOffset) {
        List<InfoSectionFlow.Item> items = Lists.newArrayList();
        List<Object> sources = Lists.newArrayList();
        if (paragraphs.isEmpty()) {
            for (Map.Entry<String, Pair<InfoSection, Integer>> entry : getIndexLinks().entrySet()) {
                String label = formatString(IModHelpers.get().getL10NHelpers().localize(entry.getKey()));
                int lines = fontRenderer.getSplitter().splitLines(FormattedText.of(label), Math.max(1, width - entry.getValue().getRight()), Style.EMPTY).size();
                items.add(InfoSectionFlow.Item.row(Math.max(1, lines)));
                sources.add(entry);
            }
        }
        for (int i = 0; i <= paragraphs.size(); i++) {
            for (SectionAppendix<?> appendix : appendixes) {
                int anchor = appendix.getParagraphAnchor();
                if (anchor < 0 || anchor > paragraphs.size()) {
                    anchor = paragraphs.size();
                }
                if (anchor == i) {
                    items.add(InfoSectionFlow.Item.block(getAppendixFlowLines(appendix, lineHeight)));
                    sources.add(appendix);
                }
            }
            if (i < paragraphs.size()) {
                List<String> lines = wrapRaw(fontRenderer, FormattedText.of(formatString(IModHelpers.get().getL10NHelpers().localize(paragraphs.get(i)))), width);
                items.add(InfoSectionFlow.Item.text(lines.size()));
                sources.add(lines);
            }
        }

        int titleLines = isTitlePage(0) ? TITLE_LINES : 0;
        if (titleLines > 0 && !sources.isEmpty() && sources.getFirst() instanceof SectionAppendix<?>) {
            titleLines++;
        }
        InfoSectionFlow.Result result = InfoSectionFlow.paginate(items, maxLines, titleLines);
        pages = result.pages();
        localizedPages = Lists.newArrayList();
        links = Lists.newArrayList();
        textLinks = Maps.newHashMap();
        for (int i = 0; i < pages; i++) {
            localizedPages.add(Lists.newArrayList());
            links.add(Lists.newArrayList());
        }
        ChatFormatting termFormatting = getInfoBook().getTermFormatting();
        Map<String, InfoSection> terms = termFormatting != null ? getRoot().getTermLinks() : Collections.emptyMap();
        Style linkStyle = Style.EMPTY.withColor(getInfoBook().getLinkColor()).withUnderlined(getInfoBook().isLinkUnderlined());
        for (int i = 0; i < items.size(); i++) {
            List<InfoSectionFlow.Position> positions = result.positions().get(i);
            Object source = sources.get(i);
            if (source instanceof SectionAppendix<?> appendix) {
                appendix.setPage(positions.get(0).page());
                appendix.setLineStart(positions.get(0).line());
            } else if (source instanceof Map.Entry<?, ?>) {
                Map.Entry<String, Pair<InfoSection, Integer>> entry = (Map.Entry<String, Pair<InfoSection, Integer>>) source;
                HyperLink link = new HyperLink(entry.getValue().getRight(), yOffset + positions.get(0).line() * lineHeight, entry.getValue().getLeft(), entry.getKey());
                link.setLines(items.get(i).lines());
                links.get(positions.get(0).page()).add(link);
            } else {
                List<InfoSectionText.Line> lines = InfoSectionText.link((List<String>) source, fontRenderer, terms, this, linkStyle, termFormatting);
                for (int j = 0; j < lines.size(); j++) {
                    InfoSectionFlow.Position position = positions.get(j);
                    List<FormattedCharSequence> page = localizedPages.get(position.page());
                    while (page.size() < position.line()) {
                        page.add(FormattedCharSequence.EMPTY);
                    }
                    page.add(lines.get(j).text());
                    for (InfoSectionText.Link link : lines.get(j).links()) {
                        textLinks.computeIfAbsent(position.page(), page_ -> Lists.newArrayList())
                                .add(new TextLink(link.x(), position.line(), link.width(), link.target()));
                    }
                }
            }
        }

        // Bake appendix contents
        advancedButtons.clear();
        for (SectionAppendix appendix : appendixes) {
            appendix.preBakeElement(this);
            appendix.bakeElement(this);
        }
    }

    protected InfoSection getRoot() {
        InfoSection root = this;
        while (!root.isRoot()) {
            root = root.getParent();
        }
        return root;
    }

    /**
     * @return The sections that terms in the text can link to, by lowercase term.
     *         These are the tagged items and all sections with a unique title.
     */
    protected Map<String, InfoSection> getTermLinks() {
        if (termLinks == null || termLinksLanguage != Language.getInstance()) {
            termLinksLanguage = Language.getInstance();
            termLinks = Maps.newHashMap();
            Set<String> ambiguous = new HashSet<>();
            collectTitles(this, termLinks, ambiguous);
            termLinks.keySet().removeAll(ambiguous);
            for (Map.Entry<String, Pair<InfoSection, Integer>> entry : getInfoBook().getConfigLinks().entrySet()) {
                termLinks.put(InfoSectionText.normalizeTerm(IModHelpers.get().getL10NHelpers().localize(entry.getKey())), entry.getValue().getLeft());
            }
            termLinks.remove("");
        }
        return termLinks;
    }

    private static void collectTitles(InfoSection section, Map<String, InfoSection> titles, Set<String> ambiguous) {
        if (!section.isRoot() && section.getTranslationKey() != null) {
            String title = InfoSectionText.normalizeTerm(section.getLocalizedTitle());
            if (titles.put(title, section) != null) {
                ambiguous.add(title);
            }
        }
        for (InfoSection subSection : section.sections) {
            collectTitles(subSection, titles, ambiguous);
        }
    }

    // Adapted from Font#trimStringToWidth
    // The problem with the vanilla implementation is that it doesn't handle formatting well across multiple lines, see https://github.com/CyclopsMC/IntegratedDynamics/issues/1078
    // What we do here, is clear the forced Style's on each line, and instead apply the raw string-based formatting codes directly.
    protected static List<FormattedCharSequence> trimStringToWidth(Font fontRenderer, FormattedText text, int width) {
        List<FormattedCharSequence> formattedLines = Lists.newArrayList();
        for (String line : wrapRaw(fontRenderer, text, width)) {
            formattedLines.add(Language.getInstance().getVisualOrder(FormattedText.of(line)));
        }
        return formattedLines;
    }

    /**
     * Wrap the given text into lines, where each line starts with the formatting codes that are active at that point.
     *
     * @param fontRenderer The font renderer.
     * @param text         Text with string-based formatting codes.
     * @param width        The maximum line width.
     * @return The lines, with string-based formatting codes.
     */
    protected static List<String> wrapRaw(Font fontRenderer, FormattedText text, int width) {
        List<FormattedText> textLines = fontRenderer.getSplitter().splitLines(text, width, Style.EMPTY);
        List<String> formattedLines = Lists.newArrayList();

        // Keep a memory of active formatting flags, which persists across lines
        Map<Character, Boolean> activeFlags = Maps.newHashMap();
        Character activeColor = null;
        for (FormattedText textLine : textLines) {
            String textLineRaw = textLine.getString(Integer.MAX_VALUE);

            // Clear the Style formatting, and instead prepend the currently active raw string-based formatting codes.
            String line = textLineRaw;
            if (!activeFlags.isEmpty()) {
                line = activeFlags.keySet().stream().map(character -> "§" + character).collect(Collectors.joining()) + line;
            }
            if (activeColor != null) {
                line = "§" + activeColor + line;
            }
            formattedLines.add(line);

            // Loop over each character of the current line, and save the active formatting flags in memory, so that they can be re-applied on the next line.
            for (int charPos = 0; charPos < textLineRaw.length(); charPos++) {
                if (textLineRaw.charAt(charPos) == '§') {
                    charPos++;
                    char character = textLineRaw.charAt(charPos);
                    if (Character.isDigit(character) || character == 'a' || character == 'b' || character == 'c' || character == 'e' || character == 'f') {
                        // A color also ends all other formatting
                        activeFlags.clear();
                        if (character == '0') {
                            activeColor = null;
                        } else {
                            activeColor = character;
                        }
                    } else if (character == 'r') {
                        activeFlags.clear();
                        activeColor = null;
                    } else {
                        activeFlags.put(character, true);
                    }
                }
            }
        }

        return formattedLines;
    }

    protected static int getAppendixLineHeight(SectionAppendix appendix, Font fontRenderer) {
        return (int) Math.ceil((double) appendix.getFullHeight() / (double) getFontHeight(fontRenderer));
    }

    public static int getFontHeight(Font fontRenderer) {
        return fontRenderer.lineHeight;
    }

    public boolean isTitlePage(int page) {
        return this.getTranslationKey() != null && page == 0;
    }

    public void registerSection(InfoSection section) {
        sections.add(section);
        section.childIndex = sections.size() - 1;
    }

    public int getPages() {
        return pages;
    }

    /**
     * Give the correct format to a string.
     * Will allow the convenient "&amp;" format codes to be used instead of "§": http://minecraft.gamepedia.com/Formatting_codes
     * Will also refresh all formats at the end of the string.
     * This will replace "&amp;N"'s with a newlines.
     *
     * @param string The string to format.
     * @return The formatted string.
     */
    public static String formatString(String string) {
        return (string + "&r").replaceAll("&N", "\n").replaceAll("&", "§");
    }

    protected List<FormattedCharSequence> getLocalizedPageLines(int page) {
        if (page >= localizedPages.size() || page < 0) return null;
        return localizedPages.get(page);
    }

    public String getLocalizedTitle() {
        return formatString(IModHelpers.get().getL10NHelpers().localize(translationKey));
    }

    public int getSubSections() {
        return sections.size();
    }

    public InfoSection getSubSection(int index) {
        return sections.get(index);
    }

    public InfoSection getParent() {
        return this.parent;
    }

    public boolean isRoot() {
        return getParent() == null;
    }

    public int getChildIndex() {
        return this.childIndex;
    }

    public List<HyperLink> getLinks(int page) {
        if (links.size() <= page || page < 0) return Collections.emptyList();
        return links.get(page);
    }

    public InfoSectionClient constructInfoSectionClient() {
        return new InfoSectionClient(this);
    }

    /**
     * Get the next InfoSection relative to this one plus page in this tree hierarchy using pre-order traversal.
     *
     * @param page        The current page.
     * @param stepSection Take a complete section as traversal step.
     * @return The next location or the current location if this was the last location.
     */
    public InfoSection.Location getNext(int page, boolean stepSection) {
        if (page < getPages() - 1 && !stepSection) {
            return new InfoSection.Location(page + 1, this);
        } else if (getSubSections() > 0) {
            return new InfoSection.Location(0, getSubSection(0));
        } else {
            InfoSection current = this;
            while (!current.isRoot()) {
                if (current.getChildIndex() < current.getParent().getSubSections() - 1) {
                    return new Location(0, current.getParent().getSubSection(current.getChildIndex() + 1));
                }
                current = current.getParent();
            }
        }
        return new InfoSection.Location(page, this);
    }

    /**
     * Get the previous InfoSection relative to this one plus page in this tree hierarchy using pre-order traversal.
     *
     * @param page        The current page.
     * @param stepSection Take a complete section as traversal step.
     * @return The previous location or the current location if this was the last location.
     */
    public InfoSection.Location getPrevious(int page, boolean stepSection) {
        if (page > 0) {
            return new InfoSection.Location(stepSection ? 0 : page - getInfoBook().getPagesPerView(), this);
        } else if (!isRoot() && getChildIndex() == 0) {
            return new InfoSection.Location(0, getParent());
        } else if (!isRoot() && getChildIndex() > 0) {
            InfoSection current = getParent().getSubSection(getChildIndex() - 1);
            while (current.getSubSections() > 0) {
                current = current.getSubSection(current.getSubSections() - 1);
            }
            return new InfoSection.Location(0, current);
        }
        return new InfoSection.Location(page, this);
    }

    protected static int getAppendixFlowLines(SectionAppendix appendix, int lineHeight) {
        return (int) Math.ceil((double) (APPENDIX_FLOW_PADDING_TOP + appendix.getContentHeight() + APPENDIX_FLOW_PADDING_BOTTOM) / lineHeight);
    }

    protected static int getAppendixOffsetLine(Font fontRenderer, SectionAppendix appendix) {
        int lineHeight = getFontHeight(fontRenderer);
        int offset = lineHeight * appendix.getLineStart();
        if (appendix.getInfoBook().isFlowLayout()) {
            // The room that is left in the last line is divided over the top and bottom
            int spare = getAppendixFlowLines(appendix, lineHeight) * lineHeight - APPENDIX_FLOW_PADDING_TOP - appendix.getContentHeight() - APPENDIX_FLOW_PADDING_BOTTOM;
            offset += APPENDIX_FLOW_PADDING_TOP + spare / 2;
        }
        return offset;
    }

    public ArrayList<String> getTags() {
        return tagList;
    }

    /**
     * @param page A page.
     * @return The links inside the text of the given page.
     */
    public List<TextLink> getTextLinks(int page) {
        return textLinks.getOrDefault(page, Collections.emptyList());
    }

    public List<AdvancedButton> getAdvancedButtons(int page) {
        if (!advancedButtons.containsKey(page)) {
            return Collections.emptyList();
        }
        return advancedButtons.get(page);
    }

    public void addAdvancedButton(int page, AdvancedButton advancedButton) {
        if (!advancedButtons.containsKey(page)) {
            advancedButtons.put(page, Lists.<AdvancedButton>newLinkedList());
        }
        advancedButtons.get(page).add(advancedButton);
    }

    public <T extends AdvancedButton> void addAdvancedButtons(int page, Collection<T> advancedButtons) {
        for (AdvancedButton advancedButton : advancedButtons) addAdvancedButton(page, advancedButton);
    }

    public IInfoBook getInfoBook() {
        return this.infoBook;
    }

    @Nullable
    public ModBaseNeoForge<?> getMod() {
        return this.mod;
    }

    public String getTranslationKey() {
        return this.translationKey;
    }

    /**
     * A link inside the text of a page.
     *
     * @param x      The x offset in the page.
     * @param line   The line in the page.
     * @param width  The width of the linked text.
     * @param target The section to link to.
     */
    public record TextLink(int x, int line, int width, InfoSection target) {
    }

    public static class Location {

        private int page;
        private InfoSection infoSection;

        public Location(int page, InfoSection infoSection) {
            this.page = page;
            this.infoSection = infoSection;
        }

        @Override
        public boolean equals(Object o) {
            if (o instanceof Location) {
                return ((Location) o).page == this.page && ((Location) o).infoSection == this.infoSection;
            }
            return false;
        }

        @Override
        public int hashCode() {
            return infoSection.hashCode() >> 4 & page;
        }

        public int getPage() {
            return this.page;
        }

        public InfoSection getInfoSection() {
            return this.infoSection;
        }

        public void setPage(int page) {
            this.page = page;
        }

        public void setInfoSection(InfoSection infoSection) {
            this.infoSection = infoSection;
        }

        public String toString() {
            return "InfoSection.Location(page=" + this.getPage() + ", infoSection=" + this.getInfoSection() + ")";
        }
    }

}
