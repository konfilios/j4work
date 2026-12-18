package org.j4work.collections.benchmarks.subject;

import java.util.PrimitiveIterator;
import org.eclipse.collections.api.iterator.DoubleIterator;
import org.eclipse.collections.api.iterator.IntIterator;
import org.eclipse.collections.api.iterator.LongIterator;

/**
 * The walks of the primitive-valued map containers: each drains a primitive iterator through its own primitive
 * {@code next} method and answers how many elements it visited, so the walk boxes nothing. One overload per iterator
 * type lets a generated container call {@code drain} without naming the iterator type of its key or value.
 */
final class PrimitiveWalks {

    private PrimitiveWalks() {
    }

    static int drain(PrimitiveIterator.OfInt iterator) {
        int visited = 0;
        while (iterator.hasNext()) {
            iterator.nextInt();
            visited++;
        }
        return visited;
    }

    static int drain(PrimitiveIterator.OfLong iterator) {
        int visited = 0;
        while (iterator.hasNext()) {
            iterator.nextLong();
            visited++;
        }
        return visited;
    }

    static int drain(PrimitiveIterator.OfDouble iterator) {
        int visited = 0;
        while (iterator.hasNext()) {
            iterator.nextDouble();
            visited++;
        }
        return visited;
    }

    static int drain(IntIterator iterator) {
        int visited = 0;
        while (iterator.hasNext()) {
            iterator.next();
            visited++;
        }
        return visited;
    }

    static int drain(LongIterator iterator) {
        int visited = 0;
        while (iterator.hasNext()) {
            iterator.next();
            visited++;
        }
        return visited;
    }

    static int drain(DoubleIterator iterator) {
        int visited = 0;
        while (iterator.hasNext()) {
            iterator.next();
            visited++;
        }
        return visited;
    }
}
