# Sets: object keys

Deep sizes measured with JOL 0.17 on JDK 21.0.12.1, run `space-fixture`.

**Which set costs least for object keys, at each size?**

Up: [sets](README.md), [space scorecard](../README.md). Other families: [maps](../maps/README.md),
[lists](../lists/README.md). Data: [space-fixture.json](../../../../../data/scorecard/space-fixture.json).

Input data: distinct String keys of equal length (8 characters), values are separate Strings. How to read the tables and
charts is explained once in the [space scorecard](../README.md#how-to-read-it). The tick on a bar is the figure under
compact object headers; its exact bytes are in the run file linked as Data above.

## Structure bytes

The container without the key and value objects. A chart per [size class](../../size-classes.md) with a tick at the
compact figure, then the exact numbers under the default header.

![Structure bytes at EMPTY (0 entries), object keys, default header (12 bytes; arrays 16): 2 rows, from 4 B (COW floor: set, holder reference (computed)) to 48 B (ConcurrentHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-empty.svg)

![Structure bytes at ONE (1 entry), object keys, default header (12 bytes; arrays 16): 2 rows, from 28 B (COW floor: set, holder reference (computed)) to 152 B (ConcurrentHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-one.svg)

![Structure bytes at TINY (4 entries), object keys, default header (12 bytes; arrays 16): 2 rows, from 36 B (COW floor: set, holder reference (computed)) to 224 B (ConcurrentHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-tiny.svg)

![Structure bytes at SMALL (16 entries), object keys, default header (12 bytes; arrays 16): 2 rows, from 84 B (COW floor: set, holder reference (computed)) to 576 B (ConcurrentHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-small.svg)

![Structure bytes at MEDIUM (256 entries), object keys, default header (12 bytes; arrays 16): 2 rows, from 1.04 KB (COW floor: set, holder reference (computed)) to 8.26 KB (ConcurrentHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-medium.svg)

![Structure bytes at LARGE (65,536 entries), object keys, default header (12 bytes; arrays 16): 1 rows, from 2.10 MB (ConcurrentHashSet) to 2.10 MB (ConcurrentHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-large.svg)

![Structure bytes at HUGE (1,048,576 entries), object keys, default header (12 bytes; arrays 16): 1 rows, from 33.6 MB (ConcurrentHashSet) to 33.6 MB (ConcurrentHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-structure-huge.svg)

| implementation | class | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------:|------:|------:|------:|------:|------:|------:|
| j4work | ConcurrentHashSet | 48 | 152 | 224 | 576 | 8,256 | 2,097,216 | 33,554,496 |
| floor | COW floor: set, holder reference (computed) | 4 | 28 | 36 | 84 | 1,044 | - | - |

## Total bytes

Keys and values included. A chart per [size class](../../size-classes.md) with a tick at the compact figure, then the
exact numbers under the default header.

![Total bytes at ONE (1 entry), object keys, default header (12 bytes; arrays 16): 1 rows, from 200 B (ConcurrentHashSet) to 200 B (ConcurrentHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-one.svg)

![Total bytes at TINY (4 entries), object keys, default header (12 bytes; arrays 16): 1 rows, from 416 B (ConcurrentHashSet) to 416 B (ConcurrentHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-tiny.svg)

![Total bytes at SMALL (16 entries), object keys, default header (12 bytes; arrays 16): 1 rows, from 1.34 KB (ConcurrentHashSet) to 1.34 KB (ConcurrentHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-small.svg)

![Total bytes at MEDIUM (256 entries), object keys, default header (12 bytes; arrays 16): 1 rows, from 20.5 KB (ConcurrentHashSet) to 20.5 KB (ConcurrentHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-medium.svg)

![Total bytes at LARGE (65,536 entries), object keys, default header (12 bytes; arrays 16): 1 rows, from 5.24 MB (ConcurrentHashSet) to 5.24 MB (ConcurrentHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-large.svg)

![Total bytes at HUGE (1,048,576 entries), object keys, default header (12 bytes; arrays 16): 1 rows, from 83.9 MB (ConcurrentHashSet) to 83.9 MB (ConcurrentHashSet). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/object-keys-total-huge.svg)

| implementation | class | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------:|------:|------:|------:|------:|------:|------:|
| j4work | ConcurrentHashSet | 48 | 200 | 416 | 1,344 | 20,544 | 5,242,944 | 83,886,144 |

## Growth with entries and ratio to the floor

Fixed overhead, marginal cost, shape and ratio to the computed copy-on-write floor, default header.

| implementation | class | Intercept (B) | Slope (B/entry) | Slope incl. payload (B/entry) | Objects per entry | Slots at ONE | Slots per entry | x floor at ONE | x floor at TINY | x floor at SMALL |
|----------------|-------|--------------:|----------------:|------------------------------:|------------------:|-------------:|----------------:|---------------:|----------------:|-----------------:|
| j4work | ConcurrentHashSet | 82.1 | 32.0 | 80.0 | 1.0 | 16 | 2.0 (HUGE) | 5.43 | 6.22 | 6.86 |
| floor | COW floor: set, holder reference (computed) | 21.4 | 4.0 | - | 0.0 | - | - | - | - | - |
