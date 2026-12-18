# Measurement presentation

Up: [contributing](README.md).

Every page that presents measured numbers shows charts first and keeps the exact numbers in a reference table below
them. This page states the seven rules and the formatting conventions that make the charts and the tables comparable
across pages, and lists the pages that follow them.

## The seven rules

1. **Charts first.** A page that presents measured numbers shows generated SVG bar charts, committed beside the page and
   byte-gated by a test. The exact-number table stays as a reference addendum directly below its chart.
2. **One chart per size class or entry count.** An empty container and a container of a million entries never share an
   axis. A logarithmic axis is used where it answers the question better: values that span several factors of ten in
   one chart, or a chart read for growth or ratio (a slope on two logarithmic axes is a growth rate). The page says
   that the axis is logarithmic, next to the chart. The charts that have a logarithmic axis are: the bar chart of
   the slowest operation over the structure's own median, whose values span several factors of ten in one chart (its
   axis starts at 1×, has one tick per factor of ten, and its bars start at 1×), and the places listed under
   [other chart kinds](#other-chart-kinds).
3. **Multiples in prose, labels and ticks.** Numbers in prose, chart labels and axis ticks are human-readable multiples
   (`22.6 KB`, `41.9 MB`, `56 ns`). Exact numbers appear only in the reference tables.
4. **The implementation is a column.** A row names the implementation in its own column (`JDK`, `j4work`, `extracted`,
   `Eclipse`, `fastutil`, `JCTools`) and the class in another. The implementation is never a prefix on some rows and
   absent on the JDK rows.
5. **What `clear()` leaves behind is its own section.** A fixed number of inserts followed by `clear()` is no size
   class. Retention after `clear()` is measured from named classes ("cleared from MEDIUM (256)", "cleared from LARGE
   (65,536)", "cleared from HUGE (1,048,576)") in a section of its own, never on the size-class axis.
6. **One collection family per page and per chart.** Maps, sets and lists are compared in separate pages and never on
   one chart; a page links its sibling family pages. A page and its charts are named after the family
   (`maps/int-keys`; `sets/int-keys` in the space scorecard folder).
7. **One question per page.** A page presents one comparison (one family, one key kind, one header model); the other
   dimensions are sibling pages in the family folder, with a README that names the question of each. A page of more than
   about 200 lines or with more than about ten charts is split. A reader must always know which section they are in:
   a page that needs a table of contents is two pages.

## Formatting conventions

- **Digits no finer than the measurement.** Multiples are decimal: K = 10^3, M = 10^6, G = 10^9, the unit written once.
  The rounds of one cell differ in the second decimal of a ratio and in the second digit of a time, so a number never
  carries more digits than that. One form for each kind of quantity:

  | Quantity | Form | Examples |
  |---|---|---|
  | A ratio, also a factor in prose and labels | at most two decimals and at most three significant digits, trailing zeros kept; from 1,000 the multiple | `0.73×`, `1.00×`, `9.87×`, `12.3×`, `123×`, `38.7K×`; a ratio above zero and below 0.005 is `< 0.01×` |
  | The lowest and highest round beside a median | the form of the median | `0.84 [0.80, 0.91]` |
  | A measured time | two significant digits, in the unit that keeps the number below 1,000 | `1.3 ns`, `12 ns`, `450 ns`, `1.2 µs` |
  | A measured rate | two significant digits with the multiple | `4.5M` |
  | Bytes of one structure, exact by construction | a whole number below 1,000, no decimal point; from 1,000 the multiple with three significant digits | `48 B`, `104 B`, `1.08 KB`, `41.9 MB` |
  | Bytes per entry or per element, an average | whole when it is whole, otherwise one decimal | `40 B`, `37.3 B` |
  | Bytes allocated per operation | three significant digits; below a hundredth of a byte `< 0.01 B`, because the allocation profiler's figure is recorded to three decimals | `2.80 B`, `< 0.01 B` |
  | Counts of entries, rows, threads and rounds | as counted, with the multiple from 1,000 | `1.05M entries`, `4 threads` |

  Rounding is half up on the decimal text of the value. Sorting, thresholds and gates use the exact values; only what is
  printed is rounded.

  Two exceptions keep a number from reading differently from the verdict drawn on it. A ratio beside a gate whose
  two-decimal form would equal the gate's limit while the verdict was decided on the exact value is written with a
  third decimal, so that a median of 1.004 over a limit of 1.00 reads `1.004, OVER (> 1.00)` and not `1.00`; the lowest
  and highest round beside it follow the digits of the median. A results page that was recorded keeps the digits it was
  recorded with, three decimals of a ratio and of the rounds beside it and three significant digits of a time, because
  its verdicts were drawn on those digits; its charts and the numbers it quotes keep them too.

- **Implementation names, exactly**: `JDK`, `j4work`, `extracted`, `Eclipse`, `fastutil`, `JCTools`, `Scala`. The class
  name is a separate column, with no prefix.
- **Pages and folders**: a family with several questions has a folder (`space/maps/`) holding a `README.md` that lists
  the questions, and one page per question named after it (`int-keys.md`, `cleared.md`, `small-policy.md`). A
  page that sits apart because it is a model and not a measurement says so in its name.
- **A chart** is an SVG file under `<page directory>/figures/`, named `<page-stem>-<section>-<class>.svg`, where the
  page stem names the page (`int-keys-total-large.svg` inside the `space/maps/` folder, where the folder names the
  family). It is
  deterministic: no timestamps, no random ids, fonts by family name only, no embedded fonts. Bars are horizontal, one
  per row, sorted by value ascending. The bar colour is by implementation from one fixed palette: JDK `#6b7280`, j4work
  `#2563eb`, extracted `#9ca3af`, Eclipse `#16a34a`, fastutil `#d97706`, JCTools `#7c3aed`, Scala `#dc2626`. The value
  label at the bar end is in multiples, with a white halo so no line cuts through it; the row label (the class, with the
  constructor-argument suffix where the row has one) is at the left; a legend of the implementations is at the top,
  against the right margin on the current pages (a results page that was recorded keeps the form it was recorded with,
  the legend at the left). The title reads `<measure> at <CLASS> (<n> entries)` with the unit in the title. The file
  carries a `<title>` and a `<desc>` element; the `desc` is the alt text and has at least 40 characters. The width is
  760 px, the height follows from the row count. A ratio chart has a vertical reference line at 1.0 and its title
  names both arms. A missing cell (`-`) is omitted from the chart, not drawn as zero.
  A table of bytes allocated per operation by several arms at several thread counts gives one ranked chart per thread
  count, in ascending order of the count: a bar per operation and arm, coloured by the arm, with the thread count in
  the title; a value that is not a number (the profiler's approximately zero) is omitted like a dash.
  A bar of a bytes chart may carry a tick: a short dark vertical rule across the bar at the same structure's figure
  under compact object headers on JDK 25; a second legend line says so, and so does the `desc`.
- **Every chart is referenced from its page** with an image link whose alt text is the chart's `desc` and whose target
  is `figures/<file>.svg`, directly above its reference table.

## Other chart kinds

A bar chart answers "which structure is smallest or fastest at this size". Other questions have other charts. Each is
SVG generated from committed data and byte-gated by a test like a bar chart: 760 px wide, the same palette, a `<title>`
and a `<desc>` of at least 40 characters, one collection family per chart. **A logarithmic axis is used where it answers
the question better: values that span several factors of ten in one chart, or a chart read for growth or ratio (a
slope on two logarithmic axes is a growth rate). The page says that the axis is logarithmic, next to the chart.**
The charts that have a logarithmic axis are: the size axis and the time axis of a scaling chart, the radius of a
radar chart, and the axis of the bar chart of the slowest operation over the structure's own median (rule 2).

- **Scaling chart (a line chart)**, used when the question is how the time of one operation changes with the size of the
  container. One chart per operation, key kind and family. One line per structure, a marker at every measured size, the
  size axis from one entry to 1,048,576 and the time axis in nanoseconds, both logarithmic, so a slope is a growth rate.
  A cell without a number breaks its line and is never interpolated. Structures of one implementation share its colour
  and differ in dash pattern and marker shape; the legend names each structure and whether it is sorted, and a dotted
  grey line is the floor of the harness.
- **Radar chart**, used when the question is where a structure wins among several dimensions at once. One chart per
  family, key kind and size class, for a committed row set of about seven structures, scaled against the best of the
  row set. Every axis is one measured cell (or a tested or quoted fact on three rings); the outer edge is the best
  structure on the chart and the radius falls with the logarithm of how many times worse a structure is, down to the
  centre at a hundred times worse, the same on every axis; a value beyond that sits at the centre with a ring around its
  marker. A dimension that was not measured is a gap: the outline is open there and is never joined across it, and the
  legend names the axes without a point. Outlines have no fill. Ordering (sorted or not) is a fact in the legend, never
  an axis.

## How the charts are kept true

- The space scorecard, the narrowing audit, the hidden-decisions page and the facts page are
  rendered from committed data files by generators in `j4work-collections-reports`. A test regenerates every page and
  every chart from the committed data and fails on a one-byte difference or on a stray file in a `figures/` directory.
- The results pages were typed from paired runs whose raw JSON is not committed. Their tables are transcribed into
  `data/experiments/<page-stem>.json`, and a test asserts that every number of every transcribed table appears
  verbatim in the matching table of the page. The pages remain the reference until a future run commits its raw data;
  the charts are generated from the transcription. A table of the kind `comparison` has several numeric columns (the
  two builds, their ratio, the spread of a control); its transcription names the one column that is drawn and the
  implementation whose colour the bars take, and the generator draws a ratio chart of that column only, one per thread
  count and per family.
  The primitive results pages are the first rendered from committed raw paired data: `PairedResultsPage` converts
  `data/experiments/raw/` into the page and its transcription, and a test asserts both equal that conversion.

## Pages that follow these rules

- Space scorecard ([overview](../measurements/scorecard/space/README.md); [maps](../measurements/scorecard/space/maps/README.md),
  [sets](../measurements/scorecard/space/sets/README.md), [lists](../measurements/scorecard/space/lists/README.md)), [hidden decisions](../measurements/scorecard/hidden-decisions.md),
  [narrowing audit](../measurements/scorecard/narrowing-audit.md) and [size classes](../measurements/scorecard/size-classes.md)
- [Space scorecard: maps](../measurements/scorecard/space/maps/README.md) and [sets](../measurements/scorecard/space/sets/README.md)
- The benchmark results pages: [set](../measurements/experiments/results-2026-11-07-set.md),
  [map](../measurements/experiments/results-2026-11-06-chm.md),
  [map loop shapes](../measurements/experiments/results-2026-11-07-chm-loop-shapes.md),
  [set loop shapes](../measurements/experiments/results-2026-11-07-set-loop-shapes.md),
  [primitive maps](../measurements/experiments/results-2026-11-primitive-maps.md),
  [primitive sets](../measurements/experiments/results-2026-11-primitive-sets.md) and
  [table policy](../measurements/experiments/results-2026-11-table-policy.md)

Manual pages carry no measured numbers and are out of scope.

## What this means for the code

- A generator that renders measured numbers returns its figures with the page (`ChartFile`: name, alt text, SVG) and
  never writes an SVG by hand.
- A new measured row names its implementation through `Implementation`, never through a name prefix.
- A hand-typed number in prose is written in multiples; its exact figure lives in the table below the chart.
