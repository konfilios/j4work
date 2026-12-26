# Maps: scaling from one to four threads, int keys, long values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

The values are the same for every row: long values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values and `JDK ConcurrentSkipListMap` over boxed keys and values.

How much faster do four threads make a shared structure? **Speedup** is four times the one-thread time divided by the
four-thread time of the same cell: 4 is perfect scaling, 1 is no gain, below 1 is slower in total. Only structures that
document themselves as thread-safe are run at four threads. At ONE and TINY the four threads share one to four keys, a
hot-key case.

### getHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 4.00× | 3.98× | 4.00× | 4.01× | 4.24× | 5.26× |
| JDK | `ConcurrentSkipListMap` | 4.00× | 4.11× | 3.99× | 4.63× | 3.90× | 3.21× |
| j4work | `IntLongConcurrentHashMap` | 3.85× | 4.28× | 4.31× | 4.15× | 4.59× | 4.51× |
| j4work | `IntLongConcurrentSkipListMap` | 4.36× | 3.79× | 3.69× | 3.94× | 4.05× | 3.22× |

### containsHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 3.94× | 4.00× | 3.89× | 3.87× | 4.00× | 4.88× |
| JDK | `ConcurrentSkipListMap` | 4.00× | 3.78× | 4.34× | 3.91× | 3.77× | 3.21× |
| j4work | `IntLongConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 4.00× | 3.24× | 3.92× |
| j4work | `IntLongConcurrentSkipListMap` | 4.40× | 4.15× | 3.73× | 3.90× | 4.02× | 3.26× |

### putNewChurn

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.34× | 0.44× | 0.61× | 1.75× | 2.57× | 6.29× |
| JDK | `ConcurrentSkipListMap` | 0.23× | 0.20× | 0.26× | 0.32× | 0.59× | 1.23× |
| j4work | `IntLongConcurrentHashMap` | 0.30× | 0.32× | 0.59× | 1.59× | 1.85× | 5.18× |
| j4work | `IntLongConcurrentSkipListMap` | 0.28× | 0.20× | 0.26× | 0.30× | 0.56× | 0.83× |

### mixed90To10

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.04× | 0.24× | 1.00× | 2.49× | 4.04× | 5.08× |
| JDK | `ConcurrentSkipListMap` | 0.16× | 0.40× | 2.53× | 3.54× | 3.83× | 3.26× |
| j4work | `IntLongConcurrentHashMap` | 0.07× | 0.10× | 0.59× | 1.94× | 4.26× | 4.29× |
| j4work | `IntLongConcurrentSkipListMap` | 0.04× | 0.17× | 1.49× | 3.02× | 4.05× | 3.27× |

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

