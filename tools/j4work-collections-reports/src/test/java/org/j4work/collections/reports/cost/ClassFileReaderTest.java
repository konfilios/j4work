package org.j4work.collections.reports.cost;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * The reader finds the name, the flags and the methods of a class of known shape, flags the synthetic and bridge
 * methods, and refuses bytes that are not a class file with a message that names the source and the offset.
 */
class ClassFileReaderTest {

    private static ClassFacts readFixture() throws IOException {
        try (InputStream stream = ClassFileReaderFixture.class.getResourceAsStream("ClassFileReaderFixture.class")) {
            return ClassFileReader.read("fixture", stream.readAllBytes());
        }
    }

    private static List<String> namesWithVisibility(List<MethodFacts> methods, String visibility) {
        return methods.stream().filter(method -> method.visibility().equals(visibility)).map(MethodFacts::name)
                .sorted().toList();
    }

    @Test
    void readsTheNameAndTheKindOfTheClass() throws IOException {
        final ClassFacts facts = readFixture();
        assertEquals("org/j4work/collections/reports/cost/ClassFileReaderFixture", facts.internalName());
        assertEquals("org.j4work.collections.reports.cost", facts.packageName());
        assertEquals("ClassFileReaderFixture", facts.topLevelName());
        assertTrue(facts.isDeclaredType());
    }

    @Test
    void countsTheDeclaredMembersAndLeavesOutTheGeneratedOnes() throws IOException {
        final ClassFacts facts = readFixture();
        final List<MethodFacts> methods = facts.methods().stream().filter(MethodFacts::isDeclaredMethod).toList();
        assertEquals(List.of("compareTo", "incrementer"), namesWithVisibility(methods, "public"));
        assertEquals(List.of("hook"), namesWithVisibility(methods, "protected"));
        assertEquals(List.of("packagePrivateOperation"), namesWithVisibility(methods, "packagePrivate"));
        assertEquals(List.of("secret"), namesWithVisibility(methods, "private"));
        assertEquals(5, methods.size());
        assertEquals(1, facts.methods().stream().filter(MethodFacts::isDeclaredConstructor).count());
    }

    @Test
    void flagsTheBridgeTheLambdaBodyAndTheStaticInitialiser() throws IOException {
        final ClassFacts facts = readFixture();
        final List<MethodFacts> compareTo = facts.methods().stream()
                .filter(method -> method.name().equals("compareTo")).toList();
        assertEquals(2, compareTo.size());
        assertEquals(1, compareTo.stream().filter(MethodFacts::isDeclaredMethod).count());
        assertTrue(facts.methods().stream()
                .anyMatch(method -> method.name().startsWith("lambda$") && method.synthetic()));
        assertTrue(facts.methods().stream()
                .anyMatch(method -> method.name().equals("<clinit>") && !method.isDeclaredMethod()));
    }

    @Test
    void refusesBytesWithoutTheMagicNumber() {
        final IllegalArgumentException refusal = assertThrows(IllegalArgumentException.class,
                () -> ClassFileReader.read("Broken.class", new byte[] {0, 1, 2, 3, 4, 5, 6, 7, 8, 9}));
        assertTrue(refusal.getMessage().contains("Broken.class"), refusal.getMessage());
        assertTrue(refusal.getMessage().contains("CAFEBABE"), refusal.getMessage());
        assertTrue(refusal.getMessage().contains("offset 4"), refusal.getMessage());
    }

    @Test
    void refusesAFileThatEndsInsideTheConstantPool() throws IOException {
        final byte[] whole;
        try (InputStream stream = ClassFileReaderFixture.class.getResourceAsStream("ClassFileReaderFixture.class")) {
            whole = stream.readAllBytes();
        }
        final IllegalArgumentException refusal = assertThrows(IllegalArgumentException.class,
                () -> ClassFileReader.read("Cut.class", Arrays.copyOf(whole, 100)));
        assertTrue(refusal.getMessage().contains("Cut.class"), refusal.getMessage());
        assertTrue(refusal.getMessage().contains("offset"), refusal.getMessage());
    }
}
