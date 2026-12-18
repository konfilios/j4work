# 02 Node family

Up: [How it works](README.md). Previous: [01 Table and bins](01-table-and-bins.md). Next: [03 Counter cells](03-counter-cells.md).

Everything a bucket holds is a `HashNode`. It is either an element, an `ElementNode` that is linked into the chain of
its bucket, or a control node, which stands in a slot to say what is happening to the bucket and carries no key.
Elements are a keyed node (a key, and for a map a value) in two forms, a plain chain node and a tree node, and a mirror
family for `int` keys. Every concrete class is final and has exactly the fields it needs. A reader sees a node fully
constructed because `hash` and `key` are final and `next` and `value` are volatile.

## What it is

![Class diagram. Classes: HashNode; ElementNode; ForwardingNode; ReservationNode; TreeBin; KeyedNode; IntKeyedNode; MapNode; SetNode; TreeNode; MapTreeNode; SetTreeNode; IntObjectNode. Inheritance: ElementNode extends HashNode; ForwardingNode extends HashNode; ReservationNode extends HashNode; TreeBin extends HashNode; KeyedNode extends ElementNode; IntKeyedNode extends ElementNode; MapNode extends KeyedNode; SetNode extends KeyedNode; TreeNode extends KeyedNode; MapTreeNode extends TreeNode; SetTreeNode extends TreeNode; IntObjectNode extends IntKeyedNode.](figures/02-node-family-classes.svg)

The element side has one branch for object keys (`KeyedNode`, with `MapNode` and `SetNode` for chain nodes and
`TreeNode` with `MapTreeNode` and `SetTreeNode` for tree buckets) and one for `int` keys (`IntKeyedNode` and
`IntObjectNode`, which are generated into the `primitive` package, together with the `long` pair). The control side has
three classes, one for each state a bucket can be in besides "a chain": moved, reserved, or a tree.

A map chain holds `MapNode`s. A bucket that is a tree has a `TreeBin` in the slot, and the tree and the list that hang
from it hold `MapTreeNode`s (`SetTreeNode`s for a set).

To find an element, a reader reads the volatile field `table` once, reads the slot with an acquire read through
`TableAccess.nodeAt`, and then walks: the final fields `hash` and `key` of a node are compared, and the volatile `next`
leads to the following node. In a tree bucket the `TreeBin` answers `find` for its bucket instead. That is why `hash`
and `key` are final (nothing to order), `next` and `value` are volatile (a reader takes what a writer last stored) and
the slot is read with acquire (a node seen through it is seen fully constructed).

The link `next` is typed `ElementNode`, not `KeyedNode`, because the `int`-keyed branch is an `ElementNode` that is not
a `KeyedNode`; the walks over object-keyed chains therefore cast, in the named helpers of invariant 6. `SetNode` and
`SetTreeNode` add no field to their parents, and exist for three reasons: the copy methods are abstract, so every
payload class must say how to copy its payload (a set element has none, and says so by being its own class); each copy
site then sees two final receiver classes per table kind, which the JIT inlines; and they are the target of the layer's
boundary cast, the one unchecked cast by which a layer takes a node from the key-free core and views it as its own node
class.

## Fields

Only own fields are listed; a class has the fields of everything above it as well.

| Class | Own fields | Kind | Who writes them, and when |
|-------|-----------|------|---------------------------|
| `HashNode` | `hash` | final `int` | the constructor |
| `HashNode` | `next` | volatile `ElementNode` | the thread that holds the bin lock: when a node is appended or unlinked, or by a constructor |
| `ElementNode` | none | | |
| `KeyedNode<K>` | `key` | final `K` | the constructor |
| `MapNode<K,V>` | `value` | volatile `V` | the constructor, then the bin update that replaces the value, under the bin lock |
| `SetNode<E>` | none | | |
| `TreeNode<K>` | `parent`, `left`, `right`, `prev` | plain `TreeNode<K>` | `TreeBin`, under the bin lock and the tree's write lock |
| `TreeNode<K>` | `red` | plain `boolean` | `TreeBin` and `RedBlackBalancing`, under the same locks |
| `MapTreeNode<K,V>` | `value` | volatile `V` | as for `MapNode` |
| `SetTreeNode<E>` | none | | |
| `ForwardingNode` | `nextTable` | final `HashNode[]` | the constructor, once per resize |
| `ReservationNode` | none | | |
| `TreeBin<K>` | `root` | plain `TreeNode<K>` | the tree code, under the bin lock and the write lock |
| `TreeBin<K>` | `first` | volatile `TreeNode<K>` | the constructor, and tree updates under the bin lock |
| `TreeBin<K>` | `waiter` | volatile `Thread` | a writer waiting for readers to leave the tree |
| `TreeBin<K>` | `lockState` | volatile `int` | readers entering and leaving, and the writer, by compare-and-set |
| `IntKeyedNode` | `key` | final `int` | the constructor |
| `IntObjectNode<V>` | `value` | volatile `V` | as for `MapNode` |

## Invariants

1. `hash` is non-negative for every element node and negative for every control node. `NodeHash.spreadHash` clears the
   sign bit of an element's hash, and the constructors of `ForwardingNode`, `ReservationNode` and `TreeBin` pass
   `NodeHash.FORWARDING_HASH`, `RESERVATION_HASH` and `TREE_BIN_HASH`.
2. A control node is never linked into a chain: the link `HashNode.next` has the type `ElementNode`, and a control node
   is not one. A control node is only ever the first thing in a slot.
3. A control node has no key. `ForwardingNode`, `ReservationNode` and `TreeBin` extend `HashNode` directly, and only
   `KeyedNode` and `IntKeyedNode` declare a key, so a method that needs a key takes one of those and no reader has to
   ask whether the key is there.
4. The key of a keyed node is never null. `ViewlessConcurrentHashMap.put` rejects a null key with
   `Objects.requireNonNull` before a node is built, and so does every other entry point that builds one.
5. A node class that carries a payload copies it. `KeyedNode.copyWithNext` and `KeyedNode.copyAsTreeNode` are abstract,
   so `MapNode`, `SetNode` and the tree classes each have to say how to copy theirs; resize and untreeify copy nodes
   through them without knowing what they hold.
6. A chain holds nodes of one key type. The one cast that says so for a map is `MapNodes.boundary`, for a set
   `SetNodes.boundary`, and the walks of the core use `KeyedNode.nextKeyed` and `TreeNode.nextTree`; each has one
   statement-scoped unchecked cast and a comment.
7. The links of a tree (`parent`, `left`, `right`, `red`) are changed only by `TreeBin` code, while the bin lock and the
   tree's write lock are held. `prev` and `next` describe the same list in two directions.

## Figures

The layouts below are computed by the JOL layouter. The `current` strip is the simulated model with a 12-byte header and
4-byte references, and `compact` is the simulated 8-byte header; `NodeLayoutTest` in `j4work-collections` pins both and
compares the first with the running virtual machine, and a test of the manual generator checks that every size and
offset drawn here is the one on the page [node layout](../contributing/node-layout.md).

![HashNode under the current layout (12-byte header) is 24 bytes: header at 0 (12 bytes), hash at 12 (4 bytes), next at 16 (4 bytes), free at 20 (4 bytes). HashNode under the compact-header layout (8-byte header) is 16 bytes: header at 0 (8 bytes), hash at 8 (4 bytes), next at 12 (4 bytes). KeyedNode under the current layout (12-byte header) is 24 bytes: header at 0 (12 bytes), hash at 12 (4 bytes), next at 16 (4 bytes), key at 20 (4 bytes). KeyedNode under the compact-header layout (8-byte header) is 24 bytes: header at 0 (8 bytes), hash at 8 (4 bytes), next at 12 (4 bytes), key at 16 (4 bytes), free at 20 (4 bytes). MapNode under the current layout (12-byte header) is 32 bytes: header at 0 (12 bytes), hash at 12 (4 bytes), next at 16 (4 bytes), key at 20 (4 bytes), value at 24 (4 bytes), free at 28 (4 bytes). MapNode under the compact-header layout (8-byte header) is 24 bytes: header at 0 (8 bytes), hash at 8 (4 bytes), next at 12 (4 bytes), key at 16 (4 bytes), value at 20 (4 bytes). SetNode under the current layout (12-byte header) is 24 bytes: header at 0 (12 bytes), hash at 12 (4 bytes), next at 16 (4 bytes), key at 20 (4 bytes). SetNode under the compact-header layout (8-byte header) is 24 bytes: header at 0 (8 bytes), hash at 8 (4 bytes), next at 12 (4 bytes), key at 16 (4 bytes), free at 20 (4 bytes). IntKeyedNode under the current layout (12-byte header) is 24 bytes: header at 0 (12 bytes), hash at 12 (4 bytes), next at 16 (4 bytes), key at 20 (4 bytes). IntKeyedNode under the compact-header layout (8-byte header) is 24 bytes: header at 0 (8 bytes), hash at 8 (4 bytes), next at 12 (4 bytes), key at 16 (4 bytes), free at 20 (4 bytes). IntObjectNode under the current layout (12-byte header) is 32 bytes: header at 0 (12 bytes), hash at 12 (4 bytes), next at 16 (4 bytes), key at 20 (4 bytes), value at 24 (4 bytes), free at 28 (4 bytes). IntObjectNode under the compact-header layout (8-byte header) is 24 bytes: header at 0 (8 bytes), hash at 8 (4 bytes), next at 12 (4 bytes), key at 16 (4 bytes), value at 20 (4 bytes).](figures/layout-chain-nodes.svg)

The chain nodes. Look at `HashNode`, the smallest: header, `hash` at offset 12, `next` at 16, and four free bytes under
the current layout, none under the compact one. Each class below it adds exactly its own field. A `MapNode` is a
`KeyedNode` plus a volatile `value`, and a `SetNode` adds nothing to a `KeyedNode`. The two `Int` classes keep the key
as an `int`, and because an `int` and a compressed reference are both 4 bytes, `IntKeyedNode` and `KeyedNode` have the
same size under both layouts drawn.

![TreeNode under the current layout (12-byte header) is 48 bytes: header at 0 (12 bytes), hash at 12 (4 bytes), next at 16 (4 bytes), key at 20 (4 bytes), red at 24 (1 byte), hole at 25 (3 bytes), parent at 28 (4 bytes), left at 32 (4 bytes), right at 36 (4 bytes), prev at 40 (4 bytes), free at 44 (4 bytes). TreeNode under the compact-header layout (8-byte header) is 40 bytes: header at 0 (8 bytes), hash at 8 (4 bytes), next at 12 (4 bytes), key at 16 (4 bytes), red at 20 (1 byte), hole at 21 (3 bytes), parent at 24 (4 bytes), left at 28 (4 bytes), right at 32 (4 bytes), prev at 36 (4 bytes). MapTreeNode under the current layout (12-byte header) is 48 bytes: header at 0 (12 bytes), hash at 12 (4 bytes), next at 16 (4 bytes), key at 20 (4 bytes), red at 24 (1 byte), hole at 25 (3 bytes), parent at 28 (4 bytes), left at 32 (4 bytes), right at 36 (4 bytes), prev at 40 (4 bytes), value at 44 (4 bytes). MapTreeNode under the compact-header layout (8-byte header) is 48 bytes: header at 0 (8 bytes), hash at 8 (4 bytes), next at 12 (4 bytes), key at 16 (4 bytes), red at 20 (1 byte), hole at 21 (3 bytes), parent at 24 (4 bytes), left at 28 (4 bytes), right at 32 (4 bytes), prev at 36 (4 bytes), value at 40 (4 bytes), free at 44 (4 bytes). SetTreeNode under the current layout (12-byte header) is 48 bytes: header at 0 (12 bytes), hash at 12 (4 bytes), next at 16 (4 bytes), key at 20 (4 bytes), red at 24 (1 byte), hole at 25 (3 bytes), parent at 28 (4 bytes), left at 32 (4 bytes), right at 36 (4 bytes), prev at 40 (4 bytes), free at 44 (4 bytes). SetTreeNode under the compact-header layout (8-byte header) is 40 bytes: header at 0 (8 bytes), hash at 8 (4 bytes), next at 12 (4 bytes), key at 16 (4 bytes), red at 20 (1 byte), hole at 21 (3 bytes), parent at 24 (4 bytes), left at 28 (4 bytes), right at 32 (4 bytes), prev at 36 (4 bytes).](figures/layout-tree-nodes.svg)

The tree nodes. A tree node adds `parent`, `left`, `right` and `prev`, four references, and the flag `red` to a keyed
node, which is why it is larger. Look at `red` and the hole after it: the 1-byte flag is followed by 3 bytes the virtual
machine cannot use, because the next field is a reference that must start on a 4-byte boundary. The flag is a `boolean`
for parity with the JDK class, and the hole is a ruled, pinned cost. A tree node is 48 bytes under the current layout,
against 32 for a `MapNode`.

![ForwardingNode under the current layout (12-byte header) is 24 bytes: header at 0 (12 bytes), hash at 12 (4 bytes), next at 16 (4 bytes), nextTable at 20 (4 bytes). ForwardingNode under the compact-header layout (8-byte header) is 24 bytes: header at 0 (8 bytes), hash at 8 (4 bytes), next at 12 (4 bytes), nextTable at 16 (4 bytes), free at 20 (4 bytes). ReservationNode under the current layout (12-byte header) is 24 bytes: header at 0 (12 bytes), hash at 12 (4 bytes), next at 16 (4 bytes), free at 20 (4 bytes). ReservationNode under the compact-header layout (8-byte header) is 16 bytes: header at 0 (8 bytes), hash at 8 (4 bytes), next at 12 (4 bytes). TreeBin under the current layout (12-byte header) is 40 bytes: header at 0 (12 bytes), hash at 12 (4 bytes), next at 16 (4 bytes), lockState at 20 (4 bytes), root at 24 (4 bytes), first at 28 (4 bytes), waiter at 32 (4 bytes), free at 36 (4 bytes). TreeBin under the compact-header layout (8-byte header) is 32 bytes: header at 0 (8 bytes), hash at 8 (4 bytes), next at 12 (4 bytes), lockState at 16 (4 bytes), root at 20 (4 bytes), first at 24 (4 bytes), waiter at 28 (4 bytes).](figures/layout-control-nodes.svg)

The control nodes. `ForwardingNode` is `HashNode` plus the pointer to the next table; `ReservationNode` is `HashNode`
and nothing else; `TreeBin` adds `lockState`, `root`, `first` and `waiter`. None has a key.

The sizes in one table, as computed for this page:

| Class | Current: size | free tail | Compact: size | free tail |
|-------|--------------:|----------:|--------------:|----------:|
| `HashNode` | 24 | 4 | 16 | 0 |
| `KeyedNode` | 24 | 0 | 24 | 4 |
| `TreeNode` | 48 | 4 | 40 | 0 |
| `MapNode` | 32 | 4 | 24 | 0 |
| `MapTreeNode` | 48 | 0 | 48 | 4 |
| `SetNode` | 24 | 0 | 24 | 4 |
| `SetTreeNode` | 48 | 4 | 40 | 0 |
| `ForwardingNode` | 24 | 0 | 24 | 4 |
| `ReservationNode` | 24 | 4 | 16 | 0 |
| `TreeBin` | 40 | 4 | 32 | 0 |
| `IntKeyedNode` | 24 | 0 | 24 | 4 |
| `IntObjectNode` | 32 | 4 | 24 | 0 |

## Where the reference does it differently

The JDK class has one `Node` class and gives a control node a null key. Here a control node is a different type with no
key field at all, so a null key can never reach code that expects an element, and the key of an element can be final and
non-null (see the [nullness contracts](../design/nullness-contracts.md)). The JDK keeps its node classes nested inside
the map; here each is a top-level class.

## Life

A node is created by an insertion, lives in a chain, may be copied into a tree node when its chain becomes a tree and
copied back when the tree shrinks, and is copied again for the half of a bucket that moves during a resize. A control
node is created for one purpose and discarded: a forwarding node when a bucket has moved, a reservation node for the
length of one compute, a tree bin for as long as the bucket is a tree. The conversions are chapter
[06](06-treeify-and-untreeify.md) and the resize chapter [05](05-lazy-allocation-and-resize.md).

## What this means for the code

- Add a field to a node only after reading the pinned layout: a field of up to the free tail bytes costs nothing, a
  larger one costs 8 bytes, and the free bytes differ between the two layouts.
- Take a key from a `KeyedNode`, never from a `HashNode`; if the node might be a control node, test its hash first.
- A new element class is `final`, implements `copyWithNext` (and `copyAsTreeNode` if it has a key), and has its own
  vocabulary entry in the manual generator.
- Do not widen the type of `next`; the chain walks rely on it being an `ElementNode` and on the cast helpers above.

## Check yourself

1. Which classes are the control nodes, and do they have a key?
2. What is the declared type of `next`, and why is it not `KeyedNode`?
3. Which node class does a map chain hold, and which class does a tree bucket of a map hold?
4. `SetNode` adds no field to `KeyedNode`. Why does it exist?
5. What are the size and the field offsets of a `MapNode` under the current layout?
6. Why is a tree node larger than a chain node, and what is the 3-byte hole?
7. Which fields of the nodes are volatile and which are final?
8. What is the boundary cast and where does a map have it?

Up: [How it works](README.md). Previous: [01 Table and bins](01-table-and-bins.md). Next: [03 Counter cells](03-counter-cells.md).
