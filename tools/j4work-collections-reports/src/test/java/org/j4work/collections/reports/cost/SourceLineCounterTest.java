package org.j4work.collections.reports.cost;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The rule of the code-line count, case by case: what is blank or inside a comment is not counted, what has code on
 * it is, also when a comment marker sits inside a string.
 */
class SourceLineCounterTest {

    @Test
    void blankLinesAndLineCommentsAreNotCounted() {
        assertEquals(1, SourceLineCounter.count(List.of("", "   ", "// comment", "  // comment", "int a;")));
    }

    @Test
    void aBlockCommentOverSeveralLinesIsNotCounted() {
        assertEquals(2, SourceLineCounter.count(
                List.of("/**", " * text // more", " */", "int a;", "/* one */", "int b;")));
    }

    @Test
    void codeBesideACommentIsCounted() {
        assertEquals(3, SourceLineCounter.count(List.of("int a; // c", "/* c */ int b;", "int c; /* c", "still */")));
    }

    @Test
    void aCommentMarkerInsideAStringStartsNoComment() {
        assertEquals(2, SourceLineCounter.count(List.of("String s = \"/* not a comment\";", "int a;")));
    }

    @Test
    void theLinesOfATextBlockThatCarryACharacterAreCounted() {
        assertEquals(3, SourceLineCounter.count(List.of("String s = \"\"\"", "  // text", "", "  \"\"\";", "// done")));
    }
}
