package org.j4work.collections.measurement.format;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A minimal JSON reader and writer for the scorecard files: objects are insertion-ordered maps, arrays are lists,
 * numbers are {@code Long} (integers) or {@code Double}. The writer breaks lines for the first levels of nesting only,
 * so a run file stays readable and diffs row by row. It exists so that the benchmarks module needs no JSON library.
 */
public final class MiniJson {

    private static final int BROKEN_DEPTH = 3;
    private static final String INDENT = "  ";

    private final String text;
    private int position;

    private MiniJson(String text) {
        this.text = text;
    }

    /**
     * Parses a complete JSON document.
     */
    public static Object parse(String text) {
        final MiniJson parser = new MiniJson(text);
        final Object value = parser.readValue();
        parser.skipWhitespace();
        if (parser.position != text.length()) {
            throw new IllegalArgumentException("unexpected text after the JSON value at offset " + parser.position);
        }
        return value;
    }

    /**
     * Writes the value; maps and lists nested less than three deep get one entry per line.
     */
    public static String write(Object value) {
        final StringBuilder out = new StringBuilder();
        writeValue(out, value, 0);
        out.append('\n');
        return out.toString();
    }

    /**
     * Writes the value on one line, with no line break and no trailing newline: one line of a JSON Lines file.
     */
    public static String writeLine(Object value) {
        final StringBuilder out = new StringBuilder();
        writeValue(out, value, BROKEN_DEPTH);
        return out.toString();
    }

    private static void writeValue(StringBuilder out, Object value, int depth) {
        switch (value) {
            case null -> out.append("null");
            case String string -> writeString(out, string);
            case Map<?, ?> map -> writeMap(out, map, depth);
            case List<?> list -> writeList(out, list, depth);
            case Double number when !Double.isFinite(number) -> out.append("null");
            default -> out.append(value);
        }
    }

    private static void writeMap(StringBuilder out, Map<?, ?> map, int depth) {
        final boolean broken = depth < BROKEN_DEPTH;
        out.append('{');
        boolean first = true;
        for (final Map.Entry<?, ?> entry : map.entrySet()) {
            if (!first) {
                out.append(',');
            }
            first = false;
            lineBreak(out, broken, depth + 1);
            writeString(out, String.valueOf(entry.getKey()));
            out.append(broken ? ": " : ":");
            writeValue(out, entry.getValue(), depth + 1);
        }
        lineBreak(out, broken && !map.isEmpty(), depth);
        out.append('}');
    }

    private static void writeList(StringBuilder out, List<?> list, int depth) {
        final boolean broken = depth < BROKEN_DEPTH;
        out.append('[');
        boolean first = true;
        for (final Object element : list) {
            if (!first) {
                out.append(',');
            }
            first = false;
            lineBreak(out, broken, depth + 1);
            writeValue(out, element, depth + 1);
        }
        lineBreak(out, broken && !list.isEmpty(), depth);
        out.append(']');
    }

    private static void lineBreak(StringBuilder out, boolean broken, int depth) {
        if (!broken) {
            return;
        }
        out.append('\n');
        out.append(INDENT.repeat(depth));
    }

    private static void writeString(StringBuilder out, String string) {
        out.append('"');
        for (int index = 0; index < string.length(); index++) {
            final char character = string.charAt(index);
            switch (character) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                case '\t' -> out.append("\\t");
                default -> appendPlain(out, character);
            }
        }
        out.append('"');
    }

    private static void appendPlain(StringBuilder out, char character) {
        if (character < ' ') {
            out.append(String.format("\\u%04x", (int) character));
        } else {
            out.append(character);
        }
    }

    private void skipWhitespace() {
        while (position < text.length() && Character.isWhitespace(text.charAt(position))) {
            position++;
        }
    }

    private Object readValue() {
        skipWhitespace();
        final char next = text.charAt(position);
        if (next == '{') {
            return readObject();
        }
        if (next == '[') {
            return readArray();
        }
        if (next == '"') {
            return readString();
        }
        return readLiteral();
    }

    private Map<String, Object> readObject() {
        final Map<String, Object> result = new LinkedHashMap<>();
        position++;
        skipWhitespace();
        if (consumeIf('}')) {
            return result;
        }
        do {
            skipWhitespace();
            final String key = readString();
            skipWhitespace();
            expect(':');
            result.put(key, readValue());
            skipWhitespace();
        } while (consumeIf(','));
        expect('}');
        return result;
    }

    private List<Object> readArray() {
        final List<Object> result = new ArrayList<>();
        position++;
        skipWhitespace();
        if (consumeIf(']')) {
            return result;
        }
        do {
            result.add(readValue());
            skipWhitespace();
        } while (consumeIf(','));
        expect(']');
        return result;
    }

    private String readString() {
        expect('"');
        final StringBuilder result = new StringBuilder();
        while (text.charAt(position) != '"') {
            final char character = text.charAt(position++);
            if (character == '\\') {
                result.append(readEscape());
            } else {
                result.append(character);
            }
        }
        position++;
        return result.toString();
    }

    private char readEscape() {
        final char code = text.charAt(position++);
        return switch (code) {
            case 'n' -> '\n';
            case 't' -> '\t';
            case 'u' -> readUnicode();
            default -> code;
        };
    }

    private char readUnicode() {
        final int codePoint = Integer.parseInt(text.substring(position, position + 4), 16);
        position += 4;
        return (char) codePoint;
    }

    private Object readLiteral() {
        final int start = position;
        while (position < text.length() && ",]} \n\r\t".indexOf(text.charAt(position)) < 0) {
            position++;
        }
        final String literal = text.substring(start, position);
        return switch (literal) {
            case "true" -> true;
            case "false" -> false;
            case "null" -> null;
            default -> readNumber(literal);
        };
    }

    private static Object readNumber(String literal) {
        if (literal.indexOf('.') >= 0 || literal.indexOf('e') >= 0 || literal.indexOf('E') >= 0) {
            return Double.valueOf(literal);
        }
        return Long.valueOf(literal);
    }

    private boolean consumeIf(char expected) {
        if (position < text.length() && text.charAt(position) == expected) {
            position++;
            return true;
        }
        return false;
    }

    private void expect(char expected) {
        if (!consumeIf(expected)) {
            throw new IllegalArgumentException("expected '" + expected + "' at offset " + position);
        }
    }
}
