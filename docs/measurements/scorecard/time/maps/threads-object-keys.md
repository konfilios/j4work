# Maps: scaling from one to four threads, object keys

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-07, run `time-d782ffaf3952`, read with the space run
`space-4b82e8f1ee48`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-d782ffaf3952.json](../../../../../data/scorecard/time-d782ffaf3952.json).

How much faster do four threads make a shared structure? **Speedup** is four times the one-thread time divided by the
four-thread time of the same cell: 4 is perfect scaling, 1 is no gain, below 1 is slower in total. Only structures that
document themselves as thread-safe are run at four threads. At ONE and TINY the four threads share one to four keys, a
hot-key case.

### getHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 3.97× | 3.96× | 3.96× | 3.65× | 3.76× | 4.61× |
| JDK | `ConcurrentSkipListMap` | 3.92× | 3.93× | 3.75× | 4.05× | 3.74× | 3.40× |
| j4work | `ObjectObjectConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 3.59× | 4.17× | 4.93× |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 4.00× | 4.00× | 4.00× | 4.20× | 3.98× | 4.77× |
| j4work | `ViewlessConcurrentHashMap` | - | - | - | - | - | - |
| JCTools | `NonBlockingHashMap` | 4.00× | 4.12× | 4.00× | 4.13× | 3.46× | 4.62× |
| Scala | `TrieMap` | 4.01× | 4.00× | 4.11× | 3.51× | 4.72× | 4.39× |

### containsHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 3.90× | 3.97× | 3.87× | 3.85× | 3.85× | 4.14× |
| JDK | `ConcurrentSkipListMap` | 4.00× | 4.07× | 4.10× | 4.04× | 3.75× | 3.46× |
| j4work | `ObjectObjectConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 4.02× | 4.09× | 4.09× |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 4.00× | 4.00× | 3.99× | 4.03× | 3.31× | 4.38× |
| j4work | `ViewlessConcurrentHashMap` | - | - | - | - | - | - |
| JCTools | `NonBlockingHashMap` | 4.00× | 4.00× | 3.99× | 4.06× | 3.03× | 4.20× |
| Scala | `TrieMap` | 3.99× | 4.00× | 3.98× | 3.77× | 3.85× | 3.60× |

### putNewChurn

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.37× | 0.48× | 0.81× | 1.05× | 2.33× | 4.16× |
| JDK | `ConcurrentSkipListMap` | 0.27× | 0.28× | 0.47× | 0.59× | 1.12× | 1.65× |
| j4work | `ObjectObjectConcurrentHashMap` | 0.33× | 0.48× | 0.85× | 1.12× | 2.50× | 3.74× |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 0.34× | 0.46× | 0.80× | 1.13× | 2.33× | 3.88× |
| j4work | `ViewlessConcurrentHashMap` | - | - | - | - | - | - |
| JCTools | `NonBlockingHashMap` | 0.43× | 0.46× | 0.82× | 0.99× | 4.05× | 2.84× |
| Scala | `TrieMap` | 0.16× | 0.12× | 0.16× | 2.17× | 3.45× | 3.72× |

### mixed90To10

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.25× | 0.26× | 0.98× | 2.51× | 4.52× | 4.97× |
| JDK | `ConcurrentSkipListMap` | 0.25× | 0.94× | 3.35× | 3.87× | 3.58× | 3.42× |
| j4work | `ObjectObjectConcurrentHashMap` | 0.16× | 0.38× | 0.92× | 2.73× | 4.32× | 4.68× |
| j4work | `ObjectObjectConcurrentHashMap(SMALL)` | 0.22× | 0.15× | 0.86× | 2.89× | 3.80× | 4.77× |
| j4work | `ViewlessConcurrentHashMap` | - | - | - | - | - | - |
| JCTools | `NonBlockingHashMap` | 3.99× | 4.00× | 4.00× | 4.13× | 3.12× | 4.43× |
| Scala | `TrieMap` | 0.12× | 0.20× | 0.63× | 2.53× | 3.65× | 4.44× |

