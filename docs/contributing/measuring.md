# Measuring for the scorecard

Up: [contributing](README.md).

This page is for whoever adds a row or a measurement to the scorecard: it says what a new row needs, how a row is
measured alone and merged with the complete run, how the commit guard of the merge works, and the rules every addition
follows. How to read a scorecard is on the [evaluation framework](../measurements/scorecard/README.md), and the
protocol of a timed measurement, with the load rule that decides whether a run counts, is on the
[benchmark method](../measurements/method.md#the-load-rule-of-the-time-scorecard). Every command named here is
described in the header of its script; the scripts are listed on [scripts](scripts.md).

## Where a row lives

A scorecard row is one implementation. The pages are rendered by the classes of `org.j4work.collections.reports` in
`j4work-collections-reports`. The rows are in `org.j4work.collections.benchmarks.subject` in
`j4work-collections-benchmarks` (the factories that build the container) and in `org.j4work.collections.measurement.format`
in `j4work-collections-measurement-format` (the facts about it), so adding an implementation is adding one row in each.
A new implementation is placed on the scorecard in the same commit that adds it. Every container the library adds is
built with its footprint at the sizes EMPTY, ONE, TINY and SMALL in mind and is measured by the space generator before
it is described as small.

## A new run never deletes the recorded one

Recorded data is never deleted. When `bin/scorecard-space.sh` or `bin/scorecard-time.sh` measures or
merges and the new run file has a different name from the committed one, it moves the committed file to the directory
given with `--superseded-to <directory>` (created if needed, `git mv` for a tracked file) and prints one line per file moved.
Without the option it refuses after the measurement and before it changes anything, names the option, and keeps the new
run where it was written. A new run with the same name as the committed file moves nothing, and `--render-only` never
moves anything. A merged time file that a frozen results page links to is named with `--keep-merged <file name>` and is
left where it is, neither moved nor deleted.

`bin/scorecard-time.sh --render-only` renders the time pages from the one committed merged file, without a
merge or a raw file, and writes nothing under the data directories. `bin/results-primitive.sh` writes a transcription
of a results page only when it is absent: an existing transcription is recorded data, it is left byte for byte, and one
line says so.

## A row that joins the time row set after a complete run

The time scorecard measures its row set in segments, and a complete run takes hours of a quiet machine. A row that is
added after that run, a new structure or one that was not ready, is measured alone and merged with the raw files of the
complete run, so the complete run is not repeated. The steps are these.

1. Add the row to the catalogue with its timed adapter, to the time row set and, where it belongs on a radar chart, to
   the radar row set of its family and key kind. A row that hands out an O(1) snapshot has the two snapshot cells,
   which exist for it and for no row whose adapter has no snapshot.
2. List what the filter selects with `timescorecard segment <forks> 1 --list --rows "<row>[,<row>...]"` from the
   benchmarks jar. A row name is the key of the row exactly as the pages print it, implementation first, for example
   `Scala TrieMap`; a name that is not a row of the time row set is refused with the list of the valid ones. The
   listing shows only the segments that have a cell of those rows, with the reduced cell count and hours.
3. Run each listed segment with the same `--rows`: `timescorecard segment <forks> 1 --segment <id> --rows
   "<row>[,<row>...]"`. The run measures the cells of those rows and nothing else. The floor cell of the harness stays
   with the row that holds it in the full plan, so a filter never measures it again, and the segments keep their ids.
4. A filtered run cannot be mistaken for the complete run. Its raw file is named `<segment>--rows-<digest>.jsonl`,
   where the digest is the first 12 hex digits of the SHA-256 of the `--rows` text as it was written, and its header
   has a `rows` field listing the row keys. A file is resumed (`--resume`) only with the same rows. The header also
   records the commit, the heap and collector and the number of forks, as for every raw file; the same heap, collector
   and forks as in the complete run are used, because otherwise the rows are not comparable.
5. The filtered raw files are put beside the complete run's and merged as before, by `bin/scorecard-time.sh`.

## What the merge does with a filtered file

For one segment the merge takes the complete run's file and any number of filtered files, in any order. A filtered file
answers for every cell of the rows in its header. A row that was in the complete run and is measured again afterwards,
because cells exist for it that did not exist at the time, supersedes its cells in the complete run's file of that
segment. Those cells are not merged, whatever their status, and it is not an error that they exist. The merged file
records this in the segment document of the complete run's file as `superseded`, with the number of cells, the rows and
the filtered files. The counts of that segment document leave the superseded cells out, a row lists only the runs of
the cells that were merged, and the segments table of the time pages says how many cells of a segment were superseded.

A row can also be measured alone more than once, for instance again after a fix. Of the filtered files of one segment
that list the row in their header, the one with the latest header `date` answers for every cell of that row. The
earlier files stay in the directory as recorded, with the cells of that row superseded in the same way: their segment
document has the same `superseded` field, and the counts cover the cells they still answer for, which may be none.

Some situations are an error: the same row in two filtered files of one segment that share the latest date or whose
date is missing or malformed (the message names the row, the segment and both files), two complete run files for one
segment, and a cell in a file that is outside its segment or, for a filtered file, outside its rows. A cell that no
file answers for is `not-run`. A cell that the complete run's file lacks because the row did not exist then is not
`not-run` when a filtered file holds it. Every file keeps its own segment document, with its run and, for a filtered
file, its rows, so rows measured in different runs are expected.

## The run of a raw file

A raw file names the run it belongs to in its header (`runId`, the id of the run). The
merge lists the run ids of the files at the top of the merged file and, for each row, the runs its cells come from, and
the segments table of the time pages shows the run of each segment. No commit appears in the published files: the
commit that the benchmarks jar was built from, and the guard that refuses to merge segments measured by different code,
belong to the working repository, where the commits are known. `bin/scorecard-time.sh` therefore only merges and
renders. It takes the pairs of commits whose difference a person reviewed from a record that the guard of the working
repository writes (`--reviewed-record <file>`), records them in the merged file, and the README of the time pages says
that the differences were reviewed.

## Published raw files

A raw file published in the repository may be a restriction of a longer run. The cell lines of rows that are not part
of the time row set of the tree are left out, every other line is the one the run wrote, and the header says so in its
field `restrictedFrom`, which holds the sha256 of the complete file and the number of cells left out. The `seconds` and
the loads of the closing line describe the whole run, not only the rows kept.

## Rules

- A size-class boundary is changed only on the maintainers' decision, in
  [size classes](../measurements/scorecard/size-classes.md), and the scorecard is regenerated.
- The third-party reference rows are fastutil, Eclipse Collections, JCTools and the Scala library (its concurrent
  `TrieMap`) only.
- A claim in a reference table links to the scorecard cell that justifies it.
- A measurement needs a quiet machine. A run is judged only below the load stated on the
  [benchmark method](../measurements/method.md#the-load-rule-of-the-time-scorecard), and above it the result is "not
  assessed", never a pass.
