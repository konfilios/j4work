# Lists: hand-stated facts per row

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-c9db66c731cd`.

**What does a lookup touch in each list, and what decides its bytes at ONE?**

Up: [lists](README.md), [space scorecard](../README.md). Other families: [maps](../maps/README.md),
[sets](../sets/README.md). Data: [space-c9db66c731cd.json](../../../../../data/scorecard/space-c9db66c731cd.json).

Not measured. **Lookup objects** is the number of objects a successful lookup touches, container and key included
(dimension A5). **Minimum** names the constant or parameter that decides the bytes at ONE (dimension A9); the number
itself is in the ONE column of the key-kind pages. The semantic facts about the JDK rows are in
[scorecard facts](../../scorecard-facts.md).

| implementation | class | Lookup objects | Minimum (A9) | Note |
|----------------|-------|----------------|--------------|------|
| JDK | ArrayList | linear scan of the elements: list, array, then the keys | constant DEFAULT_CAPACITY = 10 on first add; a shared empty array before that | - |
| JDK | LinkedList | linear scan of the elements: list, then a node per element | structural: one node per element, nothing when empty | - |
| JDK | CopyOnWriteArrayList (weak floor: 2-3 objects) | linear scan of the elements: list, array, then the keys | structural: an exact-size array, rebuilt on every write | - |
| JDK | Vector | linear scan of the elements: list, array, then the keys | constant: 10 slots allocated at construction, even when empty | - |
| JDK | ConcurrentLinkedQueue | linear scan of the elements: queue, then a node per element | structural: one dummy node at construction | - |
| JDK | ConcurrentLinkedDeque | linear scan of the elements: deque, then a node per element | structural: one dummy node at construction | - |
| floor | COW floor: list, holder reference (computed) | 1 to 2: the holder, then the array | structural: exact-size arrays | Computed, not built: holder reference plus exact-size arrays; EMPTY shares a constant empty array; reported up to MEDIUM. |
| floor | COW floor: list, holder object (computed) | 1 to 2: the holder, then the array | structural: exact-size arrays | Computed, not built: holder object plus exact-size arrays; EMPTY shares a constant empty array; reported up to MEDIUM. |
