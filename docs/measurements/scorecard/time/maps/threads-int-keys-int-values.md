# Maps: scaling from one to four threads, int keys, int values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

The values are the same for every row: int values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values and `JDK ConcurrentSkipListMap` over boxed keys and values.

How much faster do four threads make a shared structure? **Speedup** is four times the one-thread time divided by the
four-thread time of the same cell: 4 is perfect scaling, 1 is no gain, below 1 is slower in total. Only structures that
document themselves as thread-safe are run at four threads. At ONE and TINY the four threads share one to four keys, a
hot-key case.

### getHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 4.06× | 3.81× | 5.81× |
| JDK | `ConcurrentSkipListMap` | 3.96× | 3.99× | 3.99× | 4.27× | 3.92× | 3.26× |
| j4work | `IntIntConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 4.00× | 4.19× | 4.72× |
| j4work | `IntIntConcurrentSkipListMap` | 4.60× | 4.37× | 3.70× | 3.87× | 4.17× | 3.31× |

### containsHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 3.99× | 4.00× | 4.00× | 3.90× | 4.09× | 4.65× |
| JDK | `ConcurrentSkipListMap` | 4.00× | 4.04× | 4.33× | 4.29× | 3.91× | 3.16× |
| j4work | `IntIntConcurrentHashMap` | 4.07× | 4.00× | 4.00× | 4.00× | 3.37× | 3.99× |
| j4work | `IntIntConcurrentSkipListMap` | 4.43× | 4.33× | 3.82× | 3.84× | 4.08× | 3.31× |

### putNewChurn

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.35× | 0.50× | 0.52× | 1.89× | 2.52× | 5.57× |
| JDK | `ConcurrentSkipListMap` | 0.21× | 0.20× | 0.26× | 0.34× | 0.58× | 1.39× |
| j4work | `IntIntConcurrentHashMap` | 0.31× | 0.33× | 0.49× | 1.50× | 1.78× | 3.49× |
| j4work | `IntIntConcurrentSkipListMap` | 0.27× | 0.20× | 0.26× | 0.29× | 0.53× | 0.78× |

### mixed90To10

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.05× | 0.26× | 0.92× | 2.52× | 4.03× | 5.03× |
| JDK | `ConcurrentSkipListMap` | 0.15× | 0.40× | 2.56× | 3.57× | 3.79× | 3.24× |
| j4work | `IntIntConcurrentHashMap` | 0.04× | 0.34× | 0.59× | 1.95× | 4.20× | 4.81× |
| j4work | `IntIntConcurrentSkipListMap` | 0.16× | 0.23× | 1.56× | 2.91× | 4.02× | 3.28× |

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

