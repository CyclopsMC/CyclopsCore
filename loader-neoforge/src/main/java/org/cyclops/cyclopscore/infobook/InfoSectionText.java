package org.cyclops.cyclopscore.infobook;

import com.google.common.collect.Lists;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Turns terms in section text into links.
 *
 * @author rubensworks
 */
public class InfoSectionText {

    /**
     * A link inside a line.
     *
     * @param x      The x offset in the line.
     * @param width  The width of the linked text.
     * @param target The section to link to.
     */
    public record Link(int x, int width, InfoSection target) {
    }

    public record Line(FormattedCharSequence text, List<Link> links) {
    }

    /**
     * A piece of a line with a single style.
     */
    public static class Segment {
        private final String text;
        private final Style style;
        @Nullable
        private InfoSection target;

        public Segment(String text, Style style) {
            this.text = text;
            this.style = style;
        }

        public String getText() {
            return text;
        }

        public Style getStyle() {
            return style;
        }

        @Nullable
        public InfoSection getTarget() {
            return target;
        }
    }

    /**
     * @param term A term or title, possibly with formatting codes.
     * @return The form under which the term is looked up.
     */
    public static String normalizeTerm(String term) {
        String stripped = ChatFormatting.stripFormatting(term);
        int start = 0;
        int end = stripped.length();
        while (start < end && !Character.isLetterOrDigit(stripped.charAt(start))) {
            start++;
        }
        while (end > start && !Character.isLetterOrDigit(stripped.charAt(end - 1))) {
            end--;
        }
        return stripped.substring(start, end).toLowerCase(Locale.ROOT);
    }

    /**
     * @param line A line with string-based formatting codes.
     * @return The line split by style.
     */
    public static List<Segment> parse(String line) {
        List<Segment> segments = Lists.newArrayList();
        Style style = Style.EMPTY;
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char character = line.charAt(i);
            if (character == '§' && i + 1 < line.length()) {
                ChatFormatting formatting = ChatFormatting.getByCode(line.charAt(++i));
                if (formatting != null) {
                    if (!text.isEmpty()) {
                        segments.add(new Segment(text.toString(), style));
                        text.setLength(0);
                    }
                    style = formatting == ChatFormatting.RESET ? Style.EMPTY : style.applyLegacyFormat(formatting);
                }
            } else {
                text.append(character);
            }
        }
        // An empty last segment tells that the style of the segment before it has ended.
        if (!text.isEmpty() || (!segments.isEmpty() && !segments.getLast().getStyle().equals(style))) {
            segments.add(new Segment(text.toString(), style));
        }
        return segments;
    }

    /**
     * @param style      A style.
     * @param formatting A color or a text decoration.
     * @return If the style has that color or decoration.
     */
    public static boolean hasFormatting(Style style, ChatFormatting formatting) {
        if (formatting.isColor()) {
            return TextColor.fromLegacyFormat(formatting).equals(style.getColor());
        }
        return switch (formatting) {
            case BOLD -> style.isBold();
            case ITALIC -> style.isItalic();
            case UNDERLINE -> style.isUnderlined();
            case STRIKETHROUGH -> style.isStrikethrough();
            case OBFUSCATED -> style.isObfuscated();
            default -> false;
        };
    }

    /**
     * Set the link target of all terms that are known. A term can continue on the next line.
     *
     * @param lines          The lines of a paragraph.
     * @param terms          The sections to link to, by normalized term.
     * @param self           The section the lines are in, which is never linked to.
     * @param termFormatting The formatting that marks a term.
     */
    public static void findTerms(List<List<Segment>> lines, Map<String, InfoSection> terms, @Nullable InfoSection self, ChatFormatting termFormatting) {
        List<Segment> run = Lists.newArrayList();
        for (List<Segment> line : lines) {
            if (!run.isEmpty() && (line.isEmpty() || !hasFormatting(line.get(0).getStyle(), termFormatting))) {
                closeRun(run, terms, self);
            }
            for (int i = 0; i < line.size(); i++) {
                Segment segment = line.get(i);
                if (hasFormatting(segment.getStyle(), termFormatting)) {
                    run.add(segment);
                } else {
                    closeRun(run, terms, self);
                }
            }
        }
        closeRun(run, terms, self);
    }

    private static void closeRun(List<Segment> run, Map<String, InfoSection> terms, @Nullable InfoSection self) {
        if (run.isEmpty()) {
            return;
        }
        StringBuilder text = new StringBuilder();
        for (Segment segment : run) {
            if (!text.isEmpty()) {
                text.append(' ');
            }
            text.append(segment.getText().trim());
        }
        String term = normalizeTerm(text.toString());
        InfoSection target = terms.get(term);
        if (target == null && term.endsWith("s")) {
            target = terms.get(term.substring(0, term.length() - 1));
        }
        if (target != null && target != self) {
            for (Segment segment : run) {
                segment.target = target;
            }
        }
        run.clear();
    }

    /**
     * @param rawLines  The lines of a paragraph, with string-based formatting codes.
     * @param font      The font.
     * @param terms     The sections to link to, by normalized term.
     * @param self      The section the lines are in.
     * @param linkColor The color of links, as RGB.
     * @param termFormatting The formatting that marks a term, or null to not link terms.
     * @return The lines to draw, with the position of their links.
     */
    public static List<Line> link(List<String> rawLines, Font font, Map<String, InfoSection> terms, @Nullable InfoSection self, int linkColor, @Nullable ChatFormatting termFormatting) {
        List<List<Segment>> parsed = Lists.newArrayListWithCapacity(rawLines.size());
        if (!terms.isEmpty() && termFormatting != null) {
            for (String rawLine : rawLines) {
                parsed.add(parse(rawLine));
            }
            findTerms(parsed, terms, self, termFormatting);
        }

        Style linkStyle = Style.EMPTY.withColor(linkColor);
        List<Line> lines = Lists.newArrayListWithCapacity(rawLines.size());
        for (int i = 0; i < rawLines.size(); i++) {
            List<Segment> segments = parsed.isEmpty() ? Collections.emptyList() : parsed.get(i);
            if (segments.stream().noneMatch(segment -> segment.getTarget() != null)) {
                lines.add(new Line(Language.getInstance().getVisualOrder(FormattedText.of(rawLines.get(i))), Collections.emptyList()));
                continue;
            }
            List<FormattedCharSequence> parts = Lists.newArrayListWithCapacity(segments.size());
            List<Link> links = Lists.newArrayList();
            int x = 0;
            for (Segment segment : segments) {
                FormattedCharSequence part = FormattedCharSequence.forward(segment.getText(), segment.getTarget() != null ? linkStyle : segment.getStyle());
                int width = font.width(part);
                if (segment.getTarget() != null) {
                    links.add(new Link(x, width, segment.getTarget()));
                }
                parts.add(part);
                x += width;
            }
            lines.add(new Line(FormattedCharSequence.composite(parts), links));
        }
        return lines;
    }

}
