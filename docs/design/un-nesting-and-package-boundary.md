# Un-nesting and the package boundary

Up: [design](README.md).

The JDK's `ConcurrentHashMap` has 52 nested types. Every one is a standalone top-level class, with no
renames and no behaviour change, and the package, not the class, is the encapsulation boundary. The change was proven
mechanical by a token comparison: the only difference from the verbatim extraction is that `static` was removed 52
times.

## The rule

No member, static-nested, local or anonymous classes in refactored code. Anonymous classes become lambdas (when the type
is functional) or named top-level classes. The nesting was the original complaint behind the whole program: a developer
who wants one part, say the red-black tree bin, has to take the map with it and cannot see where the private state ends.

## What was un-nested

The 52 nested types, in the five groups they were moved in (each group a gated commit, with the TCK and Lincheck green
after each):

| Group | Types |
|-------|-------|
| 1. node family | `Node`, `TreeNode`, `TreeBin`, `ForwardingNode`, `ReservationNode` (the `TreeBin` lock code is the riskiest, so Lincheck ran in stress mode too) |
| 2. counters | `CounterCell`, `TableStack` |
| 3. traversal | `Traverser`, `BaseIterator`, `KeyIterator`, `ValueIterator`, `EntryIterator`, `KeySpliterator`, `ValueSpliterator`, `EntrySpliterator`, `MapEntry` |
| 4. views | `CollectionView`, `KeySetView`, `ValuesView`, `EntrySetView` |
| 5. bulk tasks | `BulkTask` and 31 task classes (`ForEach*`, `Search*`, `Reduce*`, `MapReduce*`) |

The un-nesting produced 54 files in one package. Most of them now sit below `chm.internal`; see
[package layout](package-layout.md). The node family has `ElementNode` between `HashNode` and
`KeyedNode`, and the core has no key type parameter (see [shared core by inheritance](shared-core-by-inheritance.md)).

## Consequences

1. **The package is the encapsulation boundary.** Members that nested classes reached privately became package-private
   (in the event, `ConcurrentHashMap`'s members were already package-private). Java has no friend packages, so a finer
   boundary needs a module descriptor, which the library has. Package-private access is also what lets a map-free set
   share node and bin code with the map.
2. **Public nested API becomes top-level.** `ConcurrentHashMap.KeySetView`, the only public nested type, became
   `ConcurrentHashMapKeySetView`. This is one import change for porters and is recorded as an intentional API-shape
   difference. It is the only rename.
3. **No new visibility beyond package-private**, except that one type.

## The proof

- **Token-multiset diff** against the verbatim extraction: the only removed token is `static` (52 times); additions are
  the licence header words, static imports, and `Map.Entry` imports.
- **`NoNestedClassesTest`** walks the compiled classes, loads each, and asserts `getDeclaredClasses().length == 0` and
  that it is not a member, local or anonymous class. Checkstyle has no clean rule for this. It failed with 53 offenders
  (52 nested types plus the outer class) before the un-nesting and passes after.
- The TCK, Lincheck and jcstress gates stay green on the un-nested code.
- Every un-nested file keeps the original licence header plus a one-line note saying it was un-nested from
  `java.util.concurrent.ConcurrentHashMap` at the pinned tag.

Checkstyle reports 2,156 violations on the un-nested package (see
[readability rules](../contributing/readability-rules.md)); the rewrite paid that debt down to zero.

## What this means for the code

- A new helper type is a top-level class too. `NoNestedClassesTest` stays green.
- Do not widen visibility to make an un-nesting compile without asking: package-private is the default, public needs a
  stated reason.
