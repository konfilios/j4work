# Sets: scaling from one to four threads, object keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-07, run `time-d782ffaf3952`, read with the space run
`space-4b82e8f1ee48`.

Up: [sets](README.md), [time scorecard](../README.md). Other families: [maps](../maps/README.md). Data:
[time-d782ffaf3952.json](../../../../../data/scorecard/time-d782ffaf3952.json).

How much faster do four threads make a shared structure? **Speedup** is four times the one-thread time divided by the
four-thread time of the same cell: 4 is perfect scaling, 1 is no gain, below 1 is slower in total. Only structures that
document themselves as thread-safe are run at four threads. At ONE and TINY the four threads share one to four keys, a
hot-key case.

### containsHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap.newKeySet()` | 4.03× | 4.02× | 4.35× | 3.94× | 4.07× | 4.37× |
| j4work | `ObjectConcurrentHashSet` | 4.00× | 4.00× | 4.00× | 4.00× | 3.83× | 4.38× |
| JCTools | `NonBlockingHashSet` | 4.00× | 4.00× | 3.83× | 4.01× | 3.59× | 4.18× |

### putNewChurn

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap.newKeySet()` | 1.31× | 0.57× | 0.94× | 1.05× | 2.48× | 4.18× |
| j4work | `ObjectConcurrentHashSet` | 1.40× | 0.33× | 0.66× | 0.96× | 2.40× | 3.81× |
| JCTools | `NonBlockingHashSet` | 0.71× | 0.52× | 0.90× | 1.06× | 2.95× | 4.17× |

### mixed90To10

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap.newKeySet()` | 4.76× | 4.16× | 4.13× | 3.71× | 4.04× | 4.35× |
| j4work | `ObjectConcurrentHashSet` | 4.00× | 4.00× | 4.00× | 3.29× | 4.76× | 4.37× |
| JCTools | `NonBlockingHashSet` | 4.00× | 3.96× | 4.18× | 3.97× | 3.40× | 4.69× |

