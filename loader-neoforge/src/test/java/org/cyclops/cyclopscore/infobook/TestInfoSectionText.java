package org.cyclops.cyclopscore.infobook;

import com.google.common.collect.Lists;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.Bootstrap;
import org.cyclops.cyclopscore.infobook.InfoSectionText.Segment;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author rubensworks
 */
public class TestInfoSectionText {

    @BeforeAll
    public static void init() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static InfoSection section(String name) {
        return new InfoSection(null, null, 0, name, new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), null);
    }

    private static List<List<Segment>> parseAll(String... lines) {
        List<List<Segment>> parsed = Lists.newArrayList();
        for (String line : lines) {
            parsed.add(InfoSectionText.parse(line));
        }
        return parsed;
    }

    @Test
    public void testNormalizeTerm() {
        assertEquals("drying basin", InfoSectionText.normalizeTerm("§lDrying Basin§r."));
        assertEquals("", InfoSectionText.normalizeTerm(" - "));
    }

    @Test
    public void testParsePlain() {
        List<Segment> segments = InfoSectionText.parse("Some text");
        assertEquals(1, segments.size());
        assertEquals("Some text", segments.get(0).getText());
        assertFalse(segments.get(0).getStyle().isBold());
    }

    @Test
    public void testParseBold() {
        List<Segment> segments = InfoSectionText.parse("a §lSqueezer§r and");
        assertEquals(3, segments.size());
        assertEquals("a ", segments.get(0).getText());
        assertEquals("Squeezer", segments.get(1).getText());
        assertTrue(segments.get(1).getStyle().isBold());
        assertEquals(" and", segments.get(2).getText());
        assertFalse(segments.get(2).getStyle().isBold());
    }

    @Test
    public void testParseColorEndsBold() {
        List<Segment> segments = InfoSectionText.parse("§lbold§6gold");
        assertEquals(2, segments.size());
        assertFalse(segments.get(1).getStyle().isBold());
        assertEquals(TextColor.fromLegacyFormat(ChatFormatting.GOLD), segments.get(1).getStyle().getColor());
    }

    @Test
    public void testFindTerm() {
        InfoSection squeezer = section("squeezer");
        List<List<Segment>> lines = parseAll("craft a §lSqueezer§r and");
        InfoSectionText.findTerms(lines, Map.of("squeezer", squeezer), null, ChatFormatting.BOLD);
        assertNull(lines.get(0).get(0).getTarget());
        assertSame(squeezer, lines.get(0).get(1).getTarget());
        assertNull(lines.get(0).get(2).getTarget());
    }

    @Test
    public void testFindPluralTerm() {
        InfoSection biome = section("biome");
        List<List<Segment>> lines = parseAll("in §lMeneglin Biomes§r.");
        InfoSectionText.findTerms(lines, Map.of("meneglin biome", biome), null, ChatFormatting.BOLD);
        assertSame(biome, lines.get(0).get(1).getTarget());
    }

    @Test
    public void testFindTermOverTwoLines() {
        InfoSection basin = section("basin");
        List<List<Segment>> lines = parseAll("the §lMechanical Drying", "§lBasin§r.");
        InfoSectionText.findTerms(lines, Map.of("mechanical drying basin", basin), null, ChatFormatting.BOLD);
        assertSame(basin, lines.get(0).get(1).getTarget());
        assertSame(basin, lines.get(1).get(0).getTarget());
        assertNull(lines.get(1).get(1).getTarget());
    }

    @Test
    public void testSeparateTermsOnTwoLines() {
        InfoSection squeezer = section("squeezer");
        List<List<Segment>> lines = parseAll("the §lSqueezer§r", "§lDrying Basin§r too");
        InfoSectionText.findTerms(lines, Map.of("squeezer", squeezer), null, ChatFormatting.BOLD);
        assertSame(squeezer, lines.get(0).get(1).getTarget());
        assertNull(lines.get(1).get(0).getTarget());
    }

    @Test
    public void testColoredTerm() {
        InfoSection gem = section("gem");
        List<List<Segment>> lines = parseAll("with a §1Dark Gem§0 seems §lbold§r");
        InfoSectionText.findTerms(lines, Map.of("dark gem", gem, "bold", gem), null, ChatFormatting.DARK_BLUE);
        assertNull(lines.get(0).get(0).getTarget());
        assertSame(gem, lines.get(0).get(1).getTarget());
        assertNull(lines.get(0).get(2).getTarget());
        assertNull(lines.get(0).get(3).getTarget());
    }

    @Test
    public void testColoredTermOnTwoLines() {
        InfoSection orb = section("orb");
        List<List<Segment>> lines = parseAll("an §1Empty Blood", "§1Orb§0 and §1Glass§0");
        InfoSectionText.findTerms(lines, Map.of("empty blood orb", orb), null, ChatFormatting.DARK_BLUE);
        assertSame(orb, lines.get(0).get(1).getTarget());
        assertSame(orb, lines.get(1).get(0).getTarget());
        assertNull(lines.get(1).get(2).getTarget());
    }

    @Test
    public void testUnknownTermStaysBold() {
        List<List<Segment>> lines = parseAll("some §lMenril Logs§r here");
        InfoSectionText.findTerms(lines, Map.of("squeezer", section("squeezer")), null, ChatFormatting.BOLD);
        assertNull(lines.get(0).get(1).getTarget());
    }

    @Test
    public void testNoLinkToOwnSection() {
        InfoSection squeezer = section("squeezer");
        List<List<Segment>> lines = parseAll("the §lSqueezer§r");
        InfoSectionText.findTerms(lines, Map.of("squeezer", squeezer), squeezer, ChatFormatting.BOLD);
        assertNull(lines.get(0).get(1).getTarget());
    }

}
