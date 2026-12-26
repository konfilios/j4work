# Maps: scaling from one to four threads, int keys, int values

INVENTED TEST DATA, NOT A MEASUREMENT: run `time-dbf13a510d7d`, read with the space run `space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-fixture.json](../../../../../data/scorecard/time-fixture.json).

The values are the same for every row: int values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values and `JDK ConcurrentSkipListMap` over boxed keys and values.

How much faster do four threads make a shared structure? **Speedup** is four times the one-thread time divided by the
four-thread time of the same cell: 4 is perfect scaling, 1 is no gain, below 1 is slower in total. Only structures that
document themselves as thread-safe are run at four threads. At ONE and TINY the four threads share one to four keys, a
hot-key case.

### getHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 3.10× | 3.10× | 3.10× | 3.10× | 3.10× | 3.10× |
| JDK | `ConcurrentSkipListMap` | 3.07× | 3.07× | 3.07× | 3.07× | 3.07× | 3.07× |
| j4work | `IntIntConcurrentHashMap` | 3.07× | 3.07× | 3.07× | 3.07× | 3.07× | 3.07× |
| j4work | `IntIntConcurrentSkipListMap` | 3.22× | 3.22× | 3.22× | 3.22× | 3.22× | 3.22× |

### containsHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 3.10× | 3.10× | 3.10× | 3.10× | 3.10× | 3.10× |
| JDK | `ConcurrentSkipListMap` | 3.07× | 3.07× | 3.07× | 3.07× | 3.07× | 3.07× |
| j4work | `IntIntConcurrentHashMap` | 3.07× | 3.07× | 3.07× | 3.07× | 3.07× | 3.07× |
| j4work | `IntIntConcurrentSkipListMap` | 3.22× | 3.22× | 3.22× | 3.22× | 3.22× | 3.22× |

### putNewChurn

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 1.80× | 1.80× | 1.80× | 1.80× | 1.80× | 1.80× |
| JDK | `ConcurrentSkipListMap` | 1.77× | 1.77× | 1.77× | 1.77× | 1.77× | 1.77× |
| j4work | `IntIntConcurrentHashMap` | 1.77× | 1.77× | 1.77× | 1.77× | 1.77× | 1.77× |
| j4work | `IntIntConcurrentSkipListMap` | 1.90× | 1.90× | 1.90× | 1.90× | 1.90× | 1.90× |

### mixed90To10

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 2.41× | 2.41× | 2.41× | 2.41× | 2.41× | 2.41× |
| JDK | `ConcurrentSkipListMap` | 2.38× | 2.38× | 2.38× | 2.38× | 2.38× | 2.38× |
| j4work | `IntIntConcurrentHashMap` | 2.38× | 2.38× | 2.38× | 2.38× | 2.38× | 2.38× |
| j4work | `IntIntConcurrentSkipListMap` | 2.50× | 2.50× | 2.50× | 2.50× | 2.50× | 2.50× |

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

