# Mission and principles

Up: [design](README.md).

j4work-collections exists to make the JDK's concurrent data structures readable, verifiable and recomposable by a
competent developer, without giving up their guarantees or their speed. The product is not a faster map. It is the same
map in code that someone can read cold, check with the gates we ship, and rebuild into a different structure with
different trade-offs. This page states the mission and the five principles every other page follows.

## Why

The JDK's concurrent collections are correct and fast, but they are written in a dialect that only their authors and a
few maintainers can read or change. `ConcurrentHashMap` is one file of about 6,000 lines. Resize, treeification, the CAS
protocol, views, iterators and bulk tasks are interleaved in it, nodes hide their kind in the sign bit of a hash, and
about 50 nested classes share private state. For an average, or even a better-than-average, developer this is close to
impossible to follow, and so impossible to reuse in a different shape. We call the opposite of that "democratisation":
the structure should be something you can follow, understand, and take parts of.

One gap motivates the work: concurrent primitive collections. fastutil and Eclipse Collections have every primitive map,
none of them concurrent. JCTools has exactly `NonBlockingHashMapLong` (long to object) and `NonBlockingSetInt`. The JDK
has only the boxed `ConcurrentHashMap`, and its set is a map with a dummy value.

## The five principles

1. **Kit of parts, not a monolith with nicer names.** Each concern is a standalone unit whose Javadoc states the
   invariant it upholds and the trade-off it embodies: table access, bin strategies (a tree bin is one option), resize
   protocol, counter cells, views and iterators, bulk tasks. A developer composes a different structure (no
   treeification, a map-free set, primitive keys) from the same parts. The first such recomposition is
   `ObjectConcurrentHashSet`, see [shared core by inheritance](shared-core-by-inheritance.md).
2. **Every part documents its trade-off in one fixed shape.** A short section in each class Javadoc with the same
   headings: read path, write path, memory, ordering, iteration consistency, `size()`, resize behaviour (write "n/a"
   where a heading does not apply). Alternatives are then compared under identical headings. See rule 17 in
   [readability rules](../contributing/readability-rules.md).
3. **Comprehension is a gate.** After each readability pass a fresh model with no context is handed one class and asked
   three things: what does it do, what does it guarantee under concurrency, what breaks if a named line is removed. A
   wrong or vague answer means the class is not done. It is a cheap proxy for the better-than-average developer, and it
   fails for the right reasons: hidden invariants and vague names.
4. **Invariants live at their point of use.** The upstream header essay is excellent and rarely read, because it sits
   thousands of lines from the code it explains. We keep it as the overview and restate each invariant as a one-line
   comment next to the code that depends on it.
5. **Correctness is demonstrated, not asserted.** Ported JSR166 TCK, Lincheck, jcstress and JMH parity ship with the
   code, and every structure has a recorded negative control showing the gates can fail. See [gates](../contributing/gates.md).

A sixth working rule sits beside these: the analysis ships with the code. Every design decision, rule, gate, benchmark
method and result, and every finding lives as markdown under `docs/`, and a change that alters any of them updates the
matching page in the same commit. See the [index](../README.md).

## Constraints that shape everything else

- Baseline Java 17 for the library modules, `VarHandle` only; no `sun.misc.Unsafe` (its memory-access methods are
  being removed). Records and sealed classes set the floor at 17 and the code uses no later API; the build compiles
  the library modules with `--release 17`. The build, the tools and the measurements run on JDK 21. The tests of the
  library modules that have tests (core, function and chm) run twice in every build, on JDK 21 and on a Java 17
  runtime.
- The core has no third-party interface dependencies; interop is adapters, never core.
- Every claim carries a number: footprint via JOL, throughput via JMH, correctness via the TCK, Lincheck and jcstress.
- Modules are named `j4work-collections-<name>`; directory, artifact id and name are always the same.
- Licence is a module property: clean-room modules are Apache 2, the OpenJDK-derived modules
  (`j4work-collections-chm-reference`, `j4work-collections-chm-readable`, `j4work-collections`) are GPLv2 with the
  Classpath Exception and stay in their own modules so the two never mix.
- A structure is proven and released standalone before any upstream contribution is attempted, so attribution is
  anchored regardless of the maintainer's answer.

## What this means for the code

- Any class that cannot be explained in the three comprehension questions is unfinished, whatever the tests say.
- Any new part carries its Javadoc trade-off block and its invariants before it is merged.
- No performance claim without a result page under [benchmarks](../measurements/method.md); no correctness claim without
  the gates in [gates](../contributing/gates.md).
