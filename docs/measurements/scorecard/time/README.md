# Time scorecard

Measured with JMH and a tail recorder on a quiet host (8 processors, 7.90 GB of memory, JDK 21.0.13.1; 8 processors,
7.90 GB of memory, JDK 21.0.13) from 2026-11-18 to 2026-12-25, run `time-5de3cc3283b2`, read with the space run
`space-c9db66c731cd`.

Up: [scorecard](../README.md).

The segments of this run were measured from more than one build, and the pairs of runs whose difference in the code that
can move a time was reviewed are recorded in the run file
[time-5de3cc3283b2.json](../../../../data/scorecard/time-5de3cc3283b2.json).

The time per operation of the structures of the [evaluation framework](../README.md), across
[size classes](../size-classes.md), with thread scaling, tail latency and radar charts that put them beside their bytes
and what they give back. Every number is rendered from
[time-5de3cc3283b2.json](../../../../data/scorecard/time-5de3cc3283b2.json) (merged from the raw segment files of the
run) and the space run [space-c9db66c731cd.json](../../../../data/scorecard/space-c9db66c731cd.json); none is typed by
hand.

## The families

- [Maps](maps/README.md)
- [Sets](sets/README.md)

## How to read it

- A time is the **average time of one operation** on a container that holds the size class's entries, from JMH on the
  quiet host, two forks per cell, dependent chain (the next key depends on the previous result), keys from pre-computed
  arrays and no random generator in the measured path. Mutating operations leave the container as they found it: an
  insert and remove pair, a replacement by an equal value; the pair is one score, never split into two numbers. A build
  or a walk is the time of the whole build or walk, shown per entry.
- The dotted grey line on a scaling chart is the **floor of the harness**: the same loop without a container call. Read
  a time against it.
- **Log axes** are used in exactly three places: the size axis and the time axis of a scaling chart and the radius of a
  radar chart, and each page says so next to the chart.
- Rows named with a size class suffix are the policy variants of the space scorecard; the primitive-keyed structures are
  driven with primitives, the generic ones with boxed keys.
- Structures that are not thread-safe run at one thread only; a thread-safe structure is also run at four.
- A row that no segment of the run measured has no place on the pages: it is in no table, no chart and no sentence, and
  the data file keeps its cells, each marked not run. A row with one measured cell is shown, and its cells that were not
  run are shown as gaps.
- This scorecard does not cover: first insertion, collision degradation, bulk operations, copy cost and the dependence
  on key cost (dimensions B14 and B16 to B19), and the extended operations (remove and re-add, `putIfAbsent`, `merge`,
  `replace`, entry and value iteration, clear and refill).

## The segments of the run

| segment | date | JDK | cpus | memory | run | heap and collector | own threads | load before | load after | highest load | assessed |
|---|---|---|--:|--:|---|---|--:|--:|--:|--:|---|
| maps-int-double-lookup-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.67 | 1.3 | 1.84 | yes |
| maps-int-double-lookup-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T200829Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.44 | 1.21 | 1.8 | yes |
| maps-int-double-lookup-t4 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.93 | 3.9 | 4.28 | yes |
| maps-int-double-lookup-t4 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T202126Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.9 | 3.94 | 4.76 | yes |
| maps-int-double-structure-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.93 | 1.07 | 2.09 | yes |
| maps-int-double-structure-t1 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T023729Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.6 | 1.22 | 1.65 | yes |
| maps-int-double-tail-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.79 | 1.87 | 2.13 | yes |
| maps-int-double-tail-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T210839Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.99 | 1.09 | 1.15 | yes |
| maps-int-double-update-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.81 | 1.19 | 2.22 | yes |
| maps-int-double-update-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T203010Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.99 | 1.12 | 1.7 | yes |
| maps-int-double-update-t4 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.85 | 3.89 | 4.46 | yes |
| maps-int-double-update-t4 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T204711Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.86 | 3.59 | 4.39 | yes |
| maps-int-int-lookup-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.41 | 1.92 | 2.0 | yes |
| maps-int-int-lookup-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T180138Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.91 | 1.21 | 2.26 | yes |
| maps-int-int-lookup-t4 | 2026-12-02 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.95 | 4.07 | 4.47 | yes |
| maps-int-int-lookup-t4 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T181339Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.95 | 3.6 | 4.36 | yes |
| maps-int-int-structure-t1 | 2026-12-02 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.99 | 1.44 | 1.97 | yes |
| maps-int-int-structure-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T184758Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.94 | 1.62 | 1.8 | yes |
| maps-int-int-tail-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.28 | 1.45 | 1.45 | yes |
| maps-int-int-tail-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T190053Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.83 | 1.34 | 1.66 | yes |
| maps-int-int-update-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.73 | 1.43 | 2.05 | yes |
| maps-int-int-update-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T182221Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.97 | 1.37 | 1.84 | yes |
| maps-int-int-update-t4 | 2026-12-02 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.79 | 3.78 | 4.18 | yes |
| maps-int-int-update-t4 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T183917Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.77 | 3.52 | 4.06 | yes |
| maps-int-long-lookup-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.83 | 1.78 | 2.16 | yes |
| maps-int-long-lookup-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T190421Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.61 | 1.41 | 1.62 | yes |
| maps-int-long-lookup-t4 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.97 | 4.23 | 4.23 | yes |
| maps-int-long-lookup-t4 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T191713Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.58 | 4.04 | 4.63 | yes |
| maps-int-long-structure-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.93 | 1.35 | 2.07 | yes |
| maps-int-long-structure-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T195155Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.95 | 1.07 | 2.03 | yes |
| maps-int-long-tail-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.76 | 1.76 | 2.03 | yes |
| maps-int-long-tail-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T200457Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.5 | 1.1 | 1.1 | yes |
| maps-int-long-update-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.94 | 1.37 | 1.99 | yes |
| maps-int-long-update-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T192603Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.96 | 1.82 | 1.88 | yes |
| maps-int-long-update-t4 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.51 | 3.98 | 4.88 | yes |
| maps-int-long-update-t4 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T194308Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.79 | 3.62 | 4.05 | yes |
| maps-int-lookup-t1 | 2026-11-18 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 1.01 | 1.12 | 2.5 | no |
| maps-int-lookup-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T165244Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.62 | 1.11 | 1.76 | yes |
| maps-int-lookup-t4 | 2026-11-18 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 1.25 | 3.78 | 5.15 | no |
| maps-int-lookup-t4 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T165924Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.45 | 3.38 | 3.79 | yes |
| maps-int-structure-t1 | 2026-11-18 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 3.19 | 1.26 | 3.1 | no |
| maps-int-structure-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T171741Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.96 | 1.11 | 1.7 | yes |
| maps-int-tail-t1 | 2026-11-18 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 1.72 | 2.42 | 2.86 | no |
| maps-int-tail-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T172521Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.64 | 1.18 | 1.23 | yes |
| maps-int-update-t1 | 2026-11-18 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 1.25 | 1.69 | 2.19 | no |
| maps-int-update-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T170406Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.93 | 1.45 | 2.15 | yes |
| maps-int-update-t4 | 2026-11-18 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.53 | 4.01 | 4.91 | yes |
| maps-int-update-t4 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T171308Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.68 | 3.5 | 3.94 | yes |
| maps-long-double-lookup-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.62 | 1.33 | 2.19 | yes |
| maps-long-double-lookup-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T231955Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.85 | 1.23 | 1.73 | yes |
| maps-long-double-lookup-t4 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.95 | 4.12 | 4.38 | yes |
| maps-long-double-lookup-t4 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T233235Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 1.0 | 3.32 | 4.12 | yes |
| maps-long-double-structure-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 1.0 | 1.07 | 2.12 | yes |
| maps-long-double-structure-t1 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T000618Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 1.0 | 1.46 | 1.91 | yes |
| maps-long-double-tail-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.67 | 2.38 | 2.49 | yes |
| maps-long-double-tail-t1 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T001956Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.71 | 1.01 | 1.09 | yes |
| maps-long-double-update-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 1.0 | 1.17 | 2.09 | yes |
| maps-long-double-update-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T234106Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.95 | 1.32 | 1.81 | yes |
| maps-long-double-update-t4 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.79 | 3.49 | 4.17 | yes |
| maps-long-double-update-t4 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T235749Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.97 | 3.94 | 4.33 | yes |
| maps-long-int-lookup-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.54 | 1.08 | 1.99 | yes |
| maps-long-int-lookup-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T211203Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.78 | 1.18 | 1.53 | yes |
| maps-long-int-lookup-t4 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.84 | 3.65 | 4.57 | yes |
| maps-long-int-lookup-t4 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T212445Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.58 | 4.03 | 4.62 | yes |
| maps-long-int-structure-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 1.0 | 1.07 | 2.02 | yes |
| maps-long-int-structure-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T215930Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.99 | 2.17 | 2.17 | yes |
| maps-long-int-tail-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.48 | 2.17 | 2.3 | yes |
| maps-long-int-tail-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T221207Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.97 | 1.23 | 1.38 | yes |
| maps-long-int-update-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.96 | 1.13 | 2.04 | yes |
| maps-long-int-update-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T213315Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.96 | 1.67 | 1.81 | yes |
| maps-long-int-update-t4 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.66 | 3.8 | 4.37 | yes |
| maps-long-int-update-t4 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T215100Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.61 | 3.41 | 4.27 | yes |
| maps-long-long-lookup-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.91 | 1.57 | 1.65 | yes |
| maps-long-long-lookup-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T221528Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.95 | 1.23 | 1.78 | yes |
| maps-long-long-lookup-t4 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.93 | 3.62 | 4.54 | yes |
| maps-long-long-lookup-t4 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T222804Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.99 | 3.31 | 4.29 | yes |
| maps-long-long-structure-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.99 | 1.89 | 2.32 | yes |
| maps-long-long-structure-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T230249Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.98 | 1.12 | 1.81 | yes |
| maps-long-long-tail-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.93 | 2.32 | 2.32 | yes |
| maps-long-long-tail-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T231631Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.37 | 1.66 | 1.92 | yes |
| maps-long-long-update-t1 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.95 | 1.23 | 2.07 | yes |
| maps-long-long-update-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T223634Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 1.0 | 1.65 | 1.94 | yes |
| maps-long-long-update-t4 | 2026-12-03 | 21.0.13.1 | 8 | 7.90 GB | 20261203-primitive-values | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.82 | 3.9 | 3.9 | yes |
| maps-long-long-update-t4 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T225419Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.69 | 3.79 | 4.47 | yes |
| maps-long-lookup-t1 | 2026-12-07 | 21.0.13.1 | 8 | 7.90 GB | 20261207T181617Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.9 | 1.21 | 1.99 | yes |
| maps-long-lookup-t1 (240 cells superseded by a later file) | 2026-11-18 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 1.22 | 1.05 | 2.6 | no |
| maps-long-lookup-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T172651Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.92 | 1.32 | 1.82 | yes |
| maps-long-lookup-t4 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 1.01 | 4.24 | 4.58 | no |
| maps-long-lookup-t4 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T173333Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.75 | 3.73 | 3.73 | yes |
| maps-long-structure-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 2.72 | 1.05 | 2.23 | no |
| maps-long-structure-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T175229Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.95 | 1.08 | 1.67 | yes |
| maps-long-tail-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.79 | 1.96 | 1.97 | yes |
| maps-long-tail-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T180009Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.58 | 1.06 | 1.17 | yes |
| maps-long-update-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 2.71 | 1.52 | 2.85 | no |
| maps-long-update-t1 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T173810Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.96 | 1.11 | 1.79 | yes |
| maps-long-update-t4 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.51 | 4.02 | 4.56 | yes |
| maps-long-update-t4 | 2026-12-24 | 21.0.13.1 | 8 | 7.90 GB | 20261224T174758Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.35 | 3.49 | 3.8 | yes |
| maps-object-lookup-t1 (18 cells superseded by a later file) | 2026-11-18 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.42 | 1.21 | 1.88 | yes |
| maps-object-lookup-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261119-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.18 | 1.56 | 1.65 | yes |
| maps-object-lookup-t4 (12 cells superseded by a later file) | 2026-11-18 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 1.85 | 3.93 | 4.71 | no |
| maps-object-lookup-t4 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261119-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 1.47 | 4.35 | 4.68 | no |
| maps-object-structure-t1 (30 cells superseded by a later file) | 2026-11-18 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 2.94 | 1.06 | 2.83 | no |
| maps-object-structure-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261119-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.83 | 1.06 | 1.75 | yes |
| maps-object-tail-t1 (7 cells superseded by a later file) | 2026-11-18 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 1.08 | 1.46 | 2.46 | no |
| maps-object-tail-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261119-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 5 | 0.82 | 3.63 | 3.63 | yes |
| maps-object-update-t1 (24 cells superseded by a later file) | 2026-11-18 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.6 | 1.43 | 2.01 | yes |
| maps-object-update-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261119-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 1.85 | 1.29 | 2.05 | no |
| maps-object-update-t4 (12 cells superseded by a later file) | 2026-11-18 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.45 | 3.94 | 4.6 | yes |
| maps-object-update-t4 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261119-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.64 | 3.97 | 4.18 | yes |
| sets-int-lookup-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.35 | 1.08 | 1.81 | yes |
| sets-int-lookup-t1 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T005401Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.59 | 1.67 | 1.72 | yes |
| sets-int-lookup-t4 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.45 | 4.39 | 4.89 | yes |
| sets-int-lookup-t4 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T010234Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.93 | 3.41 | 3.59 | yes |
| sets-int-structure-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 1.29 | 1.55 | 2.13 | no |
| sets-int-structure-t1 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T025021Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.67 | 1.13 | 1.89 | yes |
| sets-int-tail-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 1.1 | 2.64 | 2.76 | no |
| sets-int-tail-t1 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T014149Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.9 | 1.93 | 2.2 | yes |
| sets-int-update-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 2.14 | 1.16 | 2.23 | no |
| sets-int-update-t1 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T010659Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.95 | 1.28 | 1.77 | yes |
| sets-int-update-t4 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 1.38 | 4.06 | 4.84 | no |
| sets-int-update-t4 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T012039Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.83 | 3.8 | 4.47 | yes |
| sets-long-lookup-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 1.31 | 1.21 | 2.14 | no |
| sets-long-lookup-t1 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T014512Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.92 | 1.18 | 1.61 | yes |
| sets-long-lookup-t4 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.44 | 4.22 | 4.42 | yes |
| sets-long-lookup-t4 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T015343Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.51 | 3.54 | 3.67 | yes |
| sets-long-structure-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.92 | 1.65 | 2.08 | yes |
| sets-long-structure-t1 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T022016Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.95 | 1.11 | 1.6 | yes |
| sets-long-tail-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 1.21 | 2.53 | 2.72 | no |
| sets-long-tail-t1 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T023355Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.38 | 1.26 | 1.69 | yes |
| sets-long-update-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 2.4 | 1.44 | 2.11 | no |
| sets-long-update-t1 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T015808Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.95 | 1.29 | 1.74 | yes |
| sets-long-update-t4 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.64 | 3.73 | 4.44 | yes |
| sets-long-update-t4 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T021146Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.73 | 3.83 | 4.42 | yes |
| sets-object-lookup-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 2.01 | 1.76 | 2.07 | no |
| sets-object-lookup-t1 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T002320Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.55 | 1.18 | 1.62 | yes |
| sets-object-lookup-t4 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.76 | 3.87 | 4.35 | yes |
| sets-object-lookup-t4 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T002745Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.93 | 3.25 | 3.25 | yes |
| sets-object-structure-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 2.07 | 1.56 | 2.0 | no |
| sets-object-structure-t1 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T004255Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.95 | 1.02 | 1.4 | yes |
| sets-object-tail-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.74 | 1.15 | 2.0 | yes |
| sets-object-tail-t1 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T005032Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.58 | 1.0 | 1.0 | yes |
| sets-object-update-t1 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 1.45 | 2.0 | 2.0 | no |
| sets-object-update-t1 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T003004Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.99 | 1.36 | 1.6 | yes |
| sets-object-update-t4 | 2026-11-19 | 21.0.13 | 8 | 7.90 GB | 20261118-core | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.77 | 4.1 | 4.3 | yes |
| sets-object-update-t4 | 2026-12-25 | 21.0.13.1 | 8 | 7.90 GB | 20261225T003833Z | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.54 | 3.13 | 3.62 | yes |

A segment shown with cells "superseded by a later file" holds them in its raw file, but a later file of the same segment
measured those rows again, with every cell of them, and the page uses that file's cells; the counts of the segment leave
them out. A segment all of whose cells are superseded was measured again as a whole: the later run of the segment
answers for all of it, also for a row that the earlier file has and the later one does not, and the earlier file is kept
as it was recorded.

A segment is assessed when the one-minute load before it is at most 1.0 and its highest load and its load after are at
most its own threads plus 1.5, where the own threads are the most that run at once for a cell of the segment file, so
that a tail scenario counts its untimed writers and its snapshotter as well, and a load before above 1.0 makes the
segment not assessed even though it can be the previous segment's own decaying load, which the recorded readings cannot
tell apart from another program. The numbers of a segment that is **not assessed** are a smoke test and not evidence
(the [benchmark method](../../method.md)). Not assessed: maps-int-lookup-t1, maps-int-lookup-t4, maps-int-structure-t1,
maps-int-tail-t1, maps-int-update-t1, maps-long-lookup-t4, maps-long-structure-t1, maps-long-update-t1,
maps-object-lookup-t4, maps-object-lookup-t4, maps-object-structure-t1, maps-object-tail-t1, maps-object-update-t1,
sets-int-structure-t1, sets-int-tail-t1, sets-int-update-t1, sets-int-update-t4, sets-long-lookup-t1, sets-long-tail-t1,
sets-long-update-t1, sets-object-lookup-t1, sets-object-structure-t1, sets-object-update-t1.
