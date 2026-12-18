package org.j4work.collections.verification.lincheck.chm;

import org.j4work.collections.reference.chm.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * The verbatim extraction ({@code ...collections.reference.chm}), held to the same test as the JDK's.
 */
public class ExtractedConcurrentHashMapLincheckTest extends ConcurrentHashMapLincheckTest {

    @Override
    protected ConcurrentMap<Integer, Integer> newMap() {
        return new ConcurrentHashMap<>();
    }
}
