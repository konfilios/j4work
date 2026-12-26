# Sets: scaling from one to four threads, object keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [sets](README.md), [time scorecard](../README.md). Other families: [maps](../maps/README.md). Data:
[time-5de3cc3283b2.json](../../../../../data/scorecard/time-5de3cc3283b2.json).

How much faster do four threads make a shared structure? **Speedup** is four times the one-thread time divided by the
four-thread time of the same cell: 4 is perfect scaling, 1 is no gain, below 1 is slower in total. Only structures that
document themselves as thread-safe are run at four threads. At ONE and TINY the four threads share one to four keys, a
hot-key case.

### containsHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap.newKeySet()` | 4.03× | 4.02× | 4.35× | 3.94× | 4.07× | 4.37× |
| JDK | `ConcurrentSkipListSet` | 3.99× | 4.14× | 4.04× | 4.03× | 3.77× | 3.46× |
| j4work | `ObjectConcurrentHashSet` | 4.00× | 4.00× | 4.00× | 4.00× | 3.83× | 4.38× |
| JCTools | `NonBlockingHashSet` | 4.00× | 4.00× | 3.83× | 4.01× | 3.59× | 4.18× |

### putNewChurn

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap.newKeySet()` | 1.31× | 0.57× | 0.94× | 1.05× | 2.48× | 4.18× |
| JDK | `ConcurrentSkipListSet` | 0.69× | 0.29× | 0.45× | 0.59× | 1.18× | 1.70× |
| j4work | `ObjectConcurrentHashSet` | 1.40× | 0.33× | 0.66× | 0.96× | 2.40× | 3.81× |
| JCTools | `NonBlockingHashSet` | 0.71× | 0.52× | 0.90× | 1.06× | 2.95× | 4.17× |

### mixed90To10

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap.newKeySet()` | 4.76× | 4.16× | 4.13× | 3.71× | 4.04× | 4.35× |
| JDK | `ConcurrentSkipListSet` | 4.00× | 3.91× | 4.31× | 4.01× | 3.74× | 3.34× |
| j4work | `ObjectConcurrentHashSet` | 4.00× | 4.00× | 4.00× | 3.29× | 4.76× | 4.37× |
| JCTools | `NonBlockingHashSet` | 4.00× | 3.96× | 4.18× | 3.97× | 3.40× | 4.69× |

