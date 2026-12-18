package org.j4work.collections.benchmarks.footprint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * The failure of JOL that the pass records is recognised exactly, by the cause that names a record class.
 */
class JolRecordRefusalTest {

    private static final String RECORD_MESSAGE = "can't get field offset on a record class";

    @Test
    void aRuntimeExceptionWhoseCauseRefusesARecordClassIsRecognisedWithTheCausesMessage() {
        final RuntimeException jolFailure = new RuntimeException("Cannot get the field offset, try with "
                + "-Djol.magicFieldOffset=true", new UnsupportedOperationException(RECORD_MESSAGE));

        assertEquals(Optional.of(RECORD_MESSAGE), JolRecordRefusal.reason(jolFailure));
    }

    @Test
    void theRefusalIsFoundAlsoDeeperInTheCauseChain() {
        final RuntimeException jolFailure = new RuntimeException("outer", new IllegalStateException("middle",
                new UnsupportedOperationException(RECORD_MESSAGE)));

        assertTrue(JolRecordRefusal.reason(jolFailure).isPresent());
    }

    @Test
    void anotherRuntimeExceptionIsNotRecognised() {
        assertTrue(JolRecordRefusal.reason(new RuntimeException("boom")).isEmpty());
        assertTrue(JolRecordRefusal.reason(new IllegalStateException("record class", new RuntimeException()))
                .isEmpty());
    }

    @Test
    void anUnsupportedOperationThatIsNotAboutARecordClassIsNotRecognised() {
        assertTrue(JolRecordRefusal.reason(new RuntimeException(new UnsupportedOperationException("other"))).isEmpty());
        assertTrue(JolRecordRefusal.reason(new RuntimeException(new UnsupportedOperationException())).isEmpty());
    }
}
