# Maps: scaling from one to four threads, int keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

How much faster do four threads make a shared structure? **Speedup** is four times the one-thread time divided by the
four-thread time of the same cell: 4 is perfect scaling, 1 is no gain, below 1 is slower in total. Only structures that
document themselves as thread-safe are run at four threads. At ONE and TINY the four threads share one to four keys, a
hot-key case.

### getHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 3.95× | 3.95× | 3.98× | 4.02× | 3.84× | 4.90× |
| JDK | `ConcurrentSkipListMap` | 3.99× | 4.09× | 4.82× | 4.33× | 3.97× | 3.22× |
| j4work | `ObjectObjectConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 4.11× | 4.21× | 5.54× |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 4.00× | 4.00× | 4.00× | 4.03× | 4.11× | 5.57× |
| j4work | `ViewlessConcurrentHashMap` | - | - | - | - | - | - |
| j4work | `IntObjectConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 3.99× | 3.69× | 5.40× |
| j4work | `IntObjectConcurrentSkipListMap` | 4.38× | 3.71× | 3.65× | 3.77× | 4.27× | 3.77× |
| JCTools | `NonBlockingHashMap` | 4.00× | 4.00× | 4.00× | 3.99× | 4.22× | 4.60× |

### containsHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 4.03× | 4.01× | 4.04× | 3.75× | 3.05× | 4.62× |
| JDK | `ConcurrentSkipListMap` | 4.00× | 4.10× | 4.21× | 3.84× | 3.99× | 3.17× |
| j4work | `ObjectObjectConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 4.01× | 3.57× | 4.10× |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 4.00× | 4.00× | 4.00× | 4.00× | 4.15× | 4.37× |
| j4work | `ViewlessConcurrentHashMap` | - | - | - | - | - | - |
| j4work | `IntObjectConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 4.00× | 3.03× | 4.26× |
| j4work | `IntObjectConcurrentSkipListMap` | 4.35× | 3.57× | 3.68× | 3.90× | 4.12× | 3.63× |
| JCTools | `NonBlockingHashMap` | 4.00× | 4.00× | 4.00× | 4.00× | 3.61× | 4.29× |

### putNewChurn

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.34× | 0.45× | 0.68× | 1.82× | 2.39× | 5.75× |
| JDK | `ConcurrentSkipListMap` | 0.22× | 0.20× | 0.25× | 0.31× | 0.60× | 1.29× |
| j4work | `ObjectObjectConcurrentHashMap` | 0.36× | 0.43× | 0.58× | 1.83× | 2.27× | 5.01× |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 0.35× | 0.50× | 0.59× | 1.89× | 2.19× | 5.04× |
| j4work | `ViewlessConcurrentHashMap` | - | - | - | - | - | - |
| j4work | `IntObjectConcurrentHashMap` | 0.35× | 0.46× | 0.53× | 1.77× | 2.25× | 2.92× |
| j4work | `IntObjectConcurrentSkipListMap` | 0.28× | 0.21× | 0.30× | 0.34× | 0.50× | 0.77× |
| JCTools | `NonBlockingHashMap` | 0.45× | 0.34× | 0.44× | 1.01× | 2.63× | 3.70× |

### mixed90To10

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.24× | 0.25× | 0.90× | 2.33× | 3.39× | 5.35× |
| JDK | `ConcurrentSkipListMap` | 0.22× | 0.44× | 2.52× | 3.64× | 3.85× | 3.20× |
| j4work | `ObjectObjectConcurrentHashMap` | 0.22× | 0.09× | 0.87× | 2.40× | 3.46× | 5.32× |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 0.22× | 0.06× | 0.87× | 2.41× | 3.29× | 5.40× |
| j4work | `ViewlessConcurrentHashMap` | - | - | - | - | - | - |
| j4work | `IntObjectConcurrentHashMap` | 0.04× | 0.16× | 0.72× | 2.16× | 3.35× | 5.03× |
| j4work | `IntObjectConcurrentSkipListMap` | 0.20× | 0.67× | 2.23× | 3.27× | 4.05× | 3.70× |
| JCTools | `NonBlockingHashMap` | 4.00× | 4.00× | 4.00× | 3.98× | 4.32× | 4.95× |

