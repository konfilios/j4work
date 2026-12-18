# Results: primitive maps

Measured on {{date}} on {{host}} ({{load}}), {{rounds}} rounds, threads {{threads}}; run `{{run}}`.

Up: [experiments](README.md), [measurements](../README.md).

This page compares the primitive-valued maps of j4work with the boxed JDK maps, fastutil, Eclipse Collections and
JCTools; the sets are on the [primitive sets results](results-2026-11-primitive-sets.md) page, and maps and sets are
never compared on one page. It is generated from the raw paired data of the run,
[primitive-map-paired-raw.json](../../../data/experiments/raw/primitive-map-paired-raw.json), by `PairedResultsPage`; the method (arms run
interleaved in a rotating order, one ratio per round, the median of the {{rounds}} rounds) is in
[method](../method.md). Every cell is a median with the lowest and highest round in brackets, and a ratio below 1.00 means
the numerator arm is faster. The pre-populated map holds one million entries with the keys `i * 7919` (the value under a
key is `i`); a miss is the key plus one. The JDK and JCTools arms box at each call, which is what their user pays; the
primitive maps take primitives. fastutil and Eclipse Collections are not concurrent, so their arms ran only at one
thread.

## Headline

On `getHit`, `getHitDependent`, `getMiss`, `getMissDependent` and `addAndGet`, at one thread and at four, the int map
takes {{range j4work/jdk;getHit,getHitDependent,getMiss,getMissDependent,addAndGet;1,4}} of the boxed JDK map's time
and the long map takes {{range j4workLong/jdkLong;getHit,getHitDependent,getMiss,getMissDependent,addAndGet;1,4}} of
the boxed JDK long map's; on `putOverwrite` and `putNew` they take {{range j4work/jdk;putOverwrite,putNew;1,4}} and
{{range j4workLong/jdkLong;putOverwrite,putNew;1,4}}. Against JCTools' concurrent `NonBlockingHashMapLong` the long map
takes {{range j4workLong/jctoolsLong;getHit,getMiss,getMissDependent,addAndGet;1,4}} on `getHit`, `getMiss`,
`getMissDependent` and `addAndGet`, {{range j4workLong/jctoolsLong;getHitDependent;1,4}} on `getHitDependent`, and
{{range j4workLong/jctoolsLong;putOverwrite;1,4}} on `putOverwrite`, where the long map is the slower arm.
Against the two non-concurrent maps at one thread
the int map takes {{range j4work/fastutil;*;1}} of fastutil's time and {{range j4work/eclipse;*;1}} of Eclipse's.
Which cells the run cannot tell from its own noise is in the last table.

{{setup}}

{{pairs}}

{{expectation}}

{{arms-ns}}

{{aa}}

{{noise}}

## Where the numbers come from

- The raw data: [primitive-map-paired-raw.json](../../../data/experiments/raw/primitive-map-paired-raw.json), one object per run of one arm
  in one round, and [primitive-map-header.txt](../../../data/experiments/raw/primitive-map-header.txt), the host and the load before and
  after.
- The converter is `PairedResultsPage` in `j4work-collections-reports`; `bin/results-primitive.sh` runs it and then draws the charts.
- `PairedResultsPageTest` proves the page and its transcription equal the conversion of those raw files, and
  `ResultsTranscriptionTest` proves the transcription equals the tables of the page.
