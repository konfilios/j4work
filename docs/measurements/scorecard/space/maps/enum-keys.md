# Maps: enum keys

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-c9db66c731cd`.

**Which map costs least for enum keys?**

Up: [maps](README.md), [space scorecard](../README.md). Other families: [sets](../sets/README.md),
[lists](../lists/README.md). Data: [space-c9db66c731cd.json](../../../../../data/scorecard/space-c9db66c731cd.json).

Input data: the constants of a 16-constant enum; no more than 16 entries exist. How to read the tables and charts is
explained once in the [space scorecard](../README.md#how-to-read-it). The tick on a bar is the figure under compact
object headers; its exact bytes are in the run file linked as Data above.

## Structure bytes

The container without the key and value objects. A chart per [size class](../../size-classes.md) with a tick at the
compact figure, then the exact numbers under the default header.

![Structure bytes at EMPTY (0 entries), enum keys, default headers, measured (12 bytes; arrays 16): 1 rows, from 120 B (EnumMap) to 120 B (EnumMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/enum-keys-structure-empty.svg)

![Structure bytes at ONE (1 entry), enum keys, default headers, measured (12 bytes; arrays 16): 1 rows, from 120 B (EnumMap) to 120 B (EnumMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/enum-keys-structure-one.svg)

![Structure bytes at TINY (4 entries), enum keys, default headers, measured (12 bytes; arrays 16): 1 rows, from 120 B (EnumMap) to 120 B (EnumMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/enum-keys-structure-tiny.svg)

![Structure bytes at SMALL (16 entries), enum keys, default headers, measured (12 bytes; arrays 16): 1 rows, from 120 B (EnumMap) to 120 B (EnumMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/enum-keys-structure-small.svg)

| implementation | class | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------:|------:|------:|------:|------:|------:|------:|
| JDK | EnumMap | 120 | 120 | 120 | 120 | - | - | - |

## Total bytes

Keys and values included. A chart per [size class](../../size-classes.md) with a tick at the compact figure, then the
exact numbers under the default header.

![Total bytes at ONE (1 entry), enum keys, default headers, measured (12 bytes; arrays 16): 1 rows, from 136 B (EnumMap) to 136 B (EnumMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/enum-keys-total-one.svg)

![Total bytes at TINY (4 entries), enum keys, default headers, measured (12 bytes; arrays 16): 1 rows, from 184 B (EnumMap) to 184 B (EnumMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/enum-keys-total-tiny.svg)

![Total bytes at SMALL (16 entries), enum keys, default headers, measured (12 bytes; arrays 16): 1 rows, from 376 B (EnumMap) to 376 B (EnumMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/enum-keys-total-small.svg)

| implementation | class | EMPTY | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|----------------|-------|------:|------:|------:|------:|------:|------:|------:|
| JDK | EnumMap | 120 | 136 | 184 | 376 | - | - | - |

## Growth with entries and ratio to the floor

Fixed overhead, marginal cost, shape and ratio to the computed copy-on-write floor, default header.

| implementation | class | Intercept (B) | Slope (B/entry) | Slope incl. payload (B/entry) | Objects per entry | Slots at ONE | Slots per entry | x floor at ONE | x floor at TINY | x floor at SMALL |
|----------------|-------|--------------:|----------------:|------------------------------:|------------------:|-------------:|----------------:|---------------:|----------------:|-----------------:|
| JDK | EnumMap | 120.0 | 0.0 | 16.0 | 0.0 | 16 | 1.0 (SMALL) | - | - | - |
