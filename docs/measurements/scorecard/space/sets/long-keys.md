# Sets: long keys

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-c9db66c731cd`.

**Which set costs least for long keys, boxed or primitive, at each size?**

Up: [sets](README.md), [space scorecard](../README.md). Other families: [maps](../maps/README.md),
[lists](../lists/README.md). Data: [space-c9db66c731cd.json](../../../../../data/scorecard/space-c9db66c731cd.json).

Input data: long keys of 1,000,000 and above: the specialised structures take them as primitives, the generic structures
as distinct boxed Long objects outside the box cache; values (maps) are Integer objects for every row. How to read the
tables and charts is explained once in the [space scorecard](../README.md#how-to-read-it). The tick on a bar is the
figure under compact object headers; its exact bytes are in the run file linked as Data above.

Rows with **boxed** keys are the generic structures, which store references: they hold distinct Long objects and are the
boxing baseline. Rows with **primitive** keys are the specialised structures. Keys are the only thing that differs
between them: every map row holds the same Integer values. The primary measure is therefore **total bytes**, because the
boxed key objects are the cost this page exists to show; structure bytes follow.

## Total bytes

Keys and values included. A chart per [size class](../../size-classes.md) with a tick at the compact figure, then the
exact numbers under the default header.

![Total bytes at EMPTY (0 entries), long keys, default headers, measured (12 bytes; arrays 16): 23 rows, from 24 B (LongConcurrentSkipListSet) to 1.13 KB (NonBlockingHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-total-empty.svg)

![Total bytes at ONE (1 entry), long keys, default headers, measured (12 bytes; arrays 16): 23 rows, from 56 B (LongArraySet (linear scan)) to 1.19 KB (NonBlockingHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-total-one.svg)

![Total bytes at TINY (4 entries), long keys, default headers, measured (12 bytes; arrays 16): 23 rows, from 72 B (LongArraySet (linear scan)) to 1.26 KB (NonBlockingHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-total-tiny.svg)

![Total bytes at SMALL (16 entries), long keys, default headers, measured (12 bytes; arrays 16): 23 rows, from 168 B (LongArraySet (linear scan)) to 1.55 KB (NonBlockingHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-total-small.svg)

![Total bytes at MEDIUM (256 entries), long keys, default headers, measured (12 bytes; arrays 16): 23 rows, from 2.09 KB (LongArraySet (linear scan)) to 18.5 KB (LinkedHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-total-medium.svg)

![Total bytes at LARGE (65,536 entries), long keys, default headers, measured (12 bytes; arrays 16): 21 rows, from 1.05 MB (LongHashSet) to 4.72 MB (LinkedHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-total-large.svg)

![Total bytes at HUGE (1,048,576 entries), long keys, default headers, measured (12 bytes; arrays 16): 20 rows, from 16.8 MB (LongHashSet) to 75.5 MB (LinkedHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-total-huge.svg)

| implementation | class | keys | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------|------:|------:|------:|------:|------:|------:|------:|
| JDK | HashSet | boxed | 64 | 216 | 384 | 1,120 | 16,480 | 4,194,400 | 67,108,960 |
| JDK | HashSet(1) | boxed | 64 | 160 | 352 | 1,120 | 16,480 | 4,194,400 | 67,108,960 |
| JDK | LinkedHashSet | boxed | 80 | 240 | 432 | 1,264 | 18,544 | 4,718,704 | 75,497,584 |
| JDK | TreeSet | boxed | 64 | 144 | 336 | 1,104 | 16,464 | 4,194,384 | 67,108,944 |
| JDK | ConcurrentHashMap.newKeySet() | boxed | 104 | 240 | 408 | 1,144 | 16,504 | 4,194,424 | 67,108,984 |
| JDK | ConcurrentSkipListSet | boxed | 64 | 208 | 376 | 1,144 | 15,856 | 3,929,536 | 62,949,352 |
| JDK | CopyOnWriteArraySet (weak floor: 2-3 objects) | boxed | 72 | 104 | 184 | 520 | 7,240 | 1,835,080 | - |
| j4work | ObjectObjectConcurrentHashMap.newKeySet() | boxed | 104 | 240 | 408 | 1,144 | 16,504 | 4,194,424 | 67,108,984 |
| j4work | ObjectConcurrentHashSet | boxed | 48 | 176 | 320 | 960 | 14,400 | 3,670,080 | 58,720,320 |
| j4work | ObjectConcurrentHashSet(1) | boxed | 48 | 120 | 288 | 960 | 14,400 | 3,670,080 | 58,720,320 |
| j4work | ObjectConcurrentHashSet(SMALL) | boxed | 48 | 120 | 288 | 960 | 14,400 | 3,670,080 | 58,720,320 |
| j4work | ObjectConcurrentHashSet(shrink-on-clear) | boxed | 48 | 176 | 320 | 960 | 14,400 | 3,670,080 | 58,720,320 |
| j4work | LongConcurrentHashSet | primitive | 48 | 160 | 256 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| j4work | LongConcurrentSkipListSet | primitive | 24 | 128 | 224 | 632 | 8,024 | 1,971,464 | 31,444,856 |
| extracted | ConcurrentHashMap.newKeySet() | boxed | 104 | 240 | 408 | 1,144 | 16,504 | 4,194,424 | 67,108,984 |
| fastutil | ObjectOpenHashSet | boxed | 200 | 224 | 296 | 584 | 8,264 | 2,097,224 | 33,554,504 |
| fastutil | ObjectArraySet (linear scan) | boxed | 40 | 72 | 152 | 488 | 7,208 | - | - |
| fastutil | LongOpenHashSet | primitive | 328 | 328 | 328 | 328 | 4,168 | 1,048,648 | 16,777,288 |
| fastutil | LongArraySet (linear scan) | primitive | 40 | 56 | 72 | 168 | 2,088 | - | - |
| Eclipse | UnifiedSet | boxed | 112 | 136 | 208 | 560 | 8,240 | 2,639,920 | 33,554,480 |
| Eclipse | LongHashSet | primitive | 184 | 184 | 184 | 312 | 4,152 | 1,048,632 | 16,777,272 |
| JCTools | NonBlockingHashSet | boxed | 1,128 | 1,192 | 1,264 | 1,552 | 13,072 | 3,146,512 | 50,332,432 |
| JDK | Set.copyOf (immutable) | boxed | 40 | 64 | 168 | 552 | 8,232 | 2,097,192 | 33,554,472 |

## Structure bytes

The container without the key and value objects. A chart per [size class](../../size-classes.md) with a tick at the
compact figure, then the exact numbers under the default header.

![Structure bytes at ONE (1 entry), long keys, default headers, measured (12 bytes; arrays 16): 27 rows, from 28 B (COW floor: set, holder reference (computed)) to 1.17 KB (NonBlockingHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-structure-one.svg)

![Structure bytes at TINY (4 entries), long keys, default headers, measured (12 bytes; arrays 16): 27 rows, from 36 B (COW floor: set, holder reference (computed)) to 1.17 KB (NonBlockingHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-structure-tiny.svg)

![Structure bytes at SMALL (16 entries), long keys, default headers, measured (12 bytes; arrays 16): 27 rows, from 84 B (COW floor: set, holder reference (computed)) to 1.17 KB (NonBlockingHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-structure-small.svg)

![Structure bytes at MEDIUM (256 entries), long keys, default headers, measured (12 bytes; arrays 16): 27 rows, from 1.04 KB (COW floor: set, holder reference (computed)) to 12.4 KB (LinkedHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-structure-medium.svg)

![Structure bytes at LARGE (65,536 entries), long keys, default headers, measured (12 bytes; arrays 16): 21 rows, from 262 KB (CopyOnWriteArraySet (weak floor: 2-3 objects) (boxed)) to 3.15 MB (LinkedHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-structure-large.svg)

![Structure bytes at HUGE (1,048,576 entries), long keys, default headers, measured (12 bytes; arrays 16): 20 rows, from 8.39 MB (Set.copyOf (immutable) (boxed)) to 50.3 MB (LinkedHashSet (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-structure-huge.svg)

| implementation | class | keys | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------|------:|------:|------:|------:|------:|------:|------:|
| JDK | HashSet | boxed | 64 | 192 | 288 | 736 | 10,336 | 2,621,536 | 41,943,136 |
| JDK | HashSet(1) | boxed | 64 | 136 | 256 | 736 | 10,336 | 2,621,536 | 41,943,136 |
| JDK | LinkedHashSet | boxed | 80 | 216 | 336 | 880 | 12,400 | 3,145,840 | 50,331,760 |
| JDK | TreeSet | boxed | 64 | 120 | 240 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| JDK | ConcurrentHashMap.newKeySet() | boxed | 104 | 216 | 312 | 760 | 10,360 | 2,621,560 | 41,943,160 |
| JDK | ConcurrentSkipListSet | boxed | 64 | 184 | 280 | 760 | 9,712 | 2,356,672 | 37,783,528 |
| JDK | CopyOnWriteArraySet (weak floor: 2-3 objects) | boxed | 72 | 80 | 88 | 136 | 1,096 | 262,216 | - |
| j4work | ObjectObjectConcurrentHashMap.newKeySet() | boxed | 104 | 216 | 312 | 760 | 10,360 | 2,621,560 | 41,943,160 |
| j4work | ObjectConcurrentHashSet | boxed | 48 | 152 | 224 | 576 | 8,256 | 2,097,216 | 33,554,496 |
| j4work | ObjectConcurrentHashSet(1) | boxed | 48 | 96 | 192 | 576 | 8,256 | 2,097,216 | 33,554,496 |
| j4work | ObjectConcurrentHashSet(SMALL) | boxed | 48 | 96 | 192 | 576 | 8,256 | 2,097,216 | 33,554,496 |
| j4work | ObjectConcurrentHashSet(shrink-on-clear) | boxed | 48 | 152 | 224 | 576 | 8,256 | 2,097,216 | 33,554,496 |
| j4work | LongConcurrentHashSet | primitive | 48 | 160 | 256 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| j4work | LongConcurrentSkipListSet | primitive | 24 | 128 | 224 | 632 | 8,024 | 1,971,464 | 31,444,856 |
| extracted | ConcurrentHashMap.newKeySet() | boxed | 104 | 216 | 312 | 760 | 10,360 | 2,621,560 | 41,943,160 |
| fastutil | ObjectOpenHashSet | boxed | 200 | 200 | 200 | 200 | 2,120 | 524,360 | 8,388,680 |
| fastutil | ObjectArraySet (linear scan) | boxed | 40 | 48 | 56 | 104 | 1,064 | - | - |
| fastutil | LongOpenHashSet | primitive | 328 | 328 | 328 | 328 | 4,168 | 1,048,648 | 16,777,288 |
| fastutil | LongArraySet (linear scan) | primitive | 40 | 56 | 72 | 168 | 2,088 | - | - |
| Eclipse | UnifiedSet | boxed | 112 | 112 | 112 | 176 | 2,096 | 1,067,056 | 8,388,656 |
| Eclipse | LongHashSet | primitive | 184 | 184 | 184 | 312 | 4,152 | 1,048,632 | 16,777,272 |
| JCTools | NonBlockingHashSet | boxed | 1,128 | 1,168 | 1,168 | 1,168 | 6,928 | 1,573,648 | 25,166,608 |
| JDK | Set.copyOf (immutable) | boxed | 40 | 40 | 72 | 168 | 2,088 | 524,328 | 8,388,648 |
| floor | COW floor: set, holder reference (computed) | boxed | 4 | 28 | 36 | 84 | 1,044 | - | - |
| floor | COW floor: set, holder object (computed) | boxed | 16 | 40 | 48 | 96 | 1,056 | - | - |
| floor | COW floor: set, holder reference, primitive keys (computed) | primitive | 4 | 28 | 52 | 148 | 2,068 | - | - |
| floor | COW floor: set, holder object, primitive keys (computed) | primitive | 16 | 40 | 64 | 160 | 2,080 | - | - |

## Growth with entries and ratio to the floor

Fixed overhead, marginal cost, shape and ratio to the computed copy-on-write floor, default header.

| implementation | class | keys | Intercept (B) | Slope (B/entry) | Slope incl. payload (B/entry) | Objects per entry | Slots at ONE | Slots per entry | x floor at ONE | x floor at TINY | x floor at SMALL |
|----------------|-------|------|--------------:|----------------:|------------------------------:|------------------:|-------------:|----------------:|---------------:|----------------:|-----------------:|
| JDK | HashSet | boxed | 114.1 | 40.0 | 64.0 | 1.0 | 16 | 2.0 (HUGE) | 6.86 | 8.00 | 8.76 |
| JDK | HashSet(1) | boxed | 96.0 | 40.0 | 64.0 | 1.0 | 2 | 2.0 (HUGE) | 4.86 | 7.11 | 8.76 |
| JDK | LinkedHashSet | boxed | 130.1 | 48.0 | 72.0 | 1.0 | 16 | 2.0 (HUGE) | 7.71 | 9.33 | 10.5 |
| JDK | TreeSet | boxed | 80.0 | 40.0 | 64.0 | 1.0 | - | - | 4.29 | 6.67 | 8.57 |
| JDK | ConcurrentHashMap.newKeySet() | boxed | 138.1 | 40.0 | 64.0 | 1.0 | 16 | 2.0 (HUGE) | 7.71 | 8.67 | 9.05 |
| JDK | ConcurrentSkipListSet | boxed | -723.4 | 36.0 | 60.0 | 1.5 | - | - | 6.57 | 7.78 | 9.05 |
| JDK | CopyOnWriteArraySet (weak floor: 2-3 objects) | boxed | 73.0 | 4.0 | 28.0 | 0.0 | 1 | 1.0 (LARGE) | 2.86 | 2.44 | 1.62 |
| j4work | ObjectObjectConcurrentHashMap.newKeySet() | boxed | 138.1 | 40.0 | 64.0 | 1.0 | 16 | 2.0 (HUGE) | 7.71 | 8.67 | 9.05 |
| j4work | ObjectConcurrentHashSet | boxed | 82.1 | 32.0 | 56.0 | 1.0 | 16 | 2.0 (HUGE) | 5.43 | 6.22 | 6.86 |
| j4work | ObjectConcurrentHashSet(1) | boxed | 64.0 | 32.0 | 56.0 | 1.0 | 2 | 2.0 (HUGE) | 3.43 | 5.33 | 6.86 |
| j4work | ObjectConcurrentHashSet(SMALL) | boxed | 64.0 | 32.0 | 56.0 | 1.0 | 2 | 2.0 (HUGE) | 3.43 | 5.33 | 6.86 |
| j4work | ObjectConcurrentHashSet(shrink-on-clear) | boxed | 82.1 | 32.0 | 56.0 | 1.0 | 16 | 2.0 (HUGE) | 5.43 | 6.22 | 6.86 |
| j4work | LongConcurrentHashSet | primitive | 82.1 | 40.0 | 40.0 | 1.0 | 16 | 2.0 (HUGE) | 5.71 | 4.92 | 4.76 |
| j4work | LongConcurrentSkipListSet | primitive | 1,323.9 | 30.0 | 30.0 | 1.2 | - | - | 4.57 | 4.31 | 4.27 |
| extracted | ConcurrentHashMap.newKeySet() | boxed | 138.1 | 40.0 | 64.0 | 1.0 | 16 | 2.0 (HUGE) | 7.71 | 8.67 | 9.05 |
| fastutil | ObjectOpenHashSet | boxed | 116.3 | 8.0 | 32.0 | 0.0 | 33 | 2.0 (HUGE) | 7.14 | 5.56 | 2.38 |
| fastutil | ObjectArraySet (linear scan) | boxed | 41.4 | 4.0 | 28.0 | 0.0 | 2 | 1.0 (MEDIUM) | 1.71 | 1.56 | 1.24 |
| fastutil | LongOpenHashSet | primitive | 160.6 | 16.0 | 16.0 | 0.0 | 33 | 2.0 (HUGE) | 11.7 | 6.31 | 2.22 |
| fastutil | LongArraySet (linear scan) | primitive | 42.8 | 8.0 | 8.0 | 0.0 | 2 | 1.0 (MEDIUM) | 2.00 | 1.38 | 1.14 |
| Eclipse | UnifiedSet | boxed | 104,028.9 | 7.9 | 31.9 | 0.0 | 16 | 2.0 (HUGE) | 4.00 | 3.11 | 2.10 |
| Eclipse | LongHashSet | primitive | 92.1 | 16.0 | 16.0 | 0.0 | 16 | 2.0 (HUGE) | 6.57 | 3.54 | 2.11 |
| JCTools | NonBlockingHashSet | boxed | 916.9 | 24.0 | 48.0 | 0.0 | - | - | 41.7 | 32.4 | 13.9 |
| JDK | Set.copyOf (immutable) | boxed | 38.4 | 8.0 | 32.0 | 0.0 | - | - | 1.43 | 2.00 | 2.00 |
| floor | COW floor: set, holder reference (computed) | boxed | 21.4 | 4.0 | - | 0.0 | - | - | - | - | - |
| floor | COW floor: set, holder object (computed) | boxed | 33.4 | 4.0 | - | 0.0 | - | - | - | - | - |
| floor | COW floor: set, holder reference, primitive keys (computed) | primitive | 20.0 | 8.0 | - | 0.0 | - | - | - | - | - |
| floor | COW floor: set, holder object, primitive keys (computed) | primitive | 32.0 | 8.0 | - | 0.0 | - | - | - | - | - |

## Notes on the JDK 25 figures

- `j4work LongConcurrentSkipListSet`: On JDK 25 this class is laid out differently also without compact headers: a
  structure of 272 B against 224 B on JDK 21 (TINY), and of 31,434,896 B against 31,444,856 B on JDK 21 (HUGE).

## Rows that are absent

`JDK BitSet (dense: bit i for entry i)` is not on this page: BitSet is indexed by int.

`JCTools NonBlockingSetInt (dense bit set)` is not on this page: JCTools has no long-keyed bit set.
