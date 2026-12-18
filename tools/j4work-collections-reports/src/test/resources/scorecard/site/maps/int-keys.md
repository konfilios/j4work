# Maps: int keys, object values

Deep sizes measured with JOL 0.17 on JDK 21.0.12.1, run `space-fixture`.

**Which map costs least for int keys, object values, boxed or primitive, at each size?**

Up: [maps](README.md), [space scorecard](../README.md). Other families: [sets](../sets/README.md),
[lists](../lists/README.md). Data: [space-fixture.json](../../../../../data/scorecard/space-fixture.json).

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

![Total bytes at EMPTY (0 entries), int keys, object values, default header (12 bytes; arrays 16): 2 rows, from 48 B (HashMap (boxed)) to 48 B (IntObjectConcurrentHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-empty.svg)

![Total bytes at ONE (1 entry), int keys, object values, default header (12 bytes; arrays 16): 2 rows, from 84 B (IntObjectConcurrentHashMap) to 192 B (HashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-one.svg)

![Total bytes at TINY (4 entries), int keys, object values, default header (12 bytes; arrays 16): 2 rows, from 168 B (IntObjectConcurrentHashMap) to 384 B (HashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-tiny.svg)

![Total bytes at SMALL (16 entries), int keys, object values, default header (12 bytes; arrays 16): 2 rows, from 504 B (IntObjectConcurrentHashMap) to 1.22 KB (HashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-small.svg)

![Total bytes at MEDIUM (256 entries), int keys, object values, default header (12 bytes; arrays 16): 2 rows, from 7.22 KB (IntObjectConcurrentHashMap) to 18.5 KB (HashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-medium.svg)

![Total bytes at LARGE (65,536 entries), int keys, object values, default header (12 bytes; arrays 16): 2 rows, from 1.84 MB (IntObjectConcurrentHashMap) to 4.72 MB (HashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-large.svg)

![Total bytes at HUGE (1,048,576 entries), int keys, object values, default header (12 bytes; arrays 16): 2 rows, from 29.4 MB (IntObjectConcurrentHashMap) to 75.5 MB (HashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-total-huge.svg)

| implementation | class | keys | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------|------:|------:|------:|------:|------:|------:|------:|
| JDK | HashMap | boxed | 48 | 192 | 384 | 1,216 | 18,496 | 4,718,656 | 75,497,536 |
| j4work | IntObjectConcurrentHashMap | primitive | 48 | 84 | 168 | 504 | 7,224 | 1,835,064 | 29,360,184 |

## Structure bytes

The container without the key and value objects. A chart per [size class](../../size-classes.md) with a tick at the
compact figure, then the exact numbers under the default header.

![Structure bytes at ONE (1 entry), int keys, object values, default header (12 bytes; arrays 16): 4 rows, from 28 B (COW floor: map, holder reference (computed)) to 160 B (HashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-structure-one.svg)

![Structure bytes at TINY (4 entries), int keys, object values, default header (12 bytes; arrays 16): 4 rows, from 52 B (COW floor: map, holder reference (computed)) to 256 B (HashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-structure-tiny.svg)

![Structure bytes at SMALL (16 entries), int keys, object values, default header (12 bytes; arrays 16): 4 rows, from 148 B (COW floor: map, holder reference (computed)) to 704 B (HashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-structure-small.svg)

![Structure bytes at MEDIUM (256 entries), int keys, object values, default header (12 bytes; arrays 16): 4 rows, from 2.07 KB (COW floor: map, holder reference (computed)) to 10.3 KB (HashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-structure-medium.svg)

![Structure bytes at LARGE (65,536 entries), int keys, object values, default header (12 bytes; arrays 16): 2 rows, from 786 KB (IntObjectConcurrentHashMap) to 2.62 MB (HashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-structure-large.svg)

![Structure bytes at HUGE (1,048,576 entries), int keys, object values, default header (12 bytes; arrays 16): 2 rows, from 12.6 MB (IntObjectConcurrentHashMap) to 41.9 MB (HashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-structure-huge.svg)

| implementation | class | keys | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------|------:|------:|------:|------:|------:|------:|------:|
| JDK | HashMap | boxed | 48 | 160 | 256 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| j4work | IntObjectConcurrentHashMap | primitive | 48 | 68 | 104 | 248 | 3,128 | 786,488 | 12,582,968 |
| floor | COW floor: map, holder reference (computed) | boxed | 4 | 28 | 52 | 148 | 2,068 | - | - |
| floor | COW floor: map, holder reference, primitive keys (computed) | primitive | 4 | 36 | 60 | 156 | 2,076 | - | - |

## Growth with entries and ratio to the floor

Fixed overhead, marginal cost, shape and ratio to the computed copy-on-write floor, default header.

| implementation | class | keys | Intercept (B) | Slope (B/entry) | Slope incl. payload (B/entry) | Objects per entry | Slots at ONE | Slots per entry | x floor at ONE | x floor at TINY | x floor at SMALL |
|----------------|-------|------|--------------:|----------------:|------------------------------:|------------------:|-------------:|----------------:|---------------:|----------------:|-----------------:|
| JDK | HashMap | boxed | 82.1 | 40.0 | 72.0 | 1.0 | 16 | 2.0 (HUGE) | 5.71 | 4.92 | 4.76 |
| j4work | IntObjectConcurrentHashMap | primitive | 56.0 | 12.0 | 28.0 | 0.0 | 16 | 0.0 (HUGE) | 1.89 | 1.73 | 1.59 |
| floor | COW floor: map, holder reference (computed) | boxed | 20.0 | 8.0 | - | 0.0 | - | - | - | - | - |
| floor | COW floor: map, holder reference, primitive keys (computed) | primitive | 28.0 | 8.0 | - | 0.0 | - | - | - | - | - |
