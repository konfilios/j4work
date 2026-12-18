# Maps: object keys

Deep sizes measured with JOL 0.17 on JDK 21.0.12.1, run `space-fixture`.

**Which map costs least for object keys, at each size?**

Up: [maps](README.md), [space scorecard](../README.md). Other families: [sets](../sets/README.md),
[lists](../lists/README.md). Data: [space-fixture.json](../../../../../data/scorecard/space-fixture.json).

Input data: distinct String keys of equal length (8 characters), values are separate Strings. How to read the tables and
charts is explained once in the [space scorecard](../README.md#how-to-read-it). The tick on a bar is the figure under
compact object headers; its exact bytes are in the run file linked as Data above.

## Structure bytes

The container without the key and value objects. A chart per [size class](../../size-classes.md) with a tick at the
compact figure, then the exact numbers under the default header.

![Structure bytes at EMPTY (0 entries), object keys, default header (12 bytes; arrays 16): 2 rows, from 4 B (COW floor: map, holder reference (computed)) to 48 B (HashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-empty.svg)

![Structure bytes at ONE (1 entry), object keys, default header (12 bytes; arrays 16): 2 rows, from 28 B (COW floor: map, holder reference (computed)) to 160 B (HashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-one.svg)

![Structure bytes at TINY (4 entries), object keys, default header (12 bytes; arrays 16): 2 rows, from 52 B (COW floor: map, holder reference (computed)) to 256 B (HashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-tiny.svg)

![Structure bytes at SMALL (16 entries), object keys, default header (12 bytes; arrays 16): 2 rows, from 148 B (COW floor: map, holder reference (computed)) to 704 B (HashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-small.svg)

![Structure bytes at MEDIUM (256 entries), object keys, default header (12 bytes; arrays 16): 2 rows, from 2.07 KB (COW floor: map, holder reference (computed)) to 10.3 KB (HashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-medium.svg)

![Structure bytes at LARGE (65,536 entries), object keys, default header (12 bytes; arrays 16): 1 rows, from 2.62 MB (HashMap) to 2.62 MB (HashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-large.svg)

![Structure bytes at HUGE (1,048,576 entries), object keys, default header (12 bytes; arrays 16): 1 rows, from 41.9 MB (HashMap) to 41.9 MB (HashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-huge.svg)

| implementation | class | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------:|------:|------:|------:|------:|------:|------:|
| JDK | HashMap | 48 | 160 | 256 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| floor | COW floor: map, holder reference (computed) | 4 | 28 | 52 | 148 | 2,068 | - | - |

## Total bytes

Keys and values included. A chart per [size class](../../size-classes.md) with a tick at the compact figure, then the
exact numbers under the default header.

![Total bytes at ONE (1 entry), object keys, default header (12 bytes; arrays 16): 1 rows, from 256 B (HashMap) to 256 B (HashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-one.svg)

![Total bytes at TINY (4 entries), object keys, default header (12 bytes; arrays 16): 1 rows, from 640 B (HashMap) to 640 B (HashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-tiny.svg)

![Total bytes at SMALL (16 entries), object keys, default header (12 bytes; arrays 16): 1 rows, from 2.24 KB (HashMap) to 2.24 KB (HashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-small.svg)

![Total bytes at MEDIUM (256 entries), object keys, default header (12 bytes; arrays 16): 1 rows, from 34.9 KB (HashMap) to 34.9 KB (HashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-medium.svg)

![Total bytes at LARGE (65,536 entries), object keys, default header (12 bytes; arrays 16): 1 rows, from 8.91 MB (HashMap) to 8.91 MB (HashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-large.svg)

![Total bytes at HUGE (1,048,576 entries), object keys, default header (12 bytes; arrays 16): 1 rows, from 143 MB (HashMap) to 143 MB (HashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-huge.svg)

| implementation | class | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------:|------:|------:|------:|------:|------:|------:|
| JDK | HashMap | 48 | 256 | 640 | 2,240 | 34,880 | 8,912,960 | 142,606,400 |

## Growth with entries and ratio to the floor

Fixed overhead, marginal cost, shape and ratio to the computed copy-on-write floor, default header.

| implementation | class | Intercept (B) | Slope (B/entry) | Slope incl. payload (B/entry) | Objects per entry | Slots at ONE | Slots per entry | x floor at ONE | x floor at TINY | x floor at SMALL |
|----------------|-------|--------------:|----------------:|------------------------------:|------------------:|-------------:|----------------:|---------------:|----------------:|-----------------:|
| JDK | HashMap | 82.1 | 40.0 | 136.0 | 1.0 | 16 | 2.0 (HUGE) | 5.71 | 4.92 | 4.76 |
| floor | COW floor: map, holder reference (computed) | 20.0 | 8.0 | - | 0.0 | - | - | - | - | - |
