package org.j4work.collections.measurement.format;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Maps the names the project had before its rename to j4work-collections onto the current ones, so that a raw or
 * primary record that was written under the old names (a raw measurement segment, a raw paired run, a frozen run record
 * or transcription) is read as if it had been written under the new names, while the file itself stays byte for byte as
 * it was recorded. Every loader of such a record reads it through {@link #read(Path)} or {@link #map(String)}.
 *
 * <p>The mapping is the one that renamed the sources, in the same order: package and path of the old group ({@code
 * io.github.konfilios.javakit}, {@code io/github/konfilios/javakit}), the old group id, the module prefix ({@code
 * javakit-X}, which also covers the schema ids such as {@code javakit-time-raw-1}; inside a file-name slug of an arm
 * label, as in {@code t0-javakit-extracted-1t}, the prefix is the arm label and becomes {@code j4work-}), the
 * capitalised forms (class name parts, the manifest entry name, the constants) and last the bare arm or implementation
 * label {@code javakit}, and then the names of the benchmarks module and package, which were {@code bench} between the
 * rename to j4work-collections and the rename to {@code benchmarks}, and last the file names of the classes of the
 * scorecard package that were renamed after a recorded run (the list of reviewed files that a merged time file holds),
 * and last the generic map and set of j4work, whose classes and row labels were renamed to
 * {@code ObjectObjectConcurrentHashMap} and {@code ObjectConcurrentHashSet}, and last the class name of the plain
 * generic map, which moved to the package {@code chm.readable}. A name that is already current maps to
 * itself, so a record written after the rename is unchanged.
 *
 * <p>A record that holds a hash of its own bytes (a run id derived from the content, the file name of a raw paired
 * run) is checked on the text as recorded, BEFORE it is mapped, because the hash was taken from those bytes.
 *
 * <p>The old names in the rules below are data of this class and are never renamed.
 */
public final class LegacyNames {

    private record Rule(Pattern old, String current) {
    }

    /**
     * The end of {@code "implementation": "j4work"} and the start of the {@code "name"} field that follows it, in the
     * compact form of a footprint file and in the indented form of a space file. It is a look-behind that ends inside
     * the quotes of the name, so that a rule replaces the name and nothing before it.
     */
    private static final String IMPLEMENTATION_J4WORK_THEN_NAME =
            "(?<=\"implementation\"\\s{0,2}:\\s{0,2}\"j4work\"\\s{0,2},\\s{0,16}\"name\"\\s{0,2}:\\s{0,2}\")";

    private static final List<Rule> RULES = List.of(
            new Rule(Pattern.compile("io\\.github\\.konfilios\\.javakit"), "org.j4work.collections"),
            new Rule(Pattern.compile("io/github/konfilios/javakit"), "org/j4work/collections"),
            new Rule(Pattern.compile("io\\.github\\.konfilios"), "org.j4work"),
            new Rule(Pattern.compile("io/github/konfilios"), "org/j4work"),
            new Rule(Pattern.compile("(?<=[A-Za-z0-9_-])javakit-"), "j4work-"),
            new Rule(Pattern.compile("javakit-"), "j4work-collections-"),
            new Rule(Pattern.compile("Javakit"), "J4work"),
            new Rule(Pattern.compile("JAVAKIT"), "J4WORK"),
            new Rule(Pattern.compile("javakit"), "j4work"),
            // after the rename to j4work-collections the module and its package became benchmarks: these rules come
            // last so that a javakit name ends at the current one. A bench that is followed by "mark" or that
            // is not in front of the module or package prefix is not touched.
            new Rule(Pattern.compile("org\\.j4work\\.collections\\.bench(?!mark)"),
                    "org.j4work.collections.benchmarks"),
            new Rule(Pattern.compile("org/j4work/collections/bench(?!mark)"), "org/j4work/collections/benchmarks"),
            new Rule(Pattern.compile("j4work-collections-bench(?!mark)"), "j4work-collections-benchmarks"),
            // the classes of the scorecard package that were renamed: only their file names are recorded, in the lists
            // of reviewed files of the merged time files
            new Rule(Pattern.compile("(?<=/scorecard/)TimeCohort\\.java"), "TimeRowSet.java"),
            new Rule(Pattern.compile("(?<=/scorecard/)RadarCohorts\\.java"), "RadarRowSets.java"),
            // the generic map and the generic set of j4work were renamed to ObjectObjectConcurrentHashMap and
            // ObjectConcurrentHashSet. These rules come after the javakit ones, so that a javakit name ends at the
            // current one. Each is anchored: on the implementation label in front of a row label, on the
            // implementation field in front of the name field of a footprint row, or on the package of a class name,
            // and never on the bare word, because the JDK, the extracted reference copy, the key set view and the
            // serialization proxy keep the name ConcurrentHashMap. The name must end there: no letter, digit or
            // underscore follows.
            new Rule(Pattern.compile("(?<=j4work )ConcurrentHashMap(?![A-Za-z0-9_])"),
                    "ObjectObjectConcurrentHashMap"),
            new Rule(Pattern.compile("(?<=j4work )ConcurrentHashSet(?![A-Za-z0-9_])"), "ObjectConcurrentHashSet"),
            new Rule(Pattern.compile(IMPLEMENTATION_J4WORK_THEN_NAME + "ConcurrentHashMap(?![A-Za-z0-9_])"),
                    "ObjectObjectConcurrentHashMap"),
            new Rule(Pattern.compile(IMPLEMENTATION_J4WORK_THEN_NAME + "ConcurrentHashSet(?![A-Za-z0-9_])"),
                    "ObjectConcurrentHashSet"),
            new Rule(Pattern.compile("(?<=chm\\.generic\\.map\\.)ConcurrentHashMap(?![A-Za-z0-9_])"),
                    "ObjectObjectConcurrentHashMap"),
            new Rule(Pattern.compile("(?<=chm\\.generic\\.set\\.)ConcurrentHashSet(?![A-Za-z0-9_])"),
                    "ObjectConcurrentHashSet"),
            // the plain generic map moved from the package of the work jar to the readable module: its class name is
            // recorded in the audit and the footprint files. This rule comes last, after the rename above.
            new Rule(Pattern.compile("org\\.j4work\\.collections\\.chm\\.generic\\.map\\.ObjectObjectConcurrentHashMap"
                    + "(?![A-Za-z0-9_])"), "org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap"));

    private LegacyNames() {
    }

    /**
     * The text with every old name replaced by its current name; text that holds no old name is returned as is.
     */
    public static String map(String text) {
        String mapped = text;
        for (final Rule rule : RULES) {
            final Matcher matcher = rule.old().matcher(mapped);
            if (matcher.find()) {
                mapped = matcher.replaceAll(Matcher.quoteReplacement(rule.current()));
            }
        }
        return mapped;
    }

    /**
     * The content of a record file as UTF-8 text, mapped to the current names; the file is not changed.
     */
    public static String read(Path file) throws IOException {
        return map(Files.readString(file, StandardCharsets.UTF_8));
    }
}
