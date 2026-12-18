package org.j4work.collections.nativetests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.core.Version;
import org.junit.jupiter.api.Test;

/**
 * Gate: the Jackson 2 artifacts of this module are of the 2.23 line, the newest one that the library is tested with,
 * while the two library modules are tested on 2.21. The three core artifacts of Jackson must be of one minor line on a
 * class path; the versions read here are the ones of the databind and of the core artifact that the build resolved.
 */
class Jackson2LineVersionTest {

    private static final int MAJOR = 2;

    private static final int MINOR = 23;

    @Test
    void theDatabindIsOfTheNewestLine() {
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
