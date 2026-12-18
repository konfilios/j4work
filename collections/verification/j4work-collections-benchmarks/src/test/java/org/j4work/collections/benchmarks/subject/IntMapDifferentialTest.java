package org.j4work.collections.benchmarks.subject;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.j4work.collections.chm.primitive.map.IntObjectConcurrentHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

/**
 * Differential test of the generated int map against the JDK's
 * {@code ConcurrentHashMap<Integer, Integer>}: the same random puts (insert and overwrite) must return the same
 * previous values and leave the same entries, single-threaded and under a four-thread put storm, at sizes 0, 1, 1,000
 * and 100,000, with negative keys, the extremes, zero and keys that share a bucket at every table size up to 2^16.
 */
class IntMapDifferentialTest {

    private static final int[] SPECIAL_KEYS = {0, 1, -1, Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE + 1,
        Integer.MAX_VALUE - 1};
    private static final int STORM_THREADS = 4;

    private static IntObjectConcurrentHashMap<Integer> create(int capacity) {
        return new IntObjectConcurrentHashMap<>(capacity);
    }

    /**
     * Keys: the special ones, then random ones, then ones that collide in every table up to 2^16 buckets.
     */
    private static int[] keys(int count, long seed) {
        final Random random = new Random(seed);
        final int[] keys = new int[count];
        for (int i = 0; i < count; i++) {
            if (i < SPECIAL_KEYS.length) {
                keys[i] = SPECIAL_KEYS[i];
            } else if (i % 5 == 0) {
                keys[i] = random.nextInt(64) << 16; // same low 16 bits: one bucket in any table up to 65,536
            } else if (i % 5 == 1) {
                keys[i] = -random.nextInt(count + 1);
            } else {
                keys[i] = random.nextInt();
            }
        }
        return keys;
    }

    @Test
    void singleThreadedPutsMatchTheJdkMapAtEverySize() {
        for (final int count : new int[] {0, 1, 1_000, 100_000}) {
            final int[] keys = keys(count, 42L + count);
            final IntObjectConcurrentHashMap<Integer> map = create(0);
            final ConcurrentHashMap<Integer, Integer> oracle = new ConcurrentHashMap<>();
            final Random random = new Random(7L);
            for (int round = 0; round < 2; round++) { // the second round overwrites every key
                for (final int key : keys) {
                    final int value = random.nextInt(1_000_000) + 1;
                    assertEquals(oracle.put(key, value), map.put(key, value), "previous value of " + key);
                }
            }
            assertEquals(oracle.size(), map.size(), "size at " + count);
            for (final int key : keys) {
                assertEquals(oracle.get(key), map.get(key), "value of " + key);
            }
            assertNull(map.get(12_345_678 ^ count), "absent key");
        }
    }

    @Test
    void aFourThreadPutStormLeavesTheSameEntriesAsTheJdkMap() throws InterruptedException {
        for (final int count : new int[] {1, 1_000, 100_000}) {
            final int[] keys = keys(count, 99L + count);
            final IntObjectConcurrentHashMap<Integer> map = create(0);
            final CountDownLatch start = new CountDownLatch(1);
            final List<Thread> threads = new ArrayList<>();
            for (int t = 0; t < STORM_THREADS; t++) {
                final int offset = t;
                final Thread thread = new Thread(() -> {
                    try {
                        start.await();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                    // overlapping ranges, each key written by every thread with a value that depends on the key alone
                    for (int i = 0; i < keys.length; i++) {
                        final int key = keys[(i + offset * keys.length / STORM_THREADS) % keys.length];
                        map.put(key, key * 31 + 1);
                    }
                });
                threads.add(thread);
                thread.start();
            }
            start.countDown();
            for (final Thread thread : threads) {
                thread.join();
            }
            final ConcurrentHashMap<Integer, Integer> oracle = new ConcurrentHashMap<>();
            for (final int key : keys) {
                oracle.put(key, key * 31 + 1);
            }
            assertEquals(oracle.size(), map.size(), "size at " + count);
            for (final int key : keys) {
                assertEquals(oracle.get(key), map.get(key), "value of " + key);
            }
        }
    }

    /**
     * One writer puts keys across many table resizes while a reader keeps getting keys that are already in: every one
     * must be found with its value, also while a bucket has moved (the forwarding node's find path).
     */
    @Test
    void getsFindEveryInsertedKeyWhileThePutsResizeTheTable() throws InterruptedException {
        final int total = 400_000;
        final int sampleStep = 97;
        final int newestWindow = 64;
        final IntObjectConcurrentHashMap<Integer> map = create(0);
        final AtomicInteger published = new AtomicInteger();
        final AtomicInteger missing = new AtomicInteger();
        final Thread reader = new Thread(() -> {
            while (published.get() < total) {
                final int count = published.get();
                for (int key = 0; key < count; key += sampleStep) {
                    checkPresent(map, key, missing);
                }
                for (int key = Math.max(0, count - newestWindow); key < count; key++) {
                    checkPresent(map, key, missing);
                }
            }
        });
        reader.start();
        for (int key = 0; key < total; key++) {
            map.put(key, key + 1);
            published.set(key + 1);
        }
        reader.join();
        assertEquals(0, missing.get(), "gets that missed a key that was already inserted");
        assertEquals(total, map.size());
    }

    private static void checkPresent(IntObjectConcurrentHashMap<Integer> map, int key, AtomicInteger missing) {
        final Integer found = map.get(key);
        if (found == null || found != key + 1) {
            missing.incrementAndGet();
        }
    }
}
