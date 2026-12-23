# Reference oracle and local modifications

Up: [design](README.md).

We keep a verbatim copy of the JDK 21 `ConcurrentHashMap`, changed only where it cannot compile outside `java.base`, and
never refactor it. It is the reference oracle: the readable rewrite is tested against it, benchmarked against it, and
compared to it byte for byte on memory footprint. Every edit to the copy is a marked "local modification" listed in one
file. There are seven kinds of local modification and 26 marked hunks.

## Where it lives

Module `j4work-collections-chm-reference`, package `org.j4work.collections.reference.chm`, GPLv2 with the Classpath
Exception. It contains:

- the extracted class (benchmark and test arm `extracted`);
- `upstream/`, a pristine copy of the original files, with a sha256 for each;
- [`UPSTREAM.md`](../../collections/reference/j4work-collections-chm-reference/UPSTREAM.md), the provenance: repository, tag,
  commit, fetch date, hashes;
- [`LOCAL-MODIFICATIONS.md`](../../collections/reference/j4work-collections-chm-reference/LOCAL-MODIFICATIONS.md), the list of
  every local modification with before and after;
- the module's own script `collections/reference/j4work-collections-chm-reference/bin/diff-upstream.sh`,
  which prints the diff against `upstream/` (package and import lines ignored) and fails if any hunk has no
  `J4WORK-LOCAL-MODIFICATION` marker.

The tag is `jdk-21.0.12.1+1` of the `jdk21u` repository, chosen because it is the build of the JDK this project is
verified on. Reference extractions of other structures go under `...collections.reference.<structure>`.

The upstream file was written by Doug Lea with assistance from members of the JCP JSR-166 Expert Group, and every
file derived from it, the readable rewrite included, carries the upstream notice after the Oracle licence block.

## The three arms

| Arm | Class | Role |
|-----|-------|------|
| `jdk` | `java.util.concurrent.ConcurrentHashMap` | the JDK's own class: the performance and behaviour reference |
| `extracted` | `...collections.reference.chm.ConcurrentHashMap` | the verbatim extraction: the permanent oracle, never edited |
| `j4work` | `...collections.chm.readable.ObjectObjectConcurrentHashMap` (module `j4work-collections-chm-readable`) | the readable rewrite, the code we change |

The JSR166 TCK port, the Lincheck tests and the JMH benchmarks are generated or parameterised over these arms, so one
test source runs against all three. The generated test arms are checked in, one directory per arm (for example
`collections/core/j4work-collections/src/test/generated/tck/jdk`), and a gate keeps them equal to what the generator
renders. Differential testing against the oracle is a stronger check than the TCK alone. See
[gates](../contributing/gates.md).

On a quiet host the extraction is within 0.97 to 1.04 of the JDK class, and the readable rewrite costs nothing
measurable against the extraction: every cell is 0.77 to 1.04, and `computeIfAbsentHit` is 20 to 23 per cent faster
(see [map on a quiet host](../measurements/experiments/results-2026-11-06-chm.md)). The rewrite depends on the reference
module in test scope only. A fourth class, `...collections.chm.generic.map.ViewlessConcurrentHashMap`, is the sibling
that builds its views per call; it has a generated test arm of its own, `viewless`, beside the other three, and is held
to the same TCK.

## The seven kinds of local modification

The upstream file needs a handful of things from outside `java.util.concurrent`. Each is replaced by the smallest public
equivalent and marked `// J4WORK-LOCAL-MODIFICATION: <name>`.

| Local modification | What upstream used | What we use | Notes |
|------|--------------------|-------------|-------|
| `varhandle-table` | `Unsafe` array access by computed offset | `MethodHandles.arrayElementVarHandle(Node[].class)`, same access modes (acquire read, release write, CAS) | the offset and shift constants disappear |
| `varhandle-field` | `Unsafe` CAS on field offsets (5 fields of the map, 2 of `TreeBin`, 1 of `CounterCell`) | `VarHandle.compareAndSet`, same volatile semantics | arguments get exact static types, such as `(Thread) null`, so each call site is `invokeExact`-shaped and folds like the original |
| `varhandle-mechanics` | `Unsafe.objectFieldOffset` constants | `VarHandle` constants from `MethodHandles.lookup().findVarHandle` | one static initialiser in the map and one in `TreeBin` |
| `contended-padding` | `@jdk.internal.vm.annotation.Contended` on `CounterCell` | explicit padding fields across a class hierarchy, with a JOL layout test | see below |
| `counter-probe` | package-private `ThreadLocalRandom` probe methods | a package-private `CounterProbe`: a per-thread non-zero int in a `ThreadLocal`, same xorshift advance | on the contended path only |
| `serial-form` | pre-JDK 8 `Segment[]` serial form | a plain form: count, key/value pairs, null terminator | not stream-compatible with the JDK class |
| `map-entry-to-string` | package-private `Helpers.mapEntryToString` | `key + "=" + val` | identical behaviour, including nulls |

`jdk.internal.access.SharedSecrets` is not used by this tag, so there was nothing to remove.

### Why losing `@Contended` cost 28 %

Outside `java.base` the JVM ignores `@Contended` unless run with `-XX:-RestrictContended`, so simply deleting the
annotation loses upstream behaviour. In an interleaved A/B on a loaded host (`putNew`, 4 threads, ns/op), the JDK class
ran 338 and 341, the extraction without padding 411 and 483, and the extraction with explicit padding 351 and 378. The
unpadded copy was therefore about 1.28 times slower than the JDK on that cell, and padding restored near parity. A
variant that also replaced the thread-local probe with a cheaper thread hash was no faster (466 and 479), so the probe
was not the cause. The padding is spread over a three-class hierarchy because the JVM lays out superclass fields first
and may reorder fields within one class; a JOL test checks that `value` stays in the middle, with a negative control, so
the padding cannot rot silently.

### Why the serial form was dropped

Upstream writes the pre-JDK 8 shape: a `Segment[]` of 16 locks written through `putFields`, kept only for stream
compatibility with JDK 7. Our class is a different class with no such streams to be compatible with, so keeping
`Segment` would mean carrying a dead class for a compatibility nobody needs. The plain form round-trips with itself
only.

## Provenance and the upstream-watch procedure

`UPSTREAM.md` holds the tag, commit, fetch date and the sha256 of every upstream file, including the TCK files the test
port is derived from. The CHM algorithm has been essentially stable since JDK 8 (2014), so tracking upstream is
deliberately manual:

1. Per JDK release, diff `ConcurrentHashMap.java` between the pinned tag and the new tag.
2. Triage each hunk: documentation, performance tuning, or semantic change.
3. Port the semantic ones by hand into the rewrite, with a test for each.
4. Record the new tag and hashes in `UPSTREAM.md`.

This takes a few hours per release. The earlier plan to generate the rewrite mechanically from the JDK source was
dropped because a generator over an unreadable monolith produces unreadable output.

## What this means for the code

- Never edit `j4work-collections-chm-reference`. A behaviour question is answered by running the oracle: when a lint or
  a refactor and the oracle disagree, the oracle wins.
- A new local modification needs a marker, an entry in `LOCAL-MODIFICATIONS.md` and a test; the module's script
  `collections/reference/j4work-collections-chm-reference/bin/diff-upstream.sh` must stay clean.
- Anything that `@Contended` would have done in JDK-derived code outside `java.base` must be done explicitly.
