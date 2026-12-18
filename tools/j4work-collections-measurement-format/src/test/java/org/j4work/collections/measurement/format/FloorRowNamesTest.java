package org.j4work.collections.measurement.format;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * The recorded names of the computed floor rows, as the committed space file spells them.
 */
class FloorRowNamesTest {

    @Test
    void theNameIsTheFamilyTheHolderAndTheKeysSpelledAsRecorded() {
        assertEquals("COW floor: map, holder reference (computed)", FloorRowNames.floorName("map", false, false));
        assertEquals("COW floor: map, holder object (computed)", FloorRowNames.floorName("map", true, false));
        assertEquals("COW floor: set, holder reference, primitive keys (computed)",
                FloorRowNames.floorName("set", false, true));
        assertEquals("COW floor: list, holder object, primitive keys (computed)",
                FloorRowNames.floorName("list", true, true));
    }
}
