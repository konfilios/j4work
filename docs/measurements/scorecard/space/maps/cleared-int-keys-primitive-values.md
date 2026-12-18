# Maps: what clear() leaves behind, int keys with primitive values

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-4b82e8f1ee48`.

**How much does a map keep after clear(), for int keys with primitive values?**

Up: [maps](README.md), [space scorecard](../README.md). Other families: [sets](../sets/README.md),
[lists](../lists/README.md). Data: [space-4b82e8f1ee48.json](../../../../../data/scorecard/space-4b82e8f1ee48.json).

Structure bytes of the container after it was filled to the named class and cleared, default header, with a tick at the
figure under compact object headers. A table that is kept shows up here; read it against the same implementation at
EMPTY on the key-kind pages. A - means the row stops below that class. A fixed number of inserts followed by clear() is
no size class, so this is measured from named classes: **cleared from MEDIUM (256)**, **cleared from LARGE (65,536)**
and **cleared from HUGE (1,048,576)**.

## Int keys, int values

![Retained after clear() from MEDIUM (256 entries), int keys, int values, default headers, measured (12 bytes; arrays 16): 4 rows, from 2.11 KB (IntIntConcurrentHashMap) to 4.21 KB (Int2IntOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-int-keys-int-values-medium.svg)

![Retained after clear() from LARGE (65,536 entries), int keys, int values, default headers, measured (12 bytes; arrays 16): 4 rows, from 524 KB (IntIntConcurrentHashMap) to 1.05 MB (Int2IntOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-int-keys-int-values-large.svg)

![Retained after clear() from HUGE (1,048,576 entries), int keys, int values, default headers, measured (12 bytes; arrays 16): 4 rows, from 8.39 MB (IntIntConcurrentHashMap) to 16.8 MB (Int2IntOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-int-keys-int-values-huge.svg)

| implementation | class | keys | cleared from MEDIUM (256) | cleared from LARGE (65,536) | cleared from HUGE (1,048,576) |
|----------------|-------|------|------:|------:|------:|
| JDK | ConcurrentHashMap | boxed | 2,128 | 524,368 | 8,388,688 |
| j4work | IntIntConcurrentHashMap | primitive | 2,112 | 524,352 | 8,388,672 |
| fastutil | Int2IntOpenHashMap | primitive | 4,208 | 1,048,688 | 16,777,328 |
| Eclipse | IntIntHashMap | primitive | 4,144 | 1,048,624 | 16,777,264 |

## Int keys, long values

![Retained after clear() from MEDIUM (256 entries), int keys, long values, default headers, measured (12 bytes; arrays 16): 4 rows, from 2.11 KB (IntLongConcurrentHashMap) to 6.26 KB (Int2LongOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-int-keys-long-values-medium.svg)

![Retained after clear() from LARGE (65,536 entries), int keys, long values, default headers, measured (12 bytes; arrays 16): 4 rows, from 524 KB (IntLongConcurrentHashMap) to 1.57 MB (Int2LongOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-int-keys-long-values-large.svg)

![Retained after clear() from HUGE (1,048,576 entries), int keys, long values, default headers, measured (12 bytes; arrays 16): 4 rows, from 8.39 MB (IntLongConcurrentHashMap) to 25.2 MB (Int2LongOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-int-keys-long-values-huge.svg)

| implementation | class | keys | cleared from MEDIUM (256) | cleared from LARGE (65,536) | cleared from HUGE (1,048,576) |
|----------------|-------|------|------:|------:|------:|
| JDK | ConcurrentHashMap | boxed | 2,128 | 524,368 | 8,388,688 |
| j4work | IntLongConcurrentHashMap | primitive | 2,112 | 524,352 | 8,388,672 |
| fastutil | Int2LongOpenHashMap | primitive | 6,264 | 1,572,984 | 25,165,944 |
| Eclipse | IntLongHashMap | primitive | 6,216 | 1,572,936 | 25,165,896 |

## Int keys, double values

![Retained after clear() from MEDIUM (256 entries), int keys, double values, default headers, measured (12 bytes; arrays 16): 4 rows, from 2.11 KB (IntDoubleConcurrentHashMap) to 6.26 KB (Int2DoubleOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-int-keys-double-values-medium.svg)

![Retained after clear() from LARGE (65,536 entries), int keys, double values, default headers, measured (12 bytes; arrays 16): 4 rows, from 524 KB (IntDoubleConcurrentHashMap) to 1.57 MB (Int2DoubleOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-int-keys-double-values-large.svg)

![Retained after clear() from HUGE (1,048,576 entries), int keys, double values, default headers, measured (12 bytes; arrays 16): 4 rows, from 8.39 MB (IntDoubleConcurrentHashMap) to 25.2 MB (Int2DoubleOpenHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-int-keys-double-values-huge.svg)

| implementation | class | keys | cleared from MEDIUM (256) | cleared from LARGE (65,536) | cleared from HUGE (1,048,576) |
|----------------|-------|------|------:|------:|------:|
| JDK | ConcurrentHashMap | boxed | 2,128 | 524,368 | 8,388,688 |
| j4work | IntDoubleConcurrentHashMap | primitive | 2,112 | 524,352 | 8,388,672 |
| fastutil | Int2DoubleOpenHashMap | primitive | 6,264 | 1,572,984 | 25,165,944 |
| Eclipse | IntDoubleHashMap | primitive | 6,216 | 1,572,936 | 25,165,896 |
