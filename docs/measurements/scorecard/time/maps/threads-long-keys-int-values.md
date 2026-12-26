# Maps: scaling from one to four threads, long keys, int values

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
| JDK | `ConcurrentHashMap` | 4.00× | 4.00× | 4.03× | 3.96× | 4.29× | 5.08× |
| JDK | `ConcurrentSkipListMap` | 4.00× | 3.99× | 4.20× | 3.85× | 3.75× | 3.24× |
| j4work | `LongIntConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 4.02× | 3.92× | 5.54× |
| j4work | `LongIntConcurrentSkipListMap` | 4.56× | 4.21× | 3.73× | 3.83× | 4.09× | 3.30× |

### containsHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 4.00× | 3.99× | 4.00× | 3.87× | 3.58× | 4.62× |
| JDK | `ConcurrentSkipListMap` | 4.00× | 3.73× | 4.20× | 4.03× | 3.71× | 3.15× |
| j4work | `LongIntConcurrentHashMap` | 4.00× | 4.01× | 4.00× | 4.00× | 3.19× | 4.36× |
| j4work | `LongIntConcurrentSkipListMap` | 4.34× | 3.63× | 3.67× | 4.15× | 4.05× | 3.27× |

### putNewChurn

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.30× | 0.45× | 0.60× | 1.66× | 2.46× | 5.57× |
| JDK | `ConcurrentSkipListMap` | 0.22× | 0.19× | 0.26× | 0.32× | 0.62× | 1.17× |
| j4work | `LongIntConcurrentHashMap` | 0.31× | 0.39× | 0.55× | 1.53× | 2.32× | 3.68× |
| j4work | `LongIntConcurrentSkipListMap` | 0.27× | 0.20× | 0.27× | 0.31× | 0.52× | 0.86× |

### mixed90To10

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.03× | 0.26× | 1.03× | 2.47× | 4.52× | 5.19× |
| JDK | `ConcurrentSkipListMap` | 0.15× | 0.41× | 2.14× | 3.54× | 3.85× | 3.30× |
| j4work | `LongIntConcurrentHashMap` | 0.04× | 0.24× | 0.69× | 1.88× | 4.29× | 5.29× |
| j4work | `LongIntConcurrentSkipListMap` | 0.20× | 0.47× | 1.56× | 3.07× | 4.07× | 3.33× |

