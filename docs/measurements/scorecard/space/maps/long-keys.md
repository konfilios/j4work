# Maps: long keys, object values

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-c9db66c731cd`.

**Which map costs least for long keys, object values, boxed or primitive, at each size?**

Up: [maps](README.md), [space scorecard](../README.md). Other families: [sets](../sets/README.md),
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

![Total bytes at EMPTY (0 entries), long keys, object values, default headers, measured (12 bytes; arrays 16): 31 rows, from 24 B (LongObjectConcurrentSkipListMap) to 1.11 KB (NonBlockingHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-total-empty.svg)

![Total bytes at ONE (1 entry), long keys, object values, default headers, measured (12 bytes; arrays 16): 31 rows, from 72 B (Map.copyOf (immutable) (boxed)) to 1.15 KB (NonBlockingHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-total-one.svg)

![Total bytes at TINY (4 entries), long keys, object values, default headers, measured (12 bytes; arrays 16): 31 rows, from 184 B (Long2ObjectArrayMap (linear scan)) to 1.27 KB (NonBlockingHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-total-tiny.svg)

![Total bytes at SMALL (16 entries), long keys, object values, default headers, measured (12 bytes; arrays 16): 31 rows, from 520 B (Long2ObjectArrayMap (linear scan)) to 1.75 KB (NonBlockingHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-total-small.svg)

![Total bytes at MEDIUM (256 entries), long keys, object values, default headers, measured (12 bytes; arrays 16): 31 rows, from 7.24 KB (Long2ObjectArrayMap (linear scan)) to 22.7 KB (WeakHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-total-medium.svg)

![Total bytes at LARGE (65,536 entries), long keys, object values, default headers, measured (12 bytes; arrays 16): 29 rows, from 2.62 MB (LongObjectHashMap) to 5.77 MB (WeakHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-total-large.svg)

![Total bytes at HUGE (1,048,576 entries), long keys, object values, default headers, measured (12 bytes; arrays 16): 29 rows, from 41.9 MB (LongObjectHashMap) to 92.3 MB (WeakHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-total-huge.svg)

| implementation | class | keys | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------|------:|------:|------:|------:|------:|------:|------:|
| JDK | HashMap | boxed | 48 | 200 | 416 | 1,344 | 20,544 | 5,242,944 | 83,886,144 |
| JDK | HashMap(1) | boxed | 48 | 144 | 384 | 1,344 | 20,544 | 5,242,944 | 83,886,144 |
| JDK | LinkedHashMap | boxed | 64 | 224 | 464 | 1,488 | 22,608 | 5,767,248 | 92,274,768 |
| JDK | TreeMap | boxed | 48 | 128 | 368 | 1,328 | 20,528 | 5,242,928 | 83,886,128 |
| JDK | ConcurrentHashMap | boxed | 64 | 216 | 432 | 1,360 | 20,560 | 5,242,960 | 83,886,160 |
| JDK | ConcurrentHashMap(1) | boxed | 64 | 160 | 400 | 1,360 | 20,560 | 5,242,960 | 83,886,160 |
| JDK | ConcurrentSkipListMap | boxed | 48 | 192 | 408 | 1,368 | 19,920 | 4,978,080 | 79,726,536 |
| JDK | Hashtable | boxed | 112 | 184 | 400 | 1,312 | 20,032 | 5,111,872 | 81,788,992 |
| JDK | Collections.synchronizedMap(HashMap) | boxed | 80 | 232 | 448 | 1,376 | 20,576 | 5,242,976 | 83,886,176 |
| JDK | IdentityHashMap | boxed | 312 | 352 | 472 | 952 | 14,392 | 3,670,072 | 58,720,312 |
| JDK | WeakHashMap | boxed | 232 | 312 | 552 | 1,576 | 22,696 | 5,767,336 | 92,274,856 |
| j4work | ObjectObjectConcurrentHashMap | boxed | 64 | 216 | 432 | 1,360 | 20,560 | 5,242,960 | 83,886,160 |
| j4work | ObjectObjectConcurrentHashMap(1) | boxed | 64 | 160 | 400 | 1,360 | 20,560 | 5,242,960 | 83,886,160 |
| j4work | ObjectObjectConcurrentHashMap(SMALL) | boxed | 64 | 160 | 400 | 1,360 | 20,560 | 5,242,960 | 83,886,160 |
| j4work | ObjectObjectConcurrentHashMap(shrink-on-clear) | boxed | 64 | 216 | 432 | 1,360 | 20,560 | 5,242,960 | 83,886,160 |
| j4work | ViewlessConcurrentHashMap | boxed | 48 | 200 | 416 | 1,344 | 20,544 | 5,242,944 | 83,886,144 |
| j4work | ViewlessConcurrentHashMap(SMALL) | boxed | 48 | 144 | 384 | 1,344 | 20,544 | 5,242,944 | 83,886,144 |
| j4work | ViewlessConcurrentHashMap(shrink-on-clear) | boxed | 48 | 200 | 416 | 1,344 | 20,544 | 5,242,944 | 83,886,144 |
| j4work | LongObjectConcurrentHashMap | primitive | 48 | 176 | 320 | 960 | 14,400 | 3,670,080 | 58,720,320 |
| j4work | LongObjectConcurrentHashMap(SMALL) | primitive | 48 | 120 | 288 | 960 | 14,400 | 3,670,080 | 58,720,320 |
| j4work | LongObjectConcurrentSkipListMap | primitive | 24 | 160 | 328 | 1,024 | 14,176 | 3,544,336 | 56,610,688 |
| extracted | ConcurrentHashMap | boxed | 64 | 216 | 432 | 1,360 | 20,560 | 5,242,960 | 83,886,160 |
| fastutil | Object2ObjectOpenHashMap | boxed | 368 | 408 | 528 | 1,008 | 14,448 | 3,670,128 | 58,720,368 |
| fastutil | Object2ObjectArrayMap (linear scan) | boxed | 56 | 128 | 264 | 840 | 12,360 | - | - |
| fastutil | Long2ObjectOpenHashMap | primitive | 496 | 512 | 560 | 752 | 10,352 | 2,621,552 | 41,943,152 |
| fastutil | Long2ObjectArrayMap (linear scan) | primitive | 72 | 112 | 184 | 520 | 7,240 | - | - |
| Eclipse | UnifiedMap | boxed | 176 | 216 | 336 | 944 | 14,384 | 4,212,800 | 58,720,304 |
| Eclipse | LongObjectHashMap | primitive | 264 | 280 | 328 | 712 | 10,312 | 2,621,512 | 41,943,112 |
| JCTools | NonBlockingHashMap | boxed | 1,112 | 1,152 | 1,272 | 1,752 | 17,112 | 4,195,032 | 67,109,592 |
| JCTools | NonBlockingHashMapLong | primitive | 952 | 968 | 1,016 | 1,208 | 7,928 | 2,622,200 | 41,943,800 |
| JDK | Map.copyOf (immutable) | boxed | 48 | 72 | 272 | 944 | 14,384 | 3,670,064 | 58,720,304 |

## Structure bytes

The container without the key and value objects. A chart per [size class](../../size-classes.md) with a tick at the
compact figure, then the exact numbers under the default header.

![Structure bytes at ONE (1 entry), long keys, object values, default headers, measured (12 bytes; arrays 16): 35 rows, from 28 B (COW floor: map, holder reference (computed)) to 1.11 KB (NonBlockingHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-structure-one.svg)

![Structure bytes at TINY (4 entries), long keys, object values, default headers, measured (12 bytes; arrays 16): 35 rows, from 52 B (COW floor: map, holder reference (computed)) to 1.11 KB (NonBlockingHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-structure-tiny.svg)

![Structure bytes at SMALL (16 entries), long keys, object values, default headers, measured (12 bytes; arrays 16): 35 rows, from 148 B (COW floor: map, holder reference (computed)) to 1.11 KB (NonBlockingHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-structure-small.svg)

![Structure bytes at MEDIUM (256 entries), long keys, object values, default headers, measured (12 bytes; arrays 16): 35 rows, from 2.07 KB (COW floor: map, holder reference (computed)) to 12.5 KB (WeakHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-structure-medium.svg)

![Structure bytes at LARGE (65,536 entries), long keys, object values, default headers, measured (12 bytes; arrays 16): 29 rows, from 1.05 MB (Map.copyOf (immutable) (boxed)) to 3.15 MB (WeakHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-structure-large.svg)

![Structure bytes at HUGE (1,048,576 entries), long keys, object values, default headers, measured (12 bytes; arrays 16): 29 rows, from 16.8 MB (UnifiedMap (boxed)) to 50.3 MB (WeakHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-structure-huge.svg)

| implementation | class | keys | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------|------:|------:|------:|------:|------:|------:|------:|
| JDK | HashMap | boxed | 48 | 160 | 256 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| JDK | HashMap(1) | boxed | 48 | 104 | 224 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| JDK | LinkedHashMap | boxed | 64 | 184 | 304 | 848 | 12,368 | 3,145,808 | 50,331,728 |
| JDK | TreeMap | boxed | 48 | 88 | 208 | 688 | 10,288 | 2,621,488 | 41,943,088 |
| JDK | ConcurrentHashMap | boxed | 64 | 176 | 272 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| JDK | ConcurrentHashMap(1) | boxed | 64 | 120 | 240 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| JDK | ConcurrentSkipListMap | boxed | 48 | 152 | 248 | 728 | 9,680 | 2,356,640 | 37,783,496 |
| JDK | Hashtable | boxed | 112 | 144 | 240 | 672 | 9,792 | 2,490,432 | 39,845,952 |
| JDK | Collections.synchronizedMap(HashMap) | boxed | 80 | 192 | 288 | 736 | 10,336 | 2,621,536 | 41,943,136 |
| JDK | IdentityHashMap | boxed | 312 | 312 | 312 | 312 | 4,152 | 1,048,632 | 16,777,272 |
| JDK | WeakHashMap | boxed | 232 | 272 | 392 | 936 | 12,456 | 3,145,896 | 50,331,816 |
| j4work | ObjectObjectConcurrentHashMap | boxed | 64 | 176 | 272 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| j4work | ObjectObjectConcurrentHashMap(1) | boxed | 64 | 120 | 240 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| j4work | ObjectObjectConcurrentHashMap(SMALL) | boxed | 64 | 120 | 240 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| j4work | ObjectObjectConcurrentHashMap(shrink-on-clear) | boxed | 64 | 176 | 272 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| j4work | ViewlessConcurrentHashMap | boxed | 48 | 160 | 256 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| j4work | ViewlessConcurrentHashMap(SMALL) | boxed | 48 | 104 | 224 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| j4work | ViewlessConcurrentHashMap(shrink-on-clear) | boxed | 48 | 160 | 256 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| j4work | LongObjectConcurrentHashMap | primitive | 48 | 160 | 256 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| j4work | LongObjectConcurrentHashMap(SMALL) | primitive | 48 | 104 | 224 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| j4work | LongObjectConcurrentSkipListMap | primitive | 24 | 144 | 264 | 768 | 10,080 | 2,495,760 | 39,833,472 |
| extracted | ConcurrentHashMap | boxed | 64 | 176 | 272 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| fastutil | Object2ObjectOpenHashMap | boxed | 368 | 368 | 368 | 368 | 4,208 | 1,048,688 | 16,777,328 |
| fastutil | Object2ObjectArrayMap (linear scan) | boxed | 56 | 88 | 104 | 200 | 2,120 | - | - |
| fastutil | Long2ObjectOpenHashMap | primitive | 496 | 496 | 496 | 496 | 6,256 | 1,572,976 | 25,165,936 |
| fastutil | Long2ObjectArrayMap (linear scan) | primitive | 72 | 96 | 120 | 264 | 3,144 | - | - |
| Eclipse | UnifiedMap | boxed | 176 | 176 | 176 | 304 | 4,144 | 1,591,360 | 16,777,264 |
| Eclipse | LongObjectHashMap | primitive | 264 | 264 | 264 | 456 | 6,216 | 1,572,936 | 25,165,896 |
| JCTools | NonBlockingHashMap | boxed | 1,112 | 1,112 | 1,112 | 1,112 | 6,872 | 1,573,592 | 25,166,552 |
| JCTools | NonBlockingHashMapLong | primitive | 952 | 952 | 952 | 952 | 3,832 | 1,573,624 | 25,166,584 |
| JDK | Map.copyOf (immutable) | boxed | 48 | 32 | 112 | 304 | 4,144 | 1,048,624 | 16,777,264 |
| floor | COW floor: map, holder reference (computed) | boxed | 4 | 28 | 52 | 148 | 2,068 | - | - |
| floor | COW floor: map, holder object (computed) | boxed | 16 | 40 | 64 | 160 | 2,080 | - | - |
| floor | COW floor: map, holder reference, primitive keys (computed) | primitive | 4 | 52 | 84 | 228 | 3,108 | - | - |
| floor | COW floor: map, holder object, primitive keys (computed) | primitive | 16 | 64 | 96 | 240 | 3,120 | - | - |

## Growth with entries and ratio to the floor

Fixed overhead, marginal cost, shape and ratio to the computed copy-on-write floor, default header.

| implementation | class | keys | Intercept (B) | Slope (B/entry) | Slope incl. payload (B/entry) | Objects per entry | Slots at ONE | Slots per entry | x floor at ONE | x floor at TINY | x floor at SMALL |
|----------------|-------|------|--------------:|----------------:|------------------------------:|------------------:|-------------:|----------------:|---------------:|----------------:|-----------------:|
| JDK | HashMap | boxed | 82.1 | 40.0 | 80.0 | 1.0 | 16 | 2.0 (HUGE) | 5.71 | 4.92 | 4.76 |
| JDK | HashMap(1) | boxed | 64.0 | 40.0 | 80.0 | 1.0 | 2 | 2.0 (HUGE) | 3.71 | 4.31 | 4.76 |
| JDK | LinkedHashMap | boxed | 98.1 | 48.0 | 88.0 | 1.0 | 16 | 2.0 (HUGE) | 6.57 | 5.85 | 5.73 |
| JDK | TreeMap | boxed | 48.0 | 40.0 | 80.0 | 1.0 | - | - | 3.14 | 4.00 | 4.65 |
| JDK | ConcurrentHashMap | boxed | 98.1 | 40.0 | 80.0 | 1.0 | 16 | 2.0 (HUGE) | 6.29 | 5.23 | 4.86 |
| JDK | ConcurrentHashMap(1) | boxed | 80.0 | 40.0 | 80.0 | 1.0 | 2 | 2.0 (HUGE) | 4.29 | 4.62 | 4.86 |
| JDK | ConcurrentSkipListMap | boxed | -755.4 | 36.0 | 76.0 | 1.5 | - | - | 5.43 | 4.77 | 4.92 |
| JDK | Hashtable | boxed | 77.5 | 38.0 | 78.0 | 1.0 | 11 | 1.5 (HUGE) | 5.14 | 4.62 | 4.54 |
| JDK | Collections.synchronizedMap(HashMap) | boxed | 114.1 | 40.0 | 80.0 | 1.0 | 16 | 2.0 (HUGE) | 6.86 | 5.54 | 4.97 |
| JDK | IdentityHashMap | boxed | 144.6 | 16.0 | 56.0 | 0.0 | 32 | 2.0 (HUGE) | 11.1 | 6.00 | 2.11 |
| JDK | WeakHashMap | boxed | 186.1 | 48.0 | 88.0 | 1.0 | 16 | 2.0 (HUGE) | 9.71 | 7.54 | 6.32 |
| j4work | ObjectObjectConcurrentHashMap | boxed | 98.1 | 40.0 | 80.0 | 1.0 | 16 | 2.0 (HUGE) | 6.29 | 5.23 | 4.86 |
| j4work | ObjectObjectConcurrentHashMap(1) | boxed | 80.0 | 40.0 | 80.0 | 1.0 | 2 | 2.0 (HUGE) | 4.29 | 4.62 | 4.86 |
| j4work | ObjectObjectConcurrentHashMap(SMALL) | boxed | 80.0 | 40.0 | 80.0 | 1.0 | 2 | 2.0 (HUGE) | 4.29 | 4.62 | 4.86 |
| j4work | ObjectObjectConcurrentHashMap(shrink-on-clear) | boxed | 98.1 | 40.0 | 80.0 | 1.0 | 16 | 2.0 (HUGE) | 6.29 | 5.23 | 4.86 |
| j4work | ViewlessConcurrentHashMap | boxed | 82.1 | 40.0 | 80.0 | 1.0 | 16 | 2.0 (HUGE) | 5.71 | 4.92 | 4.76 |
| j4work | ViewlessConcurrentHashMap(SMALL) | boxed | 64.0 | 40.0 | 80.0 | 1.0 | 2 | 2.0 (HUGE) | 3.71 | 4.31 | 4.76 |
| j4work | ViewlessConcurrentHashMap(shrink-on-clear) | boxed | 82.1 | 40.0 | 80.0 | 1.0 | 16 | 2.0 (HUGE) | 5.71 | 4.92 | 4.76 |
| j4work | LongObjectConcurrentHashMap | primitive | 82.1 | 40.0 | 56.0 | 1.0 | 16 | 2.0 (HUGE) | 3.08 | 3.05 | 3.09 |
| j4work | LongObjectConcurrentHashMap(SMALL) | primitive | 64.0 | 40.0 | 56.0 | 1.0 | 2 | 2.0 (HUGE) | 2.00 | 2.67 | 3.09 |
| j4work | LongObjectConcurrentSkipListMap | primitive | 1,331.9 | 38.0 | 54.0 | 1.2 | - | - | 2.77 | 3.14 | 3.37 |
| extracted | ConcurrentHashMap | boxed | 98.1 | 40.0 | 80.0 | 1.0 | 16 | 2.0 (HUGE) | 6.29 | 5.23 | 4.86 |
| fastutil | Object2ObjectOpenHashMap | boxed | 200.6 | 16.0 | 56.0 | 0.0 | 33 | 2.0 (HUGE) | 13.1 | 7.08 | 2.49 |
| fastutil | Object2ObjectArrayMap (linear scan) | boxed | 74.8 | 8.0 | 48.0 | 0.0 | 2 | 1.0 (MEDIUM) | 3.14 | 2.00 | 1.35 |
| fastutil | Long2ObjectOpenHashMap | primitive | 244.9 | 24.0 | 40.0 | 0.0 | 33 | 2.0 (HUGE) | 9.54 | 5.90 | 2.18 |
| fastutil | Long2ObjectArrayMap (linear scan) | primitive | 76.2 | 12.0 | 28.0 | 0.0 | 2 | 1.0 (MEDIUM) | 1.85 | 1.43 | 1.16 |
| Eclipse | UnifiedMap | boxed | 104,050.0 | 15.9 | 55.9 | 0.0 | 16 | 2.0 (HUGE) | 6.29 | 3.38 | 2.05 |
| Eclipse | LongObjectHashMap | primitive | 126.2 | 24.0 | 40.0 | 0.0 | 16 | 2.0 (HUGE) | 5.08 | 3.14 | 2.00 |
| JCTools | NonBlockingHashMap | boxed | 860.9 | 24.0 | 64.0 | 0.0 | - | - | 39.7 | 21.4 | 7.51 |
| JCTools | NonBlockingHashMapLong | primitive | 144.8 | 24.0 | 40.0 | 0.0 | - | - | 18.3 | 11.3 | 4.18 |
| JDK | Map.copyOf (immutable) | boxed | 41.4 | 16.0 | 56.0 | 0.0 | - | - | 1.14 | 2.15 | 2.05 |
| floor | COW floor: map, holder reference (computed) | boxed | 20.0 | 8.0 | - | 0.0 | - | - | - | - | - |
| floor | COW floor: map, holder object (computed) | boxed | 32.0 | 8.0 | - | 0.0 | - | - | - | - | - |
| floor | COW floor: map, holder reference, primitive keys (computed) | primitive | 37.4 | 12.0 | - | 0.0 | - | - | - | - | - |
| floor | COW floor: map, holder object, primitive keys (computed) | primitive | 49.4 | 12.0 | - | 0.0 | - | - | - | - | - |

## Notes on the JDK 25 figures

- `JDK WeakHashMap`: On JDK 25 this class is laid out differently also without compact headers: its structure is 56 B
  smaller there at every size (176 B against 232 B on JDK 21 at EMPTY).
- `j4work LongObjectConcurrentSkipListMap`: On JDK 25 this class is laid out differently also without compact headers: a
  structure of 312 B against 264 B on JDK 21 (TINY), and of 39,823,512 B against 39,833,472 B on JDK 21 (HUGE).
