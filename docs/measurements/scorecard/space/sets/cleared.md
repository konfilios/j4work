# Sets: what clear() leaves behind

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-c9db66c731cd`.

**How much does a set keep after clear(), for each key kind?**

Up: [sets](README.md), [space scorecard](../README.md). Other families: [maps](../maps/README.md),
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

![Retained after clear() from MEDIUM (256 entries), object keys, default headers, measured (12 bytes; arrays 16): 17 rows, from 64 B (TreeSet) to 2.17 KB (ConcurrentHashMap.newKeySet()). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-object-medium.svg)

![Retained after clear() from LARGE (65,536 entries), object keys, default headers, measured (12 bytes; arrays 16): 16 rows, from 64 B (TreeSet) to 524 KB (ConcurrentHashMap.newKeySet()). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-object-large.svg)

![Retained after clear() from HUGE (1,048,576 entries), object keys, default headers, measured (12 bytes; arrays 16): 15 rows, from 64 B (TreeSet) to 8.39 MB (ConcurrentHashMap.newKeySet()). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-object-huge.svg)

| implementation | class | cleared from MEDIUM (256) | cleared from LARGE (65,536) | cleared from HUGE (1,048,576) |
|----------------|-------|------:|------:|------:|
| JDK | HashSet | 2,128 | 524,368 | 8,388,688 |
| JDK | HashSet(1) | 2,128 | 524,368 | 8,388,688 |
| JDK | LinkedHashSet | 2,144 | 524,384 | 8,388,704 |
| JDK | TreeSet | 64 | 64 | 64 |
| JDK | ConcurrentHashMap.newKeySet() | 2,168 | 524,408 | 8,388,728 |
| JDK | ConcurrentSkipListSet | 144 | 144 | 144 |
| JDK | CopyOnWriteArraySet (weak floor: 2-3 objects) | 72 | 72 | - |
| j4work | ObjectObjectConcurrentHashMap.newKeySet() | 2,168 | 524,408 | 8,388,728 |
| j4work | ObjectConcurrentHashSet | 2,112 | 524,352 | 8,388,672 |
| j4work | ObjectConcurrentHashSet(1) | 2,112 | 524,352 | 8,388,672 |
| j4work | ObjectConcurrentHashSet(SMALL) | 2,112 | 524,352 | 8,388,672 |
| j4work | ObjectConcurrentHashSet(shrink-on-clear) | 128 | 128 | 128 |
| extracted | ConcurrentHashMap.newKeySet() | 2,168 | 524,408 | 8,388,728 |
| fastutil | ObjectOpenHashSet | 2,120 | 524,360 | 8,388,680 |
| fastutil | ObjectArraySet (linear scan) | 1,064 | - | - |
| Eclipse | UnifiedSet | 2,096 | 524,336 | 8,388,656 |
| JCTools | NonBlockingHashSet | 1,128 | 1,128 | 1,128 |

## Int keys

![Retained after clear() from MEDIUM (256 entries), int keys, default headers, measured (12 bytes; arrays 16): 24 rows, from 64 B (TreeSet (boxed)) to 2.17 KB (ConcurrentHashMap.newKeySet() (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-int-medium.svg)

![Retained after clear() from LARGE (65,536 entries), int keys, default headers, measured (12 bytes; arrays 16): 22 rows, from 64 B (TreeSet (boxed)) to 524 KB (ConcurrentHashMap.newKeySet() (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-int-large.svg)

![Retained after clear() from HUGE (1,048,576 entries), int keys, default headers, measured (12 bytes; arrays 16): 21 rows, from 64 B (TreeSet (boxed)) to 8.39 MB (ConcurrentHashMap.newKeySet() (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-int-huge.svg)

| implementation | class | keys | cleared from MEDIUM (256) | cleared from LARGE (65,536) | cleared from HUGE (1,048,576) |
|----------------|-------|------|------:|------:|------:|
| JDK | HashSet | boxed | 2,128 | 524,368 | 8,388,688 |
| JDK | HashSet(1) | boxed | 2,128 | 524,368 | 8,388,688 |
| JDK | LinkedHashSet | boxed | 2,144 | 524,384 | 8,388,704 |
| JDK | TreeSet | boxed | 64 | 64 | 64 |
| JDK | ConcurrentHashMap.newKeySet() | boxed | 2,168 | 524,408 | 8,388,728 |
| JDK | ConcurrentSkipListSet | boxed | 144 | 144 | 144 |
| JDK | CopyOnWriteArraySet (weak floor: 2-3 objects) | boxed | 72 | 72 | - |
| JDK | BitSet (dense: bit i for entry i) | primitive | 72 | 8,232 | 131,112 |
| j4work | ObjectObjectConcurrentHashMap.newKeySet() | boxed | 2,168 | 524,408 | 8,388,728 |
| j4work | ObjectConcurrentHashSet | boxed | 2,112 | 524,352 | 8,388,672 |
| j4work | ObjectConcurrentHashSet(1) | boxed | 2,112 | 524,352 | 8,388,672 |
| j4work | ObjectConcurrentHashSet(SMALL) | boxed | 2,112 | 524,352 | 8,388,672 |
| j4work | ObjectConcurrentHashSet(shrink-on-clear) | boxed | 128 | 128 | 128 |
| j4work | IntConcurrentHashSet | primitive | 2,112 | 524,352 | 8,388,672 |
| j4work | IntConcurrentSkipListSet | primitive | 128 | 128 | 128 |
| extracted | ConcurrentHashMap.newKeySet() | boxed | 2,168 | 524,408 | 8,388,728 |
| fastutil | ObjectOpenHashSet | boxed | 2,120 | 524,360 | 8,388,680 |
| fastutil | ObjectArraySet (linear scan) | boxed | 1,064 | - | - |
| fastutil | IntOpenHashSet | primitive | 2,120 | 524,360 | 8,388,680 |
| fastutil | IntArraySet (linear scan) | primitive | 1,064 | - | - |
| Eclipse | UnifiedSet | boxed | 2,096 | 524,336 | 8,388,656 |
| Eclipse | IntHashSet | primitive | 2,104 | 524,344 | 8,388,664 |
| JCTools | NonBlockingHashSet | boxed | 1,128 | 1,128 | 1,128 |
| JCTools | NonBlockingSetInt (dense bit set) | primitive | 392 | 392 | 392 |

Notes on the JDK 25 figures of int keys:

- `j4work IntConcurrentSkipListSet`: On JDK 25 this class is laid out differently also without compact headers: its
  structure is 24 B larger there from every size class (152 B against 128 B on JDK 21 after a clear from MEDIUM).

## Long keys

![Retained after clear() from MEDIUM (256 entries), long keys, default headers, measured (12 bytes; arrays 16): 22 rows, from 64 B (TreeSet (boxed)) to 4.17 KB (LongOpenHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-long-medium.svg)

![Retained after clear() from LARGE (65,536 entries), long keys, default headers, measured (12 bytes; arrays 16): 20 rows, from 64 B (TreeSet (boxed)) to 1.05 MB (LongOpenHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-long-large.svg)

![Retained after clear() from HUGE (1,048,576 entries), long keys, default headers, measured (12 bytes; arrays 16): 19 rows, from 64 B (TreeSet (boxed)) to 16.8 MB (LongOpenHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-long-huge.svg)

| implementation | class | keys | cleared from MEDIUM (256) | cleared from LARGE (65,536) | cleared from HUGE (1,048,576) |
|----------------|-------|------|------:|------:|------:|
| JDK | HashSet | boxed | 2,128 | 524,368 | 8,388,688 |
| JDK | HashSet(1) | boxed | 2,128 | 524,368 | 8,388,688 |
| JDK | LinkedHashSet | boxed | 2,144 | 524,384 | 8,388,704 |
| JDK | TreeSet | boxed | 64 | 64 | 64 |
| JDK | ConcurrentHashMap.newKeySet() | boxed | 2,168 | 524,408 | 8,388,728 |
| JDK | ConcurrentSkipListSet | boxed | 144 | 144 | 144 |
| JDK | CopyOnWriteArraySet (weak floor: 2-3 objects) | boxed | 72 | 72 | - |
| j4work | ObjectObjectConcurrentHashMap.newKeySet() | boxed | 2,168 | 524,408 | 8,388,728 |
| j4work | ObjectConcurrentHashSet | boxed | 2,112 | 524,352 | 8,388,672 |
| j4work | ObjectConcurrentHashSet(1) | boxed | 2,112 | 524,352 | 8,388,672 |
| j4work | ObjectConcurrentHashSet(SMALL) | boxed | 2,112 | 524,352 | 8,388,672 |
| j4work | ObjectConcurrentHashSet(shrink-on-clear) | boxed | 128 | 128 | 128 |
| j4work | LongConcurrentHashSet | primitive | 2,112 | 524,352 | 8,388,672 |
| j4work | LongConcurrentSkipListSet | primitive | 128 | 128 | 128 |
| extracted | ConcurrentHashMap.newKeySet() | boxed | 2,168 | 524,408 | 8,388,728 |
| fastutil | ObjectOpenHashSet | boxed | 2,120 | 524,360 | 8,388,680 |
| fastutil | ObjectArraySet (linear scan) | boxed | 1,064 | - | - |
| fastutil | LongOpenHashSet | primitive | 4,168 | 1,048,648 | 16,777,288 |
| fastutil | LongArraySet (linear scan) | primitive | 2,088 | - | - |
| Eclipse | UnifiedSet | boxed | 2,096 | 524,336 | 8,388,656 |
| Eclipse | LongHashSet | primitive | 4,152 | 1,048,632 | 16,777,272 |
| JCTools | NonBlockingHashSet | boxed | 1,128 | 1,128 | 1,128 |

Notes on the JDK 25 figures of long keys:

- `j4work LongConcurrentSkipListSet`: On JDK 25 this class is laid out differently also without compact headers: its
  structure is 24 B larger there from every size class (152 B against 128 B on JDK 21 after a clear from MEDIUM).
