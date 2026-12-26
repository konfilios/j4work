# Lists: what clear() leaves behind

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-c9db66c731cd`.

**How much does a list keep after clear(), for each key kind?**

Up: [lists](README.md), [space scorecard](../README.md). Other families: [maps](../maps/README.md),
[sets](../sets/README.md). Data: [space-c9db66c731cd.json](../../../../../data/scorecard/space-c9db66c731cd.json).

Structure bytes of the container after it was filled to the named class and cleared, default header, with a tick at the
figure under compact object headers. A table that is kept shows up here; read it against the same implementation at
EMPTY on the key-kind pages. A - means the row stops below that class. A fixed number of inserts followed by clear() is
no size class, so this is measured from named classes: **cleared from MEDIUM (256)**, **cleared from LARGE (65,536)**
and **cleared from HUGE (1,048,576)**.

## Object keys

![Retained after clear() from MEDIUM (256 entries), object keys, default headers, measured (12 bytes; arrays 16): 6 rows, from 32 B (LinkedList) to 1.50 KB (ArrayList). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-object-medium.svg)

![Retained after clear() from LARGE (65,536 entries), object keys, default headers, measured (12 bytes; arrays 16): 6 rows, from 32 B (LinkedList) to 328 KB (Vector). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-object-large.svg)

![Retained after clear() from HUGE (1,048,576 entries), object keys, default headers, measured (12 bytes; arrays 16): 5 rows, from 32 B (LinkedList) to 5.24 MB (Vector). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/cleared-object-huge.svg)

| implementation | class | cleared from MEDIUM (256) | cleared from LARGE (65,536) | cleared from HUGE (1,048,576) |
|----------------|-------|------:|------:|------:|
| JDK | ArrayList | 1,504 | 284,600 | 4,861,992 |
| JDK | LinkedList | 32 | 32 | 32 |
| JDK | CopyOnWriteArrayList (weak floor: 2-3 objects) | 56 | 56 | - |
| JDK | Vector | 1,328 | 327,728 | 5,242,928 |
| JDK | ConcurrentLinkedQueue | 48 | 48 | 48 |
| JDK | ConcurrentLinkedDeque | 72 | 72 | 72 |
