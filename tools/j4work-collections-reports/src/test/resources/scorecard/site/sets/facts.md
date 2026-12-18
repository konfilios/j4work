# Sets: hand-stated facts per row

Deep sizes measured with JOL 0.17 on JDK 21.0.12.1, run `space-fixture`.

**What does a lookup touch in each set, and what decides its bytes at ONE?**

Up: [sets](README.md), [space scorecard](../README.md). Other families: [maps](../maps/README.md),
[lists](../lists/README.md). Data: [space-fixture.json](../../../../../data/scorecard/space-fixture.json).

Not measured. **Lookup objects** is the number of objects a successful lookup touches, container and key included
(dimension A5). **Minimum** names the constant or parameter that decides the bytes at ONE (dimension A9); the number
itself is in the ONE column of the key-kind pages. The semantic facts about the JDK rows are in
[scorecard facts](../../scorecard-facts.md).

| implementation | class | Lookup objects | Minimum (A9) | Note |
|----------------|-------|----------------|--------------|------|
| j4work | ConcurrentHashSet | 4: set, table, node, key | constant: 16 slots on first add; constructor argument | - |
| floor | COW floor: set, holder reference (computed) | 1 to 2: the holder, then the array | structural: exact-size arrays | Computed, not built: holder reference plus exact-size arrays; EMPTY shares a constant empty array; reported up to MEDIUM. |
