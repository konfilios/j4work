# Measurements

Up: [documentation](../README.md).

This area holds what was measured and how: the method every run follows, the heap footprint of the maps and sets, the
scorecard that compares every structure across size classes and workloads, and the dated reports of the benchmark runs
that settled a design question. Every number on these pages is rendered from a recorded data file under
`data/` at the top of the repository, which is described on [its own index](../../data/README.md).

| Page | What it answers |
|------|-----------------|
| [Method](method.md) | Why a shared host cannot assess a 2 % gate; paired interleaving; the quiet-host runner; the gates; loop shape and memory-level parallelism; the A/A noise floor. |
| [Evaluation framework](scorecard/README.md) | What a scorecard is, how to read it, why space and garbage collection are weighted first, and the pages of the space and time scorecards. |
| [Experiments](experiments/README.md) | The dated reports of the paired benchmark runs of the hash map family, one page per run. |
