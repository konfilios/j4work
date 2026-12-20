# Local modifications

`src/main/java/org/j4work/collections/reference/chm/ConcurrentHashMap.java` is the upstream file
(`upstream/ConcurrentHashMap.java`, tag `jdk-21.0.12.1+1`, see `UPSTREAM.md`) with the minimum edits needed
to compile and run outside `java.base`. Every edit is marked `// J4WORK-LOCAL-MODIFICATION: <name>` and listed here;
`bin/diff-upstream.sh` of this module prints the full diff (package and import lines ignored) and fails if any hunk
has no marker. Everything else, including Javadoc and implementation comments, is byte-identical to upstream.
Some upstream comments still mention `jdk.internal.misc.Unsafe`; they describe the original design and are
deliberately left untouched.

## What the upstream file needs from outside `java.util.concurrent`

| Dependency | Where | Handled by |
|------------|-------|------------|
| `jdk.internal.misc.Unsafe` | table access, CAS on 5 fields of the map, 2 of `TreeBin`, 1 of `CounterCell` | `varhandle-table`, `varhandle-field`, `varhandle-mechanics` |
| `@jdk.internal.vm.annotation.Contended` | `CounterCell` | `contended-padding` |
| package-private `ThreadLocalRandom.getProbe/advanceProbe/localInit` | `addCount`, `fullAddCount` | `counter-probe` |
| `ObjectStreamField`, `Segment`, pre-JDK8 serial form | `serialPersistentFields`, `writeObject`, `readObject` | `serial-form` |
| package-private `Helpers.mapEntryToString` | `Node.toString`, `MapEntry.toString` | `map-entry-to-string` |
| `jdk.internal.access.SharedSecrets` | not used by this tag (none to remove) | n/a |

Nothing else: the file compiles against the public API once the above are replaced
(`ConcurrentMap`, `CountedCompleter`, `ForkJoinPool` are only imported, since the file no longer lives in
`java.util.concurrent`).

## varhandle-table

Unsafe array access by computed offset becomes `MethodHandles.arrayElementVarHandle(Node[].class)`, with the
same access modes.

| Before | After |
|--------|-------|
| `U.getReferenceAcquire(tab, ((long)i << ASHIFT) + ABASE)` | `TABLE.getAcquire(tab, i)` |
| `U.compareAndSetReference(tab, ((long)i << ASHIFT) + ABASE, c, v)` | `TABLE.compareAndSet(tab, i, c, v)` |
| `U.putReferenceRelease(tab, ((long)i << ASHIFT) + ABASE, v)` | `TABLE.setRelease(tab, i, v)` |

Rationale: the only public API with these exact memory-ordering modes. `ABASE`/`ASHIFT` and their
power-of-two check disappear, because the VarHandle does the index scaling.

## varhandle-field

Unsafe CAS on a field offset becomes `VarHandle.compareAndSet` on a handle for that field. The access mode is
unchanged (both are volatile-semantics CAS); `U.getAndAddInt` becomes `getAndAdd`.

| Before | After |
|--------|-------|
| `U.compareAndSetInt(this, SIZECTL, a, b)` | `SIZECTL.compareAndSet(this, a, b)` |
| `U.compareAndSetInt(this, TRANSFERINDEX, a, b)` | `TRANSFERINDEX.compareAndSet(this, a, b)` |
| `U.compareAndSetInt(this, CELLSBUSY, a, b)` | `CELLSBUSY.compareAndSet(this, a, b)` |
| `U.compareAndSetLong(this, BASECOUNT, a, b)` | `BASECOUNT.compareAndSet(this, a, b)` |
| `U.compareAndSetLong(c, CELLVALUE, a, b)` | `CELLVALUE.compareAndSet(c, a, b)` |
| `U.compareAndSetInt(this, LOCKSTATE, a, b)` | `LOCKSTATE.compareAndSet(this, a, b)` |
| `U.compareAndSetReference(this, WAITERTHREAD, a, b)` | `WAITERTHREAD.compareAndSet(this, a, b)`; a `null` argument is written `(Thread) null` |
| `U.getAndAddInt(this, LOCKSTATE, -READER)` | `(int) LOCKSTATE.getAndAdd(this, -READER)` |

Rationale: VarHandle calls are signature-polymorphic; every argument and the result are given their exact
static types (`(Thread) null` instead of a bare `null`, the `(int)` cast) so each call site is
`invokeExact`-shaped and the JIT folds it like the Unsafe call.

## varhandle-mechanics

`U.objectFieldOffset(...)` constants become `VarHandle` constants obtained from
`MethodHandles.lookup().findVarHandle(...)`, one static initialiser in `ConcurrentHashMap`
(`SIZECTL`, `TRANSFERINDEX`, `BASECOUNT`, `CELLSBUSY`, `CELLVALUE`, and `TABLE`) and one in `TreeBin`
(`LOCKSTATE`, `WAITERTHREAD`). `Unsafe.getUnsafe()`, `ABASE` and `ASHIFT` are removed. The rest of the
static initialiser (eager class loading of `LockSupport` and `ReservationNode`) is unchanged.

## contended-padding

`@jdk.internal.vm.annotation.Contended` on `CounterCell` is replaced by explicit cache-line padding.

| Before | After |
|--------|-------|
| `@Contended static final class CounterCell { volatile long value; ... }` | `abstract static class CounterCellPrePad { long p0..p7; }`, `abstract static class CounterCellValue extends CounterCellPrePad { volatile long value; }`, `static final class CounterCell extends CounterCellValue { long q0..q7; ... }` |

Rationale: the annotation's only effect is to pad the object onto its own cache lines, and outside `java.base`
the JVM ignores it (unless run with `-XX:-RestrictContended`). Removing it would therefore *lose* upstream
behaviour, not preserve it. The padding restores it: 8 `long`s (64 bytes) before and 8 after `value`. The
fields are spread over a class hierarchy because the JVM lays out superclass fields first and may reorder
fields within one class, so the hierarchy is what guarantees `value` stays in the middle. This is the
pre-`@Contended` `Striped64` / JCTools idiom. `CounterCellLayoutTest` checks the layout with JOL (instance size
at least 128 bytes, `value` outside the first and last 64 bytes), so the padding cannot rot silently.

Evidence that it matters (JMH `putNew`, 4 threads, ns/op, two interleaved rounds on a loaded host, scratch
variants of the extracted class):

| Variant | round 1 | round 2 |
|---------|---------|---------|
| JDK `ConcurrentHashMap` | 338 | 341 |
| extracted, no padding (annotation just removed) | 411 | 483 |
| extracted, padded | 351 | 378 |

A variant that also replaced `CounterProbe`'s `ThreadLocal` with a cheaper thread hash was no faster (466/479),
so the probe is not the cause and was not kept.

## counter-probe

`ThreadLocalRandom.getProbe()`, `advanceProbe(int)` and `localInit()` are package-private in
`java.util.concurrent` (the probe lives in a field of `Thread`). They are replaced one-for-one by the
package-private `CounterProbe`: a per-thread `int` in a `ThreadLocal<int[]>`, `0` until `localInit()` gives
it a non-zero random value (`ThreadLocalRandom.current().nextInt()`, `0` mapped to `1`), and the JDK's
xorshift (`p ^= p << 13; p ^= p >>> 17; p ^= p << 5`) in `advanceProbe`. Rationale: the counter cell selection
algorithm only needs a stable, per-thread, rehashable non-zero hash. A `ThreadLocal` lookup is slower than
the JDK's field read; it is on the contended path only (`addCount` consults the probe only when counter cells exist or
the `baseCount` CAS failed).

## serial-form

Upstream serialises the pre-JDK8 shape: `serialPersistentFields` (`segments`, `segmentMask`, `segmentShift`),
a `Segment[]` of 16 locks written through `putFields`. That needs the stripped-down `Segment` class, kept only
for stream compatibility with JDK 7. This class has no JDK 7 streams to be compatible with, so:

* `serialPersistentFields` and `Segment` are removed;
* `writeObject` writes the default fields (none are non-transient), then the mapping count as a `long`, then
  each key and value, then a `null, null` terminator;
* `readObject` reads the default fields, reads and range-checks the count, and then runs the unchanged
  upstream reconstruction loop, which stops at the `null, null` terminator and builds the table from what it read;
* the `@serialData` Javadoc names the new form.

The form is not stream-compatible with `java.util.concurrent.ConcurrentHashMap` (different class name, different
layout); it only round-trips with itself.

## map-entry-to-string

`java.util.concurrent.Helpers.mapEntryToString(key, val)` is package-private. Its own Javadoc says it is the
"optimized form of: key + "=" + val", and the public expression has identical behaviour (a `null` operand or a
`toString()` that returns `null` both print `null`: JLS 5.1.11). Both call sites (`Node.toString`,
`MapEntry.toString`) become `key + "=" + val`. `ConcurrentHashMapLocalModificationsTest` checks the null cases.
