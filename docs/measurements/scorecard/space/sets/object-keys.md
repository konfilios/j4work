# Sets: object keys

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-4b82e8f1ee48`.

**Which set costs least for object keys, at each size?**

Up: [sets](README.md), [space scorecard](../README.md). Other families: [maps](../maps/README.md),
[lists](../lists/README.md). Data: [space-4b82e8f1ee48.json](../../../../../data/scorecard/space-4b82e8f1ee48.json).

Input data: distinct String keys of equal length (8 characters), values are separate Strings. How to read the tables and
charts is explained once in the [space scorecard](../README.md#how-to-read-it). The tick on a bar is the figure under
compact object headers; its exact bytes are in the run file linked as Data above.

## Structure bytes

The container without the key and value objects. A chart per [size class](../../size-classes.md) with a tick at the
compact figure, then the exact numbers under the default header.

![Structure bytes at EMPTY (0 entries), object keys, default headers, measured (12 bytes; arrays 16): 20 rows, from 4 B (COW floor: set, holder reference (computed)) to 1.13 KB (NonBlockingHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-empty.svg)

![Structure bytes at ONE (1 entry), object keys, default headers, measured (12 bytes; arrays 16): 20 rows, from 28 B (COW floor: set, holder reference (computed)) to 1.17 KB (NonBlockingHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-one.svg)

![Structure bytes at TINY (4 entries), object keys, default headers, measured (12 bytes; arrays 16): 20 rows, from 36 B (COW floor: set, holder reference (computed)) to 1.17 KB (NonBlockingHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-tiny.svg)

![Structure bytes at SMALL (16 entries), object keys, default headers, measured (12 bytes; arrays 16): 20 rows, from 84 B (COW floor: set, holder reference (computed)) to 1.17 KB (NonBlockingHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-small.svg)

![Structure bytes at MEDIUM (256 entries), object keys, default headers, measured (12 bytes; arrays 16): 20 rows, from 1.04 KB (COW floor: set, holder reference (computed)) to 13.1 KB (NonBlockingHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-medium.svg)

![Structure bytes at LARGE (65,536 entries), object keys, default headers, measured (12 bytes; arrays 16): 17 rows, from 262 KB (CopyOnWriteArraySet (weak floor: 2-3 objects)) to 3.15 MB (NonBlockingHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-large.svg)

![Structure bytes at HUGE (1,048,576 entries), object keys, default headers, measured (12 bytes; arrays 16): 16 rows, from 8.39 MB (Set.copyOf (immutable)) to 50.3 MB (LinkedHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-huge.svg)

| implementation | class | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------:|------:|------:|------:|------:|------:|------:|
| JDK | HashSet | 64 | 192 | 288 | 736 | 10,336 | 2,621,536 | 41,943,136 |
| JDK | HashSet(1) | 64 | 136 | 256 | 736 | 10,336 | 2,621,536 | 41,943,136 |
| JDK | LinkedHashSet | 80 | 216 | 336 | 880 | 12,400 | 3,145,840 | 50,331,760 |
| JDK | TreeSet | 64 | 120 | 240 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| JDK | ConcurrentHashMap.newKeySet() | 104 | 216 | 312 | 760 | 10,360 | 2,621,560 | 41,943,160 |
| JDK | ConcurrentSkipListSet | 64 | 184 | 280 | 760 | 9,712 | 2,356,672 | 37,783,528 |
| JDK | CopyOnWriteArraySet (weak floor: 2-3 objects) | 72 | 80 | 88 | 136 | 1,096 | 262,216 | - |
| j4work | ObjectObjectConcurrentHashMap.newKeySet() | 104 | 216 | 312 | 760 | 10,360 | 2,621,560 | 41,943,160 |
| j4work | ObjectConcurrentHashSet | 48 | 152 | 224 | 576 | 8,256 | 2,097,216 | 33,554,496 |
| j4work | ObjectConcurrentHashSet(1) | 48 | 96 | 192 | 576 | 8,256 | 2,097,216 | 33,554,496 |
| j4work | ObjectConcurrentHashSet(SMALL) | 48 | 96 | 192 | 576 | 8,256 | 2,097,216 | 33,554,496 |
| j4work | ObjectConcurrentHashSet(shrink-on-clear) | 48 | 152 | 224 | 576 | 8,256 | 2,097,216 | 33,554,496 |
| extracted | ConcurrentHashMap.newKeySet() | 104 | 216 | 312 | 760 | 10,360 | 2,621,560 | 41,943,160 |
| fastutil | ObjectOpenHashSet | 200 | 200 | 200 | 200 | 2,120 | 524,360 | 8,388,680 |
| fastutil | ObjectArraySet (linear scan) | 40 | 48 | 56 | 104 | 1,064 | - | - |
| Eclipse | UnifiedSet | 112 | 112 | 112 | 272 | 2,512 | 841,552 | 14,356,880 |
| JCTools | NonBlockingHashSet | 1,128 | 1,168 | 1,168 | 1,168 | 13,072 | 3,146,512 | 25,166,608 |
| JDK | Set.copyOf (immutable) | 40 | 40 | 72 | 168 | 2,088 | 524,328 | 8,388,648 |
| floor | COW floor: set, holder reference (computed) | 4 | 28 | 36 | 84 | 1,044 | - | - |
| floor | COW floor: set, holder object (computed) | 16 | 40 | 48 | 96 | 1,056 | - | - |

## Total bytes

Keys and values included. A chart per [size class](../../size-classes.md) with a tick at the compact figure, then the
exact numbers under the default header.

![Total bytes at ONE (1 entry), object keys, default headers, measured (12 bytes; arrays 16): 18 rows, from 88 B (Set.copyOf (immutable)) to 1.22 KB (NonBlockingHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-one.svg)

![Total bytes at TINY (4 entries), object keys, default headers, measured (12 bytes; arrays 16): 18 rows, from 248 B (ObjectArraySet (linear scan)) to 1.36 KB (NonBlockingHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-tiny.svg)

![Total bytes at SMALL (16 entries), object keys, default headers, measured (12 bytes; arrays 16): 18 rows, from 872 B (ObjectArraySet (linear scan)) to 1.94 KB (NonBlockingHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-small.svg)

![Total bytes at MEDIUM (256 entries), object keys, default headers, measured (12 bytes; arrays 16): 18 rows, from 13.4 KB (ObjectArraySet (linear scan)) to 25.4 KB (NonBlockingHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-medium.svg)

![Total bytes at LARGE (65,536 entries), object keys, default headers, measured (12 bytes; arrays 16): 17 rows, from 3.41 MB (CopyOnWriteArraySet (weak floor: 2-3 objects)) to 6.29 MB (NonBlockingHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-large.svg)

![Total bytes at HUGE (1,048,576 entries), object keys, default headers, measured (12 bytes; arrays 16): 16 rows, from 58.7 MB (Set.copyOf (immutable)) to 101 MB (LinkedHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-huge.svg)

| implementation | class | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------:|------:|------:|------:|------:|------:|------:|
| JDK | HashSet | 64 | 240 | 480 | 1,504 | 22,624 | 5,767,264 | 92,274,784 |
| JDK | HashSet(1) | 64 | 184 | 448 | 1,504 | 22,624 | 5,767,264 | 92,274,784 |
| JDK | LinkedHashSet | 80 | 264 | 528 | 1,648 | 24,688 | 6,291,568 | 100,663,408 |
| JDK | TreeSet | 64 | 168 | 432 | 1,488 | 22,608 | 5,767,248 | 92,274,768 |
| JDK | ConcurrentHashMap.newKeySet() | 104 | 264 | 504 | 1,528 | 22,648 | 5,767,288 | 92,274,808 |
| JDK | ConcurrentSkipListSet | 64 | 232 | 472 | 1,528 | 22,000 | 5,502,400 | 88,115,176 |
| JDK | CopyOnWriteArraySet (weak floor: 2-3 objects) | 72 | 128 | 280 | 904 | 13,384 | 3,407,944 | - |
| j4work | ObjectObjectConcurrentHashMap.newKeySet() | 104 | 264 | 504 | 1,528 | 22,648 | 5,767,288 | 92,274,808 |
| j4work | ObjectConcurrentHashSet | 48 | 200 | 416 | 1,344 | 20,544 | 5,242,944 | 83,886,144 |
| j4work | ObjectConcurrentHashSet(1) | 48 | 144 | 384 | 1,344 | 20,544 | 5,242,944 | 83,886,144 |
| j4work | ObjectConcurrentHashSet(SMALL) | 48 | 144 | 384 | 1,344 | 20,544 | 5,242,944 | 83,886,144 |
| j4work | ObjectConcurrentHashSet(shrink-on-clear) | 48 | 200 | 416 | 1,344 | 20,544 | 5,242,944 | 83,886,144 |
| extracted | ConcurrentHashMap.newKeySet() | 104 | 264 | 504 | 1,528 | 22,648 | 5,767,288 | 92,274,808 |
| fastutil | ObjectOpenHashSet | 200 | 248 | 392 | 968 | 14,408 | 3,670,088 | 58,720,328 |
| fastutil | ObjectArraySet (linear scan) | 40 | 96 | 248 | 872 | 13,352 | - | - |
| Eclipse | UnifiedSet | 112 | 160 | 304 | 1,040 | 14,800 | 3,987,280 | 64,688,528 |
| JCTools | NonBlockingHashSet | 1,128 | 1,216 | 1,360 | 1,936 | 25,360 | 6,292,240 | 75,498,256 |
| JDK | Set.copyOf (immutable) | 40 | 88 | 264 | 936 | 14,376 | 3,670,056 | 58,720,296 |

## Growth with entries and ratio to the floor

Fixed overhead, marginal cost, shape and ratio to the computed copy-on-write floor, default header.

| implementation | class | Intercept (B) | Slope (B/entry) | Slope incl. payload (B/entry) | Objects per entry | Slots at ONE | Slots per entry | x floor at ONE | x floor at TINY | x floor at SMALL |
|----------------|-------|--------------:|----------------:|------------------------------:|------------------:|-------------:|----------------:|---------------:|----------------:|-----------------:|
| JDK | HashSet | 114.1 | 40.0 | 88.0 | 1.0 | 16 | 2.0 (HUGE) | 6.86 | 8.00 | 8.76 |
| JDK | HashSet(1) | 96.0 | 40.0 | 88.0 | 1.0 | 2 | 2.0 (HUGE) | 4.86 | 7.11 | 8.76 |
| JDK | LinkedHashSet | 130.1 | 48.0 | 96.0 | 1.0 | 16 | 2.0 (HUGE) | 7.71 | 9.33 | 10.5 |
| JDK | TreeSet | 80.0 | 40.0 | 88.0 | 1.0 | - | - | 4.29 | 6.67 | 8.57 |
| JDK | ConcurrentHashMap.newKeySet() | 138.1 | 40.0 | 88.0 | 1.0 | 16 | 2.0 (HUGE) | 7.71 | 8.67 | 9.05 |
| JDK | ConcurrentSkipListSet | -723.4 | 36.0 | 84.0 | 1.5 | - | - | 6.57 | 7.78 | 9.05 |
| JDK | CopyOnWriteArraySet (weak floor: 2-3 objects) | 73.0 | 4.0 | 52.0 | 0.0 | 1 | 1.0 (LARGE) | 2.86 | 2.44 | 1.62 |
| j4work | ObjectObjectConcurrentHashMap.newKeySet() | 138.1 | 40.0 | 88.0 | 1.0 | 16 | 2.0 (HUGE) | 7.71 | 8.67 | 9.05 |
| j4work | ObjectConcurrentHashSet | 82.1 | 32.0 | 80.0 | 1.0 | 16 | 2.0 (HUGE) | 5.43 | 6.22 | 6.86 |
| j4work | ObjectConcurrentHashSet(1) | 64.0 | 32.0 | 80.0 | 1.0 | 2 | 2.0 (HUGE) | 3.43 | 5.33 | 6.86 |
| j4work | ObjectConcurrentHashSet(SMALL) | 64.0 | 32.0 | 80.0 | 1.0 | 2 | 2.0 (HUGE) | 3.43 | 5.33 | 6.86 |
| j4work | ObjectConcurrentHashSet(shrink-on-clear) | 82.1 | 32.0 | 80.0 | 1.0 | 16 | 2.0 (HUGE) | 5.43 | 6.22 | 6.86 |
| extracted | ConcurrentHashMap.newKeySet() | 138.1 | 40.0 | 88.0 | 1.0 | 16 | 2.0 (HUGE) | 7.71 | 8.67 | 9.05 |
| fastutil | ObjectOpenHashSet | 116.3 | 8.0 | 56.0 | 0.0 | 33 | 2.0 (HUGE) | 7.14 | 5.56 | 2.38 |
| fastutil | ObjectArraySet (linear scan) | 41.4 | 4.0 | 52.0 | 0.0 | 2 | 1.0 (MEDIUM) | 1.71 | 1.56 | 1.24 |
| Eclipse | UnifiedSet | -10,840.9 | 13.7 | 61.7 | 0.2 | 16 | 2.0 (HUGE) | 4.00 | 3.11 | 3.24 |
| JCTools | NonBlockingHashSet | 303,473.0 | 23.8 | 71.8 | 0.0 | - | - | 41.7 | 32.4 | 13.9 |
| JDK | Set.copyOf (immutable) | 38.4 | 8.0 | 56.0 | 0.0 | - | - | 1.43 | 2.00 | 2.00 |
| floor | COW floor: set, holder reference (computed) | 21.4 | 4.0 | - | 0.0 | - | - | - | - | - |
| floor | COW floor: set, holder object (computed) | 33.4 | 4.0 | - | 0.0 | - | - | - | - | - |
