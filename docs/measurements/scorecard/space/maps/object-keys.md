# Maps: object keys

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-c9db66c731cd`.

**Which map costs least for object keys, at each size?**

Up: [maps](README.md), [space scorecard](../README.md). Other families: [sets](../sets/README.md),
[lists](../lists/README.md). Data: [space-c9db66c731cd.json](../../../../../data/scorecard/space-c9db66c731cd.json).

Input data: distinct String keys of equal length (8 characters), values are separate Strings. How to read the tables and
charts is explained once in the [space scorecard](../README.md#how-to-read-it). The tick on a bar is the figure under
compact object headers; its exact bytes are in the run file linked as Data above.

## Structure bytes

The container without the key and value objects. A chart per [size class](../../size-classes.md) with a tick at the
compact figure, then the exact numbers under the default header.

![Structure bytes at EMPTY (0 entries), object keys, default headers, measured (12 bytes; arrays 16): 27 rows, from 4 B (COW floor: map, holder reference (computed)) to 1.11 KB (NonBlockingHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-empty.svg)

![Structure bytes at ONE (1 entry), object keys, default headers, measured (12 bytes; arrays 16): 27 rows, from 28 B (COW floor: map, holder reference (computed)) to 1.11 KB (NonBlockingHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-one.svg)

![Structure bytes at TINY (4 entries), object keys, default headers, measured (12 bytes; arrays 16): 27 rows, from 52 B (COW floor: map, holder reference (computed)) to 1.11 KB (NonBlockingHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-tiny.svg)

![Structure bytes at SMALL (16 entries), object keys, default headers, measured (12 bytes; arrays 16): 27 rows, from 148 B (COW floor: map, holder reference (computed)) to 1.11 KB (NonBlockingHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-small.svg)

![Structure bytes at MEDIUM (256 entries), object keys, default headers, measured (12 bytes; arrays 16): 27 rows, from 2.07 KB (COW floor: map, holder reference (computed)) to 13.0 KB (NonBlockingHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-medium.svg)

![Structure bytes at LARGE (65,536 entries), object keys, default headers, measured (12 bytes; arrays 16): 24 rows, from 1.05 MB (Map.copyOf (immutable)) to 3.68 MB (TrieMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-large.svg)

![Structure bytes at HUGE (1,048,576 entries), object keys, default headers, measured (12 bytes; arrays 16): 24 rows, from 16.8 MB (Map.copyOf (immutable)) to 56.5 MB (TrieMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-huge.svg)

| implementation | class | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------:|------:|------:|------:|------:|------:|------:|
| JDK | HashMap | 48 | 160 | 256 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| JDK | HashMap(1) | 48 | 104 | 224 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| JDK | LinkedHashMap | 64 | 184 | 304 | 848 | 12,368 | 3,145,808 | 50,331,728 |
| JDK | TreeMap | 48 | 88 | 208 | 688 | 10,288 | 2,621,488 | 41,943,088 |
| JDK | ConcurrentHashMap | 64 | 176 | 272 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| JDK | ConcurrentHashMap(1) | 64 | 120 | 240 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| JDK | ConcurrentSkipListMap | 48 | 152 | 248 | 728 | 9,680 | 2,356,640 | 37,783,496 |
| JDK | Hashtable | 112 | 144 | 240 | 672 | 9,792 | 2,490,432 | 39,845,952 |
| JDK | Collections.synchronizedMap(HashMap) | 80 | 192 | 288 | 736 | 10,336 | 2,621,536 | 41,943,136 |
| JDK | IdentityHashMap | 312 | 312 | 312 | 312 | 4,152 | 1,048,632 | 16,777,272 |
| JDK | WeakHashMap | 232 | 272 | 392 | 936 | 12,456 | 3,145,896 | 50,331,816 |
| j4work | ObjectObjectConcurrentHashMap | 64 | 176 | 272 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| j4work | ObjectObjectConcurrentHashMap(1) | 64 | 120 | 240 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| j4work | ObjectObjectConcurrentHashMap(SMALL) | 64 | 120 | 240 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| j4work | ObjectObjectConcurrentHashMap(shrink-on-clear) | 64 | 176 | 272 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| j4work | ViewlessConcurrentHashMap | 48 | 160 | 256 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| j4work | ViewlessConcurrentHashMap(SMALL) | 48 | 104 | 224 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| j4work | ViewlessConcurrentHashMap(shrink-on-clear) | 48 | 160 | 256 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| extracted | ConcurrentHashMap | 64 | 176 | 272 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| fastutil | Object2ObjectOpenHashMap | 368 | 368 | 368 | 368 | 4,208 | 1,048,688 | 16,777,328 |
| fastutil | Object2ObjectArrayMap (linear scan) | 56 | 88 | 104 | 200 | 2,120 | - | - |
| Eclipse | UnifiedMap | 176 | 176 | 176 | 416 | 4,576 | 1,385,136 | 23,180,864 |
| JCTools | NonBlockingHashMap | 1,112 | 1,112 | 1,112 | 1,112 | 13,016 | 3,146,456 | 25,166,552 |
| Scala | TrieMap | 184 | 216 | 296 | 712 | 12,528 | 3,682,408 | 56,488,528 |
| JDK | Map.copyOf (immutable) | 48 | 32 | 112 | 304 | 4,144 | 1,048,624 | 16,777,264 |
| floor | COW floor: map, holder reference (computed) | 4 | 28 | 52 | 148 | 2,068 | - | - |
| floor | COW floor: map, holder object (computed) | 16 | 40 | 64 | 160 | 2,080 | - | - |

## Total bytes

Keys and values included. A chart per [size class](../../size-classes.md) with a tick at the compact figure, then the
exact numbers under the default header.

![Total bytes at ONE (1 entry), object keys, default headers, measured (12 bytes; arrays 16): 25 rows, from 128 B (Map.copyOf (immutable)) to 1.21 KB (NonBlockingHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-one.svg)

![Total bytes at TINY (4 entries), object keys, default headers, measured (12 bytes; arrays 16): 25 rows, from 488 B (Object2ObjectArrayMap (linear scan)) to 1.50 KB (NonBlockingHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-tiny.svg)

![Total bytes at SMALL (16 entries), object keys, default headers, measured (12 bytes; arrays 16): 25 rows, from 1.74 KB (Object2ObjectArrayMap (linear scan)) to 2.65 KB (NonBlockingHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-small.svg)

![Total bytes at MEDIUM (256 entries), object keys, default headers, measured (12 bytes; arrays 16): 25 rows, from 26.7 KB (Object2ObjectArrayMap (linear scan)) to 37.6 KB (NonBlockingHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-medium.svg)

![Total bytes at LARGE (65,536 entries), object keys, default headers, measured (12 bytes; arrays 16): 24 rows, from 7.34 MB (Map.copyOf (immutable)) to 9.97 MB (TrieMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-large.svg)

![Total bytes at HUGE (1,048,576 entries), object keys, default headers, measured (12 bytes; arrays 16): 24 rows, from 117 MB (Map.copyOf (immutable)) to 157 MB (TrieMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-huge.svg)

| implementation | class | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------:|------:|------:|------:|------:|------:|------:|
| JDK | HashMap | 48 | 256 | 640 | 2,240 | 34,880 | 8,912,960 | 142,606,400 |
| JDK | HashMap(1) | 48 | 200 | 608 | 2,240 | 34,880 | 8,912,960 | 142,606,400 |
| JDK | LinkedHashMap | 64 | 280 | 688 | 2,384 | 36,944 | 9,437,264 | 150,995,024 |
| JDK | TreeMap | 48 | 184 | 592 | 2,224 | 34,864 | 8,912,944 | 142,606,384 |
| JDK | ConcurrentHashMap | 64 | 272 | 656 | 2,256 | 34,896 | 8,912,976 | 142,606,416 |
| JDK | ConcurrentHashMap(1) | 64 | 216 | 624 | 2,256 | 34,896 | 8,912,976 | 142,606,416 |
| JDK | ConcurrentSkipListMap | 48 | 248 | 632 | 2,264 | 34,256 | 8,648,096 | 138,446,792 |
| JDK | Hashtable | 112 | 240 | 624 | 2,208 | 34,368 | 8,781,888 | 140,509,248 |
| JDK | Collections.synchronizedMap(HashMap) | 80 | 288 | 672 | 2,272 | 34,912 | 8,912,992 | 142,606,432 |
| JDK | IdentityHashMap | 312 | 408 | 696 | 1,848 | 28,728 | 7,340,088 | 117,440,568 |
| JDK | WeakHashMap | 232 | 368 | 776 | 2,472 | 37,032 | 9,437,352 | 150,995,112 |
| j4work | ObjectObjectConcurrentHashMap | 64 | 272 | 656 | 2,256 | 34,896 | 8,912,976 | 142,606,416 |
| j4work | ObjectObjectConcurrentHashMap(1) | 64 | 216 | 624 | 2,256 | 34,896 | 8,912,976 | 142,606,416 |
| j4work | ObjectObjectConcurrentHashMap(SMALL) | 64 | 216 | 624 | 2,256 | 34,896 | 8,912,976 | 142,606,416 |
| j4work | ObjectObjectConcurrentHashMap(shrink-on-clear) | 64 | 272 | 656 | 2,256 | 34,896 | 8,912,976 | 142,606,416 |
| j4work | ViewlessConcurrentHashMap | 48 | 256 | 640 | 2,240 | 34,880 | 8,912,960 | 142,606,400 |
| j4work | ViewlessConcurrentHashMap(SMALL) | 48 | 200 | 608 | 2,240 | 34,880 | 8,912,960 | 142,606,400 |
| j4work | ViewlessConcurrentHashMap(shrink-on-clear) | 48 | 256 | 640 | 2,240 | 34,880 | 8,912,960 | 142,606,400 |
| extracted | ConcurrentHashMap | 64 | 272 | 656 | 2,256 | 34,896 | 8,912,976 | 142,606,416 |
| fastutil | Object2ObjectOpenHashMap | 368 | 464 | 752 | 1,904 | 28,784 | 7,340,144 | 117,440,624 |
| fastutil | Object2ObjectArrayMap (linear scan) | 56 | 184 | 488 | 1,736 | 26,696 | - | - |
| Eclipse | UnifiedMap | 176 | 272 | 560 | 1,952 | 29,152 | 7,676,592 | 123,844,160 |
| JCTools | NonBlockingHashMap | 1,112 | 1,208 | 1,496 | 2,648 | 37,592 | 9,437,912 | 125,829,848 |
| Scala | TrieMap | 184 | 312 | 680 | 2,248 | 37,104 | 9,973,864 | 157,151,824 |
| JDK | Map.copyOf (immutable) | 48 | 128 | 496 | 1,840 | 28,720 | 7,340,080 | 117,440,560 |

## Growth with entries and ratio to the floor

Fixed overhead, marginal cost, shape and ratio to the computed copy-on-write floor, default header.

| implementation | class | Intercept (B) | Slope (B/entry) | Slope incl. payload (B/entry) | Objects per entry | Slots at ONE | Slots per entry | x floor at ONE | x floor at TINY | x floor at SMALL |
|----------------|-------|--------------:|----------------:|------------------------------:|------------------:|-------------:|----------------:|---------------:|----------------:|-----------------:|
| JDK | HashMap | 82.1 | 40.0 | 136.0 | 1.0 | 16 | 2.0 (HUGE) | 5.71 | 4.92 | 4.76 |
| JDK | HashMap(1) | 64.0 | 40.0 | 136.0 | 1.0 | 2 | 2.0 (HUGE) | 3.71 | 4.31 | 4.76 |
| JDK | LinkedHashMap | 98.1 | 48.0 | 144.0 | 1.0 | 16 | 2.0 (HUGE) | 6.57 | 5.85 | 5.73 |
| JDK | TreeMap | 48.0 | 40.0 | 136.0 | 1.0 | - | - | 3.14 | 4.00 | 4.65 |
| JDK | ConcurrentHashMap | 98.1 | 40.0 | 136.0 | 1.0 | 16 | 2.0 (HUGE) | 6.29 | 5.23 | 4.86 |
| JDK | ConcurrentHashMap(1) | 80.0 | 40.0 | 136.0 | 1.0 | 2 | 2.0 (HUGE) | 4.29 | 4.62 | 4.86 |
| JDK | ConcurrentSkipListMap | -755.4 | 36.0 | 132.0 | 1.5 | - | - | 5.43 | 4.77 | 4.92 |
| JDK | Hashtable | 77.5 | 38.0 | 134.0 | 1.0 | 11 | 1.5 (HUGE) | 5.14 | 4.62 | 4.54 |
| JDK | Collections.synchronizedMap(HashMap) | 114.1 | 40.0 | 136.0 | 1.0 | 16 | 2.0 (HUGE) | 6.86 | 5.54 | 4.97 |
| JDK | IdentityHashMap | 144.6 | 16.0 | 112.0 | 0.0 | 32 | 2.0 (HUGE) | 11.1 | 6.00 | 2.11 |
| JDK | WeakHashMap | 186.1 | 48.0 | 144.0 | 1.0 | 16 | 2.0 (HUGE) | 9.71 | 7.54 | 6.32 |
| j4work | ObjectObjectConcurrentHashMap | 98.1 | 40.0 | 136.0 | 1.0 | 16 | 2.0 (HUGE) | 6.29 | 5.23 | 4.86 |
| j4work | ObjectObjectConcurrentHashMap(1) | 80.0 | 40.0 | 136.0 | 1.0 | 2 | 2.0 (HUGE) | 4.29 | 4.62 | 4.86 |
| j4work | ObjectObjectConcurrentHashMap(SMALL) | 80.0 | 40.0 | 136.0 | 1.0 | 2 | 2.0 (HUGE) | 4.29 | 4.62 | 4.86 |
| j4work | ObjectObjectConcurrentHashMap(shrink-on-clear) | 98.1 | 40.0 | 136.0 | 1.0 | 16 | 2.0 (HUGE) | 6.29 | 5.23 | 4.86 |
| j4work | ViewlessConcurrentHashMap | 82.1 | 40.0 | 136.0 | 1.0 | 16 | 2.0 (HUGE) | 5.71 | 4.92 | 4.76 |
| j4work | ViewlessConcurrentHashMap(SMALL) | 64.0 | 40.0 | 136.0 | 1.0 | 2 | 2.0 (HUGE) | 3.71 | 4.31 | 4.76 |
| j4work | ViewlessConcurrentHashMap(shrink-on-clear) | 82.1 | 40.0 | 136.0 | 1.0 | 16 | 2.0 (HUGE) | 5.71 | 4.92 | 4.76 |
| extracted | ConcurrentHashMap | 98.1 | 40.0 | 136.0 | 1.0 | 16 | 2.0 (HUGE) | 6.29 | 5.23 | 4.86 |
| fastutil | Object2ObjectOpenHashMap | 200.6 | 16.0 | 112.0 | 0.0 | 33 | 2.0 (HUGE) | 13.1 | 7.08 | 2.49 |
| fastutil | Object2ObjectArrayMap (linear scan) | 74.8 | 8.0 | 104.0 | 0.0 | 2 | 1.0 (MEDIUM) | 3.14 | 2.00 | 1.35 |
| Eclipse | UnifiedMap | -12,356.0 | 22.1 | 118.1 | 0.2 | 16 | 2.0 (HUGE) | 6.29 | 3.38 | 2.81 |
| JCTools | NonBlockingHashMap | 303,417.0 | 23.8 | 119.8 | 0.0 | - | - | 39.7 | 21.4 | 7.51 |
| Scala | TrieMap | 28,853.0 | 53.9 | 149.9 | 2.0 | - | - | 7.71 | 5.69 | 4.81 |
| JDK | Map.copyOf (immutable) | 41.4 | 16.0 | 112.0 | 0.0 | - | - | 1.14 | 2.15 | 2.05 |
| floor | COW floor: map, holder reference (computed) | 20.0 | 8.0 | - | 0.0 | - | - | - | - | - |
| floor | COW floor: map, holder object (computed) | 32.0 | 8.0 | - | 0.0 | - | - | - | - | - |

## Notes on the JDK 25 figures

- `JDK WeakHashMap`: On JDK 25 this class is laid out differently also without compact headers: its structure is 56 B
  smaller there at every size (176 B against 232 B on JDK 21 at EMPTY).
- `Scala TrieMap`: The compact figure of this row at EMPTY to MEDIUM has no second measurement by JOL on JDK 25, because
  JOL could not lay out the object graph (can't get field offset on a record class: private final java.lang.ClassValue
  java.lang.ClassValue$Version.classValue).
