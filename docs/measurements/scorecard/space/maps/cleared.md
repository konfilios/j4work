# Maps: what clear() leaves behind

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-c9db66c731cd`.

**How much does a map keep after clear(), for each key kind?**

Up: [maps](README.md), [space scorecard](../README.md). Other families: [sets](../sets/README.md),
[lists](../lists/README.md). Data: [space-c9db66c731cd.json](../../../../../data/scorecard/space-c9db66c731cd.json).

Structure bytes of the container after it was filled to the named class and cleared, default header, with a tick at the
figure under compact object headers. A table that is kept shows up here; read it against the same implementation at
EMPTY on the key-kind pages. A - means the row stops below that class. A fixed number of inserts followed by clear() is
no size class, so this is measured from named classes: **cleared from MEDIUM (256)**, **cleared from LARGE (65,536)**
and **cleared from HUGE (1,048,576)**.

A row named (shrink-on-clear) is built with the default policy and its shrink-on-clear field set: its table goes back to
the initial table length at the clear, so it is read against the same implementation without the field, which keeps the
table of the size class it was cleared from.

## Object keys

![Retained after clear() from MEDIUM (256 entries), object keys, default headers, measured (12 bytes; arrays 16): 24 rows, from 48 B (TreeMap) to 4.21 KB (Object2ObjectOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-object-medium.svg)

![Retained after clear() from LARGE (65,536 entries), object keys, default headers, measured (12 bytes; arrays 16): 23 rows, from 48 B (TreeMap) to 1.05 MB (Object2ObjectOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-object-large.svg)

![Retained after clear() from HUGE (1,048,576 entries), object keys, default headers, measured (12 bytes; arrays 16): 23 rows, from 48 B (TreeMap) to 16.8 MB (Object2ObjectOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-object-huge.svg)

| implementation | class | cleared from MEDIUM (256) | cleared from LARGE (65,536) | cleared from HUGE (1,048,576) |
|----------------|-------|------:|------:|------:|
| JDK | HashMap | 2,112 | 524,352 | 8,388,672 |
| JDK | HashMap(1) | 2,112 | 524,352 | 8,388,672 |
| JDK | LinkedHashMap | 2,128 | 524,368 | 8,388,688 |
| JDK | TreeMap | 48 | 48 | 48 |
| JDK | ConcurrentHashMap | 2,128 | 524,368 | 8,388,688 |
| JDK | ConcurrentHashMap(1) | 2,128 | 524,368 | 8,388,688 |
| JDK | ConcurrentSkipListMap | 128 | 128 | 128 |
| JDK | Hashtable | 1,600 | 393,280 | 6,291,520 |
| JDK | Collections.synchronizedMap(HashMap) | 2,144 | 524,384 | 8,388,704 |
| JDK | IdentityHashMap | 4,152 | 1,048,632 | 16,777,272 |
| JDK | WeakHashMap | 2,216 | 524,456 | 8,388,776 |
| j4work | ObjectObjectConcurrentHashMap | 2,128 | 524,368 | 8,388,688 |
| j4work | ObjectObjectConcurrentHashMap(1) | 2,128 | 524,368 | 8,388,688 |
| j4work | ObjectObjectConcurrentHashMap(SMALL) | 2,128 | 524,368 | 8,388,688 |
| j4work | ObjectObjectConcurrentHashMap(shrink-on-clear) | 144 | 144 | 144 |
| j4work | ViewlessConcurrentHashMap | 2,112 | 524,352 | 8,388,672 |
| j4work | ViewlessConcurrentHashMap(SMALL) | 2,112 | 524,352 | 8,388,672 |
| j4work | ViewlessConcurrentHashMap(shrink-on-clear) | 128 | 128 | 128 |
| extracted | ConcurrentHashMap | 2,128 | 524,368 | 8,388,688 |
| fastutil | Object2ObjectOpenHashMap | 4,208 | 1,048,688 | 16,777,328 |
| fastutil | Object2ObjectArrayMap (linear scan) | 2,120 | - | - |
| Eclipse | UnifiedMap | 4,144 | 1,048,624 | 16,777,264 |
| JCTools | NonBlockingHashMap | 1,112 | 1,112 | 1,112 |
| Scala | TrieMap | 184 | 184 | 184 |

Notes on the JDK 25 figures of object keys:

- `JDK WeakHashMap`: On JDK 25 this class is laid out differently also without compact headers: its structure is 56 B
  smaller there from every size class (2.16 KB against 2.22 KB on JDK 21 after a clear from MEDIUM).
- `Scala TrieMap`: The compact figure of this row at cleared from MEDIUM has no second measurement by JOL on JDK 25,
  because JOL could not lay out the object graph (can't get field offset on a record class: private final
  java.lang.ClassValue java.lang.ClassValue$Version.classValue).

## Int keys

![Retained after clear() from MEDIUM (256 entries), int keys, default headers, measured (12 bytes; arrays 16): 30 rows, from 48 B (TreeMap (boxed)) to 4.21 KB (Int2ObjectOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-int-medium.svg)

![Retained after clear() from LARGE (65,536 entries), int keys, default headers, measured (12 bytes; arrays 16): 28 rows, from 48 B (TreeMap (boxed)) to 1.05 MB (Int2ObjectOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-int-large.svg)

![Retained after clear() from HUGE (1,048,576 entries), int keys, default headers, measured (12 bytes; arrays 16): 28 rows, from 48 B (TreeMap (boxed)) to 16.8 MB (Int2ObjectOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-int-huge.svg)

| implementation | class | keys | cleared from MEDIUM (256) | cleared from LARGE (65,536) | cleared from HUGE (1,048,576) |
|----------------|-------|------|------:|------:|------:|
| JDK | HashMap | boxed | 2,112 | 524,352 | 8,388,672 |
| JDK | HashMap(1) | boxed | 2,112 | 524,352 | 8,388,672 |
| JDK | LinkedHashMap | boxed | 2,128 | 524,368 | 8,388,688 |
| JDK | TreeMap | boxed | 48 | 48 | 48 |
| JDK | ConcurrentHashMap | boxed | 2,128 | 524,368 | 8,388,688 |
| JDK | ConcurrentHashMap(1) | boxed | 2,128 | 524,368 | 8,388,688 |
| JDK | ConcurrentSkipListMap | boxed | 128 | 128 | 128 |
| JDK | Hashtable | boxed | 1,600 | 393,280 | 6,291,520 |
| JDK | Collections.synchronizedMap(HashMap) | boxed | 2,144 | 524,384 | 8,388,704 |
| JDK | IdentityHashMap | boxed | 4,152 | 1,048,632 | 16,777,272 |
| JDK | WeakHashMap | boxed | 2,216 | 524,456 | 8,388,776 |
| j4work | ObjectObjectConcurrentHashMap | boxed | 2,128 | 524,368 | 8,388,688 |
| j4work | ObjectObjectConcurrentHashMap(1) | boxed | 2,128 | 524,368 | 8,388,688 |
| j4work | ObjectObjectConcurrentHashMap(SMALL) | boxed | 2,128 | 524,368 | 8,388,688 |
| j4work | ObjectObjectConcurrentHashMap(shrink-on-clear) | boxed | 144 | 144 | 144 |
| j4work | ViewlessConcurrentHashMap | boxed | 2,112 | 524,352 | 8,388,672 |
| j4work | ViewlessConcurrentHashMap(SMALL) | boxed | 2,112 | 524,352 | 8,388,672 |
| j4work | ViewlessConcurrentHashMap(shrink-on-clear) | boxed | 128 | 128 | 128 |
| j4work | IntObjectConcurrentHashMap | primitive | 2,112 | 524,352 | 8,388,672 |
| j4work | IntObjectConcurrentHashMap(SMALL) | primitive | 2,112 | 524,352 | 8,388,672 |
| j4work | IntObjectConcurrentHashMap(shrink-on-clear) | primitive | 128 | 128 | 128 |
| j4work | IntObjectConcurrentSkipListMap | primitive | 128 | 128 | 128 |
| extracted | ConcurrentHashMap | boxed | 2,128 | 524,368 | 8,388,688 |
| fastutil | Object2ObjectOpenHashMap | boxed | 4,208 | 1,048,688 | 16,777,328 |
| fastutil | Object2ObjectArrayMap (linear scan) | boxed | 2,120 | - | - |
| fastutil | Int2ObjectOpenHashMap | primitive | 4,208 | 1,048,688 | 16,777,328 |
| fastutil | Int2ObjectArrayMap (linear scan) | primitive | 2,120 | - | - |
| Eclipse | UnifiedMap | boxed | 4,144 | 1,048,624 | 16,777,264 |
| Eclipse | IntObjectHashMap | primitive | 4,168 | 1,048,648 | 16,777,288 |
| JCTools | NonBlockingHashMap | boxed | 1,112 | 1,112 | 1,112 |

Notes on the JDK 25 figures of int keys:

- `JDK WeakHashMap`: On JDK 25 this class is laid out differently also without compact headers: its structure is 56 B
  smaller there from every size class (2.16 KB against 2.22 KB on JDK 21 after a clear from MEDIUM).
- `j4work IntObjectConcurrentSkipListMap`: On JDK 25 this class is laid out differently also without compact headers:
  its structure is 24 B larger there from every size class (152 B against 128 B on JDK 21 after a clear from MEDIUM).

## Long keys

![Retained after clear() from MEDIUM (256 entries), long keys, default headers, measured (12 bytes; arrays 16): 30 rows, from 48 B (TreeMap (boxed)) to 6.26 KB (Long2ObjectOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-long-medium.svg)

![Retained after clear() from LARGE (65,536 entries), long keys, default headers, measured (12 bytes; arrays 16): 28 rows, from 48 B (TreeMap (boxed)) to 1.57 MB (Long2ObjectOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-long-large.svg)

![Retained after clear() from HUGE (1,048,576 entries), long keys, default headers, measured (12 bytes; arrays 16): 28 rows, from 48 B (TreeMap (boxed)) to 25.2 MB (Long2ObjectOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-long-huge.svg)

| implementation | class | keys | cleared from MEDIUM (256) | cleared from LARGE (65,536) | cleared from HUGE (1,048,576) |
|----------------|-------|------|------:|------:|------:|
| JDK | HashMap | boxed | 2,112 | 524,352 | 8,388,672 |
| JDK | HashMap(1) | boxed | 2,112 | 524,352 | 8,388,672 |
| JDK | LinkedHashMap | boxed | 2,128 | 524,368 | 8,388,688 |
| JDK | TreeMap | boxed | 48 | 48 | 48 |
| JDK | ConcurrentHashMap | boxed | 2,128 | 524,368 | 8,388,688 |
| JDK | ConcurrentHashMap(1) | boxed | 2,128 | 524,368 | 8,388,688 |
| JDK | ConcurrentSkipListMap | boxed | 128 | 128 | 128 |
| JDK | Hashtable | boxed | 1,600 | 393,280 | 6,291,520 |
| JDK | Collections.synchronizedMap(HashMap) | boxed | 2,144 | 524,384 | 8,388,704 |
| JDK | IdentityHashMap | boxed | 4,152 | 1,048,632 | 16,777,272 |
| JDK | WeakHashMap | boxed | 2,216 | 524,456 | 8,388,776 |
| j4work | ObjectObjectConcurrentHashMap | boxed | 2,128 | 524,368 | 8,388,688 |
| j4work | ObjectObjectConcurrentHashMap(1) | boxed | 2,128 | 524,368 | 8,388,688 |
| j4work | ObjectObjectConcurrentHashMap(SMALL) | boxed | 2,128 | 524,368 | 8,388,688 |
| j4work | ObjectObjectConcurrentHashMap(shrink-on-clear) | boxed | 144 | 144 | 144 |
| j4work | ViewlessConcurrentHashMap | boxed | 2,112 | 524,352 | 8,388,672 |
| j4work | ViewlessConcurrentHashMap(SMALL) | boxed | 2,112 | 524,352 | 8,388,672 |
| j4work | ViewlessConcurrentHashMap(shrink-on-clear) | boxed | 128 | 128 | 128 |
| j4work | LongObjectConcurrentHashMap | primitive | 2,112 | 524,352 | 8,388,672 |
| j4work | LongObjectConcurrentHashMap(SMALL) | primitive | 2,112 | 524,352 | 8,388,672 |
| j4work | LongObjectConcurrentSkipListMap | primitive | 136 | 136 | 136 |
| extracted | ConcurrentHashMap | boxed | 2,128 | 524,368 | 8,388,688 |
| fastutil | Object2ObjectOpenHashMap | boxed | 4,208 | 1,048,688 | 16,777,328 |
| fastutil | Object2ObjectArrayMap (linear scan) | boxed | 2,120 | - | - |
| fastutil | Long2ObjectOpenHashMap | primitive | 6,256 | 1,572,976 | 25,165,936 |
| fastutil | Long2ObjectArrayMap (linear scan) | primitive | 3,144 | - | - |
| Eclipse | UnifiedMap | boxed | 4,144 | 1,048,624 | 16,777,264 |
| Eclipse | LongObjectHashMap | primitive | 6,216 | 1,572,936 | 25,165,896 |
| JCTools | NonBlockingHashMap | boxed | 1,112 | 1,112 | 1,112 |
| JCTools | NonBlockingHashMapLong | primitive | 952 | 952 | 952 |

Notes on the JDK 25 figures of long keys:

- `JDK WeakHashMap`: On JDK 25 this class is laid out differently also without compact headers: its structure is 56 B
  smaller there from every size class (2.16 KB against 2.22 KB on JDK 21 after a clear from MEDIUM).
- `j4work LongObjectConcurrentSkipListMap`: On JDK 25 this class is laid out differently also without compact headers:
  its structure is 24 B larger there from every size class (160 B against 136 B on JDK 21 after a clear from MEDIUM).
