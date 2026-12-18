package org.j4work.collections.verification.lincheck.chm;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * The JDK's own {@link ConcurrentHashMap}: the reference every other implementation is held to.
 */
public class JdkConcurrentHashMapLincheckTest extends ConcurrentHashMapLincheckTest {

    @Override
    protected ConcurrentMap<Integer, Integer> newMap() {
        return new ConcurrentHashMap<>();
    }
}
