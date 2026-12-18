# Maps: scaling from one to four threads, int keys, int values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-07, run `time-d782ffaf3952`, read with the space run
`space-4b82e8f1ee48`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-d782ffaf3952.json](../../../../../data/scorecard/time-d782ffaf3952.json).

The values are the same for every row: int values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values.

How much faster do four threads make a shared structure? **Speedup** is four times the one-thread time divided by the
four-thread time of the same cell: 4 is perfect scaling, 1 is no gain, below 1 is slower in total. Only structures that
document themselves as thread-safe are run at four threads. At ONE and TINY the four threads share one to four keys, a
hot-key case.

### getHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 4.06× | 3.81× | 5.81× |
| j4work | `IntIntConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 4.00× | 4.19× | 4.72× |

### containsHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 3.99× | 4.00× | 4.00× | 3.90× | 4.09× | 4.65× |
| j4work | `IntIntConcurrentHashMap` | 4.07× | 4.00× | 4.00× | 4.00× | 3.37× | 3.99× |

### putNewChurn

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.35× | 0.50× | 0.52× | 1.89× | 2.52× | 5.57× |
| j4work | `IntIntConcurrentHashMap` | 0.31× | 0.33× | 0.49× | 1.50× | 1.78× | 3.49× |

### mixed90To10

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.05× | 0.26× | 0.92× | 2.52× | 4.03× | 5.03× |
| j4work | `IntIntConcurrentHashMap` | 0.04× | 0.34× | 0.59× | 1.95× | 4.20× | 4.81× |

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

