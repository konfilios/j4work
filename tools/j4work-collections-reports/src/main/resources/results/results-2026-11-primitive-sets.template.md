# Results: primitive sets

Measured on {{date}} on {{host}} ({{load}}), {{rounds}} rounds, threads {{threads}}; run `{{run}}`.

The load before this run is the residual load of the map suite, which ran just before it on the same host in the same
session.

Up: [experiments](README.md), [measurements](../README.md).

This page compares the primitive sets of j4work with the boxed JDK key sets, fastutil, Eclipse Collections and JCTools;
the maps are on the [primitive maps results](results-2026-11-primitive-maps.md) page, and maps and sets are never
compared on one page. It is generated from the raw paired data of the run,
[primitive-set-paired-raw.json](../../../data/experiments/raw/primitive-set-paired-raw.json), by `PairedResultsPage`; the method (arms run
interleaved in a rotating order, one ratio per round, the median of the {{rounds}} rounds) is in
[method](../method.md). Every cell is a median with the lowest and highest round in brackets, and a ratio below 1.00 means
the numerator arm is faster. The pre-populated set holds the elements 0 to 999,999; an absent element is 1,000,000 or
above. `addNew` adds an absent element and removes it again, and `removePresent` removes a present element and adds it
back, so both cost one add plus one remove. The JDK arms box at each call, which is what their user pays; the primitive
sets take primitives. fastutil and Eclipse Collections are not concurrent, so their arms ran only at one thread.
JCTools' `NonBlockingSetInt` is a bitmap over a dense range of 0 to n-1, so its cells compare a hash set with a bit set.

## Headline

On every contains cell, at one thread and at four, the int set takes {{range j4work/jdk;contains*;1,4}} of the boxed
JDK key set's time and the long set takes {{range j4workLong/jdkLong;contains*;1,4}} of the JDK long key set's; on
`addExisting` they take {{range j4work/jdk;addExisting;1,4}} and {{range j4workLong/jdkLong;addExisting;1,4}}, on
`addNew` {{range j4work/jdk;addNew;1,4}} and {{range j4workLong/jdkLong;addNew;1,4}}, and on `removePresent`
{{range j4work/jdk;removePresent;1,4}} and {{range j4workLong/jdkLong;removePresent;1,4}}. Against JCTools'
`NonBlockingSetInt` the int set takes {{range j4work/jctools;containsHit,containsHitDependent,addExisting;1,4}} on
`containsHit`, `containsHitDependent` and `addExisting`, which compare a hash set with a bit set and where the int set is the
slower arm, and
{{range j4work/jctools;containsMiss,containsMissDependent;1,4}} on the two miss cells. Against the two non-concurrent
sets at one thread the int set takes {{range j4work/fastutil;*;1}} of fastutil's time and {{range j4work/eclipse;*;1}}
of Eclipse's. Which cells the run cannot tell from its own noise is in the last table.

{{setup}}

{{pairs}}

{{expectation}}

{{arms-ns}}

{{aa}}

{{noise}}

## Where the numbers come from

- The raw data: [primitive-set-paired-raw.json](../../../data/experiments/raw/primitive-set-paired-raw.json), one object per run of one arm
  in one round, and [primitive-set-header.txt](../../../data/experiments/raw/primitive-set-header.txt), the host and the load before and
  after.
- The converter is `PairedResultsPage` in `j4work-collections-reports`; `bin/results-primitive.sh` runs it and then draws the charts.
- `PairedResultsPageTest` proves the page and its transcription equal the conversion of those raw files, and
  `ResultsTranscriptionTest` proves the transcription equals the tables of the page.
