# Maps: what clear() leaves behind

Deep sizes measured with JOL 0.17 on JDK 21.0.12.1, run `space-fixture`.

**How much does a map keep after clear(), for each key kind?**

Up: [maps](README.md), [space scorecard](../README.md). Other families: [sets](../sets/README.md),
[lists](../lists/README.md). Data: [space-fixture.json](../../../../../data/scorecard/space-fixture.json).

Structure bytes of the container after it was filled to the named class and cleared, default header, with a tick at the
figure under compact object headers. A table that is kept shows up here; read it against the same implementation at
EMPTY on the key-kind pages. A - means the row stops below that class. A fixed number of inserts followed by clear() is
no size class, so this is measured from named classes: **cleared from MEDIUM (256)**, **cleared from LARGE (65,536)**
and **cleared from HUGE (1,048,576)**.

## Object keys

![Retained after clear() from MEDIUM (256 entries), object keys, default header (12 bytes; arrays 16): 1 rows, from 8.26 KB (HashMap) to 8.26 KB (HashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-object-medium.svg)

![Retained after clear() from LARGE (65,536 entries), object keys, default header (12 bytes; arrays 16): 1 rows, from 2.62 MB (HashMap) to 2.62 MB (HashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-object-large.svg)

| implementation | class | cleared from MEDIUM (256) | cleared from LARGE (65,536) |
|----------------|-------|------:|------:|
| JDK | HashMap | 8,256 | 2,621,504 |

## Int keys

![Retained after clear() from MEDIUM (256 entries), int keys, default header (12 bytes; arrays 16): 2 rows, from 3.13 KB (IntObjectConcurrentHashMap) to 8.26 KB (HashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-int-medium.svg)

![Retained after clear() from LARGE (65,536 entries), int keys, default header (12 bytes; arrays 16): 1 rows, from 2.62 MB (HashMap (boxed)) to 2.62 MB (HashMap (boxed)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-int-large.svg)

| implementation | class | keys | cleared from MEDIUM (256) | cleared from LARGE (65,536) |
|----------------|-------|------|------:|------:|
| JDK | HashMap | boxed | 8,256 | 2,621,504 |
| j4work | IntObjectConcurrentHashMap | primitive | 3,128 | - |
