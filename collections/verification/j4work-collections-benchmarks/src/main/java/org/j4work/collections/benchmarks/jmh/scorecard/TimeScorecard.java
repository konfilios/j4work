package org.j4work.collections.benchmarks.jmh.scorecard;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.benchmarks.cli.timescorecard.segment.TimeSegmentRun;
import org.j4work.collections.measurement.format.SizeClass;
import org.j4work.collections.measurement.format.TimedOperation;
import org.j4work.collections.measurement.format.ValueKind;
import org.j4work.collections.benchmarks.subject.Keys;
import org.j4work.collections.benchmarks.subject.Row;
import org.j4work.collections.benchmarks.subject.RowCatalog;
import org.j4work.collections.benchmarks.subject.TimeInputData;
import org.j4work.collections.benchmarks.subject.TimedContainer;
import org.j4work.collections.benchmarks.subject.TimedContainers;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

/**
 * The time scorecard (dimension group B of docs/measurements/scorecard/dimensions.md): one benchmark method per
 * {@link TimedOperation}, over an {@code impl} (a row key of the space scorecard, so the same implementations), a
 * {@code sizeClass} (an upper edge of the size classes; the container holds that many entries) and a {@code keyKind}.
 * {@link TimeSegmentRun} enumerates the cells; this class is only the measured code.
 *
 * <p>Lookups are written in the dependent shape (the next key depends on the previous result), as the gated figure of
 * {@code ChmBenchmark}: the key of a step is read from a pre-computed array at the chain's index, and the index of the
 * next step is computed from the answer of this one, so a row is the latency of one operation and no random generator
 * runs in the measured path. A map hit answers the slot its value names, which gives a data dependence; a miss and a
 * set answer a null or a boolean, which is a control dependence only (see docs/measurements/method.md). The
 * absent keys are a second set that equals no present key. Every mutating operation leaves the container as it found
 * it: a pair (add then remove, remove then add back) or a replacement by an equal value, so the size never drifts.
 * {@link #chainOnly} is the same loop without the container, the floor of the harness.
 *
 * <p>{@link #growFromEmpty} builds the whole container from nothing with the row's own builder, so the score is
 * nanoseconds per build of {@code sizeClass} entries, including allocation and every resize; a page divides by the
 * count. {@link #iterateKeys} and its siblings walk the whole container and are scored the same way. {@link #size} and
 * {@link #isEmpty} read one of two equal containers picked by the chain, so the call is not hoisted out of the loop.
 * Dimensions B14, B16, B17 and B19 are not covered.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Fork(1)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
public class TimeScorecard {

    /**
     * One write in this many of the mixed operation, decided by the low bits of the chain index (no generator).
     */
    private static final int WRITE_EVERY = 16;

    /**
     * Row key of the space scorecard: the implementation label, a space and the name.
     */
    @Param({"JDK HashMap"})
    public String impl;

    /**
     * Size class name; the container holds that class's fill level.
     */
    @Param({"TINY"})
    public String sizeClass;

    /**
     * Key kind name.
     */
    @Param({"OBJECT"})
    public String keyKind;

    /**
     * Value kind name; {@code OBJECT} for every shape with object values, as in every recorded cell.
     */
    @Param({"OBJECT"})
    public String valueKind;

    private Function<Keys, Object> builder;
    private TimedContainer container;
    private boolean map;
    private Keys present;
    private Keys absent;
    private int population;
    /**
     * Two equal containers; the receiver of size and isEmpty is picked by the chain, so the call cannot be hoisted.
     */
    private TimedContainer[] receivers;
    /**
     * A snapshot taken once, for the rows that have one; null for the others.
     */
    private Object heldSnapshot;

    @Setup
    public void setUp() {
        final Row row = RowCatalog.byKey(impl);
        final KeyKind kind = KeyKind.valueOf(keyKind);
        population = SizeClass.valueOf(sizeClass).fillLevel();
        final TimeInputData inputData = TimeInputData.of(row, kind, population, ValueKind.valueOf(valueKind));
        present = inputData.present();
        absent = inputData.absent();
        builder = row.builder();
        container = TimedContainers.build(row, present);
        map = container.isMap();
        receivers = new TimedContainer[] {container, TimedContainers.build(row, present)};
        heldSnapshot = container.supportsSnapshot() ? container.snapshot() : null;
    }

    /**
     * B1 (maps): the value of a present key.
     */
    @Benchmark
    public int getHit(ScorecardChain chain) {
        final int found = container.get(present, chain.index);
        chain.advance(found - chain.index);
        return found;
    }

    /**
     * B2 (maps): the value of an absent key.
     */
    @Benchmark
    public int getMiss(ScorecardChain chain) {
        final int found = container.get(absent, chain.index);
        chain.advance(found == TimedContainer.ABSENT ? 0 : 1);
        return found;
    }

    /**
     * B1: lookup of a present key.
     */
    @Benchmark
    public boolean containsHit(ScorecardChain chain) {
        final boolean found = container.contains(present, chain.index);
        chain.advance(found ? 0 : 1);
        return found;
    }

    /**
     * B2: lookup of an absent key.
     */
    @Benchmark
    public boolean containsMiss(ScorecardChain chain) {
        final boolean found = container.contains(absent, chain.index);
        chain.advance(found ? 1 : 0);
        return found;
    }

    /**
     * B3 and B5: insert an absent key and remove it again, so the container keeps its size. One pair, one score.
     */
    @Benchmark
    public boolean putNewChurn(ScorecardChain chain) {
        final boolean removed = container.putAndRemove(absent, chain.laneSlot());
        chain.advance(removed ? 0 : 1);
        return removed;
    }

    /**
     * B4 (maps): replace the value of a present key by an equal one.
     */
    @Benchmark
    public int putExisting(ScorecardChain chain) {
        final int previous = container.putExisting(present, chain.index);
        chain.advance(previous - chain.index);
        return previous;
    }

    /**
     * B3 and B14: build the whole container from nothing; nanoseconds per build, resizes included.
     */
    @Benchmark
    public Object growFromEmpty() {
        return builder.apply(present);
    }

    /**
     * C9: nine lookups of present keys and one write of an existing key in every sixteen steps.
     */
    @Benchmark
    public int mixed90To10(ScorecardChain chain) {
        final int slot = chain.index;
        final int outcome;
        if ((slot & (WRITE_EVERY - 1)) == 0) {
            outcome = container.putExisting(present, slot) - slot;
        } else if (map) {
            outcome = container.get(present, slot) - slot;
        } else {
            outcome = container.contains(present, slot) ? 0 : 1;
        }
        chain.advance(outcome);
        return outcome;
    }

    /**
     * B5: remove a present key and add it back; at several threads each takes only its own lane of keys.
     */
    @Benchmark
    public boolean removeReAdd(ScorecardChain chain) {
        final boolean removed = container.removeAndReAdd(present, chain.laneSlot());
        chain.advance(removed ? 0 : 1);
        return removed;
    }

    /**
     * B6: remove an absent key.
     */
    @Benchmark
    public boolean removeMissing(ScorecardChain chain) {
        final boolean removed = container.remove(absent, chain.index);
        chain.advance(removed ? 1 : 0);
        return removed;
    }

    /**
     * B7 (maps): atomic read-modify-write on a present key, the putIfAbsent form.
     */
    @Benchmark
    public int putIfAbsentHit(ScorecardChain chain) {
        final int existing = container.putIfAbsent(present, chain.index);
        chain.advance(existing - chain.index);
        return existing;
    }

    /**
     * B7 (maps): atomic read-modify-write on a present key, the merge form.
     */
    @Benchmark
    public int mergeHit(ScorecardChain chain) {
        final int merged = container.merge(present, chain.index);
        chain.advance(merged - chain.index);
        return merged;
    }

    /**
     * B8 (maps): compare-and-set form of replace on a present key.
     */
    @Benchmark
    public boolean replaceCas(ScorecardChain chain) {
        final boolean replaced = container.replaceIfEqual(present, chain.index);
        chain.advance(replaced ? 0 : 1);
        return replaced;
    }

    /**
     * B11: clear and refill, so the next invocation clears a full container again.
     */
    @Benchmark
    public int clearRefill() {
        return container.clearAndRefill(present);
    }

    /**
     * B9: element count, read from the container the chain picks, so the call cannot be hoisted out of the loop.
     */
    @Benchmark
    public int size(ScorecardChain chain) {
        final int count = receivers[chain.index & 1].size();
        chain.advance(count - population);
        return count;
    }

    /**
     * B10: emptiness test, on the container the chain picks.
     */
    @Benchmark
    public boolean isEmpty(ScorecardChain chain) {
        final boolean empty = receivers[chain.index & 1].isEmpty();
        chain.advance(empty ? 1 : 0);
        return empty;
    }

    /**
     * B12: iteration over the keys, or the elements of a set; the score is one whole walk.
     */
    @Benchmark
    public int iterateKeys() {
        return container.iterateKeys();
    }

    /**
     * B13 (maps): iteration over the entries.
     */
    @Benchmark
    public int iterateEntries() {
        return container.iterateEntries();
    }

    /**
     * B13 (maps): iteration over the values.
     */
    @Benchmark
    public int iterateValues() {
        return container.iterateValues();
    }

    /**
     * B18 (rows with an O(1) snapshot): take a read-only snapshot of the container.
     */
    @Benchmark
    public Object snapshot() {
        return container.snapshot();
    }

    /**
     * B18 (rows with an O(1) snapshot): walk every entry of a snapshot taken in set-up; one whole walk.
     */
    @Benchmark
    public int snapshotIterate() {
        return container.iterateSnapshot(heldSnapshot);
    }

    /**
     * The floor of the harness: the chain, the key array and the value read, with no container call.
     */
    @Benchmark
    public int chainOnly(ScorecardChain chain) {
        final int slot = Keys.slotOfValue(present.value(chain.index));
        chain.advance(slot - chain.index);
        return slot;
    }
}
