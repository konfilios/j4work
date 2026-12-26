# Sets: hand-stated facts per row

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-c9db66c731cd`.

**What does a lookup touch in each set, and what decides its bytes at ONE?**

Up: [sets](README.md), [space scorecard](../README.md). Other families: [maps](../maps/README.md),
[lists](../lists/README.md). Data: [space-c9db66c731cd.json](../../../../../data/scorecard/space-c9db66c731cd.json).

Not measured. **Lookup objects** is the number of objects a successful lookup touches, container and key included
(dimension A5). **Minimum** names the constant or parameter that decides the bytes at ONE (dimension A9); the number
itself is in the ONE column of the key-kind pages. The semantic facts about the JDK rows are in
[scorecard facts](../../scorecard-facts.md).

| implementation | class | Lookup objects | Minimum (A9) | Note |
|----------------|-------|----------------|--------------|------|
| JDK | HashSet | 5: set, map, table, node, key | as HashMap: 16 slots on first add; constructor argument | - |
| JDK | HashSet(1) | 5: set, map, table, node, key | constructor argument 1: a 1-slot table on first add, doubled to 2 by the first insertion | - |
| JDK | LinkedHashSet | 5: set, map, table, node, key | as HashSet; each node also carries before and after links | - |
| JDK | TreeSet | container + map + about log2(n) entries + key | structural: set, map and one entry per key, no table | - |
| JDK | ConcurrentHashMap.newKeySet() | 5: view, map, table, node, key | as ConcurrentHashMap: 16 slots on first add | - |
| JDK | ConcurrentSkipListSet | container + map + about 2 x log2(n) index and node objects + key | structural: set, map, head index and base head node | The index levels are random coin flips; the generator pins the thread's random seed so the figures repeat, and another seed gives a structure of about the same size. |
| JDK | CopyOnWriteArraySet (weak floor: 2-3 objects) | linear scan of the elements: set, list, array, then the keys | structural: an exact-size array, rebuilt on every write; the empty array is a shared constant of the wrapped list | - |
| JDK | EnumSet | 1: the set holds the membership bits | structural: one long of membership bits for up to 64 constants | The key universe array shared by all EnumSets is not counted. |
| JDK | BitSet (dense: bit i for entry i) | 2: set, words | constant: a 64-bit word array of 1 word at construction, grown to the largest bit | Bits 0 to n-1, not the 1,000,000-and-above keys of the other int rows: a bit set stores a dense universe, and a sparse key would cost a word array as long as the key's magnitude. |
| j4work | ObjectObjectConcurrentHashMap.newKeySet() | 5: view, map, table, node, key | as the map: the policy's 16 slots on first add | - |
| j4work | ObjectConcurrentHashSet | 4: set, table, node, key | policy initialTableLength = 16 (the default) slots on first add; constructor argument | - |
| j4work | ObjectConcurrentHashSet(1) | 4: set, table, node, key | constructor argument 1: sized as the map (2 slots at ONE) | - |
| j4work | ObjectConcurrentHashSet(SMALL) | 4: set, table, node, key | policy initialTableLength = 2 | - |
| j4work | ObjectConcurrentHashSet(shrink-on-clear) | 4: set, table, node, key | policy initialTableLength = 16 (the default) slots on first add; constructor argument | - |
| j4work | IntConcurrentHashSet | 3: set, table, node | policy initialTableLength = 16 (the default) slots on first add; constructor argument | - |
| j4work | LongConcurrentHashSet | 3: set, table, node | policy initialTableLength = 16 (the default) slots on first add; constructor argument | - |
| j4work | IntConcurrentSkipListSet | container + the index and node objects on the search path, no key object | structural: the container, and from the first insertion a head node and a head index | The index towers are random coin flips (one element in eight starts a tower); another run gives a structure of about the same size. |
| j4work | LongConcurrentSkipListSet | container + the index and node objects on the search path, no key object | structural: the container, and from the first insertion a head node and a head index | The index towers are random coin flips (one element in eight starts a tower); another run gives a structure of about the same size. |
| extracted | ConcurrentHashMap.newKeySet() | 5: view, map, table, node, key | as the map: 16 slots on first add | - |
| fastutil | ObjectOpenHashSet | 3: set, key array, key | constant DEFAULT_INITIAL_SIZE = 16 expected entries: a 33-slot key array (32 and the null-key slot) | - |
| fastutil | ObjectArraySet (linear scan) | linear scan: set, array, then the keys | structural: exact-size array | - |
| fastutil | IntOpenHashSet | 2: set, key array | constant DEFAULT_INITIAL_SIZE = 16 expected entries: a 33-slot int array | - |
| fastutil | IntArraySet (linear scan) | linear scan: set, int array | structural: exact-size int array | - |
| fastutil | LongOpenHashSet | 2: set, key array | constant DEFAULT_INITIAL_SIZE = 16 expected entries: a 33-slot long array | - |
| fastutil | LongArraySet (linear scan) | linear scan: set, long array | structural: exact-size long array | - |
| Eclipse | UnifiedSet | 3: set, table, key | default constructor: a 16-slot table allocated at construction | - |
| Eclipse | IntHashSet | 2: set, table | constant DEFAULT_INITIAL_CAPACITY = 16: a 16-slot int table allocated at construction | - |
| Eclipse | LongHashSet | 2: set, table | constant DEFAULT_INITIAL_CAPACITY = 16: a 16-slot long table allocated at construction | - |
| JCTools | NonBlockingHashSet | 4: set, map, key-value array, key | as the map, plus the wrapping set object | - |
| JCTools | NonBlockingSetInt (dense bit set) | 2: set, bit words | structural: bit words that grow with the largest key | Bits 0 to n-1 like the BitSet row: a non-blocking bit set stores a dense universe. |
| JDK | Set.copyOf (immutable) | 3: set, array, key | structural: exact-size open-addressing array; the empty set is a shared constant | - |
| floor | COW floor: set, holder reference (computed) | 1 to 2: the holder, then the array | structural: exact-size arrays | Computed, not built: holder reference plus exact-size arrays; EMPTY shares a constant empty array; reported up to MEDIUM. |
| floor | COW floor: set, holder object (computed) | 1 to 2: the holder, then the array | structural: exact-size arrays | Computed, not built: holder object plus exact-size arrays; EMPTY shares a constant empty array; reported up to MEDIUM. |
| floor | COW floor: set, holder reference, primitive keys (computed) | 1 to 2: the holder, then the array | structural: exact-size arrays | Computed, not built: holder reference plus exact-size arrays; EMPTY shares a constant empty array; reported up to MEDIUM. |
| floor | COW floor: set, holder object, primitive keys (computed) | 1 to 2: the holder, then the array | structural: exact-size arrays | Computed, not built: holder object plus exact-size arrays; EMPTY shares a constant empty array; reported up to MEDIUM. |
