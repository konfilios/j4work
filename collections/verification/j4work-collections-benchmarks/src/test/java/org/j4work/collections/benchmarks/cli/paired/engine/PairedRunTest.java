package org.j4work.collections.benchmarks.cli.paired.engine;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * The written form of a paired-run operation: a name, one parameter as before, or several separated by commas.
 */
class PairedRunTest {

    @Test
    void aPlainNameHasNoParameters() {
        assertEquals(Map.of(), PairedRun.parameters("getHit"));
    }

    @Test
    void anOperationWithOneParameterParsesAsItAlwaysDid() {
        assertEquals(Map.of("threshold", "1"), PairedRun.parameters("forEachValue:threshold=1"));
        assertEquals(Map.of("size", "1000"), PairedRun.parameters("getHit:size=1000"));
        assertEquals(Map.of("threshold", "max"), PairedRun.parameters("reduceKeys:threshold=max"));
    }

    @Test
    void anOperationWithSeveralParametersKeepsTheirOrder() {
        assertEquals(List.of("size", "comparator"),
                List.copyOf(PairedRun.parameters("getHit:size=1000,comparator=explicit").keySet()));
        assertEquals("explicit", PairedRun.parameters("getHit:size=1000,comparator=explicit").get("comparator"));
        assertEquals("1000", PairedRun.parameters("getHit:size=1000,comparator=explicit").get("size"));
    }

    @Test
    void theCommaSeparatedOperationListKeepsAMultiParameterOperationWhole() {
        assertArrayEquals(new String[] {"getMiss", "getHit:size=1000,comparator=explicit", "firstKey:size=1000"},
                PairedRun.joinParameters("getMiss,getHit:size=1000,comparator=explicit,firstKey:size=1000".split(",")));
        assertArrayEquals(new String[] {"getHit", "forEachValue:threshold=1", "putRemove"},
                PairedRun.joinParameters("getHit,forEachValue:threshold=1,putRemove".split(",")));
    }

    @Test
    void theOperationsArgumentJoinsParametersAndOtherwiseBehavesAsBefore() {
        final String[] all = {"a", "b"};
        assertArrayEquals(all, PairedRun.operationsArgument(new String[] {"1", "1", "-"}, all));
        assertArrayEquals(all, PairedRun.operationsArgument(new String[] {"1", "1", "-", "-"}, all));
        assertArrayEquals(new String[] {"x:size=1,comparator=explicit", "y"},
                PairedRun.operationsArgument(new String[] {"1", "1", "-", "x:size=1,comparator=explicit,y"}, all));
    }

    @Test
    void anArmIsSkippedOnAnOperationItsLibraryLacksAndItsTwinWithIt() {
        final Map<String, Set<String>> unsupported = Map.of("replace", Set.of("eclipse"), "putNew", Set.of("fastutil"));

        assertTrue(PairedRun.isSkipped("replace", "eclipse", unsupported));
        assertTrue(PairedRun.isSkipped("putNew:rebuild=true", "fastutil", unsupported), "the parameters do not matter");
        assertTrue(PairedRun.isSkipped("replace", "eclipse#2", unsupported), "the A/A twin of the arm");
        assertFalse(PairedRun.isSkipped("replace", "jdk", unsupported), "another arm runs the operation");
        assertFalse(PairedRun.isSkipped("getHit", "eclipse", unsupported), "the arm runs its other operations");
        assertFalse(PairedRun.isSkipped("replace", "eclipse", Map.of()), "a suite that declares nothing skips nothing");
    }

    @Test
    void theRunSaysInOneLinePerOperationWhichArmsItDoesNotRun() {
        final Map<String, Set<String>> unsupported = Map.of("replace", Set.of("eclipse"),
                "compute", Set.of("fastutil"));

        assertEquals(List.of("not run: arm eclipse on replace (its library has no such operation)",
                "not run: arm fastutil on compute (its library has no such operation)"),
                PairedRun.skipNotices(new String[] {"getHit", "replace", "compute"},
                        List.of("jdk", "fastutil", "eclipse", "eclipse#2"), unsupported));
        assertEquals(List.of(), PairedRun.skipNotices(new String[] {"getHit"}, List.of("eclipse"), unsupported),
                "an operation that is not run has no notice");
        assertEquals(List.of(), PairedRun.skipNotices(new String[] {"replace"}, List.of("eclipse"), Map.of()));
    }
}
