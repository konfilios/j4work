package org.j4work.collections.chm;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds the tags of a Java source file that name a type: {@code link}, {@code linkplain}, {@code see} and
 * {@code throws}, and the imports that a name can be resolved with.
 *
 * <p>A tag may be wrapped over a line end after its keyword; the break and the comment asterisk are skipped. A
 * {@code see} tag that carries a quoted text or an HTML anchor names no type and is not reported.
 */
class JavadocLinkScanner {

    private static final Pattern TAG = Pattern.compile(
            "\\{@link(?:plain)?[\\s*]+([^\\s}*]+)|@see[\\s*]+([^\\s*]+)|@throws[\\s*]+([^\\s*]+)");

    private static final Pattern IMPORT = Pattern.compile("(?m)^import\\s+([\\w.*]+)\\s*;");

    private static final Pattern WHITESPACE_AND_ASTERISKS = Pattern.compile("[\\s*]+");

    private JavadocLinkScanner() {
    }

    /**
     * Every type-naming tag of the source, in order of appearance.
     */
    static List<JavadocLinkTag> tagsOf(String source) {
        final List<JavadocLinkTag> tags = new ArrayList<>();
        final Matcher matcher = TAG.matcher(source);
        while (matcher.find()) {
            final String target = targetOf(matcher);
            if (!target.startsWith("<") && !target.startsWith("\"")) {
                final int line = lineOf(source, matcher.start());
                final String text = WHITESPACE_AND_ASTERISKS.matcher(matcher.group()).replaceAll(" ");
                tags.add(new JavadocLinkTag(line, text, typeNameOf(target)));
            }
        }
        return tags;
    }

    /**
     * The names of the non-static imports of the source, a wildcard import with its trailing {@code .*}.
     */
    static List<String> importsOf(String source) {
        final List<String> imports = new ArrayList<>();
        final Matcher matcher = IMPORT.matcher(source);
        while (matcher.find()) {
            imports.add(matcher.group(1));
        }
        return imports;
    }

    private static String targetOf(Matcher matcher) {
        for (int group = 1; group <= matcher.groupCount(); group++) {
            if (matcher.group(group) != null) {
                return matcher.group(group);
            }
        }
        throw new IllegalStateException("a tag match without a name: " + matcher.group());
    }

    private static int lineOf(String source, int index) {
        int line = 1;
        for (int position = 0; position < index; position++) {
            if (source.charAt(position) == '\n') {
                line++;
            }
        }
        return line;
    }

    private static String typeNameOf(String target) {
        String name = target;
        final int member = name.indexOf('#');
        if (member >= 0) {
            name = name.substring(0, member);
        }
        final int generic = name.indexOf('<');
        if (generic >= 0) {
            name = name.substring(0, generic);
        }
        while (name.endsWith("[]")) {
            name = name.substring(0, name.length() - "[]".length());
        }
        return name;
    }
}
