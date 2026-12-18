# Spec facts for the JDK baseline rows

Rendered from the table of facts that `FactsTest` checks against the real classes of JDK 21 on every build, with the
cited facts quoted from the class documentation.

Up: [scorecard](README.md).

The semantic facts about each JDK collection that the [dimensions](dimensions.md) ask for, with the source of every one.
A **tested** fact is an expectation that `FactsTest` checks against the real class; this page is rendered from the same
table, so it cannot disagree with the test (a build test also fails if the committed page differs from what the
generator renders). A **cited** fact is a sentence of the class documentation, copied with the markup removed and
nothing else changed. There are no performance numbers on this page; bytes are in the space scorecard pages for
[maps](space/maps/README.md), [sets](space/sets/README.md) and [lists](space/lists/README.md).

Rows are the baseline maps, sets and lists of the scorecard without their sizing variants. `BitSet` is not a collection
of objects (no iterator over elements, no null elements, no `ConcurrentModificationException`); its only cited fact is
the thread-safety sentence: "A BitSet is not safe for multithreaded use without external synchronization."

| Dimension | How it is established | Test method |
|-----------|-----------------------|-------------|
| D1, D2 iteration order and its stability | tested | `FactsTest.iterationOrder` |
| C6 null keys, values and elements | tested | `FactsTest.nullPolicy` |
| C3 iteration under modification | tested (one modification by the iterating thread) | `FactsTest.iterationUnderModification` |
| C4 `size()` under one concurrent writer | tested, best effort | `FactsTest.sizeUnderOneWriter` |
| A9 minimum capacity | tested (table slots with one entry) | `FactsTest.minimumCapacity` |
| A10 shrink policy | tested (fill with 1,000 entries, `clear()`) | `FactsTest.shrinkOnClear` |
| G1 interfaces, D3 range operations | tested (`instanceof`) | `FactsTest.interfaces` |
| G4 serialisable, G5 cloneable | tested (`instanceof`) | `FactsTest.serialisableAndCloneable` |
| D4 cost of order | tested (instance sizes) | `FactsTest.linkedEntryCostsTwoMoreReferences` |
| C1 thread safety; C2, C5, C7, C10 guarantees | cited | the quotations below |

## Order, iteration and nulls (tested)

**Order stable after growth** is yes where the test shows the relative order of the old elements unchanged after growing
the container by 4,000 more elements and after removing and re-adding one; "no" where the test shows it changed; "not
tested" for `IdentityHashMap`, whose hash order depends on object identity and differs between runs. For insertion
order, a removed and re-added element moves to the end; for sorted order it keeps its place.

| Row | Iteration order (D1) | Order stable after growth (D2) | Iteration under modification (C3) | Null keys or elements (C6) | Null values (C6) |
|-----|----------------------|--------------------------------|-----------------------------------|----------------------------|-------------------|
| HashMap | unspecified (hash order) | no | fail-fast: throws ConcurrentModificationException, best effort | yes | yes |
| LinkedHashMap | insertion order | yes | fail-fast: throws ConcurrentModificationException, best effort | yes | yes |
| TreeMap | sorted (natural ordering) | yes | fail-fast: throws ConcurrentModificationException, best effort | no | yes |
| ConcurrentHashMap | unspecified (hash order) | no | weakly consistent: never throws, may or may not show the modification | no | no |
| ConcurrentSkipListMap | sorted (natural ordering) | yes | weakly consistent: never throws, may or may not show the modification | no | no |
| Hashtable | unspecified (hash order) | no | fail-fast: throws ConcurrentModificationException, best effort | no | no |
| Collections.synchronizedMap(HashMap) | unspecified (hash order) | no | fail-fast: throws ConcurrentModificationException, best effort | yes | yes |
| IdentityHashMap | unspecified (hash order) | not tested | fail-fast: throws ConcurrentModificationException, best effort | yes | yes |
| WeakHashMap | unspecified (hash order) | no | fail-fast: throws ConcurrentModificationException, best effort | yes | yes |
| EnumMap | enum declaration order | yes | weakly consistent: never throws, may or may not show the modification | no | yes |
| HashSet | unspecified (hash order) | no | fail-fast: throws ConcurrentModificationException, best effort | yes | - |
| LinkedHashSet | insertion order | yes | fail-fast: throws ConcurrentModificationException, best effort | yes | - |
| TreeSet | sorted (natural ordering) | yes | fail-fast: throws ConcurrentModificationException, best effort | no | - |
| ConcurrentHashMap.newKeySet() | unspecified (hash order) | no | weakly consistent: never throws, may or may not show the modification | no | - |
| ConcurrentSkipListSet | sorted (natural ordering) | yes | weakly consistent: never throws, may or may not show the modification | no | - |
| CopyOnWriteArraySet (weak floor: 2-3 objects) | insertion order | yes | snapshot: never throws, never shows the modification | yes | - |
| EnumSet | enum declaration order | yes | weakly consistent: never throws, may or may not show the modification | no | - |
| ArrayList | insertion order | yes | fail-fast: throws ConcurrentModificationException, best effort | yes | - |
| LinkedList | insertion order | yes | fail-fast: throws ConcurrentModificationException, best effort | yes | - |
| CopyOnWriteArrayList (weak floor: 2-3 objects) | insertion order | yes | snapshot: never throws, never shows the modification | yes | - |
| Vector | insertion order | yes | fail-fast: throws ConcurrentModificationException, best effort | yes | - |
| ConcurrentLinkedQueue | insertion order | yes | weakly consistent: never throws, may or may not show the modification | no | - |
| ConcurrentLinkedDeque | insertion order | yes | weakly consistent: never throws, may or may not show the modification | no | - |

## Interfaces, capacity and shrinking (tested)

**Slots with one entry** is the allocated table or array length once the first entry is in (A9); - means the structure
has no slot table (a tree, linked nodes or a bit mask). **Size under a concurrent writer** is checked for the concurrent
rows only: every `size()` seen while one thread adds is between 0 and the final count, and the final `size()` is exact.

| Row | Implements (G1, D3) | Does not implement | Serialisable (G4) | Cloneable (G5) | Slots with one entry (A9) | On `clear()` after 1,000 entries (A10) | Size under a concurrent writer (C4) |
|-----|---------------------|--------------------|-------------------|----------------|---------------------------|----------------------------------------|-------------------------------------|
| HashMap | `Map` | `SequencedMap`, `SortedMap`, `ConcurrentMap` | yes | yes | 16 | never shrinks: clear() keeps the table or array at its grown size | - |
| LinkedHashMap | `Map`, `SequencedMap` | `SortedMap` | yes | yes | 16 | never shrinks: clear() keeps the table or array at its grown size | - |
| TreeMap | `NavigableMap`, `SortedMap`, `SequencedMap` | `ConcurrentMap` | yes | yes | - | shrinks on clear: back to the size of a never-written container | - |
| ConcurrentHashMap | `ConcurrentMap` | `SequencedMap`, `SortedMap` | yes | no | 16 | never shrinks: clear() keeps the table or array at its grown size | within 0 to N while writing, exact afterwards |
| ConcurrentSkipListMap | `ConcurrentNavigableMap`, `ConcurrentMap`, `NavigableMap` | - | yes | yes | - | shrinks on clear except for a small fixed residue of structure | within 0 to N while writing, exact afterwards |
| Hashtable | `Map` | `SequencedMap`, `ConcurrentMap` | yes | yes | 11 | never shrinks: clear() keeps the table or array at its grown size | - |
| Collections.synchronizedMap(HashMap) | `Map` | `ConcurrentMap`, `SequencedMap` | yes | no | 16 | never shrinks: clear() keeps the table or array at its grown size | - |
| IdentityHashMap | `Map` | `SequencedMap` | yes | yes | 32 | never shrinks: clear() keeps the table or array at its grown size | - |
| WeakHashMap | `Map` | `SequencedMap` | no | no | 16 | never shrinks: clear() keeps the table or array at its grown size | - |
| EnumMap | `Map` | `SequencedMap` | yes | yes | 16 | never shrinks: clear() keeps the table or array at its grown size | - |
| HashSet | `Set` | `SequencedSet`, `SortedSet` | yes | yes | 16 | never shrinks: clear() keeps the table or array at its grown size | - |
| LinkedHashSet | `Set`, `SequencedSet` | `SortedSet` | yes | yes | 16 | never shrinks: clear() keeps the table or array at its grown size | - |
| TreeSet | `NavigableSet`, `SortedSet`, `SequencedSet` | - | yes | yes | - | shrinks on clear: back to the size of a never-written container | - |
| ConcurrentHashMap.newKeySet() | `Set` | `SequencedSet`, `SortedSet` | yes | no | 16 | never shrinks: clear() keeps the table or array at its grown size | within 0 to N while writing, exact afterwards |
| ConcurrentSkipListSet | `NavigableSet`, `SortedSet` | - | yes | yes | - | shrinks on clear except for a small fixed residue of structure | within 0 to N while writing, exact afterwards |
| CopyOnWriteArraySet (weak floor: 2-3 objects) | `Set` | `SortedSet` | yes | no | 1 | shrinks on clear: back to the size of a never-written container | within 0 to N while writing, exact afterwards |
| EnumSet | `Set` | `SequencedSet` | yes | yes | - | shrinks on clear: back to the size of a never-written container | - |
| ArrayList | `List`, `RandomAccess` | `Deque` | yes | yes | 10 | never shrinks: clear() keeps the table or array at its grown size | - |
| LinkedList | `List`, `Deque` | `RandomAccess` | yes | yes | - | shrinks on clear: back to the size of a never-written container | - |
| CopyOnWriteArrayList (weak floor: 2-3 objects) | `List`, `RandomAccess` | `Deque` | yes | yes | 1 | shrinks on clear: back to the size of a never-written container | within 0 to N while writing, exact afterwards |
| Vector | `List`, `RandomAccess` | `Deque` | yes | yes | 10 | never shrinks: clear() keeps the table or array at its grown size | - |
| ConcurrentLinkedQueue | `Queue` | `List` | yes | no | - | shrinks on clear: back to the size of a never-written container | within 0 to N while writing, exact afterwards |
| ConcurrentLinkedDeque | `Deque` | `List` | yes | no | - | shrinks on clear except for a small fixed residue of structure | within 0 to N while writing, exact afterwards |

## Thread safety and concurrency guarantees (cited)

Sentences of the JDK 21 class documentation, markup removed. **Thread safety (C1)** is the class's own statement.
**Guarantee** is the sentence for visibility (C5), compound-operation or bulk-operation atomicity (C2, C10), snapshot or
size behaviour (C4) for the classes that make one; - means the class documentation makes none beyond the first.

| Row | Thread safety (C1) | Guarantee (C2, C4, C5, C10) |
|-----|--------------------|-----------------------------|
| HashMap | "Note that this implementation is not synchronized. If multiple threads access a hash map concurrently, and at least one of the threads modifies the map structurally, it must be synchronized externally." | - |
| LinkedHashMap | "Note that this implementation is not synchronized. If multiple threads access a linked hash map concurrently, and at least one of the threads modifies the map structurally, it must be synchronized externally." | - |
| TreeMap | "Note that this implementation is not synchronized. If multiple threads access a map concurrently, and at least one of the threads modifies the map structurally, it must be synchronized externally." | - |
| ConcurrentHashMap | "However, even though all operations are thread-safe, retrieval operations do not entail locking, and there is not any support for locking the entire table in a way that prevents all access." | "(More formally, an update operation for a given key bears a happens-before relation with any (non-null) retrieval for that key reporting the updated value.) For aggregate operations such as putAll and clear, concurrent retrievals may reflect insertion or removal of only some entries." |
| ConcurrentSkipListMap | "Insertion, removal, update, and access operations safely execute concurrently by multiple threads." | "For example, an iterator operating concurrently with a putAll operation might view only some of the added elements." |
| Hashtable | "Unlike the new collection implementations, Hashtable is synchronized." | - |
| Collections.synchronizedMap(HashMap) | "Returns a synchronized (thread-safe) map backed by the specified map. In order to guarantee serial access, it is critical that all access to the backing map is accomplished through the returned map." | - |
| IdentityHashMap | "Note that this implementation is not synchronized. If multiple threads access an identity hash map concurrently, and at least one of the threads modifies the map structurally, it must be synchronized externally." | - |
| WeakHashMap | "Like most collection classes, this class is not synchronized." | - |
| EnumMap | "Like most collection implementations EnumMap is not synchronized." | - |
| HashSet | "Note that this implementation is not synchronized. If multiple threads access a hash set concurrently, and at least one of the threads modifies the set, it must be synchronized externally." | - |
| LinkedHashSet | "Note that this implementation is not synchronized. If multiple threads access a linked hash set concurrently, and at least one of the threads modifies the set, it must be synchronized externally." | - |
| TreeSet | "Note that this implementation is not synchronized. If multiple threads access a tree set concurrently, and at least one of the threads modifies the set, it must be synchronized externally." | - |
| ConcurrentHashMap.newKeySet() | "However, even though all operations are thread-safe, retrieval operations do not entail locking, and there is not any support for locking the entire table in a way that prevents all access." | "(More formally, an update operation for a given key bears a happens-before relation with any (non-null) retrieval for that key reporting the updated value.) For aggregate operations such as putAll and clear, concurrent retrievals may reflect insertion or removal of only some entries." |
| ConcurrentSkipListSet | "Insertion, removal, and access operations safely execute concurrently by multiple threads." | "Because of the asynchronous nature of these sets, determining the current number of elements requires a traversal of the elements, and so may report inaccurate results if this collection is modified during traversal." |
| CopyOnWriteArraySet (weak floor: 2-3 objects) | "It is thread-safe." | "Iterators rely on unchanging snapshots of the array at the time the iterators were constructed." |
| EnumSet | "Like most collection implementations, EnumSet is not synchronized." | - |
| ArrayList | "Note that this implementation is not synchronized. If multiple threads access an ArrayList instance concurrently, and at least one of the threads modifies the list structurally, it must be synchronized externally." | - |
| LinkedList | "Note that this implementation is not synchronized. If multiple threads access a linked list concurrently, and at least one of the threads modifies the list structurally, it must be synchronized externally." | - |
| CopyOnWriteArrayList (weak floor: 2-3 objects) | "A thread-safe variant of java.util.ArrayList in which all mutative operations (add, set, and so on) are implemented by making a fresh copy of the underlying array." | "Memory consistency effects: As with other concurrent collections, actions in a thread prior to placing an object into a CopyOnWriteArrayList happen-before actions subsequent to the access or removal of that element from the CopyOnWriteArrayList in another thread." |
| Vector | "Unlike the new collection implementations, Vector is synchronized." | - |
| ConcurrentLinkedQueue | "An unbounded thread-safe Queue queue based on linked nodes." | "Beware that, unlike in most collections, the size method is NOT a constant-time operation. Because of the asynchronous nature of these queues, determining the current number of elements requires a traversal of the elements, and so may report inaccurate results if this collection is modified during traversal." |
| ConcurrentLinkedDeque | "Concurrent insertion, removal, and access operations execute safely across multiple threads." | "Beware that, unlike in most collections, the size method is NOT a constant-time operation. Because of the asynchronous nature of these deques, determining the current number of elements requires a traversal of the elements, and so may report inaccurate results if this collection is modified during traversal." |

## The cost of order (D4, tested)

`LinkedHashMap.Entry` is a `HashMap.Node` plus two references (`before` and `after`): the test requires its instance
size to be exactly two compressed references larger (8 bytes) under the default header model. The same node is used by
`LinkedHashSet`. The bytes per entry are in the space scorecard pages for [maps](space/maps/README.md) and
[sets](space/sets/README.md) (the LinkedHashMap rows against the HashMap rows).

## What this means for the code

- A new baseline row needs a `BaselineFact` entry in the same commit; the test that every row has facts fails otherwise.
- A j4work structure that claims a different answer to one of these rows (for example fail-fast iteration, or null
  elements) states it in its class documentation and gets its own row here.
