# Maps: hand-stated facts per row

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-c9db66c731cd`.

**What does a lookup touch in each map, and what decides its bytes at ONE?**

Up: [maps](README.md), [space scorecard](../README.md). Other families: [sets](../sets/README.md),
[lists](../lists/README.md). Data: [space-c9db66c731cd.json](../../../../../data/scorecard/space-c9db66c731cd.json).

Not measured. **Lookup objects** is the number of objects a successful lookup touches, container and key included
(dimension A5). **Minimum** names the constant or parameter that decides the bytes at ONE (dimension A9); the number
itself is in the ONE column of the key-kind pages. The semantic facts about the JDK rows are in
[scorecard facts](../../scorecard-facts.md).

| implementation | class | Lookup objects | Minimum (A9) | Note |
|----------------|-------|----------------|--------------|------|
| JDK | HashMap | 4: map, table, node, key | constant DEFAULT_INITIAL_CAPACITY = 16 slots on first put; constructor argument | - |
| JDK | HashMap(1) | 4: map, table, node, key | constructor argument 1: a 1-slot table on first put, doubled to 2 by the first insertion | - |
| JDK | LinkedHashMap | 4: map, table, node, key | as HashMap; each node also carries before and after links | - |
| JDK | TreeMap | container + about log2(n) entries + key | structural: one entry object per key, no table | - |
| JDK | ConcurrentHashMap | 4: map, table, node, key | constant DEFAULT_CAPACITY = 16 slots on first put; constructor argument | - |
| JDK | ConcurrentHashMap(1) | 4: map, table, node, key | constructor argument 1: sized by tableSizeFor(1 + 0 + 1) = 2 slots | - |
| JDK | ConcurrentSkipListMap | container + about 2 x log2(n) index and node objects + key | structural: head index and base head node, one node per key plus index nodes | The index levels are random coin flips; the generator pins the thread's random seed so the figures repeat, and another seed gives a structure of about the same size. |
| JDK | Hashtable | 4: map, table, entry, key | constant: 11 slots allocated at construction, even when empty | - |
| JDK | Collections.synchronizedMap(HashMap) | 5: wrapper, map, table, node, key | as HashMap, plus a wrapper object and a mutex reference | - |
| JDK | IdentityHashMap | 2: map, table (keys compared by reference, the key object is not read) | constant DEFAULT_CAPACITY = 32 entries (a 64-element array) allocated at construction | - |
| JDK | WeakHashMap | 4: map, table, entry, key (reached through a reference object) | constant DEFAULT_INITIAL_CAPACITY = 16 slots allocated at construction, plus a reference queue | - |
| JDK | EnumMap | 2: map, vals (index by ordinal) | structural: one value slot per enum constant, allocated at construction | The key universe array shared by all EnumMaps is not counted. |
| j4work | ObjectObjectConcurrentHashMap | 4: map, table, node, key | policy initialTableLength = 16 (the default) slots on first put; constructor argument | - |
| j4work | ObjectObjectConcurrentHashMap(1) | 4: map, table, node, key | constructor argument 1: sized as the JDK class (2 slots at ONE) | - |
| j4work | ObjectObjectConcurrentHashMap(SMALL) | 4: map, table, node, key | policy initialTableLength = 2 | - |
| j4work | ObjectObjectConcurrentHashMap(shrink-on-clear) | 4: map, table, node, key | policy initialTableLength = 16 (the default) slots on first put; constructor argument | - |
| j4work | ViewlessConcurrentHashMap | 4: map, table, node, key | policy initialTableLength = 16 (the default) slots on first put; constructor argument | - |
| j4work | ViewlessConcurrentHashMap(SMALL) | 4: map, table, node, key | policy initialTableLength = 2 | - |
| j4work | ViewlessConcurrentHashMap(shrink-on-clear) | 4: map, table, node, key | policy initialTableLength = 16 (the default) slots on first put; constructor argument | - |
| j4work | IntObjectConcurrentHashMap | 3: map, table, node | policy initialTableLength = 16 (the default) slots on first put; constructor argument | - |
| j4work | IntObjectConcurrentHashMap(SMALL) | 3: map, table, node | policy initialTableLength = 2 | - |
| j4work | IntObjectConcurrentHashMap(shrink-on-clear) | 3: map, table, node | policy initialTableLength = 16 (the default) slots on first put; constructor argument | - |
| j4work | IntIntConcurrentHashMap | 3: map, table, node | policy initialTableLength = 16 (the default) slots on first put; constructor argument | - |
| j4work | IntLongConcurrentHashMap | 3: map, table, node | policy initialTableLength = 16 (the default) slots on first put; constructor argument | - |
| j4work | IntDoubleConcurrentHashMap | 3: map, table, node | policy initialTableLength = 16 (the default) slots on first put; constructor argument | - |
| j4work | LongObjectConcurrentHashMap | 3: map, table, node | policy initialTableLength = 16 (the default) slots on first put; constructor argument | - |
| j4work | LongObjectConcurrentHashMap(SMALL) | 3: map, table, node | policy initialTableLength = 2 | - |
| j4work | LongIntConcurrentHashMap | 3: map, table, node | policy initialTableLength = 16 (the default) slots on first put; constructor argument | - |
| j4work | LongLongConcurrentHashMap | 3: map, table, node | policy initialTableLength = 16 (the default) slots on first put; constructor argument | - |
| j4work | LongDoubleConcurrentHashMap | 3: map, table, node | policy initialTableLength = 16 (the default) slots on first put; constructor argument | - |
| j4work | IntIntConcurrentSkipListMap | container + the index and node objects on the search path, no key object | structural: the container, and from the first insertion a head node and a head index | The index towers are random coin flips (one element in eight starts a tower); another run gives a structure of about the same size. |
| j4work | IntLongConcurrentSkipListMap | container + the index and node objects on the search path, no key object | structural: the container, and from the first insertion a head node and a head index | The index towers are random coin flips (one element in eight starts a tower); another run gives a structure of about the same size. |
| j4work | IntDoubleConcurrentSkipListMap | container + the index and node objects on the search path, no key object | structural: the container, and from the first insertion a head node and a head index | The index towers are random coin flips (one element in eight starts a tower); another run gives a structure of about the same size. |
| j4work | IntObjectConcurrentSkipListMap | container + the index and node objects on the search path, no key object | structural: the container, and from the first insertion a head node and a head index | The index towers are random coin flips (one element in eight starts a tower); another run gives a structure of about the same size. |
| j4work | LongIntConcurrentSkipListMap | container + the index and node objects on the search path, no key object | structural: the container, and from the first insertion a head node and a head index | The index towers are random coin flips (one element in eight starts a tower); another run gives a structure of about the same size. |
| j4work | LongLongConcurrentSkipListMap | container + the index and node objects on the search path, no key object | structural: the container, and from the first insertion a head node and a head index | The index towers are random coin flips (one element in eight starts a tower); another run gives a structure of about the same size. |
| j4work | LongDoubleConcurrentSkipListMap | container + the index and node objects on the search path, no key object | structural: the container, and from the first insertion a head node and a head index | The index towers are random coin flips (one element in eight starts a tower); another run gives a structure of about the same size. |
| j4work | LongObjectConcurrentSkipListMap | container + the index and node objects on the search path, no key object | structural: the container, and from the first insertion a head node and a head index | The index towers are random coin flips (one element in eight starts a tower); another run gives a structure of about the same size. |
| extracted | ConcurrentHashMap | 4: map, table, node, key | constant DEFAULT_CAPACITY = 16 slots on first put; constructor argument | - |
| fastutil | Object2ObjectOpenHashMap | 3: map, key array, key | constant DEFAULT_INITIAL_SIZE = 16 expected entries: 33-slot key and value arrays (32 and the null-key slot) | - |
| fastutil | Object2ObjectArrayMap (linear scan) | linear scan: map, key array, then the keys | structural: exact-size key and value arrays | - |
| fastutil | Int2ObjectOpenHashMap | 3: map, key array (hit), value array | constant DEFAULT_INITIAL_SIZE = 16 expected entries: 33-slot int and value arrays | - |
| fastutil | Int2IntOpenHashMap | 3: map, key array (hit), value array | constant DEFAULT_INITIAL_SIZE = 16 expected entries: 33-slot int and int arrays | - |
| fastutil | Int2LongOpenHashMap | 3: map, key array (hit), value array | constant DEFAULT_INITIAL_SIZE = 16 expected entries: 33-slot int and long arrays | - |
| fastutil | Int2DoubleOpenHashMap | 3: map, key array (hit), value array | constant DEFAULT_INITIAL_SIZE = 16 expected entries: 33-slot int and double arrays | - |
| fastutil | Int2ObjectArrayMap (linear scan) | linear scan: map, key array, value array | structural: exact-size int and value arrays | - |
| fastutil | Long2ObjectOpenHashMap | 3: map, key array (hit), value array | constant DEFAULT_INITIAL_SIZE = 16 expected entries: 33-slot long and value arrays | - |
| fastutil | Long2IntOpenHashMap | 3: map, key array (hit), value array | constant DEFAULT_INITIAL_SIZE = 16 expected entries: 33-slot long and int arrays | - |
| fastutil | Long2LongOpenHashMap | 3: map, key array (hit), value array | constant DEFAULT_INITIAL_SIZE = 16 expected entries: 33-slot long and long arrays | - |
| fastutil | Long2DoubleOpenHashMap | 3: map, key array (hit), value array | constant DEFAULT_INITIAL_SIZE = 16 expected entries: 33-slot long and double arrays | - |
| fastutil | Long2ObjectArrayMap (linear scan) | linear scan: map, key array, value array | structural: exact-size long and value arrays | - |
| Eclipse | UnifiedMap | 3: map, table (key and value interleaved), key | constant DEFAULT_INITIAL_CAPACITY = 8 expected entries: 16 buckets, key and value interleaved, allocated at construction | - |
| Eclipse | IntObjectHashMap | 3: map, key array (hit), value array | constant DEFAULT_INITIAL_CAPACITY = 8 expected entries: 16-slot key and value arrays allocated at construction | - |
| Eclipse | IntIntHashMap | 2: map, key and value array (interleaved, hit) | constant DEFAULT_INITIAL_CAPACITY = 8 expected entries: 16 slots, key and value interleaved in one int array, allocated at construction | - |
| Eclipse | IntLongHashMap | 3: map, key array (hit), value array | constant DEFAULT_INITIAL_CAPACITY = 8 expected entries: 16-slot int key and long value arrays allocated at construction | - |
| Eclipse | IntDoubleHashMap | 3: map, key array (hit), value array | constant DEFAULT_INITIAL_CAPACITY = 8 expected entries: 16-slot int key and double value arrays allocated at construction | - |
| Eclipse | LongObjectHashMap | 3: map, key array (hit), value array | constant DEFAULT_INITIAL_CAPACITY = 8 expected entries: 16-slot key and value arrays allocated at construction | - |
| Eclipse | LongIntHashMap | 3: map, key array (hit), value array | constant DEFAULT_INITIAL_CAPACITY = 8 expected entries: 16-slot long key and int value arrays allocated at construction | - |
| Eclipse | LongLongHashMap | 2: map, key and value array (interleaved, hit) | constant DEFAULT_INITIAL_CAPACITY = 8 expected entries: 16 slots, key and value interleaved in one long array, allocated at construction | - |
| Eclipse | LongDoubleHashMap | 3: map, key array (hit), value array | constant DEFAULT_INITIAL_CAPACITY = 8 expected entries: 16-slot long key and double value arrays allocated at construction | - |
| JCTools | NonBlockingHashMap | 3: map, key-value array, key | constant MIN_SIZE = 8 requested entries; the empty map holds a 66-element key-value array | An empty map already holds 13 objects: three concurrent counter tables (a 144-byte long array each), a 144-byte int array and the key-value array. |
| JCTools | NonBlockingHashMapLong | 3: map, key array (hit), value array | constant MIN_SIZE = 16 requested entries | - |
| Scala | TrieMap | about 5: map, root indirection node, branch node (one level per five hash bits), entry node, key | structural: a root indirection node and an empty branch node, no table | - |
| JDK | Map.copyOf (immutable) | 3: map, array of key and value pairs, key | structural: exact-size open-addressing array; the empty map is a shared constant | - |
| floor | COW floor: map, holder reference (computed) | 1 to 2: the holder, then the array | structural: exact-size arrays | Computed, not built: holder reference plus exact-size arrays; EMPTY shares a constant empty array; reported up to MEDIUM. |
| floor | COW floor: map, holder object (computed) | 1 to 2: the holder, then the array | structural: exact-size arrays | Computed, not built: holder object plus exact-size arrays; EMPTY shares a constant empty array; reported up to MEDIUM. |
| floor | COW floor: map, holder reference, primitive keys (computed) | 1 to 2: the holder, then the array | structural: exact-size arrays | Computed, not built: holder reference plus exact-size arrays; EMPTY shares a constant empty array; reported up to MEDIUM. |
| floor | COW floor: map, holder object, primitive keys (computed) | 1 to 2: the holder, then the array | structural: exact-size arrays | Computed, not built: holder object plus exact-size arrays; EMPTY shares a constant empty array; reported up to MEDIUM. |
