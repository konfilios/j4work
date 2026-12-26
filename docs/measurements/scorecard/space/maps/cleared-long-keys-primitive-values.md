# Maps: what clear() leaves behind, long keys with primitive values

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-c9db66c731cd`.

**How much does a map keep after clear(), for long keys with primitive values?**

Up: [maps](README.md), [space scorecard](../README.md). Other families: [sets](../sets/README.md),
[lists](../lists/README.md). Data: [space-c9db66c731cd.json](../../../../../data/scorecard/space-c9db66c731cd.json).

Structure bytes of the container after it was filled to the named class and cleared, default header, with a tick at the
figure under compact object headers. A table that is kept shows up here; read it against the same implementation at
EMPTY on the key-kind pages. A - means the row stops below that class. A fixed number of inserts followed by clear() is
no size class, so this is measured from named classes: **cleared from MEDIUM (256)**, **cleared from LARGE (65,536)**
and **cleared from HUGE (1,048,576)**.

## Long keys, int values

![Retained after clear() from MEDIUM (256 entries), long keys, int values, default headers, measured (12 bytes; arrays 16): 6 rows, from 128 B (ConcurrentSkipListMap (boxed)) to 6.26 KB (Long2IntOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-long-keys-int-values-medium.svg)

![Retained after clear() from LARGE (65,536 entries), long keys, int values, default headers, measured (12 bytes; arrays 16): 6 rows, from 128 B (ConcurrentSkipListMap (boxed)) to 1.57 MB (Long2IntOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-long-keys-int-values-large.svg)

![Retained after clear() from HUGE (1,048,576 entries), long keys, int values, default headers, measured (12 bytes; arrays 16): 6 rows, from 128 B (ConcurrentSkipListMap (boxed)) to 25.2 MB (Long2IntOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-long-keys-int-values-huge.svg)

| implementation | class | keys | cleared from MEDIUM (256) | cleared from LARGE (65,536) | cleared from HUGE (1,048,576) |
|----------------|-------|------|------:|------:|------:|
| JDK | ConcurrentHashMap | boxed | 2,128 | 524,368 | 8,388,688 |
| JDK | ConcurrentSkipListMap | boxed | 128 | 128 | 128 |
| j4work | LongIntConcurrentHashMap | primitive | 2,112 | 524,352 | 8,388,672 |
| j4work | LongIntConcurrentSkipListMap | primitive | 136 | 136 | 136 |
| fastutil | Long2IntOpenHashMap | primitive | 6,256 | 1,572,976 | 25,165,936 |
| Eclipse | LongIntHashMap | primitive | 6,216 | 1,572,936 | 25,165,896 |

Notes on the JDK 25 figures of long keys, int values:

- `j4work LongIntConcurrentSkipListMap`: On JDK 25 this class is laid out differently also without compact headers: its
  structure is 24 B larger there from every size class (160 B against 136 B on JDK 21 after a clear from MEDIUM).

## Long keys, long values

![Retained after clear() from MEDIUM (256 entries), long keys, long values, default headers, measured (12 bytes; arrays 16): 6 rows, from 128 B (ConcurrentSkipListMap (boxed)) to 8.31 KB (Long2LongOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-long-keys-long-values-medium.svg)

![Retained after clear() from LARGE (65,536 entries), long keys, long values, default headers, measured (12 bytes; arrays 16): 6 rows, from 128 B (ConcurrentSkipListMap (boxed)) to 2.10 MB (Long2LongOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-long-keys-long-values-large.svg)

![Retained after clear() from HUGE (1,048,576 entries), long keys, long values, default headers, measured (12 bytes; arrays 16): 6 rows, from 128 B (ConcurrentSkipListMap (boxed)) to 33.6 MB (Long2LongOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-long-keys-long-values-huge.svg)

| implementation | class | keys | cleared from MEDIUM (256) | cleared from LARGE (65,536) | cleared from HUGE (1,048,576) |
|----------------|-------|------|------:|------:|------:|
| JDK | ConcurrentHashMap | boxed | 2,128 | 524,368 | 8,388,688 |
| JDK | ConcurrentSkipListMap | boxed | 128 | 128 | 128 |
| j4work | LongLongConcurrentHashMap | primitive | 2,112 | 524,352 | 8,388,672 |
| j4work | LongLongConcurrentSkipListMap | primitive | 136 | 136 | 136 |
| fastutil | Long2LongOpenHashMap | primitive | 8,312 | 2,097,272 | 33,554,552 |
| Eclipse | LongLongHashMap | primitive | 8,240 | 2,097,200 | 33,554,480 |

Notes on the JDK 25 figures of long keys, long values:

- `j4work LongLongConcurrentSkipListMap`: On JDK 25 this class is laid out differently also without compact headers: its
  structure is 24 B larger there from every size class (160 B against 136 B on JDK 21 after a clear from MEDIUM).

## Long keys, double values

![Retained after clear() from MEDIUM (256 entries), long keys, double values, default headers, measured (12 bytes; arrays 16): 6 rows, from 128 B (ConcurrentSkipListMap (boxed)) to 8.31 KB (Long2DoubleOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-long-keys-double-values-medium.svg)

![Retained after clear() from LARGE (65,536 entries), long keys, double values, default headers, measured (12 bytes; arrays 16): 6 rows, from 128 B (ConcurrentSkipListMap (boxed)) to 2.10 MB (Long2DoubleOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-long-keys-double-values-large.svg)

![Retained after clear() from HUGE (1,048,576 entries), long keys, double values, default headers, measured (12 bytes; arrays 16): 6 rows, from 128 B (ConcurrentSkipListMap (boxed)) to 33.6 MB (Long2DoubleOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-long-keys-double-values-huge.svg)

| implementation | class | keys | cleared from MEDIUM (256) | cleared from LARGE (65,536) | cleared from HUGE (1,048,576) |
|----------------|-------|------|------:|------:|------:|
| JDK | ConcurrentHashMap | boxed | 2,128 | 524,368 | 8,388,688 |
| JDK | ConcurrentSkipListMap | boxed | 128 | 128 | 128 |
| j4work | LongDoubleConcurrentHashMap | primitive | 2,112 | 524,352 | 8,388,672 |
| j4work | LongDoubleConcurrentSkipListMap | primitive | 136 | 136 | 136 |
| fastutil | Long2DoubleOpenHashMap | primitive | 8,312 | 2,097,272 | 33,554,552 |
| Eclipse | LongDoubleHashMap | primitive | 8,264 | 2,097,224 | 33,554,504 |

Notes on the JDK 25 figures of long keys, double values:

- `j4work LongDoubleConcurrentSkipListMap`: On JDK 25 this class is laid out differently also without compact headers:
  its structure is 24 B larger there from every size class (160 B against 136 B on JDK 21 after a clear from MEDIUM).
