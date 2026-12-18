package org.j4work.collections.chm.internal.table;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.chm.generic.map.MapSibling;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.ConcurrentMap;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * The clearing transfer next to other threads: a clear that meets a lock held on a bucket, a writer that read the table
 * before the clear, an iterator that straddles it, and a bounded stress run. The interleavings are made with latches
 * inside a key's {@code equals} or a mapping function, which hold a bucket lock or a reading thread at a known place.
 */
class ShrinkOnClearConcurrencyTest {

    private static final TablePolicy SHRINKING = TablePolicy.DEFAULT.withShrinkOnClear(true);
    private static final int AWAIT_SECONDS = 60;

    /**
     * A key with a chosen hash code whose {@code equals} can be made to wait for a latch when it is the receiver.
     */
    private static final class GatedKey {
        private final int hashCode;
        private final int id;
        private final CountDownLatch entered = new CountDownLatch(1);
        private final CountDownLatch release = new CountDownLatch(1);
        private volatile boolean armed;

        GatedKey(int hashCode, int id) {
            this.hashCode = hashCode;
            this.id = id;
        }

        @Override
        public int hashCode() {
            return hashCode;
        }

        @Override
        public boolean equals(Object other) {
            if (armed) {
                entered.countDown();
                await(release);
            }
            return other instanceof GatedKey that && that.id == id && that.hashCode == hashCode;
        }
    }

    private static void await(CountDownLatch latch) {
        try {
            if (!latch.await(AWAIT_SECONDS, TimeUnit.SECONDS)) {
                throw new AssertionError("latch not released");
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new AssertionError(interrupted);
        }
    }

    private static void growAndEmptyExcept(ConcurrentMap<Object, Object> map, Object kept) {
        for (int key = 0; key < 5_000; key++) {
            map.put(key, key);
        }
        map.put(kept, "kept");
        for (int key = 0; key < 5_000; key++) {
            map.remove(key);
        }
        assertEquals(1, map.size());
        assertTrue(TableProbe.table(map).length >= 4_096);
    }

    private static void assertConsistent(ConcurrentMap<?, ?> map) {
        int iterated = 0;
        for (Iterator<?> iterator = map.keySet().iterator(); iterator.hasNext(); iterator.next()) {
            iterated++;
        }
        assertEquals(iterated, map.size());
        assertEquals(iterated, TableProbe.mappingCount(map));
    }

    @ParameterizedTest
    @EnumSource(MapSibling.class)
    void aClearWaitsForAMappingFunctionOnItsBucketAndThenDropsWhatItComputedAndTheMapIsConsistent(MapSibling sibling)
            throws Exception {
        final ConcurrentMap<Object, Object> map = sibling.create(SHRINKING);
        for (int key = 0; key < 5_000; key++) {
            map.put(key, key);
        }
        final CountDownLatch computing = new CountDownLatch(1);
        final CountDownLatch finish = new CountDownLatch(1);
        final Thread computer = new Thread(() -> map.computeIfAbsent("computed", key -> {
            computing.countDown();
            await(finish);
            return "value";
        }));
        computer.start();
        await(computing);
        final Thread clearer = new Thread(map::clear);
        clearer.start();
        clearer.join(300);
        assertTrue(clearer.isAlive(), "the clear waits for the reservation on its bucket");

        finish.countDown();
        computer.join(AWAIT_SECONDS * 1_000L);
        clearer.join(AWAIT_SECONDS * 1_000L);

        assertFalse(computer.isAlive());
        assertFalse(clearer.isAlive());
        assertEquals(16, TableProbe.table(map).length);
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
        assertNull(map.get("computed"));
        assertConsistent(map);
        map.put("again", 1);
        assertEquals(1, map.get("again"));
    }

    @ParameterizedTest
    @EnumSource(MapSibling.class)
    void aWriterThatReadTheOldTableBeforeTheClearEndsUpInTheShortTableAndIsVisible(MapSibling sibling)
            throws Exception {
        final ConcurrentMap<Object, Object> map = sibling.create(SHRINKING);
        final int hash = 0x5A5A;
        growAndEmptyExcept(map, new GatedKey(hash, 1));
        final GatedKey late = new GatedKey(hash, 2);
        late.armed = true;
        // putIfAbsent reads the table and the first node of the bucket, then compares keys with the late key as the
        // receiver, before it takes any lock: it waits there, holding the old table
        final Thread writer = new Thread(() -> map.putIfAbsent(late, "late"));
        writer.start();
        await(late.entered);

        map.clear();
        assertEquals(16, TableProbe.table(map).length, "the clear shrank the table while the writer held the old one");
        assertTrue(map.isEmpty());
        late.release.countDown();
        writer.join(AWAIT_SECONDS * 1_000L);

        assertFalse(writer.isAlive());
        assertEquals("late", map.get(late), "visible after the clear returned");
        assertEquals(1, map.size());
        assertEquals(16, TableProbe.table(map).length);
        assertConsistent(map);
        assertEquals(1, new ArrayList<>(map.keySet()).size());
    }

    @ParameterizedTest
    @EnumSource(MapSibling.class)
    void anIteratorPausedAcrossTheClearReturnsNoDuplicateAndOnlyKeysThatWereThere(MapSibling sibling) {
        final ConcurrentMap<Integer, Integer> map = sibling.create(SHRINKING);
        final Set<Integer> original = new HashSet<>();
        for (int key = 0; key < 5_000; key++) {
            map.put(key, key);
            original.add(key);
        }
        final Iterator<Integer> iterator = map.keySet().iterator();
        final Set<Integer> seen = new HashSet<>();
        for (int step = 0; step < 100; step++) {
            assertTrue(seen.add(iterator.next()));
        }

        map.clear();
        assertEquals(16, TableProbe.table(map).length);
        final Set<Integer> inserted = new HashSet<>();
        for (int key = 10_000; key < 10_050; key++) {
            map.put(key, key);
            inserted.add(key);
        }
        while (iterator.hasNext()) {
            final Integer key = iterator.next();
            assertTrue(seen.add(key), "no key twice: " + key);
            assertTrue(original.contains(key) || inserted.contains(key), "a key that was never there: " + key);
        }
        assertConsistent(map);
        assertEquals(inserted.size(), map.size());
    }

    private static void runStress(MapSibling sibling, TablePolicy policy) throws Exception {
        final ConcurrentMap<Integer, Integer> map = sibling.create(policy);
        final int writers = 3;
        final int range = 1_500;
        final int clears = 300;
        final AtomicBoolean clearerDone = new AtomicBoolean();
        final AtomicBoolean stop = new AtomicBoolean();
        final ConcurrentLinkedQueue<Throwable> failures = new ConcurrentLinkedQueue<>();
        final List<Thread> threads = new ArrayList<>();
        for (int writer = 0; writer < writers; writer++) {
            final int base = writer * range;
            threads.add(guarded(failures, () -> {
                while (!clearerDone.get()) {
                    for (int key = base; key < base + range; key++) {
                        map.put(key, key);
                    }
                }
                for (int key = base; key < base + range; key++) { // every put here starts after the last clear ended
                    map.put(key, -key);
                }
            }));
        }
        for (int reader = 0; reader < 2; reader++) {
            threads.add(guarded(failures, () -> {
                while (!stop.get()) {
                    final Set<Integer> pass = new HashSet<>();
                    for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
                        if (!pass.add(entry.getKey())) {
                            throw new AssertionError("a pass returned a key twice: " + entry.getKey());
                        }
                    }
                    map.get(pass.size());
                }
            }));
        }
        final Thread clearer = guarded(failures, () -> {
            for (int clear = 0; clear < clears; clear++) {
                map.clear();
                Thread.yield();
            }
            clearerDone.set(true);
        });
        threads.add(clearer);
        threads.forEach(Thread::start);
        clearer.join(AWAIT_SECONDS * 1_000L);
        for (Thread thread : threads.subList(0, writers)) {
            thread.join(AWAIT_SECONDS * 1_000L);
        }
        stop.set(true);
        for (Thread thread : threads) {
            thread.join(AWAIT_SECONDS * 1_000L);
            assertFalse(thread.isAlive(), "a thread is stuck");
        }

        assertTrue(failures.isEmpty(), () -> "failures: " + failures);
        assertEquals(writers * range, map.size());
        assertEquals(writers * range, TableProbe.mappingCount(map));
        int iterated = 0;
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            iterated++;
            assertEquals(-entry.getKey(), entry.getValue());
        }
        assertEquals(writers * range, iterated);
        for (int key = 0; key < writers * range; key++) {
            assertEquals(-key, map.get(key), "a key put after the last clear is missing: " + key);
        }
        final int length = TableProbe.table(map).length;
        assertEquals(1, Integer.bitCount(length));
        assertTrue(length >= policy.initialTableLength());
    }

    private static Thread guarded(ConcurrentLinkedQueue<Throwable> failures, Runnable body) {
        return new Thread(() -> {
            try {
                body.run();
            } catch (Throwable failure) {
                failures.add(failure);
            }
        });
    }

    @ParameterizedTest
    @EnumSource(MapSibling.class)
    void stressWithTheDefaultInitialLength(MapSibling sibling) throws Exception {
        runStress(sibling, SHRINKING);
    }

    @ParameterizedTest
    @EnumSource(MapSibling.class)
    void stressWithATinyInitialLengthSoThatLengthsRecurConstantly(MapSibling sibling) throws Exception {
        runStress(sibling, TableTuning.withTransferStride(
                TablePolicy.DEFAULT.withInitialTableLength(1).withShrinkOnClear(true), 1));
    }
}
