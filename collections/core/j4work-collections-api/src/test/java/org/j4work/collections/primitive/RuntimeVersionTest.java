package org.j4work.collections.primitive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

/**
 * Proves which Java runtime a test execution of this module runs on: the build passes the feature release the
 * execution is meant to use in the system property {@code j4work.test.java.feature}, and the running JVM must report
 * the same one. The same small class is in each published module, because the run of each module needs its own proof
 * and the modules share no test code.
 */
class RuntimeVersionTest {

    private static final String EXPECTED_FEATURE_PROPERTY = "j4work.test.java.feature";

    @Test
    void theRuntimeIsTheJavaReleaseTheExecutionWasStartedFor() {
        final String expected = System.getProperty(EXPECTED_FEATURE_PROPERTY);
        assertNotNull(expected, "the build must set the system property " + EXPECTED_FEATURE_PROPERTY);
        assertEquals(expected, String.valueOf(Runtime.version().feature()),
                "the Java feature release of the running JVM differs from the one this test execution is meant to use");
    }
}
