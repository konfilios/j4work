package org.j4work.collections.reports.cost;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Counts the code lines of a Java source file. The rule: a line is a code line when, once the comments are taken out,
 * a character other than white space is left on it. A line of white space, a line that holds only a {@code //} comment,
 * a line that is only the start, the middle or the end of a block comment, and a line of one or
 * more complete block comments are therefore not counted; a line with code before or after a comment is counted. The
 * text of a string literal, of a character literal and of a text block is code, so a comment marker inside it starts
 * no comment, and the lines of a text block that carry a character are counted. Annotations, imports, the package
 * line and braces are code.
 */
public final class SourceLineCounter {

    private static final String BLOCK_COMMENT_START = "/*";
    private static final String BLOCK_COMMENT_END = "*/";
    private static final String LINE_COMMENT_START = "//";
    private static final String TEXT_BLOCK_DELIMITER = "\"\"\"";
    private static final int TWO_CHARACTERS = 2;
    private static final int THREE_CHARACTERS = 3;

    private boolean insideBlockComment;
    private boolean insideTextBlock;
    private boolean codeOnLine;

    private SourceLineCounter() {
    }

    /**
     * The number of code lines of a file.
     */
    public static int count(Path file) {
        final List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("cannot read the source file " + file + ": " + exception.getMessage(),
                    exception);
        }
        return count(lines);
    }

    /**
     * The number of code lines of the given lines.
     */
    public static int count(List<String> lines) {
        final SourceLineCounter counter = new SourceLineCounter();
        int codeLines = 0;
        for (final String line : lines) {
            if (counter.hasCode(line)) {
                codeLines++;
            }
        }
        return codeLines;
    }

    private boolean hasCode(String line) {
        codeOnLine = false;
        int index = 0;
        while (index < line.length()) {
            index = step(line, index);
        }
        return codeOnLine;
    }

    private int step(String line, int index) {
        if (insideBlockComment) {
            return skipBlockComment(line, index);
        }
        if (insideTextBlock) {
            return stepInTextBlock(line, index);
        }
        return stepInCode(line, index);
    }

    private int skipBlockComment(String line, int index) {
        final int end = line.indexOf(BLOCK_COMMENT_END, index);
        if (end < 0) {
            return line.length();
        }
        insideBlockComment = false;
        return end + TWO_CHARACTERS;
    }

    private int stepInTextBlock(String line, int index) {
        if (line.startsWith(TEXT_BLOCK_DELIMITER, index)) {
            insideTextBlock = false;
            return index + THREE_CHARACTERS;
        }
        final char current = line.charAt(index);
        markCode(current);
        return index + (current == '\\' ? TWO_CHARACTERS : 1);
    }

    private int stepInCode(String line, int index) {
        if (line.startsWith(LINE_COMMENT_START, index)) {
            return line.length();
        }
        if (line.startsWith(BLOCK_COMMENT_START, index)) {
            insideBlockComment = true;
            return index + TWO_CHARACTERS;
        }
        if (line.startsWith(TEXT_BLOCK_DELIMITER, index)) {
            insideTextBlock = true;
            codeOnLine = true;
            return index + THREE_CHARACTERS;
        }
        final char current = line.charAt(index);
        if (current == '"' || current == '\'') {
            codeOnLine = true;
            return skipQuoted(line, index);
        }
        markCode(current);
        return index + 1;
    }

    private static int skipQuoted(String line, int start) {
        final char quote = line.charAt(start);
        int index = start + 1;
        while (index < line.length() && line.charAt(index) != quote) {
            index += line.charAt(index) == '\\' ? TWO_CHARACTERS : 1;
        }
        return index + 1;
    }

    private void markCode(char current) {
        if (!Character.isWhitespace(current)) {
            codeOnLine = true;
        }
    }
}
