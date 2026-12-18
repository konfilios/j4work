package org.j4work.collections.eclipse.jackson2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseLongObjectConcurrentHashMap;
import org.j4work.collections.chm.eclipse.primitive.set.EclipseIntConcurrentHashSet;
import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.databind.json.JsonMapper;

class SubclassJsonTest {

    private final JsonMapper mapper = JsonMapper.builder().addModule(new J4workCollectionsEclipseModule()).build();

    static class NamedSet extends EclipseIntConcurrentHashSet {
    }

    static class NamedMap extends EclipseLongObjectConcurrentHashMap<String> {
    }

    @Test
    void aSubclassOfASetIsWritten() throws IOException {
        final NamedSet set = new NamedSet();
        set.add(5);
        assertEquals("[5]", mapper.writeValueAsString(set));
    }

    @Test
    void aSubclassOfAnObjectValuedMapIsWritten() throws IOException {
        final NamedMap map = new NamedMap();
        map.put(5L, "five");
        assertEquals("{\"5\":\"five\"}", mapper.writeValueAsString(map));
    }
}
