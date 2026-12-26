# Maps: scaling from one to four threads, long keys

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
| JDK | `ConcurrentHashMap` | 4.01× | 3.99× | 4.00× | 4.13× | 3.76× | 4.69× |
| JDK | `ConcurrentSkipListMap` | 3.92× | 3.97× | 3.78× | 3.63× | 3.81× | 3.22× |
| j4work | `ObjectObjectConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 4.02× | 3.51× | 5.34× |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 4.00× | 4.00× | 4.00× | 4.07× | 3.83× | 5.23× |
| j4work | `ViewlessConcurrentHashMap` | - | - | - | - | - | - |
| j4work | `LongObjectConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 3.57× | 3.54× | 5.88× |
| j4work | `LongObjectConcurrentSkipListMap` | 4.78× | 4.37× | 4.00× | 3.74× | 4.34× | 3.80× |
| JCTools | `NonBlockingHashMap` | 3.98× | 3.98× | 3.98× | 3.89× | 3.92× | 5.10× |
| JCTools | `NonBlockingHashMapLong` | 4.00× | 4.00× | 4.00× | 4.02× | 3.70× | 5.57× |

### containsHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 3.99× | 3.98× | 3.99× | 4.00× | 3.08× | 4.24× |
| JDK | `ConcurrentSkipListMap` | 4.00× | 3.87× | 4.08× | 4.15× | 3.62× | 3.11× |
| j4work | `ObjectObjectConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 3.97× | 2.90× | 4.17× |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 4.00× | 4.00× | 4.00× | 4.01× | 3.34× | 4.19× |
| j4work | `ViewlessConcurrentHashMap` | - | - | - | - | - | - |
| j4work | `LongObjectConcurrentHashMap` | 4.02× | 4.00× | 3.98× | 4.00× | 3.06× | 4.87× |
| j4work | `LongObjectConcurrentSkipListMap` | 4.80× | 4.31× | 3.68× | 3.88× | 4.23× | 3.68× |
| JCTools | `NonBlockingHashMap` | 4.00× | 4.00× | 4.00× | 3.99× | 3.95× | 4.60× |
| JCTools | `NonBlockingHashMapLong` | 4.02× | 4.03× | 4.01× | 4.00× | 3.55× | 4.40× |

### putNewChurn

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.31× | 0.47× | 0.58× | 1.88× | 2.55× | 5.27× |
| JDK | `ConcurrentSkipListMap` | 0.22× | 0.20× | 0.26× | 0.32× | 0.62× | 1.35× |
| j4work | `ObjectObjectConcurrentHashMap` | 0.36× | 0.46× | 0.60× | 1.78× | 2.38× | 5.11× |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 0.35× | 0.43× | 0.67× | 1.89× | 2.36× | 4.71× |
| j4work | `ViewlessConcurrentHashMap` | - | - | - | - | - | - |
| j4work | `LongObjectConcurrentHashMap` | 0.32× | 0.47× | 0.50× | 1.64× | 2.34× | 4.22× |
| j4work | `LongObjectConcurrentSkipListMap` | 0.30× | 0.20× | 0.30× | 0.32× | 0.57× | 0.82× |
| JCTools | `NonBlockingHashMap` | 0.45× | 0.30× | 0.45× | 1.02× | 2.58× | 3.86× |
| JCTools | `NonBlockingHashMapLong` | 0.43× | 0.45× | 0.34× | 0.85× | 2.07× | 3.06× |

### mixed90To10

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.25× | 0.25× | 0.99× | 2.51× | 3.43× | 5.24× |
| JDK | `ConcurrentSkipListMap` | 0.18× | 0.45× | 2.07× | 3.55× | 3.98× | 3.23× |
| j4work | `ObjectObjectConcurrentHashMap` | 0.22× | 0.09× | 0.90× | 2.57× | 3.73× | 5.06× |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 0.23× | 0.08× | 0.94× | 2.69× | 4.00× | 5.28× |
| j4work | `ViewlessConcurrentHashMap` | - | - | - | - | - | - |
| j4work | `LongObjectConcurrentHashMap` | 0.23× | 0.08× | 0.79× | 2.17× | 3.84× | 5.34× |
| j4work | `LongObjectConcurrentSkipListMap` | 0.19× | 0.73× | 2.31× | 3.44× | 4.16× | 3.77× |
| JCTools | `NonBlockingHashMap` | 4.00× | 4.00× | 4.00× | 4.02× | 4.59× | 5.00× |
| JCTools | `NonBlockingHashMapLong` | 4.00× | 4.00× | 4.01× | 3.99× | 3.81× | 5.60× |

