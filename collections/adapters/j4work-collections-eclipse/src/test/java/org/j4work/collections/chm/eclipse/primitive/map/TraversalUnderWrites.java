package org.j4work.collections.chm.eclipse.primitive.map;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * One trial of writers against traversing threads on a map that starts empty. All threads wait on one latch and start
 * together. Each writer owns the keys of its residue modulo {@link #WRITERS}: in a growth pass it puts them in
 * ascending chunks of {@link #CHUNK} keys, then it makes {@link #CHURN_ROUNDS} churn rounds over them in the same
 * chunks (a key divisible by {@link #PERMANENT_STEP} is never removed and is put again with a new value; any other key
 * is removed and put again in alternation). After each chunk the writer waits until every family has completed at
 * least {@link #REQUIRED_TRAVERSALS} more traversals than when the chunk began, by spinning a bounded number of times;
 * when the bound is exhausted the trial fails naming the family that did not advance. A traversing thread traverses
 * continuously until the last writer is done.
 *
 * <p>What this guarantees: every chunk of writing, and so every growth of the table from its first size to the final
 * one, is overlapped by traversals of every family that run to completion, and the trial reports for each family how
 * many traversals completed and how many distinct counts of shown keys they saw, which the caller's check requires to
 * be large. What it does not guarantee: that a traversal is inside a particular bin transfer of a resize. The number of
 * threads and rounds are counts; no time limit is involved.
 */
public final class TraversalUnderWrites {

    /**
     * The trials the tests run, each on a new map.
     */
    public static final int TRIALS = 8;

    /**
     * The size of the written key range, large enough for the table to resize several times.
     */
    public static final int KEY_RANGE = 6000;

    /**
     * Keys divisible by this step are never removed.
     */
    public static final int PERMANENT_STEP = 3;

    private static final int WRITERS = 4;
    private static final int CHUNK = 50;
    private static final int CHURN_ROUNDS = 3;
    private static final int REQUIRED_TRAVERSALS = 2;
    private static final int MINIMUM_DISTINCT_COUNTS = 10;
    private static final long MAXIMUM_SPINS = 200_000_000L;
    private static final int YIELD_EVERY = 256;

    private final List<String> names = new ArrayList<>();
    private final List<Consumer<TraversalChecker>> traversals = new ArrayList<>();
    private final List<Set<Integer>> distinctCounts = new ArrayList<>();
    private final AtomicIntegerArray putKeys = new AtomicIntegerArray(KEY_RANGE);
    private final AtomicIntegerArray completed;
    private final AtomicIntegerArray chunksWritten = new AtomicIntegerArray(WRITERS);
    private final Queue<String> failures = new ConcurrentLinkedQueue<>();
    private final AtomicInteger activeWriters = new AtomicInteger(WRITERS);
    private final AtomicBoolean aborted = new AtomicBoolean();
    private final CountDownLatch start = new CountDownLatch(1);

    private TraversalUnderWrites(Map<String, Consumer<TraversalChecker>> families) {
        for (Map.Entry<String, Consumer<TraversalChecker>> family : families.entrySet()) {
            names.add(family.getKey());
            traversals.add(family.getValue());
            distinctCounts.add(new HashSet<>());
        }
        completed = new AtomicIntegerArray(names.size());
    }

    /**
     * Runs one trial and returns its failures, among them the failures of the evidence that the overlap happened:
     * empty when the trial held and overlapped.
     */
    public static List<String> run(
            EntryWriter put, IntConsumer remove, Map<String, Consumer<TraversalChecker>> families)
            throws InterruptedException {
        return new TraversalUnderWrites(families).execute(put, remove);
    }

    private List<String> execute(EntryWriter put, IntConsumer remove) throws InterruptedException {
        final List<Thread> threads = new ArrayList<>();
        for (int writer = 0; writer < WRITERS; writer++) {
            final int residue = writer;
            threads.add(new Thread(() -> write(residue, put, remove), "writer-" + writer));
        }
        for (int family = 0; family < names.size(); family++) {
            final int index = family;
            threads.add(new Thread(() -> traverse(index), "traversal-" + names.get(family)));
        }
        for (Thread thread : threads) {
            thread.start();
        }
        start.countDown();
        for (Thread thread : threads) {
            thread.join();
        }
        checkEvidence();
        return new ArrayList<>(failures);
    }

    private void checkEvidence() {
        int fewestChunks = Integer.MAX_VALUE;
        for (int writer = 0; writer < WRITERS; writer++) {
            fewestChunks = Math.min(fewestChunks, chunksWritten.get(writer));
        }
        for (int family = 0; family < names.size(); family++) {
            if (completed.get(family) < REQUIRED_TRAVERSALS * fewestChunks) {
                failures.add("family " + names.get(family) + " completed only " + completed.get(family)
                        + " traversals for " + fewestChunks + " chunks of writing");
            }
            if (distinctCounts.get(family).size() < MINIMUM_DISTINCT_COUNTS) {
                failures.add("family " + names.get(family) + " saw only " + distinctCounts.get(family).size()
                        + " distinct counts of keys while the map grew");
            }
        }
    }

    private void write(int residue, EntryWriter put, IntConsumer remove) {
        try {
            awaitStart();
            for (int round = 0; round <= CHURN_ROUNDS && !aborted.get(); round++) {
                writeRound(residue, round, put, remove);
            }
        } catch (RuntimeException failure) {
            failures.add("writer " + residue + " threw " + failure);
            aborted.set(true);
        } finally {
            activeWriters.decrementAndGet();
        }
    }

    private void awaitStart() {
        try {
            start.await();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted before the start", interrupted);
        }
    }

    private void writeRound(int residue, int round, EntryWriter put, IntConsumer remove) {
        for (int first = residue; first < KEY_RANGE && !aborted.get(); first += CHUNK * WRITERS) {
            final int[] baseline = new int[names.size()];
            for (int family = 0; family < baseline.length; family++) {
                baseline[family] = completed.get(family);
            }
            for (int index = 0; index < CHUNK && first + index * WRITERS < KEY_RANGE; index++) {
                writeKey(round, first + index * WRITERS, put, remove);
            }
            chunksWritten.incrementAndGet(residue);
            awaitProgress(baseline);
        }
    }

    private void writeKey(int round, int key, EntryWriter put, IntConsumer remove) {
        if (key % PERMANENT_STEP == 0) {
            put.put(key, round == 0 ? key : key + TraversalChecker.UPDATED_OFFSET);
            putKeys.set(key, 1);
        } else if (round == 0 || (round + key) % 2 == 0) {
            put.put(key, key);
        } else {
            remove.accept(key);
        }
    }

    private void awaitProgress(int[] baseline) {
        for (int family = 0; family < baseline.length; family++) {
            long spins = 0;
            while (completed.get(family) < baseline[family] + REQUIRED_TRAVERSALS) {
                if (aborted.get()) {
                    return;
                }
                spins++;
                if (spins > MAXIMUM_SPINS) {
                    failures.add("family " + names.get(family) + " did not advance");
                    aborted.set(true);
                    return;
                }
                Thread.onSpinWait();
                if (spins % YIELD_EVERY == 0) {
                    Thread.yield();
                }
            }
        }
    }

    private void traverse(int family) {
        awaitStart();
        int round = 0;
        while (activeWriters.get() > 0) {
            final boolean[] mustSee = new boolean[KEY_RANGE];
            for (int key = 0; key < KEY_RANGE; key += PERMANENT_STEP) {
                mustSee[key] = putKeys.get(key) == 1;
            }
            final TraversalChecker checker = new TraversalChecker(names.get(family), round, mustSee, failures);
            try {
                traversals.get(family).accept(checker);
                checker.finish();
            } catch (RuntimeException failure) {
                checker.failed(failure);
            }
            distinctCounts.get(family).add(checker.shownCount());
            completed.incrementAndGet(family);
            round++;
        }
    }
}
