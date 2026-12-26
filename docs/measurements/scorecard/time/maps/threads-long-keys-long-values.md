# Maps: scaling from one to four threads, long keys, long values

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
| JDK | `ConcurrentHashMap` | 4.00× | 4.00× | 3.99× | 4.19× | 5.65× | 4.79× |
| JDK | `ConcurrentSkipListMap` | 4.00× | 4.01× | 4.05× | 4.10× | 3.74× | 3.41× |
| j4work | `LongLongConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 4.01× | 4.35× | 5.48× |
| j4work | `LongLongConcurrentSkipListMap` | 4.73× | 3.38× | 3.72× | 3.88× | 4.07× | 3.28× |

### containsHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 4.00× | 4.00× | 3.99× | 3.88× | 3.89× | 4.65× |
| JDK | `ConcurrentSkipListMap` | 4.00× | 3.89× | 4.26× | 4.00× | 3.83× | 3.27× |
| j4work | `LongLongConcurrentHashMap` | 4.02× | 4.00× | 4.00× | 4.00× | 3.13× | 4.38× |
| j4work | `LongLongConcurrentSkipListMap` | 4.34× | 4.34× | 3.83× | 4.08× | 4.04× | 3.24× |

### putNewChurn

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.33× | 0.40× | 0.64× | 1.84× | 2.43× | 5.30× |
| JDK | `ConcurrentSkipListMap` | 0.21× | 0.20× | 0.26× | 0.32× | 0.63× | 1.28× |
| j4work | `LongLongConcurrentHashMap` | 0.32× | 0.35× | 0.56× | 1.55× | 2.42× | 5.72× |
| j4work | `LongLongConcurrentSkipListMap` | 0.28× | 0.19× | 0.26× | 0.31× | 0.53× | 0.84× |

### mixed90To10

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.03× | 0.26× | 0.97× | 2.78× | 3.94× | 4.49× |
| JDK | `ConcurrentSkipListMap` | 0.24× | 0.41× | 2.59× | 3.54× | 3.81× | 3.34× |
| j4work | `LongLongConcurrentHashMap` | 0.06× | 0.11× | 0.63× | 2.05× | 4.59× | 5.51× |
| j4work | `LongLongConcurrentSkipListMap` | 0.13× | 0.46× | 1.63× | 2.92× | 4.01× | 3.28× |

