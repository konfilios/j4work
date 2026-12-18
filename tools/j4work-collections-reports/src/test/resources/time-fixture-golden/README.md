# Time scorecard

INVENTED TEST DATA, NOT A MEASUREMENT: run `time-6be8a3200da6`, read with the space run `space-4b82e8f1ee48`.

Up: [scorecard](../README.md).

The time per operation of the structures of the [evaluation framework](../README.md), across
[size classes](../size-classes.md), with thread scaling, tail latency and radar charts that put them beside their bytes
and what they give back. Every number is rendered from [time-fixture.json](../../../../data/scorecard/time-fixture.json)
(merged from the raw segment files of the run) and the space run
[space-4b82e8f1ee48.json](../../../../data/scorecard/space-4b82e8f1ee48.json); none is typed by hand.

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

| segment | date | JDK | cpus | memory | commit | heap and collector | own threads | load before | load after | highest load | assessed |
|---|---|---|--:|--:|---|---|--:|--:|--:|--:|---|
| maps-int-int-lookup-t1 | 2000-01-01 | 21.0.0 | 8 | 7.90 GB | fixture | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.4 | 0.5 | 1.2 | yes |
| maps-int-int-lookup-t4 | 2000-01-01 | 21.0.0 | 8 | 7.90 GB | fixture | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.4 | 0.5 | 1.2 | yes |
| maps-int-int-structure-t1 | 2000-01-01 | 21.0.0 | 8 | 7.90 GB | fixture | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.4 | 0.5 | 1.2 | yes |
| maps-int-int-tail-t1 | 2000-01-01 | 21.0.0 | 8 | 7.90 GB | fixture | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.4 | 0.5 | 1.2 | yes |
| maps-int-int-update-t1 | 2000-01-01 | 21.0.0 | 8 | 7.90 GB | fixture | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.4 | 0.5 | 1.2 | yes |
| maps-int-int-update-t4 | 2000-01-01 | 21.0.0 | 8 | 7.90 GB | fixture | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.4 | 0.5 | 1.2 | yes |
| maps-object-lookup-t1 | 2000-01-01 | 21.0.0 | 8 | 7.90 GB | fixture | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.4 | 0.5 | 1.2 | yes |
| maps-object-lookup-t4 | 2000-01-01 | 21.0.0 | 8 | 7.90 GB | fixture | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.4 | 0.5 | 1.2 | yes |
| maps-object-structure-t1 | 2000-01-01 | 21.0.0 | 8 | 7.90 GB | fixture | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.4 | 0.5 | 3.4 | no |
| maps-object-tail-t1 | 2000-01-01 | 21.0.0 | 8 | 7.90 GB | fixture | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 5 | 0.4 | 0.5 | 1.2 | yes |
| maps-object-update-t1 | 2000-01-01 | 21.0.0 | 8 | 7.90 GB | fixture | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.4 | 0.5 | 1.2 | yes |
| maps-object-update-t4 | 2000-01-01 | 21.0.0 | 8 | 7.90 GB | fixture | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.4 | 0.5 | 1.2 | yes |
| sets-object-lookup-t1 | 2000-01-01 | 21.0.0 | 8 | 7.90 GB | fixture | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.4 | 0.5 | 1.2 | yes |
| sets-object-lookup-t4 | 2000-01-01 | 21.0.0 | 8 | 7.90 GB | fixture | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.4 | 0.5 | 1.2 | yes |
| sets-object-structure-t1 | 2000-01-01 | 21.0.0 | 8 | 7.90 GB | fixture | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.4 | 0.5 | 1.2 | yes |
| sets-object-tail-t1 | 2000-01-01 | 21.0.0 | 8 | 7.90 GB | fixture | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.4 | 0.5 | 1.2 | yes |
| sets-object-update-t1 | 2000-01-01 | 21.0.0 | 8 | 7.90 GB | fixture | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 1 | 0.4 | 0.5 | 1.2 | yes |
| sets-object-update-t4 | 2000-01-01 | 21.0.0 | 8 | 7.90 GB | fixture | -Xms3g -Xmx3g -XX:+UseG1GC -XX:+AlwaysPreTouch | 4 | 0.4 | 0.5 | 1.2 | yes |

A segment is assessed when the one-minute load before it is at most 1.0 and its highest load and its load after are at
most its own threads plus 1.5, where the own threads are the most that run at once for a cell of the segment file, so
that a tail scenario counts its untimed writers and its snapshotter as well, and a load before above 1.0 makes the
segment not assessed even though it can be the previous segment's own decaying load, which the recorded readings cannot
tell apart from another program. The numbers of a segment that is **not assessed** are a smoke test and not evidence
(the [benchmark method](../../method.md)). Not assessed: maps-object-structure-t1.
