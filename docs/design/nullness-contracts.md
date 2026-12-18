# Nullness contracts

Up: [design](README.md).

j4work-collections declares nullness with JSpecify annotations, non-null by default, and enforces it at compile time
with NullAway. A reader can tell from the signature whether `null` may appear, and the build fails if the code
disagrees.

## The decision

- **Annotation set: JSpecify 1.0.1** (`@Nullable`, `@NonNull`, `@NullMarked`, `@NullUnmarked`; 1.0.0 was the first
  stable release, July 2024, and 1.0.1 changes no semantics): the tool-independent set the ecosystem has converged on.
- **Language-level null markers are not an option.** The JDK's own proposal for null-restricted types (a JEP draft,
  "Null-Restricted and Nullable Types") is still a draft, so it cannot be used on Java 21. When it ships, the
  annotations map onto it.
- **Checker: NullAway 0.14.3**, an Error Prone plugin, in JSpecify mode, at error level. It runs in the same compile as
  the other Error Prone checks.
- **Non-null by default.** `@NullMarked` on the module descriptor of `j4work-collections` makes every type use
  non-null unless annotated. Only genuine nullables carry `@Nullable`.
- **`@NonNull` is forbidden in j4work-collections code.** It exists to override an unmarked context, and there is none.
- **Zero suppressions.** No `@SuppressWarnings("NullAway")`, no `Objects.requireNonNull` to quiet the tool, and no
  per-site opt-out. A report is fixed by a guard clause that states the invariant (see rule 5 in
  [readability rules](../contributing/readability-rules.md)), by capturing a volatile into a final local once, or by changing a
  signature to say what is true. A genuine false positive would be handled by one line of build policy with its
  rationale, never at the site; there is none.

## The build configuration

In the parent POM, inside the one `-Xplugin:ErrorProne` argument:

```
-Xep:NullAway:ERROR -XepOpt:NullAway:OnlyNullMarked=true -XepOpt:NullAway:JSpecifyMode=true
```

`OnlyNullMarked` makes NullAway check only code that is `@NullMarked`, so `j4work-collections-chm-reference` (the verbatim JDK
copy, un-annotated by design), the tests and the generated TCK sources are never touched. `JSpecifyMode` is what makes
NullAway read type-use annotations and array and generic nullness. On JDK 21 it needs
`-XDaddTypeAnnotationsToSymbol=true`, which the build already passes.

## Retention and cost

JSpecify declares `@Nullable` as `@Target(TYPE_USE) @Retention(RUNTIME)` and `@NullMarked` as `@Retention(RUNTIME)` too.
They end up in the class files as annotations and do nothing at run time: no bytecode instruction changes, no
reflection, no allocation. The dependency `org.jspecify:jspecify` (module `org.jspecify`) is
`requires static transitive` in the module descriptor, and an ordinary compile dependency in the POM so that a
consumer's own checker can read the annotations.

## Where `@Nullable` appears, and why

- **Map results.** `get`, `put`, `putIfAbsent`, `remove`, `replace`, `compute`, `computeIfAbsent`, `computeIfPresent`
  and `merge` return `@Nullable V`: `null` means no mapping (or, for the compute family, that the function removed it).
  The Javadoc already said so. `getOrDefault` takes a `@Nullable` default and so returns `@Nullable V`.
  `ConcurrentHashMapKeySetView.getMappedValue` is `@Nullable`: it is null for a plain key set.
- **The remapping functions of the core map.** `ViewlessConcurrentHashMap` implements `ConcurrentMap`, so `compute`,
  `computeIfPresent` and `merge` keep the JDK's parameter types, wildcards included: `? super V` cannot become an
  invariant `@Nullable V`, because that is a different signature, not an override. Nullness is stated through the type
  arguments, which do not affect overriding: the result is `? extends @Nullable V` on all three (`null` removes the
  mapping, as the Javadoc says in the JDK's words), and on `compute` alone the old value is `? super @Nullable V` (it is
  null for an absent key); `computeIfPresent` and `merge` never pass null and keep `? super V`. The step on `compute`
  was accepted by NullAway 0.14.3, with the caveat that it enforces neither side: a lambda that returns null, and one
  that dereferences the old value of `compute` without a test, both compiled on the unannotated signature and still
  compile, so for the core map these annotations are the written contract, not a compile gap that was closed. The
  primitive object-valued maps take the JDK's wildcards: `compute` takes
  `IntObjectToObjectFunction<? super @Nullable V, ? extends @Nullable V>`, and `computeIfPresent` and `replaceAll` take
  `? super V`. NullAway rejects passing null through `? super @Nullable V` to an interface it checks, so the bin helper
  that calls the function for an absent key views it, in one named method with one `unchecked` local, as the
  `<@Nullable V, ...>` function it accepts. A test class that wants NullAway to check its lambdas is marked
  `@NullMarked` itself, since `OnlyNullMarked` skips the tests otherwise (`RemappingFunctionNullnessTest`).
- **The table.** `table`, `nextTable` and `counterCells` are null until first used. Their element type is nullable too
  (an empty bucket), written `@Nullable HashNode<K> @Nullable []`. Every read captures the volatile field once into a
  local, and the existing check for an unallocated table is the guard. The helper `isUnallocated` carries
  `@Contract("null -> true")` (the library's own `Contract` of the hidden table package, which the checker is told to
  read), so NullAway knows the table is non-null where the helper returned false; NullAway documents partial support for
  `@Contract` ([supported annotations](https://github.com/uber/NullAway/wiki/Supported-Annotations)), and the shapes `if
  (isUnallocated(tab)) { ... } else { tab[...] }` in `put` and `add` pass the check, so the helper is called by our own
  layers as before.
- **A null table is core-private; consumers receive an empty table.** The core's `table` field is null until the first
  insertion, and that null would leak into every signature that took a table (`@Nullable HashNode<K> @Nullable []`):
  the traverser, the iterators, the spliterators, the bulk tasks. Now the core hands out a non-null array whose elements
  may be null: `tableToWalk()` returns the current table, or the shared table with no buckets
  (`TableAccess.noBuckets()`) before the first insertion, and a walk over zero buckets ends at once, with no special
  case. The consumers declare `@Nullable HashNode<K>[]` (nullable elements only) and lost their `table == null` tests.
  The double form `@Nullable X @Nullable []` stays where a null array is real: the core's `table`, `nextTable` and
  `counterCells` fields and the lazy-read paths that test them (`isUnallocated`, `helpTransfer`, `isSameTable`, the
  counter-cell protocol): 12 declarations, all in the core and its two helpers
  `CounterCells`/`ContendedAdd`/`TableAccess`.
- **Node links.** `HashNode.next` (the end of a chain), the tree links `parent`, `left`, `right`, `prev`,
  `TreeBin.root`, `TreeBin.first` and `TreeBin.waiter`.
- **Lookups that can miss.** `find`, `findTreeNode`, `nodeAt`, `Traverser.advance` and the like return `@Nullable`.
  Their `lookupKey` parameter is `@Nullable` where the method treats null as "not found".
- **Iteration and bulk-task state.** The last returned node, a partial reduction result, a chain of forked tasks, the
  shared answer of a search (`AtomicReference<@Nullable U>`).
- **Bucket results.** A bucket operation returns `@Nullable BinUpdate`: null means the bucket changed before it was
  locked and the operation retries. `BinUpdate.result` is `@Nullable`.
- **`isSameNodeAs`** takes a `@Nullable` node: an empty bucket is never the same node.

No API return changed its contract; the annotations state what the Javadoc already said. The control nodes and the
element nodes are different types (see below), so a node's key is never `@Nullable`.

## Guard clauses and restructurings the checker asked for

Three guard clauses throw `IllegalStateException`, each stating an invariant that holds and each
off the lookup and insertion paths: `TreeBin.rootOfNonEmptyTree` (a tree bin that is not too small for a tree has a
root), `TreeNodeChain.nonEmptyHead` (a chain that becomes a tree bin has a node) and the bucket check in the map's
deserialisation (a table under construction holds only elements and tree bins). The other fixes keep the behaviour: a
`node != null &&` in the loop that copies a chain up to its last run, `ResizeTransfer` made non-null by construction (a
factory allocates the next table first, so the fields are final), and `Traverser` testing its table once. `get`,
`contains`, `put` and `add` gained no guard. Compiled with `javap` against the state before the node split, `get` goes
from 59 to 65 bytecodes with the same three null tests (it casts the head to the map node once, after the hash
comparison), `contains` stays at 60, `put` goes from 95 to 97 and `add` from 85 to 87, each with one more null test that
is the inlined unallocated-table check.

## Defensive, not contract

A few null tests remain on values the types now say are non-null. NullAway does not flag them and they are not
invariants a reader may rely on: the bulk tasks test their function fields in `compute()` (the public methods reject a
null function before a task exists), `ForwardingNode` tests its next table, and `helpTransfer` tests the next table it
reads from a forwarding node. They predate the annotations and were left as they are, because removing them is a
behaviour question, not a nullness one.

## Why a control node is a different type, not a node with a nullable key

A control node (forwarding, reservation, tree bin) has no key, and the JDK gives it a null one. Declaring the key
nullable would make every one of the roughly 65 places that read `node.key` restate, with a guard clause, the fact that
the code has already excluded control nodes (by the negative hash, by the traverser skipping them, or by the tree walk).
The type system should carry that fact once. So a node is either an element or a control node: `HashNode` is the base
(hash, next, `find`), `KeyedNode` extends it with the non-null `key`, and the control nodes extend `HashNode` directly.
A chain links `KeyedNode`s only; the traverser yields `KeyedNode`s. See
[the node family](shared-core-by-inheritance.md#the-node-family).

## Where the annotation is written

`@Nullable` stands before the modifiers, like `@Override`: on its own line above a field or a method, and before `final`
on a parameter. A local variable carries no nullness annotation, except a local array whose element type is nullable
(`@Nullable final HashNode<K>[] cells = table;`): NullAway infers a local's nullness from the dataflow but not the
nullness of its elements, and rejects `HashNode<K>[] cells = table;` as "@Nullable HashNode<K> @Nullable [] cannot be
converted to HashNode<K> []" (and, for a local array assigned null, "Writing @Nullable expression into array with
@NonNull contents"). Of the 37 locals that carried the annotation, removing it from all of them was tried first: 36 were
rejected by the checker and kept, 1 (`newCells` in the contended add) compiled without it and lost it. The field the
array is read from carries the same annotation. It is never written between a modifier and the type. For an array the
leading annotation applies to the element type (JLS 9.7.4), so `@Nullable` above `private final HashNode<K>[] table` is
an array of nullable elements, the same meaning as before; the nullable array itself keeps its dimension spelling,
`HashNode<K> @Nullable []`. The rule is enforced by the Checkstyle regexp `annotation-before-modifiers` (see
[readability rules](../contributing/readability-rules.md#19-annotations-stand-before-the-modifiers)).

**Proof that the sweep changed nothing.** Before and after the sweep (170 declarations: 144 fields and methods, 26
locals; the local-variable annotations were pruned in a second step, see above), every class of `j4work-collections` was
compiled and disassembled with `javap -v -p`; the lines kept were the member headers, the `descriptor` and `Signature`
lines, and every `RuntimeVisibleAnnotations`, `RuntimeInvisibleAnnotations`, `RuntimeVisibleTypeAnnotations` and
`RuntimeInvisibleTypeAnnotations` block (members and `Code`), with constant-pool indices removed. The command was
`bin/javap-annotations.py collections/core/j4work-collections/target/classes <out>` on each tree and `diff before after`. Both dumps have 5359
lines (`wc -l`), and the diff is empty, including the 37 `LOCAL_VARIABLE` entries and their `start_pc`/`length`, so the
bytecode and the annotation targets are identical. The second step, which removed the one local annotation that the
checker did not need, changes the dump by exactly one `LOCAL_VARIABLE` entry (3 lines, `index=3` in the contended add)
and nothing else.

## What this means for the code

- The contract is in the signature, the Javadoc says when null happens, and the public entry points still reject a null
  argument at run time (`Objects.requireNonNull(x, "message")`), because callers outside a checked build can pass one.
- A new `@Nullable` in an API signature is a contract change and goes through review like any other. A new nullable
  field or return inside the module is fine when it is true; the checker will then ask every reader to handle it.
- To add a type, mark it nothing: the module is `@NullMarked`. To add a module, put `@NullMarked` on its descriptor (or
  its packages) before the first class.
- A generic functional interface of `j4work-function` declares every type variable with the bound
  `extends @Nullable Object` and no other nullness annotation; the use site states nullness through the type argument
  (`computeIfPresent`: `<? super V, ? extends @Nullable V>`, never given null, may return null; `compute`:
  `<@Nullable V, ? extends @Nullable V>`, may be given null for an absent key). The core map cannot use the
  invariant form, see the bullet on its remapping functions above. NullAway 0.14.3 cannot see that
  `? super @Nullable V` accepts null, so `compute` loses contravariance on its value argument; revisit when NullAway
  does.
- A genuine false positive is a build-policy line with a rationale in the parent POM, never an annotation or suppression
  at the site.
