package org.j4work.collections.benchmarks.jmh.map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * The key walk of the cells that need keys no other thread touches: disjoint slices, whole laps, a known parity.
 */
class SliceWalkTest {

    private static final int POPULATION = 1000;
    private static final int SLICE_LENGTH = POPULATION / SliceWalk.SLICES;

    /**
     * The number of times a key is visited by more than one of the walks, over a number of steps each.
     */
    private static int collisions(SliceWalk[] walks, int steps) {
        final Set<Integer> seen = new HashSet<>();
        int collisions = 0;
        for (final SliceWalk walk : walks) {
            final Set<Integer> own = new HashSet<>();
            for (int step = 0; step < steps; step++) {
                walk.advance();
                own.add(walk.index());
            }
            for (final int index : own) {
                if (!seen.add(index)) {
                    collisions++;
                }
            }
        }
        return collisions;
    }

    @Test
    void fourThreadsNeverNameTheSameKey() {
        final SliceWalk[] walks = new SliceWalk[SliceWalk.SLICES];
        for (int slice = 0; slice < walks.length; slice++) {
            walks[slice] = new SliceWalk(slice, POPULATION);
        }

        assertEquals(0, collisions(walks, 3 * SLICE_LENGTH));
    }

    @Test
    void theCheckCanFailTwoWalksOfTheSameSliceCollide() {
        final SliceWalk[] walks = {new SliceWalk(2, POPULATION), new SliceWalk(2, POPULATION)};

        assertEquals(SLICE_LENGTH, collisions(walks, SLICE_LENGTH));
    }

    @Test
    void aLapVisitsEveryKeyOfTheSliceOnceAndTheParityFlipsWithEachLap() {
        final SliceWalk walk = new SliceWalk(3, POPULATION);
        for (int lap = 0; lap < 4; lap++) {
            final Set<Integer> visited = new HashSet<>();
            for (int step = 0; step < SLICE_LENGTH; step++) {
                walk.advance();
                assertTrue(visited.add(walk.index()), "key visited twice in lap " + lap);
                assertEquals(3, walk.index() % SliceWalk.SLICES, "the key belongs to the slice");
                assertTrue(walk.index() >= 0 && walk.index() < POPULATION);
                assertEquals(lap % 2, walk.lap(), "parity of lap " + lap);
            }
            assertEquals(SLICE_LENGTH, visited.size());
        }
    }

    @Test
    void aSliceThatDoesNotExistOrAPopulationThatDoesNotDivideIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new SliceWalk(SliceWalk.SLICES, POPULATION));
        assertThrows(IllegalArgumentException.class, () -> new SliceWalk(0, POPULATION + 1));
    }

    @Test
    void aReplaceThatDidNotHappenIsCountedPassedOnAndFailsTheTeardown() {
        final SliceWalk walk = new SliceWalk(0, POPULATION);

        assertTrue(walk.replaced(true));
        assertDoesNotThrow(walk::checkNoMisses);
        assertFalse(walk.replaced(false), "the result is passed on unchanged");
        final IllegalStateException failure = assertThrows(IllegalStateException.class, walk::checkNoMisses);
        assertTrue(failure.getMessage().contains("replaceIfEqual: 1 "), failure.getMessage());
        walk.replaced(false);
        assertTrue(assertThrows(IllegalStateException.class, walk::checkNoMisses).getMessage()
                .contains("replaceIfEqual: 2 "), "the count is the number of misses");
    }

    @Test
    void aRemoveThatReturnedAnotherValueIsCountedPassedOnAndFailsTheTeardown() {
        final SliceWalk walk = new SliceWalk(1, POPULATION);

        assertEquals(5, walk.removed(5, 5));
        assertDoesNotThrow(walk::checkNoMisses);
        assertEquals(-1, walk.removed(5, -1), "the value is passed on unchanged");
        final IllegalStateException failure = assertThrows(IllegalStateException.class, walk::checkNoMisses);
        assertTrue(failure.getMessage().contains("removeThenPut: 1 "), failure.getMessage());
    }
}
