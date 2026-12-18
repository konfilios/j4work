package org.j4work.collections.chm.eclipse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.Serializable;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntLongConcurrentHashMap;
import org.junit.jupiter.api.Test;

/**
 * Gate: the reachability metadata of this module for GraalVM native images names exactly the classes that can be
 * written to a Java serialization stream when one of its classes is written, in both file formats.
 *
 * <p>Native image reads a serializable class from a stream only when the class is registered. The test scans the
 * compiled classes of the module and expects three groups: every class that is assignable to {@link Serializable} and
 * is not an interface, every serializable superclass of such a class (whichever library it comes from), and the
 * classes of {@code OUTSIDE_CLASSES}, which a stream written from a class of the module contains although they are not
 * in its hierarchy. It requires that {@code reachability-metadata.json} (the unified format) and
 * {@code serialization-config.json} (the format of earlier GraalVM releases) each name that set, nothing missing and
 * nothing left over. Both files must stand in
 * {@code META-INF/native-image/org.j4work.collections/j4work-collections-eclipse}.
 */
class NativeImageMetadataTest {

    private static final String ARTIFACT_ID = "j4work-collections-eclipse";
    private static final String METADATA_DIRECTORY = "META-INF/native-image/org.j4work.collections";
    private static final String UNIFIED_FILE = "reachability-metadata.json";
    private static final String OLDER_FILE = "serialization-config.json";
    private static final Pattern UNIFIED_ENTRY = Pattern.compile("\"type\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern OLDER_ENTRY = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]+)\"");

    /**
     * Classes outside the hierarchy of this module that a stream written from one of its classes contains, each with
     * the reason.
     */
    private static final Map<String, String> OUTSIDE_CLASSES = Map.of(
            "org.eclipse.collections.impl.map.mutable.SynchronizedMapSerializationProxy",
            "the proxy that the inherited writeReplace() of SynchronizedMutableMap writes for a synchronized wrapper",
            "org.eclipse.collections.impl.set.mutable.primitive.IntHashSet",
            "the copy of its keys that writeReplace() of an Int key set writes in place of the key set",
            "org.eclipse.collections.impl.set.mutable.primitive.LongHashSet",
            "the copy of its keys that writeReplace() of a Long key set writes in place of the key set");

    @Test
    void theMetadataStandsInTheDirectoryOfThisArtifact() throws IOException, URISyntaxException {
        final Path directory = classesDirectory().resolve(METADATA_DIRECTORY);
        assertTrue(Files.isDirectory(directory), directory + " is missing");
        try (Stream<Path> children = Files.list(directory)) {
            assertEquals(List.of(ARTIFACT_ID), children.map(path -> path.getFileName().toString()).sorted().toList(),
                    "the directories below " + METADATA_DIRECTORY + " must be exactly the artifact id");
        }
        for (final String file : List.of(UNIFIED_FILE, OLDER_FILE)) {
            final Path path = directory.resolve(ARTIFACT_ID).resolve(file);
            assertTrue(Files.isRegularFile(path), path + " is missing");
        }
    }

    @Test
    void theUnifiedFileNamesExactlyTheSerializableClasses() throws IOException, URISyntaxException,
            ClassNotFoundException {
        assertSameClasses(UNIFIED_FILE, UNIFIED_ENTRY);
    }

    @Test
    void theOlderFileNamesExactlyTheSerializableClasses() throws IOException, URISyntaxException,
            ClassNotFoundException {
        assertSameClasses(OLDER_FILE, OLDER_ENTRY);
    }

    @Test
    void bothFilesAreSortedByNameWithoutRepeats() throws IOException, URISyntaxException {
        for (final String file : List.of(UNIFIED_FILE, OLDER_FILE)) {
            final Pattern entry = file.equals(UNIFIED_FILE) ? UNIFIED_ENTRY : OLDER_ENTRY;
            final List<String> names = namesIn(file, entry);
            assertEquals(new TreeSet<>(names).stream().toList(), names, file + " must be sorted, one entry per class");
        }
    }

    private static void assertSameClasses(final String file, final Pattern entry) throws IOException,
            URISyntaxException, ClassNotFoundException {
        final TreeSet<String> expected = new TreeSet<>(serializableClassNames());
        assertFalse(expected.isEmpty(), "no serializable class found in " + classesDirectory());
        final TreeSet<String> named = new TreeSet<>(namesIn(file, entry));
        final TreeSet<String> missing = new TreeSet<>(expected);
        missing.removeAll(named);
        final TreeSet<String> leftOver = new TreeSet<>(named);
        leftOver.removeAll(expected);
        assertTrue(missing.isEmpty() && leftOver.isEmpty(),
                file + " differs from the classes this module must name; missing: " + missing
                        + "; left over: " + leftOver);
    }

    private static List<String> namesIn(final String file, final Pattern entry) throws IOException,
            URISyntaxException {
        final Path path = classesDirectory().resolve(METADATA_DIRECTORY).resolve(ARTIFACT_ID).resolve(file);
        assertTrue(Files.isRegularFile(path), path + " is missing");
        final Matcher matcher = entry.matcher(Files.readString(path));
        final List<String> names = new ArrayList<>();
        while (matcher.find()) {
            names.add(matcher.group(1));
        }
        return names;
    }

    private static List<String> serializableClassNames() throws IOException, URISyntaxException,
            ClassNotFoundException {
        final Path root = classesDirectory();
        final List<Path> classFiles;
        try (Stream<Path> files = Files.walk(root)) {
            classFiles = files.filter(path -> path.getFileName().toString().endsWith(".class")).sorted().toList();
        }
        final List<String> names = new ArrayList<>();
        for (final Path classFile : classFiles) {
            final String simpleName = classFile.getFileName().toString();
            if (simpleName.equals("module-info.class") || simpleName.equals("package-info.class")) {
                continue;
            }
            final String relative = root.relativize(classFile).toString().replaceAll("\\.class$", "");
            final ClassLoader loader = NativeImageMetadataTest.class.getClassLoader();
            final Class<?> type = Class.forName(relative.replace('/', '.'), false, loader);
            if (Serializable.class.isAssignableFrom(type) && !type.isInterface()) {
                names.add(type.getName());
                addSerializableSuperclasses(type, names);
            }
        }
        names.addAll(OUTSIDE_CLASSES.keySet());
        return names;
    }

    private static void addSerializableSuperclasses(final Class<?> type, final List<String> names) {
        Class<?> superclass = type.getSuperclass();
        while (superclass != null && Serializable.class.isAssignableFrom(superclass)) {
            names.add(superclass.getName());
            superclass = superclass.getSuperclass();
        }
    }

    private static Path classesDirectory() throws URISyntaxException {
        final Class<?> anchor = EclipseIntLongConcurrentHashMap.class;
        return Path.of(anchor.getProtectionDomain().getCodeSource().getLocation().toURI());
    }
}
