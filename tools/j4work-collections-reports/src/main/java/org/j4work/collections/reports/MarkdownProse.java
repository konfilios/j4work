package org.j4work.collections.reports;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Wraps the prose of a generated Markdown page at a column limit, so that the pages the generators write obey the
 * same 120-column rule as the pages people write ({@code bin/check-docs-lines.sh}). Tables, fenced code, headings and
 * horizontal rules are never touched. A paragraph is filled greedily at word boundaries; a Markdown link
 * {@code [text](target)} and an inline code span are never broken, and a word that would turn into list, quote,
 * heading or table syntax at the start of a line is kept on the previous line. Every function is pure: the same
 * input gives the same output, which keeps the page-equals-render tests stable.
 */
public final class MarkdownProse {

    /**
     * The column limit of the documentation rule.
     */
    public static final int PAGE_WIDTH = 120;

    private static final Pattern ITEM_PREFIX = Pattern.compile("^(\\s*(?:[-*+]|\\d+[.)])\\s+)");
    private static final Pattern QUOTE_PREFIX = Pattern.compile("^(\\s*(?:>\\s?)+)");
    private static final Pattern LEADING_SPACE = Pattern.compile("^(\\s*)");
    private static final Pattern FENCE = Pattern.compile("^\\s*(```|~~~)");
    private static final Pattern TABLE_ROW = Pattern.compile("^\\s*\\|");
    private static final Pattern HEADING_OR_RULE = Pattern.compile("^(#|\\s*(?:-{3,}|\\*{3,}|_{3,})\\s*$)");
    private static final Pattern BARE_QUOTE = Pattern.compile("^\\s*>+\\s*$");
    private static final Pattern URL = Pattern.compile("\\(https?://[^)]*\\)|<https?://[^>]*>|https?://\\S+");
    private static final Pattern UNSAFE_LINE_START = Pattern.compile("^(?:[-*+>#]+|\\d+[.)]|={2,}|\\|.*)$");

    private MarkdownProse() {
    }

    /**
     * Wraps one paragraph (or one list item, or one block quote) to {@code width} code points. The first line of the
     * paragraph carries the prefix (indentation, list marker or quote marker); continuation lines are indented to
     * align under the text. Lines of the input are joined with a single space first.
     */
    public static String wrap(String paragraph, int width) {
        final String[] lines = paragraph.split("\n", -1);
        final String firstPrefix = prefixOf(lines[0]);
        final String restPrefix = continuationPrefix(firstPrefix);
        final StringBuilder body = new StringBuilder(lines[0].substring(firstPrefix.length()).strip());
        for (int index = 1; index < lines.length; index++) {
            body.append(' ').append(stripPrefix(lines[index], firstPrefix).strip());
        }
        final List<List<String>> filled = fill(tokens(body.toString()), width, firstPrefix, restPrefix);
        final StringBuilder result = new StringBuilder();
        for (int row = 0; row < filled.size(); row++) {
            if (row > 0) {
                result.append('\n');
            }
            result.append(row == 0 ? firstPrefix : restPrefix).append(String.join(" ", filled.get(row)));
        }
        return result.toString();
    }

    /**
     * Wraps every prose paragraph of a whole page that has a line longer than {@code width}; everything else, and
     * every paragraph that already fits, is returned byte for byte.
     */
    public static String wrapPage(String page, int width) {
        final List<String> out = new ArrayList<>();
        final List<String> block = new ArrayList<>();
        boolean inFence = false;
        for (final String line : page.split("\n", -1)) {
            if (FENCE.matcher(line).find()) {
                flush(block, out, width);
                inFence = !inFence;
                out.add(line);
            } else if (inFence || !isProse(line)) {
                flush(block, out, width);
                out.add(line);
            } else {
                if (startsNewBlock(block, line)) {
                    flush(block, out, width);
                }
                block.add(line);
            }
        }
        flush(block, out, width);
        return String.join("\n", out);
    }

    private static boolean isProse(String line) {
        return !line.isBlank() && !TABLE_ROW.matcher(line).find() && !HEADING_OR_RULE.matcher(line).find()
                && !BARE_QUOTE.matcher(line).find();
    }

    /**
     * A list item always opens a block; a quote line and a plain line never share one.
     */
    private static boolean startsNewBlock(List<String> block, String line) {
        if (block.isEmpty()) {
            return false;
        }
        if (ITEM_PREFIX.matcher(line).find()) {
            return true;
        }
        return QUOTE_PREFIX.matcher(line).find() != QUOTE_PREFIX.matcher(block.get(0)).find();
    }

    private static void flush(List<String> block, List<String> out, int width) {
        if (block.isEmpty()) {
            return;
        }
        final boolean tooLong = block.stream().anyMatch(line -> overLength(line, width));
        if (tooLong) {
            out.addAll(List.of(wrap(String.join("\n", block), width).split("\n", -1)));
        } else {
            out.addAll(block);
        }
        block.clear();
    }

    /**
     * A line is over-length unless a URL is the only reason (the rule's single-link exemption).
     */
    private static boolean overLength(String line, int width) {
        return length(line) > width && length(URL.matcher(line).replaceAll("")) > width;
    }

    private static int length(String text) {
        return text.codePointCount(0, text.length());
    }

    private static String prefixOf(String line) {
        final Matcher quote = QUOTE_PREFIX.matcher(line);
        if (quote.find()) {
            return quote.group(1);
        }
        final Matcher item = ITEM_PREFIX.matcher(line);
        if (item.find()) {
            return item.group(1);
        }
        final Matcher space = LEADING_SPACE.matcher(line);
        return space.find() ? space.group(1) : "";
    }

    private static String continuationPrefix(String firstPrefix) {
        if (firstPrefix.contains(">")) {
            return firstPrefix;
        }
        return " ".repeat(firstPrefix.length());
    }

    private static String stripPrefix(String line, String firstPrefix) {
        if (firstPrefix.contains(">")) {
            final Matcher quote = QUOTE_PREFIX.matcher(line);
            return quote.find() ? line.substring(quote.end()) : line;
        }
        return line;
    }

    private static List<List<String>> fill(List<String> words, int width, String firstPrefix, String restPrefix) {
        final List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        for (final String word : words) {
            final String prefix = rows.isEmpty() ? firstPrefix : restPrefix;
            final boolean fits = length(prefix) + length(String.join(" ", row)) + (row.isEmpty() ? 0 : 1)
                    + length(word) <= width;
            if (!row.isEmpty() && !fits) {
                rows.add(row);
                row = nextRow(row, word);
            }
            row.add(word);
        }
        if (!row.isEmpty()) {
            rows.add(row);
        }
        return rows;
    }

    /**
     * Starts the next row; a word that would read as Markdown syntax at a line start pulls its predecessor along.
     */
    private static List<String> nextRow(List<String> previous, String word) {
        final List<String> row = new ArrayList<>();
        if (UNSAFE_LINE_START.matcher(word).matches() && previous.size() > 1) {
            row.add(previous.remove(previous.size() - 1));
        }
        return row;
    }

    private static List<String> tokens(String text) {
        final List<String> tokens = new ArrayList<>();
        int index = 0;
        while (index < text.length()) {
            if (Character.isWhitespace(text.charAt(index))) {
                index++;
                continue;
            }
            final int end = tokenEnd(text, index);
            tokens.add(text.substring(index, end));
            index = end;
        }
        return tokens;
    }

    /**
     * The end of the word that starts at {@code start}: whitespace ends it, except inside a code span or a link.
     */
    private static int tokenEnd(String text, int start) {
        int index = start;
        while (index < text.length() && !Character.isWhitespace(text.charAt(index))) {
            final int skipped = protectedEnd(text, index);
            index = skipped > index ? skipped : index + 1;
        }
        return index;
    }

    /**
     * The index after a code span or link that begins at {@code index}, or {@code index} when none does.
     */
    private static int protectedEnd(String text, int index) {
        final char current = text.charAt(index);
        if (current == '`') {
            return codeSpanEnd(text, index);
        }
        if (current == '[') {
            return linkEnd(text, index);
        }
        return index;
    }

    private static int codeSpanEnd(String text, int start) {
        int ticks = 0;
        while (start + ticks < text.length() && text.charAt(start + ticks) == '`') {
            ticks++;
        }
        final String closing = "`".repeat(ticks);
        int search = start + ticks;
        while (true) {
            final int found = text.indexOf(closing, search);
            if (found < 0) {
                return start;
            }
            final boolean longer = found + ticks < text.length() && text.charAt(found + ticks) == '`';
            if (!longer) {
                return found + ticks;
            }
            search = found + 1;
        }
    }

    private static int linkEnd(String text, int start) {
        final int close = text.indexOf("](", start);
        if (close < 0 || text.substring(start + 1, close).indexOf('[') >= 0) {
            return start;
        }
        int depth = 0;
        for (int index = close + 1; index < text.length(); index++) {
            final char current = text.charAt(index);
            if (current == '(') {
                depth++;
            } else if (current == ')') {
                depth--;
                if (depth == 0) {
                    return index + 1;
                }
            }
        }
        return start;
    }
}
