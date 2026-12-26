# Maps: scaling from one to four threads, int keys, double values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

The values are the same for every row: double values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values and `JDK ConcurrentSkipListMap` over boxed keys and values.

How much faster do four threads make a shared structure? **Speedup** is four times the one-thread time divided by the
four-thread time of the same cell: 4 is perfect scaling, 1 is no gain, below 1 is slower in total. Only structures that
document themselves as thread-safe are run at four threads. At ONE and TINY the four threads share one to four keys, a
hot-key case.

### getHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 4.00× | 4.17× | 5.35× |
| JDK | `ConcurrentSkipListMap` | 4.00× | 4.00× | 4.09× | 4.23× | 3.76× | 3.27× |
| j4work | `IntDoubleConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 3.99× | 4.09× | 4.70× |
| j4work | `IntDoubleConcurrentSkipListMap` | 4.54× | 3.81× | 3.83× | 4.04× | 4.13× | 3.28× |

### containsHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 4.00× | 3.99× | 4.10× | 3.85× | 3.28× | 4.96× |
| JDK | `ConcurrentSkipListMap` | 4.00× | 3.93× | 4.33× | 3.92× | 3.80× | 3.29× |
| j4work | `IntDoubleConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 4.00× | 3.14× | 3.97× |
| j4work | `IntDoubleConcurrentSkipListMap` | 4.88× | 4.06× | 3.58× | 3.93× | 4.04× | 3.27× |

### putNewChurn

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.34× | 0.48× | 0.64× | 1.98× | 2.55× | 5.45× |
| JDK | `ConcurrentSkipListMap` | 0.22× | 0.20× | 0.25× | 0.31× | 0.62× | 1.25× |
| j4work | `IntDoubleConcurrentHashMap` | 0.28× | 0.39× | 0.50× | 1.67× | 2.44× | 4.83× |
| j4work | `IntDoubleConcurrentSkipListMap` | 0.27× | 0.20× | 0.28× | 0.30× | 0.51× | 0.89× |

### mixed90To10

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.04× | 0.27× | 1.17× | 2.53× | 3.60× | 5.36× |
| JDK | `ConcurrentSkipListMap` | 0.22× | 0.57× | 2.09× | 3.53× | 3.91× | 3.00× |
| j4work | `IntDoubleConcurrentHashMap` | 0.04× | 0.37× | 0.83× | 2.18× | 4.05× | 4.57× |
| j4work | `IntDoubleConcurrentSkipListMap` | 0.17× | 0.31× | 1.62× | 3.03× | 4.03× | 3.26× |

## Rows that are absent

`JCTools NonBlockingHashMapLong` is not on this page: JCTools has no int-keyed hash map.

