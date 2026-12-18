# Readability rules

Up: [contributing](README.md).

These are the rules the readable `ObjectObjectConcurrentHashMap` (module `j4work-collections-chm-readable`) was
rewritten to and that every new class follows. Each
rule has a reason, a BEFORE taken from the verbatim JDK extraction (`j4work-collections-chm-reference`), an AFTER taken
from the rewrite (`j4work-collections`), and the check that enforces it. Thresholds in the Checkstyle configuration
may only be tightened, never loosened. The rewrite took Checkstyle from 2,156 violations to 0 and cut the worst method
from cyclomatic complexity 39 to 10 (NPath 557,641 to 194, longest method 133 to 35 lines).

The rules apply to the refactored module only, never to the verbatim extraction. Performance is guarded by measurement:
see [benchmark method](../measurements/method.md). A readable form that measurably costs is adopted only with the cost
explained and logged.

Where the ambiguity is the point, we say so: the reason for rules 1 and 5 is not taste. Quick index:

| # | Rule | Enforced by |
|--:|------|-------------|
| 1 | One declaration per statement, no assignment inside an expression, no magic numbers | `MultipleVariableDeclarations`, `InnerAssignment`, `MagicNumber` |
| 2 | Names of three or more characters, no abbreviations | `LocalVariableName`, `ParameterName`, `MemberName`, `LocalFinalVariableName` |
| 3 | Braces on every branch and loop | `NeedBraces` |
| 4 | Complexity caps; split until they pass | `CyclomaticComplexity`, `NPathComplexity`, `NestedIfDepth`, `NestedForDepth`, `MethodLength` |
| 5 | Guard clauses over compound booleans | `BooleanExpressionComplexity` |
| 6 | Retry loops are `while (true)` | regexp `no-open-for` |
| 7 | No copy-pasted expressions: name them | review, plus the parity expectation |
| 8 | Exceptions carry a diagnosis | regexp `no-bare-exception` |
| 9 | No `@SuppressWarnings` where the cause is fixable | regexp `no-suppress-warnings` |
| 10 | Split first, comment second; why-comments on lock, CAS, retry, complexity | review, probe |
| 11 | No nested classes | `NoNestedClassesTest` |
| 12 | `final` on every never-reassigned local | `FinalLocalVariable` |
| 13 | No inline fully-qualified names | regexp `no-inline-fqn` |
| 14 | Bit operations only inside named helpers | regexp `no-bit-shift` |
| 15 | Equality is `Objects.equals(lookup, stored)`, lookup first; one hot-path exception | regexp `no-handrolled-equals` |
| 16 | No type witnesses or casts at call sites | review, `TypeParameterUnusedInFormals` policy |
| 17 | Trade-off Javadoc headings on a class that owns a structure or a protocol | review, probe |
| 18 | Comprehension probe | the gate itself |
| 19 | Annotations stand before the modifiers | regexp `annotation-before-modifiers` |
| 20 | 120 columns, code and comments | `LineLength` (`line-length`) |
| 21 | Markdown prose wraps at 120 | `bin/check-docs-lines.sh` in `./mvnw verify` |
| 22 | A Javadoc comment is never on one line | regexp `javadoc-form` |

## 1. One declaration per statement; no assignment inside an expression; no magic numbers

The reason is ambiguity, not taste. `return this.next = e;` returns `e`, and javac compiles it to a duplicate and a
field store with no re-read. But the language specification (JLS 15.26.1) says the result of an assignment is "the value
of the variable after the assignment", which under a race reads as if the field were read again. It is unambiguous to
the compiler and ambiguous to every human reader, including one who checks the spec. The same hazard sits in
`(f = tabAt(tab, i)) == null`: which value do later uses of `f` see? The two-statement form is identical bytecode and
removes the question. In concurrent code this is a rule about correctness of reading.

BEFORE (reference):

```java
Node<K,V> f; int n, i, fh; K fk; V fv;
if (tab == null || (n = tab.length) == 0)
    tab = initTable();
else if ((f = tabAt(tab, i = (n - 1) & hash)) == null) {
```

AFTER (rewrite):

```java
if (isUnallocated(currentTable)) {
    currentTable = initTable();
    continue;
}
final int index = tableIndex(hash, currentTable.length);
final HashNode<K> first = nodeAt(currentTable, index);
if (first == null) {
```

Numbers are named constants with Javadoc, for example `LOAD_FACTOR_FOURTHS` in `SizeControl`.

## 2. Names of three or more characters, descriptive

No single-letter or two-letter identifiers, loop indices included. Public API member names never change. The canonical
renames, applied across the package:

| Before | After |
|--------|-------|
| `tab`, `nextTab` | `table`, `nextTable` |
| `n` | `tableLength` |
| `i` | `bucketIndex` (or `index`) |
| `f`, `b` | `firstNode` (or `first`) |
| `fh` | `firstNodeHash` |
| `e` | `node` or `current` |
| `ek`, `ev` | `nodeKey`, `nodeValue` |
| `pred` | `predecessor` |
| `p`, `q` | `node`/`parent`, `sibling`/`next` (by context) |
| `sc` | `sizeControl` |
| `c` | `requestedCapacity` or `count` (by context) |
| `h` | `hash` |
| `hd`, `tl` | `listHead`, `listTail` |
| `ln`, `hn` | `lowHead`, `highHead` |
| `lc`, `hc` | `lowCount`, `highCount` |
| `bit` | `splitBit` |
| `stride` | `transferStride` |
| `binCount` | `binLength` |
| `fwd` | `forwardingNode` |
| `as`, `a` | `counterCells`, `counterCell` |
| `x` | `delta` |
| `u` | `currentValue` (volatile snapshot) |
| `r` | `result` |
| `pl`, `pr` | `parentLeft`, `parentRight` |
| `xp`, `xpp`, `xppl`, `xppr` | `parent`, `grandparent`, `grandparentLeft`, `grandparentRight` |
| field `val` | `value` |
| field `sizeCtl` | `sizeControl` |
| field `cellsBusy` | `counterCellsLock` |

`transferIndex`, `baseCount`, `lockState` and `waiter` keep their names. Enforced by the four name checks with the
pattern `^[a-z][a-zA-Z0-9]{2,}$`.

## 3. Braces on every branch and loop

One-liners included. A missing brace is how a second statement ends up outside the `if`.

BEFORE:

```java
if (key == null || value == null) throw new NullPointerException();
if (initialCapacity < concurrencyLevel)   // Use at least as many bins
    initialCapacity = concurrencyLevel;   // as estimated threads
```

AFTER:

```java
if (concurrencyLevel <= 0) {
    throw new IllegalArgumentException("concurrencyLevel must be positive, but was " + concurrencyLevel);
}
final int capacityForThreads = Math.max(initialCapacity, concurrencyLevel); // use at least as many bins as threads
```

Enforced by `NeedBraces`.

## 4. Complexity caps; decompose until they pass

Per method: cyclomatic complexity at most 10, NPath at most 200, nested `if` depth at most 2, nested `for` depth at most
2, length at most 60 lines. `putVal`, `transfer` and the `TreeBin` operations exceeded all of these and were decomposed
into named steps. The worst figures went from 39 (`TreeBin`) to 10 and from 557,641 to 194. The longest method went from
133 to 35 lines.

BEFORE (reference): `putVal` is one loop body holding the whole insert protocol; it opens with

```java
for (Node<K,V>[] tab = table;;) {
    Node<K,V> f; int n, i, fh; K fk; V fv;
```

and carries the empty-bin CAS, forwarding-node help, the `synchronized` list and tree updates, the `binCount`
bookkeeping and the treeify decision inline.

AFTER (the orchestration, with the steps named):

```java
final V put(K key, V value, boolean onlyIfAbsent) {
    ...
    final BinUpdate<V> update = putInBin(currentTable, index, first, hash, key, value, onlyIfAbsent);
    if (update != null) {
        finishInsertion(currentTable, index, update);
        return update.result();
    }
    ...
}
```

Smaller methods have a measured upside: upstream `computeIfAbsent` is 576 bytecode bytes, over the JIT's 325-byte
hot-inlining budget, so it is a real call (the JIT reports it as "hot method too big"); the readable decomposition is
171 bytes and inlines. On a present key that makes `computeIfAbsent` 20 to 23 per cent faster than the verbatim
extraction: 0.772 at one thread and 0.799 at four, on the [map results
page](../measurements/experiments/results-2026-11-06-chm.md).

## 5. Guard clauses over compound booleans

Any condition or return that chains more than two `&&`/`||` terms, or embeds an assignment, becomes a sequence of early
`if (...) { return ...; }` lines, one condition each, in the same short-circuit order. Java 16+ pattern-matching
`instanceof` replaces cast-and-assign. Where the original read a volatile once through an inline assignment, the
readable form keeps one explicit local with a `// volatile: read exactly once` comment, and never re-reads the field.
Enforced by `BooleanExpressionComplexity` (at most 2). A nullness report is fixed the same way (see
[nullness contracts](../design/nullness-contracts.md)): a guard clause that throws with a message stating the
invariant it relies on, or a final local that captures a volatile once; never `@SuppressWarnings("NullAway")` and never
an `Objects.requireNonNull` added only to quiet the checker.

BEFORE (`Node.equals`, reference):

```java
public final boolean equals(Object o) {
    Object k, v, u; Map.Entry<?,?> e;
    return ((o instanceof Map.Entry) &&
            (k = (e = (Map.Entry<?,?>)o).getKey()) != null &&
            (v = e.getValue()) != null &&
            (k == key || k.equals(key)) &&
            (v == (u = val) || v.equals(u)));
}
```

AFTER (`MapNodes.isSameEntry`):

```java
if (!(other instanceof Map.Entry<?, ?> entry)) {
    return false;
}
final Object otherKey = entry.getKey();
if (otherKey == null) {
    return false;
}
final Object otherValue = entry.getValue();
if (otherValue == null) {
    return false;
}
if (!node.hasKey(otherKey)) {
    return false;
}
return otherValue == currentValue || otherValue.equals(currentValue);
```

## 6. Retry loops are `while (true)`

The `for` header with no initialiser hides three facts: it is a retry loop, the variable is re-read from a volatile on
each attempt, and the exit is a CAS or `return` inside. The rewrite spells them out. A long body becomes a method named
for the attempt, called from a two-line loop. Comments mark the exit condition. Checkstyle: regexps `no-open-for` forbid
a `for` with no condition and a `for` header that declares an uninitialised variable.

BEFORE (`TreeBin.contendedLock`, reference):

```java
Thread current = Thread.currentThread(), w;
for (int s;;) {
    if (((s = lockState) & ~WAITER) == 0) {
        if (LOCKSTATE.compareAndSet(this, s, WRITER)) {
```

AFTER:

```java
private void contendedLock() {
    final Thread current = Thread.currentThread();
    boolean acquired = false;
    // loop exit: the CAS to WRITER succeeded, which needs no reader inside; the writer spins, announces WAITER and then parks until the last reader unparks it
    while (!acquired) {
        final int state = lockState; // volatile: read exactly once per attempt
        acquired = tryAcquireRootLock(state, current);
    }
}
```

## 7. No copy-pasted expressions: make them named methods

Repeated arithmetic or predicates become a small named method used at every call site. HotSpot inlines small methods
(trivially up to 35 bytecodes, up to 325 when hot), and the parity expectation reports it. Use the library where it
exists.

BEFORE (the index mask, repeated about a dozen times in the reference, and a hand-written maximum):

```java
(f = tabAt(tab, i = (n - 1) & hash)) == null
...
n = (sc > c) ? sc : c;
```

AFTER:

```java
final int index = tableIndex(hash, currentTable.length);   // (tableLength - 1) & hash, in NodeHash
final int length = Math.max(control, targetCapacity);
```

## 8. Exceptions carry a diagnosis

Never a bare `throw new IllegalArgumentException()` guarding a compound condition. One `if` per condition; the message
names the parameter, the constraint and the offending value. The same goes for `IllegalStateException` and for nulls
through `Objects.requireNonNull(x, "message")`. Beware NaN: the original `!(loadFactor > 0.0f)` rejects NaN, so the
rewrite must be `Float.isNaN(loadFactor) || loadFactor <= 0.0f`, never `loadFactor <= 0.0f`. The TCK asserts only the
exception type, so messages are free. Enforced by the regexp `no-bare-exception`, whose pattern first missed dotted
names like `new java.io.IOException()` and was fixed to `new [\w.]*(Exception|Error)\(\)`.

BEFORE:

```java
if (!(loadFactor > 0.0f) || initialCapacity < 0 || concurrencyLevel <= 0)
    throw new IllegalArgumentException();
```

AFTER:

```java
if (Float.isNaN(loadFactor) || loadFactor <= 0.0f) {
    throw new IllegalArgumentException("loadFactor must be positive, but was " + loadFactor);
}
if (initialCapacity < 0) {
    throw new IllegalArgumentException("initialCapacity must not be negative, but was " + initialCapacity);
}
if (concurrencyLevel <= 0) {
    throw new IllegalArgumentException("concurrencyLevel must be positive, but was " + concurrencyLevel);
}
```

## 9. No `@SuppressWarnings` where the cause can be fixed

Fix raw types, redundant casts, unused code and deprecation instead of silencing them. The only tolerated suppressions
are `"unchecked"` on a local declaration that carries a cast generics cannot express, with a one-line reason (the declared
type of that local may carry type-use annotations), and `"unchecked"` on the override of an interface method with a
generic varargs parameter, written as `@SuppressWarnings("unchecked") // Generic varargs of an interface method`, and
`"unchecked"` on a non-static, non-final method with a generic varargs parameter that `@SafeVarargs` cannot cover
because it requires `final`, written as `@SuppressWarnings("unchecked") // Generic varargs of a method open to
overriding`. See [lint policy](lint-policy.md).

BEFORE (method-level, with two categories, reference):

```java
@SuppressWarnings({"rawtypes","unchecked"}) // for cast to Comparable
static int compareComparables(Class<?> kc, Object k, Object x) {
    return (x == null || x.getClass() != kc ? 0 :
            ((Comparable)k).compareTo(x));
}
```

AFTER (raw type gone; one statement-scoped `unchecked`, with its reason):

```java
static int compareComparables(Class<?> keyClass, Object key, Object other) {
    if (other == null || other.getClass() != keyClass) {
        return 0;
    }
    // generics cannot say "key is Comparable of its own class"; comparableClassFor verified it
    @SuppressWarnings("unchecked") final Comparable<Object> comparable = (Comparable<Object>) key;
    return comparable.compareTo(other);
}
```

## 10. Split first, comment second; why-comments on the hard methods

Long functions are decomposed into named methods, because a good name is a comment that cannot go stale. Inline comments
are reserved for what a name cannot carry, which in this code is almost always a concurrency invariant at its point of
dependence: a volatile read exactly once; why a CAS failure re-reads the table; the bin is locked on its first node;
what a forwarding node promises a reader mid-resize; the meaning of a negative `sizeControl`. Forbidden: comments that
restate the code, and helper methods whose name is vaguer than the body they hide. The reviewer check per extracted
method: does the name alone let you skip reading the body?

The one exception to "split first" is the locked region of the put and add families of the primitive-valued maps. The
JIT does not inline the calls inside it, so it makes one call under the lock and does the rest as field reads and
writes; the reason is measured.

A one-line why-comment is mandatory on every method that holds a lock, performs a CAS, is a `while (true)` retry loop
(comment at the exit condition), or has cyclomatic complexity of 7 or more. The first rewrite leaned too far toward "the
name is the comment" and under-commented; a polish sweep added 96 such comments (lock 12, CAS 34, retry 25, complexity
19, tree-bin lock word 6).

BEFORE (reference `initTable`): the lock protocol is only visible to someone who already knows that `sizeCtl == -1`
means "initialising".

AFTER:

```java
if (SizeControl.isTableBusy(control)) {
    Thread.yield(); // lost the initialization race; just spin
// sizeControl -1 is the initialization lock: exactly one thread wins this CAS and allocates, the others yield until the table is published
} else if (compareAndSetSizeControl(control, SIZE_CONTROL_INITIALIZING)) {
    return allocateInitialTable(control);
}
```

The upstream header essay stays as the overview; each invariant in it is additionally placed next to the code that
relies on it. A comment that states an invariant wrongly is worse than none, so an invariant we cannot state with
confidence is a stop-and-ask condition.

## 11. No nested classes

No member, static-nested, local or anonymous classes in refactored code. Anonymous becomes a lambda or a top-level
class. See [un-nesting](../design/un-nesting-and-package-boundary.md). Enforced by `NoNestedClassesTest`
(reflection over the compiled classes).

BEFORE: `ConcurrentHashMap.KeySetView`, `ConcurrentHashMap.TreeBin`, and 50 others, nested in a 6,000-line file.

AFTER: top-level files `ConcurrentHashMapKeySetView`, `TreeBin`, and so on.

## 12. `final` on every never-reassigned local

In concurrent code the non-final locals are then exactly the retry-loop state re-read from volatiles, so mutability
stands out. Bytecode-neutral. Locals only, not parameters. Enforced by `FinalLocalVariable`. The sweep added 420 `final`
modifiers.

BEFORE:

```java
Node<K,V> f; int n, i, fh;
```

AFTER:

```java
final CounterCell[] currentCells = map.counterCells; // volatile: read exactly once
final long base = map.baseCount;                     // volatile: read exactly once
```

## 13. No inline fully-qualified names

Import the type and use its simple name. Enforced by the regexp `no-inline-fqn` on code lines.

BEFORE:

```java
throw new java.io.InvalidObjectException("negative size");
```

AFTER:

```java
throw new InvalidObjectException("serialized size must not be negative, but was " + serializedSize);
```

## 14. Bit operations only inside named helpers; arithmetic stays arithmetic

Bit operations come in three kinds:

1. The index mask `(length - 1) & hash` and hash spreading are the data structure itself (a modulo costs 20 to 40 cycles
   against 1; spreading folds the high bits in and reserves the sign bit for control nodes). Keep them, once, in
   `tableIndex` and `spreadHash`, with the explanation.
2. Two values packed in one word (the `sizeControl` stamp and resizer count; the `TreeBin` writer/waiter/reader bits)
   are a correctness requirement, because one CAS must update both. Keep them behind named constants and predicates.
3. `n >>> 2` or `n << 1` used as divide or multiply is a JDK 5-era habit. The JIT strength-reduces `/ 4` identically, so
   write arithmetic and note the positive-range invariant.

BEFORE:

```java
static final int spread(int h) {
    return (h ^ (h >>> 16)) & HASH_BITS;
}
...
sizeCtl = n - (n >>> 2);
```

AFTER:

```java
public static int spreadHash(int hashCode) {
    return (hashCode ^ (hashCode >>> SPREAD_SHIFT)) & HASH_BITS;
}
...
static int resizeThreshold(int tableLength) {
    // tableLength is a positive power of two (or the 2^30 maximum), so / 4 equals the unsigned shift by 2
    return tableLength - tableLength / LOAD_FACTOR_FOURTHS;
}
```

Checkstyle's `no-bit-shift` regexp forbids shift operators everywhere except four helper classes: `NodeHash`,
`SizeControl`, `CounterProbe` and `TreeBinLockState` of the hash table. The sweep turned
20 shifts into arithmetic and about 16 masks into named helpers.

The JIT turns a division into a shift only when the divisor is a constant. Where the width is a field, as the bits per
level of the trie are, the division is real and is paid on every lookup. Such a shift is not written as arithmetic: it
goes into a small named method of a helper class, the class joins the list above, and callers read the name.

## 15. Equality is `Objects.equals(lookup, stored)`, lookup value first

Key and value comparisons are written `Objects.equals(lookup, stored)`: one idiom, the caller-supplied lookup value is
the receiver of `equals` (the `HashMap` convention for asymmetric `equals`), and the null-checking hand-written form is
banned by the Checkstyle rule `no-handrolled-equals`.

**One exception: the hot lookup helper `KeyedNode.hasKey`.** `Objects.equals` is one shared static method, so the type
profile at its internal `a.equals(b)` call site is polluted by every caller in the JVM and the compiler emits an unbound
virtual call. A call site of our own keeps a profile of its own (one key class per map), and `equals` is inlined.
Measured as instructions per operation with `bin/perfnorm-local.sh`, `computeIfAbsentHit` in a tight loop costs 107 with
`Objects.equals` and 91 with the hand-written form; the pre-core map costs 90. The experiments are in the
[residual cost](../design/shared-core-by-inheritance.md#residual-cost) of the shared core. Everything that is not a lookup
hot path (entry equality, `remove(key, value)`, `replace`, `equals` of the map) keeps `Objects.equals`.

BEFORE (reference):

```java
((ek = e.key) == k || (ek != null && k.equals(ek)))
```

AFTER, the one hot helper (the lookup key is never null: every public entry point rejects it before a node is reached,
so no null test is needed):

```java
public final boolean hasKey(Object lookupKey) {
    return lookupKey == key || lookupKey.equals(key);
}
```

AFTER, everywhere else: `Objects.equals(value, MapNodes.valueOf(node))`, with the lookup value first.

## 16. No type witnesses or casts at call sites

An explicit `Foo.<K, V>bar(x)` or `((Baz) x).y` at a call site means a named method is missing. The cast lives once,
statement-scoped, inside that method, with its reason. Here the root cause was that `MapNode` and `MapTreeNode` cannot
share a value-carrying superclass (single inheritance; `MapTreeNode` extends the value-free `TreeNode`), so the first
rewrite reached for `Map.Entry`, the only common type with `getValue()`. The polish sweep removed 40 such sites;
`valueOf` replaced 34 of them.

BEFORE (rewrite, before the sweep):

```java
MapNodes.<K, V>entryOf(node).getValue()
```

AFTER:

```java
MapNodes.valueOf(node)
```

The method's shape trips Error Prone's `TypeParameterUnusedInFormals`, which is turned off for the module under the lint
policy, see [lint policy](lint-policy.md).

## 17. Trade-off Javadoc headings on a class that owns a structure or a protocol

A class that owns a structure or a protocol has a Javadoc with a purpose paragraph, a **Trade-offs** block and an
**Invariants** list. The block uses the seven fixed headings: read path, write path, memory, ordering, iteration
consistency, `size()` and resize behaviour. It writes only the headings that apply to the class and never a heading
to say that it does not apply. A class that owns neither, such as a value, a serial form, a bridge between packages or
a holder of static helpers, has a purpose paragraph and no block. A class that shares the costs of another refers to it
("Those of ..., plus:"). Comparing two parts means reading the same headings. The test `PublishedTradeOffsTest` holds
the rule for the published types; review holds it for the other classes.

Example from `ObjectConcurrentHashSet`:

```java
 * <p><b>Trade-offs.</b> Those of {@link ConcurrentHashTable}, plus:
 * <ul>
 *   <li><b>Read path:</b> {@code contains} is lock-free: one acquire read of the table and of the bucket, a walk of
 *       the chain (or a tree search), no value to load.</li>
 *   <li><b>Write path:</b> {@code add} is a compare-and-set into an empty bucket, otherwise a lock on the bucket's
 *       first node; ...</li>
 *   <li><b>Memory:</b> 48 bytes when empty ..., 24 bytes per element, plus the table (4 bytes per bucket).</li>
 *   ...
```

## 18. Comprehension probe

After each readability pass, a fresh model with no other context gets one file and the prompt: read the file; in at most
15 lines answer (1) what does this class do, (2) what does it guarantee under concurrent access and how, (3) if the line
`<a load-bearing line you pick>` were deleted, what would break and why; do not speculate beyond the file. Pass means
all three are correct against our own understanding. A wrong or vague answer means the class is not done: fix names and
comments and re-probe. In the rewrite, 38 of 38 non-bulk classes and six bulk families passed; two bulk Javadoc fixes
(an unstated completion contract, an unexplained constant) came from probe feedback, and a `TreeBin` probe correctly
derived the liveness failure from deleting the `unpark`.

## 19. Annotations stand before the modifiers

`@Nullable` is written the way `@Override` is: before the modifiers. On a field or a method it stands on its own line,
then the declaration; on a parameter it precedes `final` and the type on the same line. It never sits between a modifier
and the type. A local variable carries no nullness annotation: the checker infers a local's nullness by dataflow from
what is assigned to it. The one exception is a local array whose element type is nullable (a table read from a field
such as `table`), where the checker cannot infer the element nullness; there `@Nullable` precedes `final` and the field
the array is read from carries the same annotation. Of the 37 annotated locals at the time of the ruling, 1 was removed
and 36 stay.

BEFORE:

```java
public volatile @Nullable KeyedNode<K> next;
protected final @Nullable HashNode<K>[] initTable() {
final @Nullable HashNode<K>[] currentTable = table;
```

AFTER:

```java
@Nullable
public volatile KeyedNode<K> next;
@Nullable
protected final HashNode<K>[] initTable() {
@Nullable final HashNode<K>[] currentTable = table;
```

The reason is that a modifier list is a list of keywords and annotations, and the annotation is the part a reader scans
for first; burying it after `public final` makes the same fact take a different place on every line. The meaning does
not change. `@Nullable` is a type-use annotation, and the language specification (JLS 9.7.4) says that in declaration
position it annotates the type that follows: for an array type, the element type. So `@Nullable HashNode<K>[] table` is
an array of nullable elements, exactly as `final @Nullable HashNode<K>[] table` was. The array dimension has no leading
spelling: `HashNode<K> @Nullable []` (a nullable array) stays where it is, and it is not matched by the check because no
modifier precedes it. The same holds for a method with type parameters: `@Nullable` goes before
`private static <K> HashNode<K> first(...)`, not between `<K>` and the return type.

The sweep that introduced the rule changed 170 declarations (the locals among them were then pruned as described above)
and was proved to change no class file annotation: see
[the placement proof](../design/nullness-contracts.md#where-the-annotation-is-written). Checkstyle: the regexp
`annotation-before-modifiers` reports a modifier or the type parameters of a method followed by `@Nullable`. There is no
check for the locals rule: the 36 kept locals are indistinguishable by pattern from the ones that must go, so a regexp
would either report them or miss the rest, and it is left to review and to the checker itself (a local that needs the
annotation is one NullAway rejects without it).

## 20. 120 columns, code and comments

A line of code or of a comment is at most 120 characters. Only a `package` or `import` line and a comment line that is a
bare URL are exempt; nothing else is, comments included. Comments and Javadoc are wrapped at word boundaries with the
`*` gutter and the paragraph structure kept, code is broken after a comma or before a binary operator, with the
continuation indent the file already uses. Text is never shortened to fit and a why-comment is never dropped to save a
line.

The reason is review and diff width: a line that needs horizontal scrolling is a line that is not read, and the longest
comment lines were exactly the why-comments that carry the invariants. Checkstyle: `LineLength` with `max` 120, reported
with the tag `line-length`. It runs on the main and the test sources of every module except
`j4work-collections-chm-reference` (the verbatim JDK copy, never reformatted), and on the Java sources of the TCK
templates; generated sources are not checked. The wrap changes no class file annotation or signature: `LineNumberTable`
is not part of the javap identity dump (see
[the placement proof](../design/nullness-contracts.md#where-the-annotation-is-written)).

## 21. Markdown prose wraps at 120

Markdown prose wraps at 120 columns at word boundaries. Tables, fenced code, headings, and a line whose only over-length
cause is one unbreakable token (code span, link, URL) are exempt: the line is exempt when removing that one token leaves
at most 120 characters, and two tokens that each fit on their own are not exempt. A file below a directory named
`upstream` is a pristine copy of someone else's text, kept byte for byte, and is left out by path. Words, link targets
and tables are never changed to make a line fit. List items and block quotes keep their marker on the first line and an
aligned indent (or the quote marker) on the continuation lines. The pages that the generators write obey the same rule:
`MarkdownProse` wraps their prose, so the page-equals-render tests still hold.

The reason is the same as for code: review and diff width, and a changed sentence shows as one changed line instead of a
whole paragraph only when the paragraph is wrapped. Enforced by `bin/check-docs-lines.sh`, run together with
`bin/check-docs-links.sh` in the `verify` phase of the root module (`exec-maven-plugin`); a violation is listed as
`path:line: N chars` and fails the build.

## 22. A Javadoc comment is never on one line

A Javadoc comment is never written on one line. The opening `/**` and the closing `*/` each stand on a line of their
own, also for one sentence. The text line starts with ` * ` at the indentation of the comment and is the text unchanged.

BEFORE (one line):

```java
/** Returns the child on the side of {@code lookupHash}, or this node if its hash is equal. */
```

AFTER:

```java
/**
 * Returns the child on the side of {@code lookupHash}, or this node if its hash is equal.
 */
```

The reason is one form for every comment: a comment that grows a second sentence or a tag does not change its shape, so
the diff shows the added text and nothing else, and the eye finds the start and the end of a comment in the same
columns. Checkstyle: the regexp `javadoc-form` (`RegexpSinglelineJava` with the format `^\s*/\*\*.*\*/\s*$`,
comments included) in its own execution, `j4work-collections-javadoc-form`, with the same scope as `line-length`: the
main and the test sources of every module except `j4work-collections-chm-reference`. A verbatim copy in another module
is excluded by path in the pom of that module, on this execution only, because every byte of it, Javadoc included, is
the original's. The Java sources of the TCK templates and the generated sources are not checked.

## What this means for the code

- A pull request that adds or changes code in `j4work-collections` passes Checkstyle at zero violations, `-Werror`,
  and the no-nested-classes test before review.
- Review covers what tools cannot: names that let you skip the body, why-comments that state an invariant, Javadoc
  trade-offs, and the probe.
- A rule change updates this page in the same commit, and a Checkstyle threshold is only ever tightened.
