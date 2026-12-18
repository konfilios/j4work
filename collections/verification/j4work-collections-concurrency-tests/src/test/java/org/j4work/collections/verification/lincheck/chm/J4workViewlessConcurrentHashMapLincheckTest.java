package org.j4work.collections.verification.lincheck.chm;

import org.j4work.collections.chm.generic.map.ViewlessConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * The sibling that builds its views on every call, held to the same test as the map that caches them.
 */
public class J4workViewlessConcurrentHashMapLincheckTest extends ConcurrentHashMapLincheckTest {

    @Override
    protected ConcurrentMap<Integer, Integer> newMap() {
        return new ViewlessConcurrentHashMap<>();
    }
}
