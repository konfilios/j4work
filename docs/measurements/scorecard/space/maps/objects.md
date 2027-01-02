# Maps: instance sizes

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-30f6471502b0`.

**How many bytes is each object a map allocates?**

Up: [maps](README.md), [space scorecard](../README.md). Other families: [sets](../sets/README.md),
[lists](../lists/README.md). Data: [space-30f6471502b0.json](../../../../../data/scorecard/space-30f6471502b0.json).

Bytes of one instance, from JOL's layout of the class (alignment padding included): under the default header on JDK 21,
and measured on JDK 25 with compact object headers (`-XX:+UseCompactObjectHeaders`), which is the tick on each bar.
Classes that serve both maps and sets, such as the shared table core, are listed on both families' pages.

![Instance size of one object, default header, 86 classes: from 24 B (concurrent.ConcurrentSkipListMap$Node) to 152 B (chm.internal.table.CounterCell). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/objects-instance-sizes.svg)

| implementation | class | Default header | Compact headers (JDK 25) |
|----------------|-------|---------------:|-------------------------:|
| JDK | `java.util.HashMap` | 48 | 40 |
| JDK | `java.util.HashMap$Node` | 32 | 24 |
| JDK | `java.util.HashMap$TreeNode` | 56 | 56 |
| JDK | `java.util.LinkedHashMap$Entry` | 40 | 32 |
| JDK | `java.util.TreeMap` | 48 | 48 |
| JDK | `java.util.TreeMap$Entry` | 40 | 32 |
| JDK | `java.util.concurrent.ConcurrentSkipListMap` | 48 | 48 |
| JDK | `java.util.concurrent.ConcurrentSkipListMap$Node` | 24 | 24 |
| JDK | `java.util.concurrent.ConcurrentSkipListMap$Index` | 24 | 24 |
| JDK | `java.util.concurrent.ConcurrentHashMap` | 64 | 64 |
| JDK | `java.util.concurrent.ConcurrentHashMap$Node` | 32 | 24 |
| JDK | `java.util.concurrent.ConcurrentHashMap$TreeNode` | 48 | 48 |
| JDK | `java.util.concurrent.ConcurrentHashMap$TreeBin` | 48 | 40 |
| JDK | `java.util.concurrent.ConcurrentHashMap$ForwardingNode` | 32 | 32 |
| JDK | `java.util.concurrent.ConcurrentHashMap$ReservationNode` | 32 | 24 |
| JDK | `java.util.concurrent.ConcurrentHashMap$CounterCell` | 152 | 144 |
| JDK | `java.util.concurrent.ConcurrentHashMap$Traverser` | 48 | 40 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap` | 64 | 64 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$Node` | 32 | 24 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$TreeNode` | 48 | 48 |
| extracted | `org.j4work.collections.reference.chm.ConcurrentHashMap$TreeBin` | 48 | 40 |
| j4work | `org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap` | 64 | 56 |
| j4work | `org.j4work.collections.chm.internal.table.ConcurrentHashTable` | 48 | 48 |
| j4work | `org.j4work.collections.chm.generic.map.MapNode` | 32 | 24 |
| j4work | `org.j4work.collections.chm.generic.map.MapTreeNode` | 48 | 48 |
| j4work | `org.j4work.collections.chm.internal.bin.TreeBin` | 40 | 32 |
| j4work | `org.j4work.collections.chm.internal.bin.ForwardingNode` | 24 | 24 |
| j4work | `org.j4work.collections.chm.internal.bin.ReservationNode` | 24 | 16 |
| j4work | `org.j4work.collections.chm.internal.table.CounterCell` | 152 | 144 |
| j4work | `org.j4work.collections.chm.internal.table.Traverser` | 48 | 40 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntIntConcurrentSkipListMap` | 24 | 16 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntIntMapNode` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntIntMapIndex` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntIntSkipListMapView` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntIntSkipListCursor` | 40 | 40 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntLongConcurrentSkipListMap` | 24 | 16 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntLongMapNode` | 32 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntLongMapIndex` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntLongSkipListMapView` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntLongSkipListCursor` | 48 | 40 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntDoubleConcurrentSkipListMap` | 24 | 16 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntDoubleMapNode` | 32 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntDoubleMapIndex` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntDoubleSkipListMapView` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntDoubleSkipListCursor` | 48 | 40 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntObjectConcurrentSkipListMap` | 24 | 16 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntObjectMapNode` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntObjectMapIndex` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntObjectSkipListMapView` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.map.IntObjectSkipListCursor` | 40 | 40 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongIntConcurrentSkipListMap` | 24 | 16 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongIntMapNode` | 32 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongIntMapIndex` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongIntSkipListMapView` | 32 | 32 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongIntSkipListCursor` | 56 | 48 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongLongConcurrentSkipListMap` | 24 | 16 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongLongMapNode` | 32 | 32 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongLongMapIndex` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongLongSkipListMapView` | 32 | 32 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongLongSkipListCursor` | 56 | 56 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongDoubleConcurrentSkipListMap` | 24 | 16 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongDoubleMapNode` | 32 | 32 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongDoubleMapIndex` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongDoubleSkipListMapView` | 32 | 32 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongDoubleSkipListCursor` | 56 | 56 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongObjectConcurrentSkipListMap` | 24 | 16 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongObjectMapNode` | 32 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongObjectMapIndex` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongObjectSkipListMapView` | 32 | 32 |
| j4work | `org.j4work.collections.skiplist.primitive.map.LongObjectSkipListCursor` | 56 | 48 |
| j4work | `org.j4work.collections.skiplist.fastutil.FastutilInt2IntConcurrentSkipListMap` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.fastutil.Int2IntSortedMapView` | 32 | 32 |
| j4work | `org.j4work.collections.skiplist.fastutil.FastutilInt2LongConcurrentSkipListMap` | 32 | 24 |
| j4work | `org.j4work.collections.skiplist.fastutil.Int2LongSortedMapView` | 40 | 32 |
| j4work | `org.j4work.collections.skiplist.fastutil.FastutilInt2DoubleConcurrentSkipListMap` | 32 | 24 |
| j4work | `org.j4work.collections.skiplist.fastutil.Int2DoubleSortedMapView` | 40 | 32 |
| j4work | `org.j4work.collections.skiplist.fastutil.FastutilInt2ObjectConcurrentSkipListMap` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.fastutil.Int2ObjectSortedMapView` | 32 | 32 |
| j4work | `org.j4work.collections.skiplist.fastutil.FastutilLong2IntConcurrentSkipListMap` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.fastutil.Long2IntSortedMapView` | 40 | 40 |
| j4work | `org.j4work.collections.skiplist.fastutil.FastutilLong2LongConcurrentSkipListMap` | 32 | 24 |
| j4work | `org.j4work.collections.skiplist.fastutil.Long2LongSortedMapView` | 48 | 40 |
| j4work | `org.j4work.collections.skiplist.fastutil.FastutilLong2DoubleConcurrentSkipListMap` | 32 | 24 |
| j4work | `org.j4work.collections.skiplist.fastutil.Long2DoubleSortedMapView` | 48 | 40 |
| j4work | `org.j4work.collections.skiplist.fastutil.FastutilLong2ObjectConcurrentSkipListMap` | 24 | 24 |
| j4work | `org.j4work.collections.skiplist.fastutil.Long2ObjectSortedMapView` | 40 | 40 |
