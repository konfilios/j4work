# Maps: long keys, double values

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-c9db66c731cd`.

**Which map costs least for long keys, double values, boxed or primitive, at each size?**

Up: [maps](README.md), [space scorecard](../README.md). Other families: [sets](../sets/README.md),
[lists](../lists/README.md). Data: [space-c9db66c731cd.json](../../../../../data/scorecard/space-c9db66c731cd.json).

Input data: long keys of 1,000,000 and above: the specialised structures take them as primitives, the generic structures
as distinct boxed Long objects outside the box cache. Values: double values equal to the key, stored as primitives by
the specialised maps and as distinct boxed Double objects by the generic maps. How to read the tables and charts is
explained once in the [space scorecard](../README.md#how-to-read-it). The tick on a bar is the figure under compact
object headers; its exact bytes are in the run file linked as Data above.

Rows with **boxed** keys are the generic structures, which store references: they hold distinct Long objects and are the
boxing baseline. Rows with **primitive** keys are the specialised structures. The values are the same for every row:
double values, boxed by the generic rows. The generic alternative is `JDK ConcurrentHashMap` over boxed keys and values
and `JDK ConcurrentSkipListMap` over boxed keys and values. The primary measure is therefore **total bytes**, because
the boxed key objects are the cost this page exists to show; structure bytes follow.

## Total bytes

Keys and values included. A chart per [size class](../../size-classes.md) with a tick at the compact figure, then the
exact numbers under the default header.

![Total bytes at EMPTY (0 entries), long keys, double values, default headers, measured (12 bytes; arrays 16): 6 rows, from 24 B (LongDoubleConcurrentSkipListMap) to 632 B (Long2DoubleOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-double-values-total-empty.svg)

![Total bytes at ONE (1 entry), long keys, double values, default headers, measured (12 bytes; arrays 16): 6 rows, from 144 B (LongDoubleConcurrentSkipListMap) to 632 B (Long2DoubleOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-double-values-total-one.svg)

![Total bytes at TINY (4 entries), long keys, double values, default headers, measured (12 bytes; arrays 16): 6 rows, from 264 B (LongDoubleConcurrentSkipListMap) to 632 B (Long2DoubleOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-double-values-total-tiny.svg)

![Total bytes at SMALL (16 entries), long keys, double values, default headers, measured (12 bytes; arrays 16): 6 rows, from 584 B (LongDoubleHashMap) to 1.50 KB (ConcurrentSkipListMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-double-values-total-small.svg)

![Total bytes at MEDIUM (256 entries), long keys, double values, default headers, measured (12 bytes; arrays 16): 6 rows, from 8.26 KB (LongDoubleHashMap) to 22.6 KB (ConcurrentHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-double-values-total-medium.svg)

![Total bytes at LARGE (65,536 entries), long keys, double values, default headers, measured (12 bytes; arrays 16): 6 rows, from 2.10 MB (LongDoubleHashMap) to 5.77 MB (ConcurrentHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-double-values-total-large.svg)

![Total bytes at HUGE (1,048,576 entries), long keys, double values, default headers, measured (12 bytes; arrays 16): 6 rows, from 33.6 MB (LongDoubleHashMap) to 92.3 MB (ConcurrentHashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-double-values-total-huge.svg)

| implementation | class | keys | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------|------:|------:|------:|------:|------:|------:|------:|
| JDK | ConcurrentHashMap | boxed | 64 | 224 | 464 | 1,488 | 22,608 | 5,767,248 | 92,274,768 |
| JDK | ConcurrentSkipListMap | boxed | 48 | 200 | 440 | 1,496 | 21,968 | 5,502,368 | 88,115,144 |
| j4work | LongDoubleConcurrentHashMap | primitive | 48 | 168 | 288 | 832 | 12,352 | 3,145,792 | 50,331,712 |
| j4work | LongDoubleConcurrentSkipListMap | primitive | 24 | 144 | 264 | 768 | 10,080 | 2,495,760 | 39,833,472 |
| fastutil | Long2DoubleOpenHashMap | primitive | 632 | 632 | 632 | 632 | 8,312 | 2,097,272 | 33,554,552 |
| Eclipse | LongDoubleHashMap | primitive | 328 | 328 | 328 | 584 | 8,264 | 2,097,224 | 33,554,504 |

## Structure bytes

The container without the key and value objects. A chart per [size class](../../size-classes.md) with a tick at the
compact figure, then the exact numbers under the default header.

![Structure bytes at ONE (1 entry), long keys, double values, default headers, measured (12 bytes; arrays 16): 6 rows, from 144 B (LongDoubleConcurrentSkipListMap) to 632 B (Long2DoubleOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-double-values-structure-one.svg)

![Structure bytes at TINY (4 entries), long keys, double values, default headers, measured (12 bytes; arrays 16): 6 rows, from 248 B (ConcurrentSkipListMap (boxed)) to 632 B (Long2DoubleOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-double-values-structure-tiny.svg)

![Structure bytes at SMALL (16 entries), long keys, double values, default headers, measured (12 bytes; arrays 16): 6 rows, from 584 B (LongDoubleHashMap) to 832 B (LongDoubleConcurrentHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-double-values-structure-small.svg)

![Structure bytes at MEDIUM (256 entries), long keys, double values, default headers, measured (12 bytes; arrays 16): 6 rows, from 8.26 KB (LongDoubleHashMap) to 12.4 KB (LongDoubleConcurrentHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-double-values-structure-medium.svg)

![Structure bytes at LARGE (65,536 entries), long keys, double values, default headers, measured (12 bytes; arrays 16): 6 rows, from 2.10 MB (LongDoubleHashMap) to 3.15 MB (LongDoubleConcurrentHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-double-values-structure-large.svg)

![Structure bytes at HUGE (1,048,576 entries), long keys, double values, default headers, measured (12 bytes; arrays 16): 6 rows, from 33.6 MB (LongDoubleHashMap) to 50.3 MB (LongDoubleConcurrentHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/long-keys-double-values-structure-huge.svg)

| implementation | class | keys | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------|------:|------:|------:|------:|------:|------:|------:|
| JDK | ConcurrentHashMap | boxed | 64 | 176 | 272 | 720 | 10,320 | 2,621,520 | 41,943,120 |
| JDK | ConcurrentSkipListMap | boxed | 48 | 152 | 248 | 728 | 9,680 | 2,356,640 | 37,783,496 |
| j4work | LongDoubleConcurrentHashMap | primitive | 48 | 168 | 288 | 832 | 12,352 | 3,145,792 | 50,331,712 |
| j4work | LongDoubleConcurrentSkipListMap | primitive | 24 | 144 | 264 | 768 | 10,080 | 2,495,760 | 39,833,472 |
| fastutil | Long2DoubleOpenHashMap | primitive | 632 | 632 | 632 | 632 | 8,312 | 2,097,272 | 33,554,552 |
| Eclipse | LongDoubleHashMap | primitive | 328 | 328 | 328 | 584 | 8,264 | 2,097,224 | 33,554,504 |

## Growth with entries and ratio to the floor

Fixed overhead, marginal cost, shape and ratio to the computed copy-on-write floor, default header.

| implementation | class | keys | Intercept (B) | Slope (B/entry) | Slope incl. payload (B/entry) | Objects per entry | Slots at ONE | Slots per entry | x floor at ONE | x floor at TINY | x floor at SMALL |
|----------------|-------|------|--------------:|----------------:|------------------------------:|------------------:|-------------:|----------------:|---------------:|----------------:|-----------------:|
| JDK | ConcurrentHashMap | boxed | 98.1 | 40.0 | 88.0 | 1.0 | 16 | 2.0 (HUGE) | - | - | - |
| JDK | ConcurrentSkipListMap | boxed | -755.4 | 36.0 | 84.0 | 1.5 | - | - | - | - | - |
| j4work | LongDoubleConcurrentHashMap | primitive | 82.1 | 48.0 | 48.0 | 1.0 | 16 | 2.0 (HUGE) | - | - | - |
| j4work | LongDoubleConcurrentSkipListMap | primitive | 1,331.9 | 38.0 | 38.0 | 1.2 | - | - | - | - | - |
| fastutil | Long2DoubleOpenHashMap | primitive | 297.2 | 32.0 | 32.0 | 0.0 | 33 | 2.0 (HUGE) | - | - | - |
| Eclipse | LongDoubleHashMap | primitive | 144.2 | 32.0 | 32.0 | 0.0 | 16 | 2.0 (HUGE) | - | - | - |

## Notes on the JDK 25 figures

- `j4work LongDoubleConcurrentSkipListMap`: On JDK 25 this class is laid out differently also without compact headers: a
  structure of 312 B against 264 B on JDK 21 (TINY), and of 39,823,512 B against 39,833,472 B on JDK 21 (HUGE).
