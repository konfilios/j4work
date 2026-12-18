package org.j4work.collections.jackson3;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.util.Arrays;
import java.util.List;
import org.j4work.collections.chm.primitive.set.IntConcurrentHashSet;
import org.j4work.collections.primitive.set.ConcurrentIntSet;
import org.j4work.collections.primitive.set.IntSet;
import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

class IntSetJsonTest {

    private static final List<Class<? extends IntSet>> NAMED_TYPES =
            List.of(IntSet.class, ConcurrentIntSet.class, IntConcurrentHashSet.class);

    private final JsonMapper mapper = JsonMapper.builder().addModule(new J4workCollectionsModule()).build();

    record Holder(@JsonInclude(JsonInclude.Include.NON_EMPTY) IntSet set) {
    }

    record Tagged(
            @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "@type")
            @JsonSubTypes(@JsonSubTypes.Type(value = IntConcurrentHashSet.class, name = "chm"))
            IntSet set) {
    }

    private static IntSet setOf(int... elements) {
        final IntSet set = new IntConcurrentHashSet();
        set.addAll(elements);
        return set;
    }

    private int[] sortedElementsOf(String json) {
        final int[] elements = mapper.readValue(json, int[].class);
        Arrays.sort(elements);
        return elements;
    }

    @Test
    void everyNamedTypeIsReadIntoTheConcurrentHashClass() {
        for (final Class<? extends IntSet> type : NAMED_TYPES) {
            final IntSet set = mapper.readValue("[1,2,3]", type);
            assertInstanceOf(IntConcurrentHashSet.class, set, type.getName());
            assertEquals(setOf(1, 2, 3), set);
        }
    }

    @Test
    void everyNamedTypeRoundTrips() {
        for (final Class<? extends IntSet> type : NAMED_TYPES) {
            final IntSet original = setOf(Integer.MIN_VALUE, -1, 0, Integer.MAX_VALUE);
            assertEquals(original, mapper.readValue(mapper.writeValueAsString(original), type), type.getName());
        }
    }

    @Test
    void writesAnArrayOfNumbers() {
        assertEquals("[5]", mapper.writeValueAsString(setOf(5)));
        assertArrayEquals(new int[] {1, 2, 3}, sortedElementsOf(mapper.writeValueAsString(setOf(3, 1, 2))));
    }

    @Test
    void acceptsARepeatedElement() {
        assertEquals(setOf(1, 2), mapper.readValue("[1,2,1]", IntSet.class));
    }

    @Test
    void refusesTheWrongToken() {
        for (final String json : List.of("{\"a\":1}", "\"a\"", "5")) {
            assertThrows(JacksonException.class, () -> mapper.readValue(json, IntSet.class), json);
        }
    }

    @Test
    void refusesAnElementOutOfRange() {
        assertThrows(JacksonException.class, () -> mapper.readValue("[3000000000]", IntSet.class));
    }

    @Test
    void theSetIsAFieldOfARecord() {
        final String json = mapper.writeValueAsString(new Holder(setOf(9)));
        assertEquals("{\"set\":[9]}", json);
        assertEquals(setOf(9), mapper.readValue(json, Holder.class).set());
        assertEquals("{}", mapper.writeValueAsString(new Holder(setOf())));
    }

    @Test
    void aTypeIdOnTheFieldRoundTrips() {
        final String json = mapper.writeValueAsString(new Tagged(setOf(4)));
        assertTrue(json.contains("chm"), json);
        assertEquals(setOf(4), mapper.readValue(json, Tagged.class).set());
    }

    @Test
    void updatesAnExistingSet() {
        final IntSet existing = setOf(1);
        final IntSet result = mapper.readerForUpdating(existing).readValue("[2,3]");
        assertEquals(existing, result);
        assertEquals(setOf(1, 2, 3), existing);
    }
}
