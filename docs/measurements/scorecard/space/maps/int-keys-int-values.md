# Maps: int keys, int values

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-c9db66c731cd`.

**Which map costs least for int keys, int values, boxed or primitive, at each size?**

Up: [maps](README.md), [space scorecard](../README.md). Other families: [sets](../sets/README.md),
[lists](../lists/README.md). Data: [space-c9db66c731cd.json](../../../../../data/scorecard/space-c9db66c731cd.json).

Input data: int keys of 1,000,000 and above: the specialised structures take them as primitives, the generic structures
as distinct boxed Integer objects outside the box cache. Values: int values equal to the key, stored as primitives by
the specialised maps and as distinct boxed Integer objects by the generic maps. How to read the tables and charts is
explained once in the [space scorecard](../README.md#how-to-read-it). The tick on a bar is the figure under compact
object headers; its exact bytes are in the run file linked as Data above.

Rows with **boxed** keys are the generic structures, which store references: they hold distinct Integer objects and are
the boxing baseline. Rows with **primitive** keys are the specialised structures. The values are the same for every row:
int values, boxed by the generic rows. The generic alternative is `JDK ConcurrentHashMap` over boxed keys and values and
`JDK ConcurrentSkipListMap` over boxed keys and values. The primary measure is therefore **total bytes**, because the
boxed key objects are the cost this page exists to show; structure bytes follow.

## Total bytes

Keys and values included. A chart per [size class](../../size-classes.md) with a tick at the compact figure, then the
exact numbers under the default header.

![Total bytes at EMPTY (0 entries), int keys, int values, default headers, measured (12 bytes; arrays 16): 6 rows, from 24 B (IntIntConcurrentSkipListMap) to 368 B (Int2IntOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-int-values-total-empty.svg)

![Total bytes at ONE (1 entry), int keys, int values, default headers, measured (12 bytes; arrays 16): 6 rows, from 128 B (IntIntConcurrentSkipListMap) to 368 B (Int2IntOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-int-values-total-one.svg)

![Total bytes at TINY (4 entries), int keys, int values, default headers, measured (12 bytes; arrays 16): 6 rows, from 176 B (IntIntHashMap) to 400 B (ConcurrentHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-int-values-total-tiny.svg)

![Total bytes at SMALL (16 entries), int keys, int values, default headers, measured (12 bytes; arrays 16): 6 rows, from 304 B (IntIntHashMap) to 1.24 KB (ConcurrentSkipListMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-int-values-total-small.svg)

![Total bytes at MEDIUM (256 entries), int keys, int values, default headers, measured (12 bytes; arrays 16): 6 rows, from 4.14 KB (IntIntHashMap) to 18.5 KB (ConcurrentHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-int-values-total-medium.svg)

![Total bytes at LARGE (65,536 entries), int keys, int values, default headers, measured (12 bytes; arrays 16): 6 rows, from 1.05 MB (IntIntHashMap) to 4.72 MB (ConcurrentHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-int-values-total-large.svg)

![Total bytes at HUGE (1,048,576 entries), int keys, int values, default headers, measured (12 bytes; arrays 16): 6 rows, from 16.8 MB (IntIntHashMap) to 75.5 MB (ConcurrentHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-int-values-total-huge.svg)

| implementation | class | keys | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------|------:|------:|------:|------:|------:|------:|------:|
| JDK | ConcurrentHashMap | boxed | 64 | 208 | 400 | 1,232 | 18,512 | 4,718,672 | 75,497,552 |
| JDK | ConcurrentSkipListMap | boxed | 48 | 184 | 376 | 1,240 | 17,872 | 4,453,792 | 71,337,928 |
| j4work | IntIntConcurrentHashMap | primitive | 48 | 160 | 256 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| j4work | IntIntConcurrentSkipListMap | primitive | 24 | 128 | 224 | 632 | 8,024 | 1,971,464 | 31,444,856 |
| fastutil | Int2IntOpenHashMap | primitive | 368 | 368 | 368 | 368 | 4,208 | 1,048,688 | 16,777,328 |
| Eclipse | IntIntHashMap | primitive | 176 | 176 | 176 | 304 | 4,144 | 1,048,624 | 16,777,264 |

## Structure bytes

The container without the key and value objects. A chart per [size class](../../size-classes.md) with a tick at the
compact figure, then the exact numbers under the default header.

![Structure bytes at ONE (1 entry), int keys, int values, default headers, measured (12 bytes; arrays 16): 6 rows, from 128 B (IntIntConcurrentSkipListMap) to 368 B (Int2IntOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-int-values-structure-one.svg)

![Structure bytes at TINY (4 entries), int keys, int values, default headers, measured (12 bytes; arrays 16): 6 rows, from 176 B (IntIntHashMap) to 368 B (Int2IntOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-int-values-structure-tiny.svg)

![Structure bytes at SMALL (16 entries), int keys, int values, default headers, measured (12 bytes; arrays 16): 6 rows, from 304 B (IntIntHashMap) to 728 B (ConcurrentSkipListMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-int-values-structure-small.svg)

![Structure bytes at MEDIUM (256 entries), int keys, int values, default headers, measured (12 bytes; arrays 16): 6 rows, from 4.14 KB (IntIntHashMap) to 10.3 KB (ConcurrentHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-int-values-structure-medium.svg)

![Structure bytes at LARGE (65,536 entries), int keys, int values, default headers, measured (12 bytes; arrays 16): 6 rows, from 1.05 MB (IntIntHashMap) to 2.62 MB (ConcurrentHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-int-values-structure-large.svg)

![Structure bytes at HUGE (1,048,576 entries), int keys, int values, default headers, measured (12 bytes; arrays 16): 6 rows, from 16.8 MB (IntIntHashMap) to 41.9 MB (ConcurrentHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-int-values-structure-huge.svg)

| implementation | class | keys | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------|------:|------:|------:|------:|------:|------:|------:|
| JDK | ConcurrentHashMap | boxed | 64 | 176 | 272 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| JDK | ConcurrentSkipListMap | boxed | 48 | 152 | 248 | 728 | 9,680 | 2,356,640 | 37,783,496 |
| j4work | IntIntConcurrentHashMap | primitive | 48 | 160 | 256 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| j4work | IntIntConcurrentSkipListMap | primitive | 24 | 128 | 224 | 632 | 8,024 | 1,971,464 | 31,444,856 |
| fastutil | Int2IntOpenHashMap | primitive | 368 | 368 | 368 | 368 | 4,208 | 1,048,688 | 16,777,328 |
| Eclipse | IntIntHashMap | primitive | 176 | 176 | 176 | 304 | 4,144 | 1,048,624 | 16,777,264 |

## Growth with entries and ratio to the floor

Fixed overhead, marginal cost, shape and ratio to the computed copy-on-write floor, default header.

| implementation | class | keys | Intercept (B) | Slope (B/entry) | Slope incl. payload (B/entry) | Objects per entry | Slots at ONE | Slots per entry | x floor at ONE | x floor at TINY | x floor at SMALL |
|----------------|-------|------|--------------:|----------------:|------------------------------:|------------------:|-------------:|----------------:|---------------:|----------------:|-----------------:|
| JDK | ConcurrentHashMap | boxed | 98.1 | 40.0 | 72.0 | 1.0 | 16 | 2.0 (HUGE) | - | - | - |
| JDK | ConcurrentSkipListMap | boxed | -755.4 | 36.0 | 68.0 | 1.5 | - | - | - | - | - |
| j4work | IntIntConcurrentHashMap | primitive | 82.1 | 40.0 | 40.0 | 1.0 | 16 | 2.0 (HUGE) | - | - | - |
| j4work | IntIntConcurrentSkipListMap | primitive | 1,323.9 | 30.0 | 30.0 | 1.2 | - | - | - | - | - |
| fastutil | Int2IntOpenHashMap | primitive | 200.6 | 16.0 | 16.0 | 0.0 | 33 | 2.0 (HUGE) | - | - | - |
| Eclipse | IntIntHashMap | primitive | 84.1 | 16.0 | 16.0 | 0.0 | 16 | 2.0 (HUGE) | - | - | - |

## Notes on the JDK 25 figures

- `j4work IntIntConcurrentSkipListMap`: On JDK 25 this class is laid out differently also without compact headers: a
  structure of 272 B against 224 B on JDK 21 (TINY), and of 31,434,896 B against 31,444,856 B on JDK 21 (HUGE).

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.
