# Sets: scaling from one to four threads, long keys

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
| JDK | `ConcurrentHashMap.newKeySet()` | 3.99× | 3.98× | 3.96× | 3.97× | 3.65× | 4.38× |
| JDK | `ConcurrentSkipListSet` | 4.00× | 3.96× | 3.97× | 3.93× | 3.85× | 3.18× |
| j4work | `ObjectConcurrentHashSet` | 4.00× | 4.00× | 4.00× | 4.01× | 3.41× | 3.92× |
| j4work | `LongConcurrentHashSet` | 4.02× | 4.00× | 4.00× | 4.00× | 2.94× | 4.89× |
| j4work | `LongConcurrentSkipListSet` | 4.64× | 4.12× | 3.62× | 4.23× | 4.19× | 3.52× |
| JCTools | `NonBlockingHashSet` | 4.00× | 4.00× | 4.00× | 4.00× | 4.38× | 4.62× |

### putNewChurn

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap.newKeySet()` | 1.94× | 0.45× | 0.70× | 1.79× | 2.42× | 5.02× |
| JDK | `ConcurrentSkipListSet` | 0.58× | 0.20× | 0.27× | 0.32× | 0.60× | 1.33× |
| j4work | `ObjectConcurrentHashSet` | 1.27× | 0.35× | 0.42× | 1.30× | 2.18× | 4.76× |
| j4work | `LongConcurrentHashSet` | 1.71× | 0.38× | 0.50× | 1.59× | 2.13× | 3.49× |
| j4work | `LongConcurrentSkipListSet` | 0.71× | 0.15× | 0.21× | 0.24× | 0.41× | 0.67× |
| JCTools | `NonBlockingHashSet` | 1.07× | 0.31× | 0.47× | 1.54× | 2.66× | 4.01× |

### mixed90To10

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap.newKeySet()` | 3.93× | 3.99× | 3.99× | 3.97× | 3.70× | 4.38× |
| JDK | `ConcurrentSkipListSet` | 3.99× | 3.99× | 3.96× | 4.00× | 3.92× | 3.22× |
| j4work | `ObjectConcurrentHashSet` | 4.00× | 3.93× | 3.99× | 4.08× | 3.63× | 4.41× |
| j4work | `LongConcurrentHashSet` | 4.00× | 4.02× | 4.01× | 3.99× | 4.06× | 4.95× |
| j4work | `LongConcurrentSkipListSet` | 4.28× | 3.67× | 3.69× | 4.06× | 4.16× | 3.62× |
| JCTools | `NonBlockingHashSet` | 4.00× | 4.01× | 4.00× | 3.96× | 4.03× | 4.72× |

