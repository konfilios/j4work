# Maps: int keys, object values

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-c9db66c731cd`.

**Which map costs least for int keys, object values, boxed or primitive, at each size?**

Up: [maps](README.md), [space scorecard](../README.md). Other families: [sets](../sets/README.md),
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

![Total bytes at EMPTY (0 entries), int keys, object values, default headers, measured (12 bytes; arrays 16): 31 rows, from 24 B (IntObjectConcurrentSkipListMap) to 1.11 KB (NonBlockingHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-empty.svg)

![Total bytes at ONE (1 entry), int keys, object values, default headers, measured (12 bytes; arrays 16): 31 rows, from 64 B (Map.copyOf (immutable) (boxed)) to 1.14 KB (NonBlockingHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-one.svg)

![Total bytes at TINY (4 entries), int keys, object values, default headers, measured (12 bytes; arrays 16): 31 rows, from 168 B (Int2ObjectArrayMap (linear scan)) to 1.24 KB (NonBlockingHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-tiny.svg)

![Total bytes at SMALL (16 entries), int keys, object values, default headers, measured (12 bytes; arrays 16): 31 rows, from 456 B (Int2ObjectArrayMap (linear scan)) to 1.62 KB (NonBlockingHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-small.svg)

![Total bytes at MEDIUM (256 entries), int keys, object values, default headers, measured (12 bytes; arrays 16): 31 rows, from 6.22 KB (Int2ObjectArrayMap (linear scan)) to 20.6 KB (WeakHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-medium.svg)

![Total bytes at LARGE (65,536 entries), int keys, object values, default headers, measured (12 bytes; arrays 16): 29 rows, from 2.10 MB (IntObjectHashMap) to 5.24 MB (WeakHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-large.svg)

![Total bytes at HUGE (1,048,576 entries), int keys, object values, default headers, measured (12 bytes; arrays 16): 29 rows, from 33.6 MB (IntObjectHashMap) to 83.9 MB (WeakHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-huge.svg)

| implementation | class | keys | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------|------:|------:|------:|------:|------:|------:|------:|
| JDK | HashMap | boxed | 48 | 192 | 384 | 1,216 | 18,496 | 4,718,656 | 75,497,536 |
| JDK | HashMap(1) | boxed | 48 | 136 | 352 | 1,216 | 18,496 | 4,718,656 | 75,497,536 |
| JDK | LinkedHashMap | boxed | 64 | 216 | 432 | 1,360 | 20,560 | 5,242,960 | 83,886,160 |
| JDK | TreeMap | boxed | 48 | 120 | 336 | 1,200 | 18,480 | 4,718,640 | 75,497,520 |
| JDK | ConcurrentHashMap | boxed | 64 | 208 | 400 | 1,232 | 18,512 | 4,718,672 | 75,497,552 |
| JDK | ConcurrentHashMap(1) | boxed | 64 | 152 | 368 | 1,232 | 18,512 | 4,718,672 | 75,497,552 |
| JDK | ConcurrentSkipListMap | boxed | 48 | 184 | 376 | 1,240 | 17,872 | 4,453,792 | 71,337,928 |
| JDK | Hashtable | boxed | 112 | 176 | 368 | 1,184 | 17,984 | 4,587,584 | 73,400,384 |
| JDK | Collections.synchronizedMap(HashMap) | boxed | 80 | 224 | 416 | 1,248 | 18,528 | 4,718,688 | 75,497,568 |
| JDK | IdentityHashMap | boxed | 312 | 344 | 440 | 824 | 12,344 | 3,145,784 | 50,331,704 |
| JDK | WeakHashMap | boxed | 232 | 304 | 520 | 1,448 | 20,648 | 5,243,048 | 83,886,248 |
| j4work | ObjectObjectConcurrentHashMap | boxed | 64 | 208 | 400 | 1,232 | 18,512 | 4,718,672 | 75,497,552 |
| j4work | ObjectObjectConcurrentHashMap(1) | boxed | 64 | 152 | 368 | 1,232 | 18,512 | 4,718,672 | 75,497,552 |
| j4work | ObjectObjectConcurrentHashMap(SMALL) | boxed | 64 | 152 | 368 | 1,232 | 18,512 | 4,718,672 | 75,497,552 |
| j4work | ObjectObjectConcurrentHashMap(shrink-on-clear) | boxed | 64 | 208 | 400 | 1,232 | 18,512 | 4,718,672 | 75,497,552 |
| j4work | ViewlessConcurrentHashMap | boxed | 48 | 192 | 384 | 1,216 | 18,496 | 4,718,656 | 75,497,536 |
| j4work | ViewlessConcurrentHashMap(SMALL) | boxed | 48 | 136 | 352 | 1,216 | 18,496 | 4,718,656 | 75,497,536 |
| j4work | ViewlessConcurrentHashMap(shrink-on-clear) | boxed | 48 | 192 | 384 | 1,216 | 18,496 | 4,718,656 | 75,497,536 |
| j4work | IntObjectConcurrentHashMap | primitive | 48 | 176 | 320 | 960 | 14,400 | 3,670,080 | 58,720,320 |
| j4work | IntObjectConcurrentHashMap(SMALL) | primitive | 48 | 120 | 288 | 960 | 14,400 | 3,670,080 | 58,720,320 |
| j4work | IntObjectConcurrentHashMap(shrink-on-clear) | primitive | 48 | 176 | 320 | 960 | 14,400 | 3,670,080 | 58,720,320 |
| j4work | IntObjectConcurrentSkipListMap | primitive | 24 | 144 | 288 | 888 | 12,120 | 3,020,040 | 48,222,072 |
| extracted | ConcurrentHashMap | boxed | 64 | 208 | 400 | 1,232 | 18,512 | 4,718,672 | 75,497,552 |
| fastutil | Object2ObjectOpenHashMap | boxed | 368 | 400 | 496 | 880 | 12,400 | 3,145,840 | 50,331,760 |
| fastutil | Object2ObjectArrayMap (linear scan) | boxed | 56 | 120 | 232 | 712 | 10,312 | - | - |
| fastutil | Int2ObjectOpenHashMap | primitive | 368 | 384 | 432 | 624 | 8,304 | 2,097,264 | 33,554,544 |
| fastutil | Int2ObjectArrayMap (linear scan) | primitive | 72 | 104 | 168 | 456 | 6,216 | - | - |
| Eclipse | UnifiedMap | boxed | 176 | 208 | 304 | 816 | 12,336 | 3,688,512 | 50,331,696 |
| Eclipse | IntObjectHashMap | primitive | 200 | 216 | 264 | 584 | 8,264 | 2,097,224 | 33,554,504 |
| JCTools | NonBlockingHashMap | boxed | 1,112 | 1,144 | 1,240 | 1,624 | 15,064 | 3,670,744 | 58,720,984 |
| JDK | Map.copyOf (immutable) | boxed | 48 | 64 | 240 | 816 | 12,336 | 3,145,776 | 50,331,696 |

## Structure bytes

The container without the key and value objects. A chart per [size class](../../size-classes.md) with a tick at the
compact figure, then the exact numbers under the default header.

![Structure bytes at ONE (1 entry), int keys, object values, default headers, measured (12 bytes; arrays 16): 35 rows, from 28 B (COW floor: map, holder reference (computed)) to 1.11 KB (NonBlockingHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-structure-one.svg)

![Structure bytes at TINY (4 entries), int keys, object values, default headers, measured (12 bytes; arrays 16): 35 rows, from 52 B (COW floor: map, holder reference (computed)) to 1.11 KB (NonBlockingHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-structure-tiny.svg)

![Structure bytes at SMALL (16 entries), int keys, object values, default headers, measured (12 bytes; arrays 16): 35 rows, from 148 B (COW floor: map, holder reference (computed)) to 1.11 KB (NonBlockingHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-structure-small.svg)

![Structure bytes at MEDIUM (256 entries), int keys, object values, default headers, measured (12 bytes; arrays 16): 35 rows, from 2.07 KB (COW floor: map, holder reference (computed)) to 12.5 KB (WeakHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-structure-medium.svg)

![Structure bytes at LARGE (65,536 entries), int keys, object values, default headers, measured (12 bytes; arrays 16): 29 rows, from 1.05 MB (Map.copyOf (immutable) (boxed)) to 3.15 MB (WeakHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-structure-large.svg)

![Structure bytes at HUGE (1,048,576 entries), int keys, object values, default headers, measured (12 bytes; arrays 16): 29 rows, from 16.8 MB (UnifiedMap (boxed)) to 50.3 MB (WeakHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-structure-huge.svg)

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
| j4work | IntObjectConcurrentHashMap | primitive | 48 | 160 | 256 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| j4work | IntObjectConcurrentHashMap(SMALL) | primitive | 48 | 104 | 224 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| j4work | IntObjectConcurrentHashMap(shrink-on-clear) | primitive | 48 | 160 | 256 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| j4work | IntObjectConcurrentSkipListMap | primitive | 24 | 128 | 224 | 632 | 8,024 | 1,971,464 | 31,444,856 |
| extracted | ConcurrentHashMap | boxed | 64 | 176 | 272 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| fastutil | Object2ObjectOpenHashMap | boxed | 368 | 368 | 368 | 368 | 4,208 | 1,048,688 | 16,777,328 |
| fastutil | Object2ObjectArrayMap (linear scan) | boxed | 56 | 88 | 104 | 200 | 2,120 | - | - |
| fastutil | Int2ObjectOpenHashMap | primitive | 368 | 368 | 368 | 368 | 4,208 | 1,048,688 | 16,777,328 |
| fastutil | Int2ObjectArrayMap (linear scan) | primitive | 72 | 88 | 104 | 200 | 2,120 | - | - |
| Eclipse | UnifiedMap | boxed | 176 | 176 | 176 | 304 | 4,144 | 1,591,360 | 16,777,264 |
| Eclipse | IntObjectHashMap | primitive | 200 | 200 | 200 | 328 | 4,168 | 1,048,648 | 16,777,288 |
| JCTools | NonBlockingHashMap | boxed | 1,112 | 1,112 | 1,112 | 1,112 | 6,872 | 1,573,592 | 25,166,552 |
| JDK | Map.copyOf (immutable) | boxed | 48 | 32 | 112 | 304 | 4,144 | 1,048,624 | 16,777,264 |
| floor | COW floor: map, holder reference (computed) | boxed | 4 | 28 | 52 | 148 | 2,068 | - | - |
| floor | COW floor: map, holder object (computed) | boxed | 16 | 40 | 64 | 160 | 2,080 | - | - |
| floor | COW floor: map, holder reference, primitive keys (computed) | primitive | 4 | 52 | 68 | 164 | 2,084 | - | - |
| floor | COW floor: map, holder object, primitive keys (computed) | primitive | 16 | 64 | 80 | 176 | 2,096 | - | - |

## Growth with entries and ratio to the floor

Fixed overhead, marginal cost, shape and ratio to the computed copy-on-write floor, default header.

| implementation | class | keys | Intercept (B) | Slope (B/entry) | Slope incl. payload (B/entry) | Objects per entry | Slots at ONE | Slots per entry | x floor at ONE | x floor at TINY | x floor at SMALL |
|----------------|-------|------|--------------:|----------------:|------------------------------:|------------------:|-------------:|----------------:|---------------:|----------------:|-----------------:|
| JDK | HashMap | boxed | 82.1 | 40.0 | 72.0 | 1.0 | 16 | 2.0 (HUGE) | 5.71 | 4.92 | 4.76 |
| JDK | HashMap(1) | boxed | 64.0 | 40.0 | 72.0 | 1.0 | 2 | 2.0 (HUGE) | 3.71 | 4.31 | 4.76 |
| JDK | LinkedHashMap | boxed | 98.1 | 48.0 | 80.0 | 1.0 | 16 | 2.0 (HUGE) | 6.57 | 5.85 | 5.73 |
| JDK | TreeMap | boxed | 48.0 | 40.0 | 72.0 | 1.0 | - | - | 3.14 | 4.00 | 4.65 |
| JDK | ConcurrentHashMap | boxed | 98.1 | 40.0 | 72.0 | 1.0 | 16 | 2.0 (HUGE) | 6.29 | 5.23 | 4.86 |
| JDK | ConcurrentHashMap(1) | boxed | 80.0 | 40.0 | 72.0 | 1.0 | 2 | 2.0 (HUGE) | 4.29 | 4.62 | 4.86 |
| JDK | ConcurrentSkipListMap | boxed | -755.4 | 36.0 | 68.0 | 1.5 | - | - | 5.43 | 4.77 | 4.92 |
| JDK | Hashtable | boxed | 77.5 | 38.0 | 70.0 | 1.0 | 11 | 1.5 (HUGE) | 5.14 | 4.62 | 4.54 |
| JDK | Collections.synchronizedMap(HashMap) | boxed | 114.1 | 40.0 | 72.0 | 1.0 | 16 | 2.0 (HUGE) | 6.86 | 5.54 | 4.97 |
| JDK | IdentityHashMap | boxed | 144.6 | 16.0 | 48.0 | 0.0 | 32 | 2.0 (HUGE) | 11.1 | 6.00 | 2.11 |
| JDK | WeakHashMap | boxed | 186.1 | 48.0 | 80.0 | 1.0 | 16 | 2.0 (HUGE) | 9.71 | 7.54 | 6.32 |
| j4work | ObjectObjectConcurrentHashMap | boxed | 98.1 | 40.0 | 72.0 | 1.0 | 16 | 2.0 (HUGE) | 6.29 | 5.23 | 4.86 |
| j4work | ObjectObjectConcurrentHashMap(1) | boxed | 80.0 | 40.0 | 72.0 | 1.0 | 2 | 2.0 (HUGE) | 4.29 | 4.62 | 4.86 |
| j4work | ObjectObjectConcurrentHashMap(SMALL) | boxed | 80.0 | 40.0 | 72.0 | 1.0 | 2 | 2.0 (HUGE) | 4.29 | 4.62 | 4.86 |
| j4work | ObjectObjectConcurrentHashMap(shrink-on-clear) | boxed | 98.1 | 40.0 | 72.0 | 1.0 | 16 | 2.0 (HUGE) | 6.29 | 5.23 | 4.86 |
| j4work | ViewlessConcurrentHashMap | boxed | 82.1 | 40.0 | 72.0 | 1.0 | 16 | 2.0 (HUGE) | 5.71 | 4.92 | 4.76 |
| j4work | ViewlessConcurrentHashMap(SMALL) | boxed | 64.0 | 40.0 | 72.0 | 1.0 | 2 | 2.0 (HUGE) | 3.71 | 4.31 | 4.76 |
| j4work | ViewlessConcurrentHashMap(shrink-on-clear) | boxed | 82.1 | 40.0 | 72.0 | 1.0 | 16 | 2.0 (HUGE) | 5.71 | 4.92 | 4.76 |
| j4work | IntObjectConcurrentHashMap | primitive | 82.1 | 40.0 | 56.0 | 1.0 | 16 | 2.0 (HUGE) | 3.08 | 3.76 | 4.29 |
| j4work | IntObjectConcurrentHashMap(SMALL) | primitive | 64.0 | 40.0 | 56.0 | 1.0 | 2 | 2.0 (HUGE) | 2.00 | 3.29 | 4.29 |
| j4work | IntObjectConcurrentHashMap(shrink-on-clear) | primitive | 82.1 | 40.0 | 56.0 | 1.0 | 16 | 2.0 (HUGE) | 3.08 | 3.76 | 4.29 |
| j4work | IntObjectConcurrentSkipListMap | primitive | 1,323.9 | 30.0 | 46.0 | 1.2 | - | - | 2.46 | 3.29 | 3.85 |
| extracted | ConcurrentHashMap | boxed | 98.1 | 40.0 | 72.0 | 1.0 | 16 | 2.0 (HUGE) | 6.29 | 5.23 | 4.86 |
| fastutil | Object2ObjectOpenHashMap | boxed | 200.6 | 16.0 | 48.0 | 0.0 | 33 | 2.0 (HUGE) | 13.1 | 7.08 | 2.49 |
| fastutil | Object2ObjectArrayMap (linear scan) | boxed | 74.8 | 8.0 | 40.0 | 0.0 | 2 | 1.0 (MEDIUM) | 3.14 | 2.00 | 1.35 |
| fastutil | Int2ObjectOpenHashMap | primitive | 200.6 | 16.0 | 32.0 | 0.0 | 33 | 2.0 (HUGE) | 7.08 | 5.41 | 2.24 |
| fastutil | Int2ObjectArrayMap (linear scan) | primitive | 74.8 | 8.0 | 24.0 | 0.0 | 2 | 1.0 (MEDIUM) | 1.69 | 1.53 | 1.22 |
| Eclipse | UnifiedMap | boxed | 104,050.0 | 15.9 | 47.9 | 0.0 | 16 | 2.0 (HUGE) | 6.29 | 3.38 | 2.05 |
| Eclipse | IntObjectHashMap | primitive | 108.1 | 16.0 | 32.0 | 0.0 | 16 | 2.0 (HUGE) | 3.85 | 2.94 | 2.00 |
| JCTools | NonBlockingHashMap | boxed | 860.9 | 24.0 | 56.0 | 0.0 | - | - | 39.7 | 21.4 | 7.51 |
| JDK | Map.copyOf (immutable) | boxed | 41.4 | 16.0 | 48.0 | 0.0 | - | - | 1.14 | 2.15 | 2.05 |
| floor | COW floor: map, holder reference (computed) | boxed | 20.0 | 8.0 | - | 0.0 | - | - | - | - | - |
| floor | COW floor: map, holder object (computed) | boxed | 32.0 | 8.0 | - | 0.0 | - | - | - | - | - |
| floor | COW floor: map, holder reference, primitive keys (computed) | primitive | 38.8 | 8.0 | - | 0.0 | - | - | - | - | - |
| floor | COW floor: map, holder object, primitive keys (computed) | primitive | 50.8 | 8.0 | - | 0.0 | - | - | - | - | - |

## Notes on the JDK 25 figures

- `JDK WeakHashMap`: On JDK 25 this class is laid out differently also without compact headers: its structure is 56 B
  smaller there at every size (176 B against 232 B on JDK 21 at EMPTY).
- `j4work IntObjectConcurrentSkipListMap`: On JDK 25 this class is laid out differently also without compact headers: a
  structure of 272 B against 224 B on JDK 21 (TINY), and of 31,434,896 B against 31,444,856 B on JDK 21 (HUGE).

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.
