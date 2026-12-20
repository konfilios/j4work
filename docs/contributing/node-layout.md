# Node layout

Up: [contributing](README.md).

Every node class of the table has a pinned instance size and a pinned offset for every field, own and inherited, under
four object layouts: the running JDK's (a 12-byte header, compressed references), simulated compact object headers
(8 bytes; JOL 0.17's Lilliput model with the 8-byte header of the shipped experiment), and each of the two with wide
(uncompressed) references. The gate is `NodeLayoutTest` in the `chm` test package.

## The rule

1. **Size and offsets are pinned.** Each of the twenty-two node classes (`HashNode`, `KeyedNode`, `TreeNode`,
   `MapNode`, `MapTreeNode`, `SetNode`, `SetTreeNode`, `ForwardingNode`, `ReservationNode`, `TreeBin`, and the generated
   primitive layer's `IntKeyedNode`, `IntObjectNode`, `IntIntNode`, `LongKeyedNode`, `LongObjectNode`, `LongIntNode`,
   `LongLongNode`, `LongDoubleNode`, `IntLongNode`, `IntDoubleNode`, `IntSetNode` and `LongSetNode`) is asserted, under
   all four models, to have the instance size and the field offsets in the tables below. Adding, removing, retyping or
   reordering a field of a node, or of a class a node extends, fails the build until the test's table is re-pinned in
   the same commit as the change and this page is updated.
2. **No new internal hole.** Under the two compressed-reference models, bytes between two fields are asserted to be
   zero for every class except the classes in the allow-list below. The allow-list is a policy table, not a per-site
   suppression. A new hole fails the build until it is either removed or ruled into the table, with its cause and
   status. Under wide references the hole is pinned as measured (see "Reference width dominates").
3. **Free tail bytes are pinned, not forbidden.** The padding after the last field, up to the 8-byte alignment, is
   never asserted to be zero. It is reported below as a design input.
4. **A child may not add a sub-8-byte field when its parent ends 8-aligned without re-pinning.** Such a field costs a
   whole 8 bytes on that model.

## What the free bytes mean

A field of up to that many bytes added to a class costs nothing on that model, and a field that does not fit costs 8
bytes. A class with 4 free bytes under one model usually has 0 under the other (the headers differ by 4 bytes), so a
sub-8-byte field is free on one model and costs 8 bytes on the other. That is why every model is pinned: a size that
looks free on the current layout is not free once compact headers are on.

## Pinned layouts

Tables list every field with its offset in bytes; `Hole` is the bytes between two fields, `Free tail` the padding after
the last one.

### Current VM layout (12-byte header, compressed references)

| Class | Size | Free tail | Hole | Offsets |
|-------|-----:|----------:|-----:|---------|
| `HashNode` | 24 | 4 | 0 | hash 12, next 16 |
| `KeyedNode` | 24 | 0 | 0 | hash 12, next 16, key 20 |
| `TreeNode` | 48 | 4 | 3 | hash 12, next 16, key 20, red 24, parent 28, left 32, right 36, prev 40 |
| `MapNode` | 32 | 4 | 0 | hash 12, next 16, key 20, value 24 |
| `MapTreeNode` | 48 | 0 | 3 | hash 12, next 16, key 20, red 24, parent 28, left 32, right 36, prev 40, value 44 |
| `SetNode` | 24 | 0 | 0 | hash 12, next 16, key 20 |
| `SetTreeNode` | 48 | 4 | 3 | hash 12, next 16, key 20, red 24, parent 28, left 32, right 36, prev 40 |
| `ForwardingNode` | 24 | 0 | 0 | hash 12, next 16, nextTable 20 |
| `ReservationNode` | 24 | 4 | 0 | hash 12, next 16 |
| `TreeBin` | 40 | 4 | 0 | hash 12, next 16, lockState 20, root 24, first 28, waiter 32 |
| `IntKeyedNode` | 24 | 0 | 0 | hash 12, next 16, key 20 |
| `IntObjectNode` | 32 | 4 | 0 | hash 12, next 16, key 20, value 24 |
| `LongKeyedNode` | 32 | 0 | 4 | hash 12, next 16, key 24 |
| `LongObjectNode` | 32 | 0 | 0 | hash 12, next 16, value 20, key 24 |
| `IntIntNode` | 32 | 4 | 0 | hash 12, next 16, key 20, value 24 |
| `LongIntNode` | 32 | 0 | 0 | hash 12, next 16, value 20, key 24 |
| `LongLongNode` | 40 | 0 | 4 | hash 12, next 16, key 24, value 32 |
| `LongDoubleNode` | 40 | 0 | 4 | hash 12, next 16, key 24, value 32 |
| `IntLongNode` | 32 | 0 | 0 | hash 12, next 16, key 20, value 24 |
| `IntDoubleNode` | 32 | 0 | 0 | hash 12, next 16, key 20, value 24 |
| `IntSetNode` | 24 | 0 | 0 | hash 12, next 16, key 20 |
| `LongSetNode` | 32 | 0 | 4 | hash 12, next 16, key 24 |

### Simulated compact headers (8-byte header, compressed references)

| Class | Size | Free tail | Hole | Offsets |
|-------|-----:|----------:|-----:|---------|
| `HashNode` | 16 | 0 | 0 | hash 8, next 12 |
| `KeyedNode` | 24 | 4 | 0 | hash 8, next 12, key 16 |
| `TreeNode` | 40 | 0 | 3 | hash 8, next 12, key 16, red 20, parent 24, left 28, right 32, prev 36 |
| `MapNode` | 24 | 0 | 0 | hash 8, next 12, key 16, value 20 |
| `MapTreeNode` | 48 | 4 | 3 | hash 8, next 12, key 16, red 20, parent 24, left 28, right 32, prev 36, value 40 |
| `SetNode` | 24 | 4 | 0 | hash 8, next 12, key 16 |
| `SetTreeNode` | 40 | 0 | 3 | hash 8, next 12, key 16, red 20, parent 24, left 28, right 32, prev 36 |
| `ForwardingNode` | 24 | 4 | 0 | hash 8, next 12, nextTable 16 |
| `ReservationNode` | 16 | 0 | 0 | hash 8, next 12 |
| `TreeBin` | 32 | 0 | 0 | hash 8, next 12, lockState 16, root 20, first 24, waiter 28 |
| `IntKeyedNode` | 24 | 4 | 0 | hash 8, next 12, key 16 |
| `IntObjectNode` | 24 | 0 | 0 | hash 8, next 12, key 16, value 20 |
| `LongKeyedNode` | 24 | 0 | 0 | hash 8, next 12, key 16 |
| `LongObjectNode` | 32 | 4 | 0 | hash 8, next 12, key 16, value 24 |
| `IntIntNode` | 24 | 0 | 0 | hash 8, next 12, key 16, value 20 |
| `LongIntNode` | 32 | 4 | 0 | hash 8, next 12, key 16, value 24 |
| `LongLongNode` | 32 | 0 | 0 | hash 8, next 12, key 16, value 24 |
| `LongDoubleNode` | 32 | 0 | 0 | hash 8, next 12, key 16, value 24 |
| `IntLongNode` | 32 | 0 | 4 | hash 8, next 12, key 16, value 24 |
| `IntDoubleNode` | 32 | 0 | 4 | hash 8, next 12, key 16, value 24 |
| `IntSetNode` | 24 | 4 | 0 | hash 8, next 12, key 16 |
| `LongSetNode` | 24 | 0 | 0 | hash 8, next 12, key 16 |

### Current header, wide references (12-byte header)

| Class | Size | Free tail | Hole | Offsets |
|-------|-----:|----------:|-----:|---------|
| `HashNode` | 24 | 0 | 0 | hash 12, next 16 |
| `KeyedNode` | 32 | 0 | 0 | hash 12, next 16, key 24 |
| `TreeNode` | 72 | 0 | 7 | hash 12, next 16, key 24, red 32, parent 40, left 48, right 56, prev 64 |
| `MapNode` | 40 | 0 | 0 | hash 12, next 16, key 24, value 32 |
| `MapTreeNode` | 80 | 0 | 7 | hash 12, next 16, key 24, red 32, parent 40, left 48, right 56, prev 64, value 72 |
| `SetNode` | 32 | 0 | 0 | hash 12, next 16, key 24 |
| `SetTreeNode` | 72 | 0 | 7 | hash 12, next 16, key 24, red 32, parent 40, left 48, right 56, prev 64 |
| `ForwardingNode` | 32 | 0 | 0 | hash 12, next 16, nextTable 24 |
| `ReservationNode` | 24 | 0 | 0 | hash 12, next 16 |
| `TreeBin` | 56 | 0 | 4 | hash 12, next 16, lockState 24, root 32, first 40, waiter 48 |
| `IntKeyedNode` | 32 | 4 | 0 | hash 12, next 16, key 24 |
| `IntObjectNode` | 40 | 0 | 4 | hash 12, next 16, key 24, value 32 |
| `LongKeyedNode` | 32 | 0 | 0 | hash 12, next 16, key 24 |
| `LongObjectNode` | 40 | 0 | 0 | hash 12, next 16, key 24, value 32 |
| `IntIntNode` | 32 | 0 | 0 | hash 12, next 16, key 24, value 28 |
| `LongIntNode` | 40 | 4 | 0 | hash 12, next 16, key 24, value 32 |
| `LongLongNode` | 40 | 0 | 0 | hash 12, next 16, key 24, value 32 |
| `LongDoubleNode` | 40 | 0 | 0 | hash 12, next 16, key 24, value 32 |
| `IntLongNode` | 40 | 0 | 4 | hash 12, next 16, key 24, value 32 |
| `IntDoubleNode` | 40 | 0 | 4 | hash 12, next 16, key 24, value 32 |
| `IntSetNode` | 32 | 4 | 0 | hash 12, next 16, key 24 |
| `LongSetNode` | 32 | 0 | 0 | hash 12, next 16, key 24 |

### Compact headers, wide references (8-byte header)

| Class | Size | Free tail | Hole | Offsets |
|-------|-----:|----------:|-----:|---------|
| `HashNode` | 24 | 0 | 4 | hash 8, next 16 |
| `KeyedNode` | 32 | 0 | 4 | hash 8, next 16, key 24 |
| `TreeNode` | 64 | 0 | 3 | hash 8, red 12, next 16, key 24, parent 32, left 40, right 48, prev 56 |
| `MapNode` | 40 | 0 | 4 | hash 8, next 16, key 24, value 32 |
| `MapTreeNode` | 72 | 0 | 3 | hash 8, red 12, next 16, key 24, parent 32, left 40, right 48, prev 56, value 64 |
| `SetNode` | 32 | 0 | 4 | hash 8, next 16, key 24 |
| `SetTreeNode` | 64 | 0 | 3 | hash 8, red 12, next 16, key 24, parent 32, left 40, right 48, prev 56 |
| `ForwardingNode` | 32 | 0 | 4 | hash 8, next 16, nextTable 24 |
| `ReservationNode` | 24 | 0 | 4 | hash 8, next 16 |
| `TreeBin` | 48 | 0 | 0 | hash 8, lockState 12, next 16, root 24, first 32, waiter 40 |
| `IntKeyedNode` | 24 | 0 | 0 | hash 8, key 12, next 16 |
| `IntObjectNode` | 32 | 0 | 0 | hash 8, key 12, next 16, value 24 |
| `LongKeyedNode` | 32 | 0 | 4 | hash 8, next 16, key 24 |
| `LongObjectNode` | 40 | 0 | 4 | hash 8, next 16, key 24, value 32 |
| `IntIntNode` | 32 | 4 | 0 | hash 8, key 12, next 16, value 24 |
| `LongIntNode` | 32 | 0 | 0 | hash 8, value 12, next 16, key 24 |
| `LongLongNode` | 40 | 0 | 4 | hash 8, next 16, key 24, value 32 |
| `LongDoubleNode` | 40 | 0 | 4 | hash 8, next 16, key 24, value 32 |
| `IntLongNode` | 32 | 0 | 0 | hash 8, key 12, next 16, value 24 |
| `IntDoubleNode` | 32 | 0 | 0 | hash 8, key 12, next 16, value 24 |
| `IntSetNode` | 24 | 0 | 0 | hash 8, key 12, next 16 |
| `LongSetNode` | 32 | 0 | 4 | hash 8, next 16, key 24 |

## Reference width dominates

Wide references add 8 bytes to the keyed node (32 against 24) and 8 to 16 bytes to the map node (40 against 32 under
the current header, 40 against 24 under compact headers), more than compact headers save. The set's 8 bytes per
element over the map returns under wide references (32 against 40), because a wide key reference costs the map node an
extra value reference. Our hosts run compressed references, so the two compressed models carry the strict rule; under
wide references the holes are pinned as measured and are structural: a 4-byte int `hash` ahead of 8-byte references
that must start 8-aligned (a 4-byte hole at offset 12 under compact headers, and the tree nodes' flag hole of 3 or 7
bytes).

## Findings from the layout gate

- **The set's per-node saving exists only under the current header.** `SetNode` is 24 bytes and `MapNode` 32 under the
  current layout, so a set saves 8 bytes per element. Under compact headers both are 24 bytes (a `SetNode` is 20 bytes
  of fields rounded up, with 4 free), so the set then saves only the key-set view objects. `SetFootprintTest` keeps the
  set-versus-key-set assertion, which holds on the running layout, and takes the node sizes from the pinned constants.
- **Free bytes to spend.** `SetNode` has 4 free bytes under compact headers, `MapNode` 4 under the current header,
  `KeyedNode` and `ForwardingNode` 4 under compact headers, `HashNode`, `ReservationNode` and `TreeBin` 4 under the
  current header.

## Allow-list of internal holes

| Class family | Hole | Cause | Ruling |
|--------------|-----:|-------|--------|
| `TreeNode`, `MapTreeNode`, `SetTreeNode` | 3 bytes after `boolean red` | HotSpot places the 1-byte flag after the superclass fields and aligns the following reference | Accepted: the boolean is kept for oracle parity, and the 3-byte hole is pinned |
| `IntLongNode`, `IntDoubleNode` (generated, `chm.primitive.map`) | none under the current header, 4 bytes before `value` under compact headers | The mirror image of the long-key nodes: under the compact header the superclass fields `hash`, `next` and the `int` key end at 20 and an 8-byte `value` must start at 24; no field of ours can fill the gap (a map node adds nothing else) and HotSpot lays out superclass fields first, so no reordering is available | Accepted, allow-listed beside `LongKeyedNode`, pinned exactly per model (0 current, 4 compact) |
| `LongLongNode`, `LongDoubleNode` (generated, `chm.primitive.map`) | 4 bytes before `key` under the current header, none under compact headers | The same hole as `LongKeyedNode`: an 8-byte key starts 8-aligned after the 4-byte hash and the reference, and the 8-byte value starts after the key, so unlike the object or int value it cannot fill the hole | Accepted, allow-listed beside `LongKeyedNode`, pinned exactly per model (4 current, 0 compact) |
| `LongKeyedNode` (generated, `chm.internal.primitive`), `LongSetNode` (generated, `chm.primitive.set`) | 4 bytes before `key` under the current header, none under compact headers | An 8-byte key starts 8-aligned after the 4-byte hash and the reference; `LongKeyedNode` is abstract and measured alone, and `LongObjectNode` puts its value reference into the hole, so the object node has none; `LongSetNode` adds no field, so it keeps the hole | Accepted: `LongKeyedNode` is pinned exactly per model (4 current, 0 compact; `LongObjectNode` 0 and 0). A long set element keeps the hole (32 bytes against 24 for an int one): `LongSetNode` is measured at 4 and 0 |

## How to regenerate

Run

```
./mvnw -B -o test -pl :j4work-collections -am -Dtest=NodeLayoutTest -Dsurefire.failIfNoSpecifiedTests=false
```

and read the assertion message: it names the class, the model and the actual value. The last option is needed because
the modules that are built along with this one have no test of that name. To see a whole layout, print `ClassLayout.parseClass(type).toPrintable()` and the same
call with the simulated layouter (a `HotSpotLayouter` over `Model64_Lilliput(true, 8, false)` for JDK 21, the layouter
of `HeaderModel.COMPACT` in the benchmarks module). Then edit the table in `NodeLayoutTest` and the four tables above in the
same commit.
