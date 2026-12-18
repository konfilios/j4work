package org.j4work.collections.eclipse.jackson2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.core.Version;
import org.junit.jupiter.api.Test;

/**
 * Gate: the Jackson 2 artifacts that the tests of this module run against are of the 2.21 line, the oldest line that
 * this module is tested with. The three core artifacts of Jackson must be of one minor line on a class path; the
 * versions read here are the ones of the databind and of the core artifact that the build resolved.
 */
class JacksonLineVersionTest {

    private static final int MAJOR = 2;

    private static final int MINOR = 21;

    @Test
    void theDatabindIsOfTheOldestLineTestedHere() {
        final Version databind = com.fasterxml.jackson.databind.cfg.PackageVersion.VERSION;
        assertEquals(MAJOR, databind.getMajorVersion(), databind.toString());
        assertEquals(MINOR, databind.getMinorVersion(), databind.toString());
    }

    @Test
    void theCoreIsOfTheSameLine() {
        final Version core = com.fasterxml.jackson.core.json.PackageVersion.VERSION;
        assertEquals(MAJOR, core.getMajorVersion(), core.toString());
        assertEquals(MINOR, core.getMinorVersion(), core.toString());
    }
}
