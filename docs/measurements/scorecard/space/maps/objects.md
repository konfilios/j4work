# Maps: instance sizes

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-4b82e8f1ee48`.

**How many bytes is each object a map allocates?**

Up: [maps](README.md), [space scorecard](../README.md). Other families: [sets](../sets/README.md),
[lists](../lists/README.md). Data: [space-4b82e8f1ee48.json](../../../../../data/scorecard/space-4b82e8f1ee48.json).

Bytes of one instance, from JOL's layout of the class (alignment padding included): under the default header on JDK 21,
and measured on JDK 25 with compact object headers (`-XX:+UseCompactObjectHeaders`), which is the tick on each bar.
Classes that serve both maps and sets, such as the shared table core, are listed on both families' pages.

![Instance size of one object, default header, 30 classes: from 24 B (concurrent.ConcurrentSkipListMap$Node) to 152 B (chm.internal.table.CounterCell). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/objects-instance-sizes.svg)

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
