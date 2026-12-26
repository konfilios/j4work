# Lists: object keys

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-c9db66c731cd`.

**Which list costs least for object keys, at each size?**

Up: [lists](README.md), [space scorecard](../README.md). Other families: [maps](../maps/README.md),
[sets](../sets/README.md). Data: [space-c9db66c731cd.json](../../../../../data/scorecard/space-c9db66c731cd.json).

Input data: distinct String keys of equal length (8 characters), values are separate Strings. How to read the tables and
charts is explained once in the [space scorecard](../README.md#how-to-read-it). The tick on a bar is the figure under
compact object headers; its exact bytes are in the run file linked as Data above.

## Structure bytes

The container without the key and value objects. A chart per [size class](../../size-classes.md) with a tick at the
compact figure, then the exact numbers under the default header.

![Structure bytes at EMPTY (0 entries), object keys, default headers, measured (12 bytes; arrays 16): 8 rows, from 4 B (COW floor: list, holder reference (computed)) to 88 B (Vector). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-empty.svg)

![Structure bytes at ONE (1 entry), object keys, default headers, measured (12 bytes; arrays 16): 8 rows, from 28 B (COW floor: list, holder reference (computed)) to 88 B (Vector). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-one.svg)

![Structure bytes at TINY (4 entries), object keys, default headers, measured (12 bytes; arrays 16): 8 rows, from 36 B (COW floor: list, holder reference (computed)) to 144 B (ConcurrentLinkedDeque). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-tiny.svg)

![Structure bytes at SMALL (16 entries), object keys, default headers, measured (12 bytes; arrays 16): 8 rows, from 84 B (COW floor: list, holder reference (computed)) to 432 B (ConcurrentLinkedDeque). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-small.svg)

![Structure bytes at MEDIUM (256 entries), object keys, default headers, measured (12 bytes; arrays 16): 8 rows, from 1.04 KB (COW floor: list, holder reference (computed)) to 6.19 KB (ConcurrentLinkedDeque). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-medium.svg)

![Structure bytes at LARGE (65,536 entries), object keys, default headers, measured (12 bytes; arrays 16): 6 rows, from 262 KB (CopyOnWriteArrayList (weak floor: 2-3 objects)) to 1.57 MB (ConcurrentLinkedDeque). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-large.svg)

![Structure bytes at HUGE (1,048,576 entries), object keys, default headers, measured (12 bytes; arrays 16): 5 rows, from 4.86 MB (ArrayList) to 25.2 MB (ConcurrentLinkedDeque). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-huge.svg)

| implementation | class | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------:|------:|------:|------:|------:|------:|------:|
| JDK | ArrayList | 40 | 80 | 80 | 128 | 1,504 | 284,600 | 4,861,992 |
| JDK | LinkedList | 32 | 56 | 128 | 416 | 6,176 | 1,572,896 | 25,165,856 |
| JDK | CopyOnWriteArrayList (weak floor: 2-3 objects) | 56 | 64 | 72 | 120 | 1,080 | 262,200 | - |
| JDK | Vector | 88 | 88 | 88 | 128 | 1,328 | 327,728 | 5,242,928 |
| JDK | ConcurrentLinkedQueue | 48 | 72 | 144 | 432 | 6,192 | 1,572,912 | 25,165,872 |
| JDK | ConcurrentLinkedDeque | 48 | 72 | 144 | 432 | 6,192 | 1,572,912 | 25,165,872 |
| floor | COW floor: list, holder reference (computed) | 4 | 28 | 36 | 84 | 1,044 | - | - |
| floor | COW floor: list, holder object (computed) | 16 | 40 | 48 | 96 | 1,056 | - | - |

## Total bytes

Keys and values included. A chart per [size class](../../size-classes.md) with a tick at the compact figure, then the
exact numbers under the default header.

![Total bytes at ONE (1 entry), object keys, default headers, measured (12 bytes; arrays 16): 6 rows, from 104 B (LinkedList) to 136 B (Vector). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-one.svg)

![Total bytes at TINY (4 entries), object keys, default headers, measured (12 bytes; arrays 16): 6 rows, from 264 B (CopyOnWriteArrayList (weak floor: 2-3 objects)) to 336 B (ConcurrentLinkedDeque). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-tiny.svg)

![Total bytes at SMALL (16 entries), object keys, default headers, measured (12 bytes; arrays 16): 6 rows, from 888 B (CopyOnWriteArrayList (weak floor: 2-3 objects)) to 1.20 KB (ConcurrentLinkedDeque). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-small.svg)

![Total bytes at MEDIUM (256 entries), object keys, default headers, measured (12 bytes; arrays 16): 6 rows, from 13.4 KB (CopyOnWriteArrayList (weak floor: 2-3 objects)) to 18.5 KB (ConcurrentLinkedDeque). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-medium.svg)

![Total bytes at LARGE (65,536 entries), object keys, default headers, measured (12 bytes; arrays 16): 6 rows, from 3.41 MB (CopyOnWriteArrayList (weak floor: 2-3 objects)) to 4.72 MB (ConcurrentLinkedDeque). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-large.svg)

![Total bytes at HUGE (1,048,576 entries), object keys, default headers, measured (12 bytes; arrays 16): 5 rows, from 55.2 MB (ArrayList) to 75.5 MB (ConcurrentLinkedDeque). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-huge.svg)

| implementation | class | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------:|------:|------:|------:|------:|------:|------:|
| JDK | ArrayList | 40 | 128 | 272 | 896 | 13,792 | 3,430,328 | 55,193,640 |
| JDK | LinkedList | 32 | 104 | 320 | 1,184 | 18,464 | 4,718,624 | 75,497,504 |
| JDK | CopyOnWriteArrayList (weak floor: 2-3 objects) | 56 | 112 | 264 | 888 | 13,368 | 3,407,928 | - |
| JDK | Vector | 88 | 136 | 280 | 896 | 13,616 | 3,473,456 | 55,574,576 |
| JDK | ConcurrentLinkedQueue | 48 | 120 | 336 | 1,200 | 18,480 | 4,718,640 | 75,497,520 |
| JDK | ConcurrentLinkedDeque | 48 | 120 | 336 | 1,200 | 18,480 | 4,718,640 | 75,497,520 |

## Growth with entries and ratio to the floor

Fixed overhead, marginal cost, shape and ratio to the computed copy-on-write floor, default header.

| implementation | class | Intercept (B) | Slope (B/entry) | Slope incl. payload (B/entry) | Objects per entry | Slots at ONE | Slots per entry | x floor at ONE | x floor at TINY | x floor at SMALL |
|----------------|-------|--------------:|----------------:|------------------------------:|------------------:|-------------:|----------------:|---------------:|----------------:|-----------------:|
| JDK | ArrayList | -3,588.1 | 4.6 | 52.6 | 0.0 | 10 | 1.2 (HUGE) | 2.86 | 2.22 | 1.52 |
| JDK | LinkedList | 32.0 | 24.0 | 72.0 | 1.0 | - | - | 2.00 | 3.56 | 4.95 |
| JDK | CopyOnWriteArrayList (weak floor: 2-3 objects) | 57.0 | 4.0 | 52.0 | 0.0 | 1 | 1.0 (LARGE) | 2.29 | 2.00 | 1.43 |
| JDK | Vector | 59.3 | 5.0 | 53.0 | 0.0 | 10 | 1.3 (HUGE) | 3.14 | 2.44 | 1.52 |
| JDK | ConcurrentLinkedQueue | 48.0 | 24.0 | 72.0 | 1.0 | - | - | 2.57 | 4.00 | 5.14 |
| JDK | ConcurrentLinkedDeque | 48.0 | 24.0 | 72.0 | 1.0 | - | - | 2.57 | 4.00 | 5.14 |
| floor | COW floor: list, holder reference (computed) | 21.4 | 4.0 | - | 0.0 | - | - | - | - | - |
| floor | COW floor: list, holder object (computed) | 33.4 | 4.0 | - | 0.0 | - | - | - | - | - |
