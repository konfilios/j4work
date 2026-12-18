package org.j4work.collections.chm.eclipse.generic.map;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

/**
 * What one procedure of a parallel traversal has seen: how many entries, the sum of their values, and how many times
 * each key. It is written by the thread of one part and read by the test after the call has returned, and it is safe
 * for several writers.
 */
class ParallelTally {

    private final LongAdder count = new LongAdder();
    private final LongAdder sum = new LongAdder();
    private final Map<Integer, Integer> timesSeen = new ConcurrentHashMap<>();

    void see(int key, int value) {
        count.increment();
        sum.add(value);
        timesSeen.merge(key, 1, Integer::sum);
    }

    long count() {
        return count.sum();
    }

    long sum() {
        return sum.sum();
    }

    Map<Integer, Integer> timesSeen() {
        return timesSeen;
    }
}
