# Sets: instance sizes

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-30f6471502b0`.

**How many bytes is each object a set allocates?**

Up: [sets](README.md), [space scorecard](../README.md). Other families: [maps](../maps/README.md),
[lists](../lists/README.md). Data: [space-30f6471502b0.json](../../../../../data/scorecard/space-30f6471502b0.json).

Bytes of one instance, from JOL's layout of the class (alignment padding included): under the default header on JDK 21,
and measured on JDK 25 with compact object headers (`-XX:+UseCompactObjectHeaders`), which is the tick on each bar.
Classes that serve both maps and sets, such as the shared table core, are listed on both families' pages.

![Instance size of one object, default header, 27 classes: from 16 B (HashSet) to 152 B (chm.internal.table.CounterCell). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/objects-instance-sizes.svg)

| implementation | class | Default header | Compact headers (JDK 25) |
|----------------|-------|---------------:|-------------------------:|
| JDK | `java.util.HashSet` | 16 | 16 |
| JDK | `java.util.concurrent.CopyOnWriteArraySet` | 16 | 16 |
| JDK | `java.util.concurrent.ConcurrentHashMap$KeySetView` | 24 | 16 |
| j4work | `org.j4work.collections.chm.generic.map.ConcurrentHashMapKeySetView` | 24 | 16 |
| j4work | `org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet` | 48 | 48 |
| j4work | `org.j4work.collections.chm.internal.table.ConcurrentHashTable` | 48 | 48 |
| j4work | `org.j4work.collections.chm.generic.set.SetNode` | 24 | 24 |
| j4work | `org.j4work.collections.chm.generic.set.SetTreeNode` | 48 | 40 |
| j4work | `org.j4work.collections.chm.internal.bin.TreeBin` | 40 | 32 |
| j4work | `org.j4work.collections.chm.internal.bin.ForwardingNode` | 24 | 24 |
| j4work | `org.j4work.collections.chm.internal.bin.ReservationNode` | 24 | 16 |
| j4work | `org.j4work.collections.chm.internal.table.CounterCell` | 152 | 144 |
| j4work | `org.j4work.collections.chm.internal.table.Traverser` | 48 | 40 |
| j4work | `org.j4work.collections.skiplist.primitive.set.IntConcurrentSkipListSet` | 24 | 16 |
| j4work | `org.j4work.collections.skiplist.primitive.set.IntSetNode` | 24 | 16 |
| j4work | `org.j4work.collections.skiplist.primitive.set.IntSetIndex` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.set.IntSkipListSetView` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.set.IntSkipListCursor` | 40 | 32 |
| j4work | `org.j4work.collections.skiplist.primitive.set.LongConcurrentSkipListSet` | 24 | 16 |
| j4work | `org.j4work.collections.skiplist.primitive.set.LongSetNode` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.set.LongSetIndex` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.set.LongSkipListSetView` | 32 | 32 |
| j4work | `org.j4work.collections.skiplist.primitive.set.LongSkipListCursor` | 48 | 48 |
| j4work | `org.j4work.collections.skiplist.fastutil.FastutilIntConcurrentSkipListSet` | 24 | 16 |
| j4work | `org.j4work.collections.skiplist.fastutil.IntSortedSetView` | 32 | 24 |
| j4work | `org.j4work.collections.skiplist.fastutil.FastutilLongConcurrentSkipListSet` | 24 | 16 |
| j4work | `org.j4work.collections.skiplist.fastutil.LongSortedSetView` | 40 | 32 |
