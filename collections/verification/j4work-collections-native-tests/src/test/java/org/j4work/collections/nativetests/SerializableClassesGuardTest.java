package org.j4work.collections.nativetests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.Serializable;
import java.net.URISyntaxException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.eclipse.generic.map.EclipseObjectObjectConcurrentHashMap;
import org.j4work.collections.chm.fastutil.FastutilIntConcurrentHashSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;

/**
 * Gate: no serializable class of the three collection modules is forgotten by the native tests. The classes that are
 * written in {@link SerializationRoundTripTest}, the serial forms (read and written through their owners) and the
 * fixed list of {@link NonRoundTrippedClasses} together are exactly the serializable classes found by scanning the
 * compiled classes of the modules, nothing missing and nothing left over. A new serializable class makes this test
 * fail until it is added to {@link RoundTripInstances} or, with its reason, to the exclusions.
 *
 * <p>The scan reads the class path, which a native image does not have, so the test is disabled in a native image
 * with {@link DisabledInNativeImage}, JUnit's own condition for it.
 */
@DisabledInNativeImage
class SerializableClassesGuardTest {

    private static final String SERIAL_FORM_SUFFIX = "SerialForm";

    @Test
    void theRoundTrippedSerialFormAndExcludedClassesAreTheScannedOnes() throws IOException, URISyntaxException,
            ClassNotFoundException {
        final Set<String> scanned = scanSerializableClasses(TablePolicy.class,
                EclipseObjectObjectConcurrentHashMap.class, FastutilIntConcurrentHashSet.class);
        final Set<String> accountedFor = new TreeSet<>();
        for (final Object instance : RoundTripInstances.create()) {
            accountedFor.add(instance.getClass().getName());
        }
        for (final String name : scanned) {
            if (name.endsWith(SERIAL_FORM_SUFFIX)) {
                accountedFor.add(name);
            }
        }
        accountedFor.addAll(NonRoundTrippedClasses.reasons().keySet());

        final Set<String> missing = new TreeSet<>(scanned);
        missing.removeAll(accountedFor);
        final Set<String> leftOver = new TreeSet<>(accountedFor);
        leftOver.removeAll(scanned);
        assertTrue(missing.isEmpty() && leftOver.isEmpty(), "serializable classes not covered: " + missing
                + "; covered but not found in the compiled classes: " + leftOver);
    }

    @Test
    void anExcludedClassIsNeitherRoundTrippedNorASerialForm() {
        final Set<String> roundTripped = new TreeSet<>();
        for (final Object instance : RoundTripInstances.create()) {
            roundTripped.add(instance.getClass().getName());
        }
        for (final String excluded : NonRoundTrippedClasses.reasons().keySet()) {
            assertTrue(!roundTripped.contains(excluded) && !excluded.endsWith(SERIAL_FORM_SUFFIX),
                    excluded + " is excluded and also covered");
        }
    }

    private static Set<String> scanSerializableClasses(final Class<?>... anchors) throws IOException,
            URISyntaxException, ClassNotFoundException {
        final Set<String> names = new TreeSet<>();
        for (final Class<?> anchor : anchors) {
            final Path location = Path.of(anchor.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (Files.isDirectory(location)) {
                addSerializable(names, location, anchor.getClassLoader());
            } else {
                try (FileSystem jar = FileSystems.newFileSystem(location)) {
                    addSerializable(names, jar.getPath("/"), anchor.getClassLoader());
                }
            }
        }
        return names;
    }

    private static void addSerializable(final Set<String> names, final Path root, final ClassLoader loader)
            throws IOException, ClassNotFoundException {
        final List<Path> classFiles;
        try (Stream<Path> files = Files.walk(root)) {
            classFiles = files.filter(SerializableClassesGuardTest::isClassOfTheModule).sorted().toList();
        }
        for (final Path classFile : classFiles) {
            final String relative = root.relativize(classFile).toString().replaceAll("\\.class$", "");
            final Class<?> type = Class.forName(relative.replace('/', '.'), false, loader);
            if (Serializable.class.isAssignableFrom(type) && !type.isInterface()) {
                names.add(type.getName());
            }
        }
    }

    private static boolean isClassOfTheModule(final Path path) {
        final String text = path.toString();
        return text.endsWith(".class") && !text.endsWith("module-info.class") && !text.endsWith("package-info.class")
                && !text.contains("META-INF");
    }
}
