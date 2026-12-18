# Maps: scaling from one to four threads, long keys, double values

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-07, run `time-d782ffaf3952`, read with the space run
`space-4b82e8f1ee48`.

Up: [maps](README.md), [time scorecard](../README.md). Other families: [sets](../sets/README.md). Data:
[time-d782ffaf3952.json](../../../../../data/scorecard/time-d782ffaf3952.json).

The values are the same for every row: double values, boxed by the generic rows. The generic alternative is
`JDK ConcurrentHashMap` over boxed keys and values.

How much faster do four threads make a shared structure? **Speedup** is four times the one-thread time divided by the
four-thread time of the same cell: 4 is perfect scaling, 1 is no gain, below 1 is slower in total. Only structures that
document themselves as thread-safe are run at four threads. At ONE and TINY the four threads share one to four keys, a
hot-key case.

### getHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 4.10× | 4.45× | 4.87× |
| j4work | `LongDoubleConcurrentHashMap` | 4.00× | 4.00× | 4.00× | 4.04× | 4.08× | 5.46× |

### containsHit

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 3.99× | 4.00× | 4.00× | 3.86× | 3.87× | 4.64× |
| j4work | `LongDoubleConcurrentHashMap` | 4.00× | 4.02× | 4.00× | 4.00× | 3.27× | 4.42× |

### putNewChurn

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.31× | 0.49× | 0.71× | 1.86× | 2.47× | 4.58× |
| j4work | `LongDoubleConcurrentHashMap` | 0.31× | 0.38× | 0.63× | 1.51× | 2.38× | 5.59× |

### mixed90To10

| implementation | class | ONE | TINY | SMALL | MEDIUM | LARGE | HUGE |
|---|---|--:|--:|--:|--:|--:|--:|
| JDK | `ConcurrentHashMap` | 0.04× | 0.29× | 1.21× | 2.83× | 3.56× | 4.75× |
| j4work | `LongDoubleConcurrentHashMap` | 0.01× | 0.15× | 0.90× | 2.25× | 3.62× | 5.48× |

