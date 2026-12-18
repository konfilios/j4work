package org.j4work.collections.reports.scorecard.space;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.reports.MarkdownProse;
import org.junit.jupiter.api.Test;

class MarkdownProseTest {

    private static final int WIDTH = 20;

    @Test
    void aParagraphThatFitsIsUnchanged() {
        assertEquals("short line here", MarkdownProse.wrap("short line here", WIDTH));
    }

    @Test
    void aLongParagraphWrapsAtWordBoundariesWithinTheWidth() {
        final String wrapped = MarkdownProse.wrap("alpha beta gamma delta epsilon zeta eta theta", WIDTH);

        assertEquals("alpha beta gamma\ndelta epsilon zeta\neta theta", wrapped);
        for (final String line : wrapped.split("\n")) {
            assertTrue(line.length() <= WIDTH, line);
        }
    }

    @Test
    void aLinkIsNeverBrokenEvenWhenItsTextHasSpaces() {
        final String wrapped = MarkdownProse.wrap("see the [space scorecard page](scorecard-space.md) now", WIDTH);

        assertEquals("see the\n[space scorecard page](scorecard-space.md)\nnow", wrapped);
    }

    @Test
    void aCodeSpanIsNeverBrokenEvenWhenItHasSpaces() {
        final String wrapped = MarkdownProse.wrap("call `new HashMap<>(16, 0.75f)` early", WIDTH);

        assertEquals("call\n`new HashMap<>(16, 0.75f)`\nearly", wrapped);
    }

    @Test
    void anUnmatchedBacktickAndAnUnmatchedBracketAreOrdinaryWords() {
        final String wrapped = MarkdownProse.wrap("a ` b [ c d e f g h i j k l m n", WIDTH);

        assertEquals("a ` b [ c d e f g h\ni j k l m n", wrapped);
    }

    @Test
    void listItemContinuationLinesAlignUnderTheItemText() {
        assertEquals("- one two three four\n  five six seven\n  eight", MarkdownProse.wrap(
                "- one two three four five six seven eight", WIDTH));
        assertEquals("12. one two three\n    four five six\n    seven eight", MarkdownProse.wrap(
                "12. one two three four five six seven eight", WIDTH));
    }

    @Test
    void quoteLinesKeepTheirPrefix() {
        assertEquals("> one two three four\n> five six seven\n> eight", MarkdownProse.wrap(
                "> one two three four five six seven eight", WIDTH));
    }

    @Test
    void indentedParagraphKeepsItsIndentation() {
        assertEquals("   one two three\n   four five six\n   seven", MarkdownProse.wrap(
                "   one two three four five six seven", WIDTH));
    }

    @Test
    void aWordThatWouldStartAListIsKeptOnThePreviousLine() {
        final String wrapped = MarkdownProse.wrap("aaaa bbbb cccc dddd - ffff", WIDTH);

        assertEquals("aaaa bbbb cccc\ndddd - ffff", wrapped);
    }

    @Test
    void aWordLongerThanTheWidthStandsAloneOnItsLine() {
        assertEquals("see\nhttps://example.org/a/very/long/path\nend", MarkdownProse.wrap(
                "see https://example.org/a/very/long/path end", WIDTH));
    }

    @Test
    void multiLineInputIsJoinedBeforeWrapping() {
        assertEquals("alpha beta gamma\ndelta epsilon", MarkdownProse.wrap("alpha beta\ngamma delta\nepsilon", WIDTH));
    }

    @Test
    void aPageWrapsOnlyProseAndLeavesTablesFencesHeadingsAndFittingParagraphsAlone() {
        final String page = String.join("\n",
                "# A heading that is quite a bit longer than twenty characters",
                "",
                "| table | row that is far longer than twenty characters in total |",
                "",
                "```",
                "a fenced line that is far longer than twenty characters in total",
                "```",
                "",
                "- alpha beta gamma delta epsilon zeta",
                "- fits",
                "",
                "kept as typed",
                "two lines",
                "");

        final String wrapped = MarkdownProse.wrapPage(page, WIDTH);

        assertEquals(String.join("\n",
                "# A heading that is quite a bit longer than twenty characters",
                "",
                "| table | row that is far longer than twenty characters in total |",
                "",
                "```",
                "a fenced line that is far longer than twenty characters in total",
                "```",
                "",
                "- alpha beta gamma",
                "  delta epsilon zeta",
                "- fits",
                "",
                "kept as typed",
                "two lines",
                ""), wrapped);
    }

    @Test
    void aLineThatIsLongOnlyBecauseOfAUrlIsLeftAlone() {
        final String line = "see [the page](https://example.org/a/very/long/path/that/exceeds) ok";

        assertEquals(line, MarkdownProse.wrapPage(line, WIDTH));
    }

    @Test
    void wrappingPreservesTheWhitespaceCollapsedContent() {
        final String paragraph = "- the quick `brown fox` jumps over [the lazy dog](dog.md) and keeps running far away";

        assertEquals(paragraph, MarkdownProse.wrap(paragraph, WIDTH).replaceAll("\\s+", " "));
    }
}
