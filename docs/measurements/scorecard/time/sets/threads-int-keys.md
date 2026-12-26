# Sets: scaling from one to four threads, int keys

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
| JDK | `ConcurrentHashMap.newKeySet()` | 3.98× | 4.00× | 4.01× | 4.01× | 3.44× | 4.63× |
| JDK | `ConcurrentSkipListSet` | 4.00× | 3.90× | 4.40× | 3.92× | 3.92× | 3.11× |
| j4work | `ObjectConcurrentHashSet` | 4.00× | 4.00× | 4.00× | 4.01× | 3.17× | 3.98× |
| j4work | `IntConcurrentHashSet` | 4.00× | 4.00× | 4.00× | 4.07× | 3.01× | 4.64× |
| j4work | `IntConcurrentSkipListSet` | 4.29× | 4.02× | 3.30× | 4.07× | 4.06× | 3.58× |
| JCTools | `NonBlockingHashSet` | 4.00× | 4.00× | 3.99× | 4.00× | 3.85× | 4.42× |

### putNewChurn

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap.newKeySet()` | 2.06× | 0.47× | 0.52× | 1.90× | 2.50× | 5.41× |
| JDK | `ConcurrentSkipListSet` | 0.61× | 0.20× | 0.26× | 0.33× | 0.60× | 1.30× |
| j4work | `ObjectConcurrentHashSet` | 1.54× | 0.31× | 0.43× | 1.26× | 2.10× | 5.39× |
| j4work | `IntConcurrentHashSet` | 1.51× | 0.39× | 0.62× | 1.47× | 2.37× | 2.92× |
| j4work | `IntConcurrentSkipListSet` | 0.74× | 0.16× | 0.20× | 0.24× | 0.44× | 0.56× |
| JCTools | `NonBlockingHashSet` | 0.76× | 0.31× | 0.46× | 1.04× | 2.30× | 3.17× |

### mixed90To10

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap.newKeySet()` | 3.94× | 3.97× | 4.01× | 4.03× | 3.58× | 4.60× |
| JDK | `ConcurrentSkipListSet` | 4.02× | 3.99× | 4.58× | 3.99× | 3.94× | 3.25× |
| j4work | `ObjectConcurrentHashSet` | 4.00× | 4.02× | 4.00× | 3.89× | 3.87× | 4.56× |
| j4work | `IntConcurrentHashSet` | 4.00× | 4.00× | 3.99× | 4.00× | 2.96× | 5.22× |
| j4work | `IntConcurrentSkipListSet` | 4.58× | 4.00× | 3.82× | 3.75× | 4.08× | 3.51× |
| JCTools | `NonBlockingHashSet` | 4.00× | 3.99× | 4.00× | 3.95× | 3.98× | 4.51× |

