# Maps: int keys, long values

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-4b82e8f1ee48`.

**Which map costs least for int keys, long values, boxed or primitive, at each size?**

Up: [maps](README.md), [space scorecard](../README.md). Other families: [sets](../sets/README.md),
[lists](../lists/README.md). Data: [space-4b82e8f1ee48.json](../../../../../data/scorecard/space-4b82e8f1ee48.json).

Input data: int keys of 1,000,000 and above: the specialised structures take them as primitives, the generic structures
as distinct boxed Integer objects outside the box cache. Values: long values equal to the key, stored as primitives by
the specialised maps and as distinct boxed Long objects by the generic maps. How to read the tables and charts is
explained once in the [space scorecard](../README.md#how-to-read-it). The tick on a bar is the figure under compact
object headers; its exact bytes are in the run file linked as Data above.

Rows with **boxed** keys are the generic structures, which store references: they hold distinct Integer objects and are
the boxing baseline. Rows with **primitive** keys are the specialised structures. The values are the same for every row:
long values, boxed by the generic rows. The generic alternative is `JDK ConcurrentHashMap` over boxed keys and values.
The primary measure is therefore **total bytes**, because the boxed key objects are the cost this page exists to show;
structure bytes follow.

## Total bytes

Keys and values included. A chart per [size class](../../size-classes.md) with a tick at the compact figure, then the
exact numbers under the default header.

![Total bytes at EMPTY (0 entries), int keys, long values, default headers, measured (12 bytes; arrays 16): 4 rows, from 48 B (IntLongConcurrentHashMap) to 504 B (Int2LongOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-long-values-total-empty.svg)

![Total bytes at ONE (1 entry), int keys, long values, default headers, measured (12 bytes; arrays 16): 4 rows, from 160 B (IntLongConcurrentHashMap) to 504 B (Int2LongOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-long-values-total-one.svg)

![Total bytes at TINY (4 entries), int keys, long values, default headers, measured (12 bytes; arrays 16): 4 rows, from 256 B (IntLongConcurrentHashMap) to 504 B (Int2LongOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-long-values-total-tiny.svg)

![Total bytes at SMALL (16 entries), int keys, long values, default headers, measured (12 bytes; arrays 16): 4 rows, from 456 B (IntLongHashMap) to 1.36 KB (ConcurrentHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-long-values-total-small.svg)

![Total bytes at MEDIUM (256 entries), int keys, long values, default headers, measured (12 bytes; arrays 16): 4 rows, from 6.22 KB (IntLongHashMap) to 20.6 KB (ConcurrentHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-long-values-total-medium.svg)

![Total bytes at LARGE (65,536 entries), int keys, long values, default headers, measured (12 bytes; arrays 16): 4 rows, from 1.57 MB (IntLongHashMap) to 5.24 MB (ConcurrentHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-long-values-total-large.svg)

![Total bytes at HUGE (1,048,576 entries), int keys, long values, default headers, measured (12 bytes; arrays 16): 4 rows, from 25.2 MB (IntLongHashMap) to 83.9 MB (ConcurrentHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-long-values-total-huge.svg)

| implementation | class | keys | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------|------:|------:|------:|------:|------:|------:|------:|
| JDK | ConcurrentHashMap | boxed | 64 | 216 | 432 | 1,360 | 20,560 | 5,242,960 | 83,886,160 |
| j4work | IntLongConcurrentHashMap | primitive | 48 | 160 | 256 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| fastutil | Int2LongOpenHashMap | primitive | 504 | 504 | 504 | 504 | 6,264 | 1,572,984 | 25,165,944 |
| Eclipse | IntLongHashMap | primitive | 264 | 264 | 264 | 456 | 6,216 | 1,572,936 | 25,165,896 |

## Structure bytes

The container without the key and value objects. A chart per [size class](../../size-classes.md) with a tick at the
compact figure, then the exact numbers under the default header.

![Structure bytes at ONE (1 entry), int keys, long values, default headers, measured (12 bytes; arrays 16): 4 rows, from 160 B (IntLongConcurrentHashMap) to 504 B (Int2LongOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-long-values-structure-one.svg)

![Structure bytes at TINY (4 entries), int keys, long values, default headers, measured (12 bytes; arrays 16): 4 rows, from 256 B (IntLongConcurrentHashMap) to 504 B (Int2LongOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-long-values-structure-tiny.svg)

![Structure bytes at SMALL (16 entries), int keys, long values, default headers, measured (12 bytes; arrays 16): 4 rows, from 456 B (IntLongHashMap) to 720 B (ConcurrentHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-long-values-structure-small.svg)

![Structure bytes at MEDIUM (256 entries), int keys, long values, default headers, measured (12 bytes; arrays 16): 4 rows, from 6.22 KB (IntLongHashMap) to 10.3 KB (ConcurrentHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-long-values-structure-medium.svg)

![Structure bytes at LARGE (65,536 entries), int keys, long values, default headers, measured (12 bytes; arrays 16): 4 rows, from 1.57 MB (IntLongHashMap) to 2.62 MB (ConcurrentHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-long-values-structure-large.svg)

![Structure bytes at HUGE (1,048,576 entries), int keys, long values, default headers, measured (12 bytes; arrays 16): 4 rows, from 25.2 MB (IntLongHashMap) to 41.9 MB (ConcurrentHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/int-keys-long-values-structure-huge.svg)

| implementation | class | keys | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------|------:|------:|------:|------:|------:|------:|------:|
| JDK | ConcurrentHashMap | boxed | 64 | 176 | 272 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| j4work | IntLongConcurrentHashMap | primitive | 48 | 160 | 256 | 704 | 10,304 | 2,621,504 | 41,943,104 |
| fastutil | Int2LongOpenHashMap | primitive | 504 | 504 | 504 | 504 | 6,264 | 1,572,984 | 25,165,944 |
| Eclipse | IntLongHashMap | primitive | 264 | 264 | 264 | 456 | 6,216 | 1,572,936 | 25,165,896 |

## Growth with entries and ratio to the floor

Fixed overhead, marginal cost, shape and ratio to the computed copy-on-write floor, default header.

| implementation | class | keys | Intercept (B) | Slope (B/entry) | Slope incl. payload (B/entry) | Objects per entry | Slots at ONE | Slots per entry | x floor at ONE | x floor at TINY | x floor at SMALL |
|----------------|-------|------|--------------:|----------------:|------------------------------:|------------------:|-------------:|----------------:|---------------:|----------------:|-----------------:|
| JDK | ConcurrentHashMap | boxed | 98.1 | 40.0 | 80.0 | 1.0 | 16 | 2.0 (HUGE) | - | - | - |
| j4work | IntLongConcurrentHashMap | primitive | 82.1 | 40.0 | 40.0 | 1.0 | 16 | 2.0 (HUGE) | - | - | - |
| fastutil | Int2LongOpenHashMap | primitive | 252.9 | 24.0 | 24.0 | 0.0 | 33 | 2.0 (HUGE) | - | - | - |
| Eclipse | IntLongHashMap | primitive | 126.2 | 24.0 | 24.0 | 0.0 | 16 | 2.0 (HUGE) | - | - | - |

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.
