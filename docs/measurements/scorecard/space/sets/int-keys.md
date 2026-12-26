# Sets: int keys

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-c9db66c731cd`.

**Which set costs least for int keys, boxed or primitive, at each size?**

Up: [sets](README.md), [space scorecard](../README.md). Other families: [maps](../maps/README.md),
[lists](../lists/README.md). Data: [space-c9db66c731cd.json](../../../../../data/scorecard/space-c9db66c731cd.json).

Input data: int keys of 1,000,000 and above: the specialised structures take them as primitives, the generic structures
as distinct boxed Integer objects outside the box cache; values (maps) are Integer objects for every row. How to read
the tables and charts is explained once in the [space scorecard](../README.md#how-to-read-it). The tick on a bar is the
figure under compact object headers; its exact bytes are in the run file linked as Data above.

Rows with **boxed** keys are the generic structures, which store references: they hold distinct Integer objects and are
the boxing baseline. Rows with **primitive** keys are the specialised structures. Keys are the only thing that differs
between them: every map row holds the same Integer values. The primary measure is therefore **total bytes**, because the
boxed key objects are the cost this page exists to show; structure bytes follow.

## Total bytes

Keys and values included. A chart per [size class](../../size-classes.md) with a tick at the compact figure, then the
exact numbers under the default header.

![Total bytes at EMPTY (0 entries), int keys, default headers, measured (12 bytes; arrays 16): 25 rows, from 24 B (IntConcurrentSkipListSet) to 1.13 KB (NonBlockingHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-empty.svg)

![Total bytes at ONE (1 entry), int keys, default headers, measured (12 bytes; arrays 16): 25 rows, from 48 B (BitSet (dense: bit i for entry i)) to 1.18 KB (NonBlockingHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-one.svg)

![Total bytes at TINY (4 entries), int keys, default headers, measured (12 bytes; arrays 16): 25 rows, from 48 B (BitSet (dense: bit i for entry i)) to 1.23 KB (NonBlockingHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-tiny.svg)

![Total bytes at SMALL (16 entries), int keys, default headers, measured (12 bytes; arrays 16): 25 rows, from 48 B (BitSet (dense: bit i for entry i)) to 1.42 KB (NonBlockingHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-small.svg)

![Total bytes at MEDIUM (256 entries), int keys, default headers, measured (12 bytes; arrays 16): 25 rows, from 72 B (BitSet (dense: bit i for entry i)) to 16.5 KB (LinkedHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-medium.svg)

![Total bytes at LARGE (65,536 entries), int keys, default headers, measured (12 bytes; arrays 16): 23 rows, from 8.23 KB (BitSet (dense: bit i for entry i)) to 4.19 MB (LinkedHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-large.svg)

![Total bytes at HUGE (1,048,576 entries), int keys, default headers, measured (12 bytes; arrays 16): 22 rows, from 131 KB (BitSet (dense: bit i for entry i)) to 67.1 MB (LinkedHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-huge.svg)

| implementation | class | keys | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------|------:|------:|------:|------:|------:|------:|------:|
| JDK | HashSet | boxed | 64 | 208 | 352 | 992 | 14,432 | 3,670,112 | 58,720,352 |
| JDK | HashSet(1) | boxed | 64 | 152 | 320 | 992 | 14,432 | 3,670,112 | 58,720,352 |
| JDK | LinkedHashSet | boxed | 80 | 232 | 400 | 1,136 | 16,496 | 4,194,416 | 67,108,976 |
| JDK | TreeSet | boxed | 64 | 136 | 304 | 976 | 14,416 | 3,670,096 | 58,720,336 |
| JDK | ConcurrentHashMap.newKeySet() | boxed | 104 | 232 | 376 | 1,016 | 14,456 | 3,670,136 | 58,720,376 |
| JDK | ConcurrentSkipListSet | boxed | 64 | 200 | 344 | 1,016 | 13,808 | 3,405,248 | 54,560,744 |
| JDK | CopyOnWriteArraySet (weak floor: 2-3 objects) | boxed | 72 | 96 | 152 | 392 | 5,192 | 1,310,792 | - |
| JDK | BitSet (dense: bit i for entry i) | primitive | 48 | 48 | 48 | 48 | 72 | 8,232 | 131,112 |
| j4work | ObjectObjectConcurrentHashMap.newKeySet() | boxed | 104 | 232 | 376 | 1,016 | 14,456 | 3,670,136 | 58,720,376 |
| j4work | ObjectConcurrentHashSet | boxed | 48 | 168 | 288 | 832 | 12,352 | 3,145,792 | 50,331,712 |
| j4work | ObjectConcurrentHashSet(1) | boxed | 48 | 112 | 256 | 832 | 12,352 | 3,145,792 | 50,331,712 |
| j4work | ObjectConcurrentHashSet(SMALL) | boxed | 48 | 112 | 256 | 832 | 12,352 | 3,145,792 | 50,331,712 |
| j4work | ObjectConcurrentHashSet(shrink-on-clear) | boxed | 48 | 168 | 288 | 832 | 12,352 | 3,145,792 | 50,331,712 |
| j4work | IntConcurrentHashSet | primitive | 48 | 152 | 224 | 576 | 8,256 | 2,097,216 | 33,554,496 |
| j4work | IntConcurrentSkipListSet | primitive | 24 | 128 | 224 | 632 | 8,024 | 1,971,464 | 31,444,856 |
| extracted | ConcurrentHashMap.newKeySet() | boxed | 104 | 232 | 376 | 1,016 | 14,456 | 3,670,136 | 58,720,376 |
| fastutil | ObjectOpenHashSet | boxed | 200 | 216 | 264 | 456 | 6,216 | 1,572,936 | 25,165,896 |
| fastutil | ObjectArraySet (linear scan) | boxed | 40 | 64 | 120 | 360 | 5,160 | - | - |
| fastutil | IntOpenHashSet | primitive | 200 | 200 | 200 | 200 | 2,120 | 524,360 | 8,388,680 |
| fastutil | IntArraySet (linear scan) | primitive | 40 | 48 | 56 | 104 | 1,064 | - | - |
| Eclipse | UnifiedSet | boxed | 112 | 128 | 176 | 432 | 6,192 | 2,115,632 | 25,165,872 |
| Eclipse | IntHashSet | primitive | 120 | 120 | 120 | 184 | 2,104 | 524,344 | 8,388,664 |
| JCTools | NonBlockingHashSet | boxed | 1,128 | 1,184 | 1,232 | 1,424 | 11,024 | 2,622,224 | 41,943,824 |
| JCTools | NonBlockingSetInt (dense bit set) | primitive | 392 | 392 | 392 | 392 | 416 | 8,768 | 133,664 |
| JDK | Set.copyOf (immutable) | boxed | 40 | 56 | 136 | 424 | 6,184 | 1,572,904 | 25,165,864 |

## Structure bytes

The container without the key and value objects. A chart per [size class](../../size-classes.md) with a tick at the
compact figure, then the exact numbers under the default header.

![Structure bytes at ONE (1 entry), int keys, default headers, measured (12 bytes; arrays 16): 29 rows, from 28 B (COW floor: set, holder reference (computed)) to 1.17 KB (NonBlockingHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-structure-one.svg)

![Structure bytes at TINY (4 entries), int keys, default headers, measured (12 bytes; arrays 16): 29 rows, from 36 B (COW floor: set, holder reference (computed)) to 1.17 KB (NonBlockingHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-structure-tiny.svg)

![Structure bytes at SMALL (16 entries), int keys, default headers, measured (12 bytes; arrays 16): 29 rows, from 48 B (BitSet (dense: bit i for entry i)) to 1.17 KB (NonBlockingHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-structure-small.svg)

![Structure bytes at MEDIUM (256 entries), int keys, default headers, measured (12 bytes; arrays 16): 29 rows, from 72 B (BitSet (dense: bit i for entry i)) to 12.4 KB (LinkedHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-structure-medium.svg)

![Structure bytes at LARGE (65,536 entries), int keys, default headers, measured (12 bytes; arrays 16): 23 rows, from 8.23 KB (BitSet (dense: bit i for entry i)) to 3.15 MB (LinkedHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-structure-large.svg)

![Structure bytes at HUGE (1,048,576 entries), int keys, default headers, measured (12 bytes; arrays 16): 22 rows, from 131 KB (BitSet (dense: bit i for entry i)) to 50.3 MB (LinkedHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-structure-huge.svg)

| implementation | class | keys | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------|------:|------:|------:|------:|------:|------:|------:|
| JDK | HashSet | boxed | 64 | 192 | 288 | 736 | 10,336 | 2,621,536 | 41,943,136 |
| JDK | HashSet(1) | boxed | 64 | 136 | 256 | 736 | 10,336 | 2,621,536 | 41,943,136 |
| JDK | LinkedHashSet | boxed | 80 | 216 | 336 | 880 | 12,400 | 3,145,840 | 50,331,760 |
| JDK | TreeSet | boxed | 64 | 120 | 240 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| JDK | ConcurrentHashMap.newKeySet() | boxed | 104 | 216 | 312 | 760 | 10,360 | 2,621,560 | 41,943,160 |
| JDK | ConcurrentSkipListSet | boxed | 64 | 184 | 280 | 760 | 9,712 | 2,356,672 | 37,783,528 |
| JDK | CopyOnWriteArraySet (weak floor: 2-3 objects) | boxed | 72 | 80 | 88 | 136 | 1,096 | 262,216 | - |
| JDK | BitSet (dense: bit i for entry i) | primitive | 48 | 48 | 48 | 48 | 72 | 8,232 | 131,112 |
| j4work | ObjectObjectConcurrentHashMap.newKeySet() | boxed | 104 | 216 | 312 | 760 | 10,360 | 2,621,560 | 41,943,160 |
| j4work | ObjectConcurrentHashSet | boxed | 48 | 152 | 224 | 576 | 8,256 | 2,097,216 | 33,554,496 |
| j4work | ObjectConcurrentHashSet(1) | boxed | 48 | 96 | 192 | 576 | 8,256 | 2,097,216 | 33,554,496 |
| j4work | ObjectConcurrentHashSet(SMALL) | boxed | 48 | 96 | 192 | 576 | 8,256 | 2,097,216 | 33,554,496 |
| j4work | ObjectConcurrentHashSet(shrink-on-clear) | boxed | 48 | 152 | 224 | 576 | 8,256 | 2,097,216 | 33,554,496 |
| j4work | IntConcurrentHashSet | primitive | 48 | 152 | 224 | 576 | 8,256 | 2,097,216 | 33,554,496 |
| j4work | IntConcurrentSkipListSet | primitive | 24 | 128 | 224 | 632 | 8,024 | 1,971,464 | 31,444,856 |
| extracted | ConcurrentHashMap.newKeySet() | boxed | 104 | 216 | 312 | 760 | 10,360 | 2,621,560 | 41,943,160 |
| fastutil | ObjectOpenHashSet | boxed | 200 | 200 | 200 | 200 | 2,120 | 524,360 | 8,388,680 |
| fastutil | ObjectArraySet (linear scan) | boxed | 40 | 48 | 56 | 104 | 1,064 | - | - |
| fastutil | IntOpenHashSet | primitive | 200 | 200 | 200 | 200 | 2,120 | 524,360 | 8,388,680 |
| fastutil | IntArraySet (linear scan) | primitive | 40 | 48 | 56 | 104 | 1,064 | - | - |
| Eclipse | UnifiedSet | boxed | 112 | 112 | 112 | 176 | 2,096 | 1,067,056 | 8,388,656 |
| Eclipse | IntHashSet | primitive | 120 | 120 | 120 | 184 | 2,104 | 524,344 | 8,388,664 |
| JCTools | NonBlockingHashSet | boxed | 1,128 | 1,168 | 1,168 | 1,168 | 6,928 | 1,573,648 | 25,166,608 |
| JCTools | NonBlockingSetInt (dense bit set) | primitive | 392 | 392 | 392 | 392 | 416 | 8,768 | 133,664 |
| JDK | Set.copyOf (immutable) | boxed | 40 | 40 | 72 | 168 | 2,088 | 524,328 | 8,388,648 |
| floor | COW floor: set, holder reference (computed) | boxed | 4 | 28 | 36 | 84 | 1,044 | - | - |
| floor | COW floor: set, holder object (computed) | boxed | 16 | 40 | 48 | 96 | 1,056 | - | - |
| floor | COW floor: set, holder reference, primitive keys (computed) | primitive | 4 | 28 | 36 | 84 | 1,044 | - | - |
| floor | COW floor: set, holder object, primitive keys (computed) | primitive | 16 | 40 | 48 | 96 | 1,056 | - | - |

## Growth with entries and ratio to the floor

Fixed overhead, marginal cost, shape and ratio to the computed copy-on-write floor, default header.

| implementation | class | keys | Intercept (B) | Slope (B/entry) | Slope incl. payload (B/entry) | Objects per entry | Slots at ONE | Slots per entry | x floor at ONE | x floor at TINY | x floor at SMALL |
|----------------|-------|------|--------------:|----------------:|------------------------------:|------------------:|-------------:|----------------:|---------------:|----------------:|-----------------:|
| JDK | HashSet | boxed | 114.1 | 40.0 | 56.0 | 1.0 | 16 | 2.0 (HUGE) | 6.86 | 8.00 | 8.76 |
| JDK | HashSet(1) | boxed | 96.0 | 40.0 | 56.0 | 1.0 | 2 | 2.0 (HUGE) | 4.86 | 7.11 | 8.76 |
| JDK | LinkedHashSet | boxed | 130.1 | 48.0 | 64.0 | 1.0 | 16 | 2.0 (HUGE) | 7.71 | 9.33 | 10.5 |
| JDK | TreeSet | boxed | 80.0 | 40.0 | 56.0 | 1.0 | - | - | 4.29 | 6.67 | 8.57 |
| JDK | ConcurrentHashMap.newKeySet() | boxed | 138.1 | 40.0 | 56.0 | 1.0 | 16 | 2.0 (HUGE) | 7.71 | 8.67 | 9.05 |
| JDK | ConcurrentSkipListSet | boxed | -723.4 | 36.0 | 52.0 | 1.5 | - | - | 6.57 | 7.78 | 9.05 |
| JDK | CopyOnWriteArraySet (weak floor: 2-3 objects) | boxed | 73.0 | 4.0 | 20.0 | 0.0 | 1 | 1.0 (LARGE) | 2.86 | 2.44 | 1.62 |
| JDK | BitSet (dense: bit i for entry i) | primitive | 44.4 | 0.1 | 0.1 | 0.0 | - | - | 1.71 | 1.33 | 0.57 |
| j4work | ObjectObjectConcurrentHashMap.newKeySet() | boxed | 138.1 | 40.0 | 56.0 | 1.0 | 16 | 2.0 (HUGE) | 7.71 | 8.67 | 9.05 |
| j4work | ObjectConcurrentHashSet | boxed | 82.1 | 32.0 | 48.0 | 1.0 | 16 | 2.0 (HUGE) | 5.43 | 6.22 | 6.86 |
| j4work | ObjectConcurrentHashSet(1) | boxed | 64.0 | 32.0 | 48.0 | 1.0 | 2 | 2.0 (HUGE) | 3.43 | 5.33 | 6.86 |
| j4work | ObjectConcurrentHashSet(SMALL) | boxed | 64.0 | 32.0 | 48.0 | 1.0 | 2 | 2.0 (HUGE) | 3.43 | 5.33 | 6.86 |
| j4work | ObjectConcurrentHashSet(shrink-on-clear) | boxed | 82.1 | 32.0 | 48.0 | 1.0 | 16 | 2.0 (HUGE) | 5.43 | 6.22 | 6.86 |
| j4work | IntConcurrentHashSet | primitive | 82.1 | 32.0 | 32.0 | 1.0 | 16 | 2.0 (HUGE) | 5.43 | 6.22 | 6.86 |
| j4work | IntConcurrentSkipListSet | primitive | 1,323.9 | 30.0 | 30.0 | 1.2 | - | - | 4.57 | 6.22 | 7.52 |
| extracted | ConcurrentHashMap.newKeySet() | boxed | 138.1 | 40.0 | 56.0 | 1.0 | 16 | 2.0 (HUGE) | 7.71 | 8.67 | 9.05 |
| fastutil | ObjectOpenHashSet | boxed | 116.3 | 8.0 | 24.0 | 0.0 | 33 | 2.0 (HUGE) | 7.14 | 5.56 | 2.38 |
| fastutil | ObjectArraySet (linear scan) | boxed | 41.4 | 4.0 | 20.0 | 0.0 | 2 | 1.0 (MEDIUM) | 1.71 | 1.56 | 1.24 |
| fastutil | IntOpenHashSet | primitive | 116.3 | 8.0 | 8.0 | 0.0 | 33 | 2.0 (HUGE) | 7.14 | 5.56 | 2.38 |
| fastutil | IntArraySet (linear scan) | primitive | 41.4 | 4.0 | 4.0 | 0.0 | 2 | 1.0 (MEDIUM) | 1.71 | 1.56 | 1.24 |
| Eclipse | UnifiedSet | boxed | 104,028.9 | 7.9 | 23.9 | 0.0 | 16 | 2.0 (HUGE) | 4.00 | 3.11 | 2.10 |
| Eclipse | IntHashSet | primitive | 74.1 | 8.0 | 8.0 | 0.0 | 16 | 2.0 (HUGE) | 4.29 | 3.33 | 2.19 |
| JCTools | NonBlockingHashSet | boxed | 916.9 | 24.0 | 40.0 | 0.0 | - | - | 41.7 | 32.4 | 13.9 |
| JCTools | NonBlockingSetInt (dense bit set) | primitive | 398.6 | 0.1 | 0.1 | 0.0 | - | - | 14.0 | 10.9 | 4.67 |
| JDK | Set.copyOf (immutable) | boxed | 38.4 | 8.0 | 24.0 | 0.0 | - | - | 1.43 | 2.00 | 2.00 |
| floor | COW floor: set, holder reference (computed) | boxed | 21.4 | 4.0 | - | 0.0 | - | - | - | - | - |
| floor | COW floor: set, holder object (computed) | boxed | 33.4 | 4.0 | - | 0.0 | - | - | - | - | - |
| floor | COW floor: set, holder reference, primitive keys (computed) | primitive | 21.4 | 4.0 | - | 0.0 | - | - | - | - | - |
| floor | COW floor: set, holder object, primitive keys (computed) | primitive | 33.4 | 4.0 | - | 0.0 | - | - | - | - | - |

## Notes on the JDK 25 figures

- `j4work IntConcurrentSkipListSet`: On JDK 25 this class is laid out differently also without compact headers: a
  structure of 272 B against 224 B on JDK 21 (TINY), and of 31,434,896 B against 31,444,856 B on JDK 21 (HUGE).
