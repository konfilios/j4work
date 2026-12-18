# Results: does the table policy cost the read path anything? 2026-11-11

Up: [experiments](README.md), [measurements](../README.md).

Measured on 2026-11-11 on a quiet 8-core x86 host, two runs of 3 rounds each, threads 1 and 4. The hash-spreading knob
of the policy cost the dependent miss path and was removed; hash spreading is listed among the
[variation points](../../design/variation-points.md).

**The question.** The `TablePolicy` (see [tuning](../../how-it-works/18-tuning.md)) is a field of the table that the read path
could have to read. Does the policy field cost the read path anything? The gate is the one of the
[benchmark method](../method.md): `j4work/pretask` on the dependent lookup shapes and on the writes (the arm `pretask` is the readable map as it was
before the shared core was extracted), at most 1.02 at one
thread and at most 1.05 at four. **The answer for the tree that carried the hash-spreading knob is yes: the dependent
miss (`getMissDependent`) was over the gate at both thread counts.** The knob was removed; the read path of the shipped
tree reads nothing from the policy.

## Setup

- A quiet 8-core x86 host, 2026-11-11, suite `chm`, 3 rounds, 1 and 4 threads, interleaved paired (see the
  [benchmark method](../method.md#loop-shapes-and-memory-level-parallelism)). The window was quiet: another service on the
  host was stopped for it.
- Two runs, on the same host, one after the other:
  - **base**, run `20261111T102549Z` (the shared core without a policy). load1 at the start 0.67; per
    round 0.67 to 3.81, 3.81 to 4.05, 4.05 to 4.43. Load average after: 4.43 3.68 3.01.
  - **task**, run `20261111T111718Z` (the arm `task` is the tree with the change under test): the policy
    **with** the hash-spreading knob, which is the tree this page judges; the shipped tree is the one after it, see
    [What was done](#what-was-done). load1 at the start 2.27; per round 2.27 to 3.95, 3.95 to 3.62, 3.62 to 3.89. Load average after: 3.89 3.46 2.88.
  - Both start below the 3.0 of the validity rule, so both gates are assessed.
- Arms: `jdk`, `extracted`, `pretask` (the readable map before the shared core), `j4work` (the tree of the run), and
  the A/A twins `pretask/pretask` and `jdk/jdk`. The gate is `j4work/pretask`; the A/A rows are the noise floor of the
  cell.
- The charts are rendered from the transcription of the tables by `bin/results-figures.sh`; the figure that shows two
  runs side by side does not exist, so each run is charted as the mechanism does and the two are compared in Table 3 and
  in prose. Raw data: [base header](../../../data/experiments/raw/table-policy-base-header.txt),
  [base table](../../../data/experiments/raw/table-policy-base-chm-paired.txt),
  [base rounds](../../../data/experiments/raw/table-policy-base-chm-paired-raw.json), [task header](../../../data/experiments/raw/table-policy-task-header.txt),
  [task table](../../../data/experiments/raw/table-policy-task-chm-paired.txt),
  [task rounds](../../../data/experiments/raw/table-policy-task-chm-paired-raw.json).

## Table 1: gated cells, base tree

Median [min, max] of the per-round ratios. A ratio above 1 means the numerator is slower.

![j4work / pretask by operation, 1 thread: 6 bars, from 0.917× (getHitDependent) to 1.00× (putNew)](figures/results-2026-11-table-policy-t0-j4work-pretask-1t.svg)

![j4work / pretask by operation, 4 threads: 6 bars, from 0.887× (getMissDependent) to 1.06× (mixed90To10Dependent)](figures/results-2026-11-table-policy-t0-j4work-pretask-4t.svg)

| operation | threads | j4work/pretask | gate on j4work/pretask |
|---|--:|--:|---|
| computeIfAbsentHitDependent | 1 | 0.924 [0.898, 0.934] | ok (<= 1.02) |
| computeIfAbsentHitDependent | 4 | 1.020 [0.996, 1.024] | ok (<= 1.05) |
| getHitDependent | 1 | 0.917 [0.915, 0.945] | ok (<= 1.02) |
| getHitDependent | 4 | 1.002 [0.935, 1.099] | ok (<= 1.05) |
| getMissDependent | 1 | 0.955 [0.933, 0.973] | ok (<= 1.02) |
| getMissDependent | 4 | 0.887 [0.800, 0.963] | ok (<= 1.05) |
| mixed90To10Dependent | 1 | 0.921 [0.885, 0.925] | ok (<= 1.02) |
| mixed90To10Dependent | 4 | 1.059 [0.946, 1.094] | **OVER** (> 1.05) |
| putExisting | 1 | 0.998 [0.996, 1.030] | ok (<= 1.02) |
| putExisting | 4 | 1.020 [1.019, 1.023] | ok (<= 1.05) |
| putNew | 1 | 1.002 [0.978, 1.013] | ok (<= 1.02) |
| putNew | 4 | 1.005 [1.004, 1.007] | ok (<= 1.05) |

## Table 2: gated cells, task tree

![j4work / pretask by operation, 1 thread: 6 bars, from 0.894× (getHitDependent) to 1.04× (getMissDependent)](figures/results-2026-11-table-policy-t1-j4work-pretask-1t.svg)

![j4work / pretask by operation, 4 threads: 6 bars, from 0.953× (getHitDependent) to 1.06× (getMissDependent)](figures/results-2026-11-table-policy-t1-j4work-pretask-4t.svg)

| operation | threads | j4work/pretask | gate on j4work/pretask |
|---|--:|--:|---|
| computeIfAbsentHitDependent | 1 | 0.901 [0.887, 0.953] | ok (<= 1.02) |
| computeIfAbsentHitDependent | 4 | 1.001 [0.992, 1.059] | ok (<= 1.05) |
| getHitDependent | 1 | 0.894 [0.867, 0.920] | ok (<= 1.02) |
| getHitDependent | 4 | 0.953 [0.914, 1.097] | ok (<= 1.05) |
| getMissDependent | 1 | 1.042 [1.032, 1.044] | **OVER** (> 1.02) |
| getMissDependent | 4 | 1.061 [1.044, 1.127] | **OVER** (> 1.05) |
| mixed90To10Dependent | 1 | 0.896 [0.866, 0.941] | ok (<= 1.02) |
| mixed90To10Dependent | 4 | 1.012 [1.004, 1.088] | ok (<= 1.05) |
| putExisting | 1 | 1.025 [0.993, 1.030] | **OVER** (> 1.02) |
| putExisting | 4 | 1.014 [1.007, 1.019] | ok (<= 1.05) |
| putNew | 1 | 1.003 [0.999, 1.019] | ok (<= 1.02) |
| putNew | 4 | 1.016 [0.998, 1.016] | ok (<= 1.05) |

## Table 3: the two runs side by side

The median of `j4work/pretask` per cell, base against task. The task run is over the gate in three cells; the base run
is over the gate in one (see the finding).

| operation | threads | base j4work/pretask | task j4work/pretask | gate on the task run |
|---|--:|--:|--:|---|
| computeIfAbsentHitDependent | 1 | 0.924 [0.898, 0.934] | 0.901 [0.887, 0.953] | ok (<= 1.02) |
| computeIfAbsentHitDependent | 4 | 1.020 [0.996, 1.024] | 1.001 [0.992, 1.059] | ok (<= 1.05) |
| getHitDependent | 1 | 0.917 [0.915, 0.945] | 0.894 [0.867, 0.920] | ok (<= 1.02) |
| getHitDependent | 4 | 1.002 [0.935, 1.099] | 0.953 [0.914, 1.097] | ok (<= 1.05) |
| getMissDependent | 1 | 0.955 [0.933, 0.973] | 1.042 [1.032, 1.044] | **OVER** (> 1.02) |
| getMissDependent | 4 | 0.887 [0.800, 0.963] | 1.061 [1.044, 1.127] | **OVER** (> 1.05) |
| mixed90To10Dependent | 1 | 0.921 [0.885, 0.925] | 0.896 [0.866, 0.941] | ok (<= 1.02) |
| mixed90To10Dependent | 4 | 1.059 [0.946, 1.094] | 1.012 [1.004, 1.088] | ok (<= 1.05) |
| putExisting | 1 | 0.998 [0.996, 1.030] | 1.025 [0.993, 1.030] | **OVER** (> 1.02) |
| putExisting | 4 | 1.020 [1.019, 1.023] | 1.014 [1.007, 1.019] | ok (<= 1.05) |
| putNew | 1 | 1.002 [0.978, 1.013] | 1.003 [0.999, 1.019] | ok (<= 1.02) |
| putNew | 4 | 1.005 [1.004, 1.007] | 1.016 [0.998, 1.016] | ok (<= 1.05) |

## Finding

- `getMissDependent` is **over the gate at both thread counts** on the task tree: 1.042 [1.032, 1.044] at one thread
  against a gate of 1.02, and 1.061 [1.044, 1.127] at four threads against 1.05, where the base tree gave 0.955 and
  0.887. The range at one thread is tight, 1.032 to 1.044, so every round is above the gate. The A/A twin
  `pretask/pretask` of the same cell in the task run is 0.960 [0.959, 1.011] at one thread and 1.007 [1.006, 1.016] at
  four, so the noise floor of the run is below the size of the effect.
- `putExisting` at one thread is marginal: 1.025 [0.993, 1.030] against 1.02, with a range that crosses 1.0 and a
  base value of 0.998. Its A/A twin is 0.998 [0.995, 1.000].
- Every other gated cell of the task run is within the gate: `getHitDependent` 0.894 and 0.953,
  `computeIfAbsentHitDependent` 0.901 and 1.001, `mixed90To10Dependent` 0.896 and 1.012, `putNew` 1.003 and 1.016,
  `putExisting` at four threads 1.014.
- The base run has one cell over the gate of its own: `mixed90To10Dependent` at four threads, 1.059 [0.946, 1.094]
  against 1.05, with a range of 0.15. The task run gives 1.012 there. It is a cell of that run and not a finding about
  the policy.

**Cause, from the bytecode.** In the task tree `get` loads `this.policy`, then `policy.hashSpreading`, and compares it,
before the hash exists. A dependent miss is the chain hash, index, one load of the slot, null: two more dependent loads
in front of it are of the size of the 4% that the cell shows. A hit has a longer chain after the hash and absorbs them
(`getHitDependent` 0.894 and 0.953 on the task tree).

## What was done

On 2026-11-11 `HashSpreading` was dropped from the policy. The commit that follows the task tree removes
the enum, the field, the constructor parameter, `DEFAULT_HASH_SPREADING`, `hashSpreading()`, `withHashSpreading(...)` and
`spread(int)` from `TablePolicy`; every layer computes the stored hash as `NodeHash.spreadHash(hashCode)` again, as the
pretask did; the serial form of the policy loses the field (the form was new in this tree, so nothing is
incompatible); a policy object is 32 bytes. Hash spreading stays a variation point of the
[inventory](../../design/variation-points.md), now one that awaits a trade-off subclass.

**The javap proof.** The shipped read path is bytecode-identical to the pretask. `javap -c -p` of the compiled classes of
the shipped tree, against the pretask (main `20261111-pretask-main`), with constant-pool indices and bytecode offsets normalised away:
[the diff](../../../data/experiments/raw/table-policy-javap-hot-methods.diff.txt) has no hunk in `ConcurrentHashMap.get`, `put`, `putInBin`,
`ConcurrentHashTable.addCount`, or `IntIntConcurrentHashMap.getOrDefault`, `nodeOf`, `put` and `putEntry`. Its hunks are
the ones of the treeify decision and the resize, which are not on the read path: `finishInsertion` (the treeify
threshold read from the policy), `treeifyBin` (the minimum treeify capacity), `ResizeTransfer.halfOf` (the untreeify
threshold) and `strideFor` (the stride, passed in).

**The open point.** At the date of these runs no measurement is of the shipped tree; the bytecode proof above is the
evidence for its read path.

## Table 4: tight shapes, base tree (MLP-sensitivity, not gated)

The plain operations use an independent random index with a constant bound, so the CPU overlaps their cache misses; they
are reported as the suite reports them and are not gated (see the
[method](../method.md#loop-shapes-and-memory-level-parallelism)).

![j4work / pretask by operation, 1 thread: 4 bars, from 0.987× (computeIfAbsentHit) to 1.15× (getMiss)](figures/results-2026-11-table-policy-t3-j4work-pretask-1t.svg)

![j4work / pretask by operation, 4 threads: 4 bars, from 1.00× (computeIfAbsentHit) to 1.13× (getMiss)](figures/results-2026-11-table-policy-t3-j4work-pretask-4t.svg)

| operation | threads | j4work/pretask | MLP-sensitivity |
|---|--:|--:|---|
| computeIfAbsentHit | 1 | 0.987 [0.983, 1.020] | not gated |
| computeIfAbsentHit | 4 | 1.003 [0.993, 1.011] | not gated |
| getHit | 1 | 0.992 [0.977, 1.007] | not gated |
| getHit | 4 | 1.011 [0.997, 1.014] | not gated |
| getMiss | 1 | 1.146 [1.145, 1.156] | not gated |
| getMiss | 4 | 1.128 [1.124, 1.132] | not gated |
| mixed90To10 | 1 | 1.037 [1.024, 1.041] | not gated |
| mixed90To10 | 4 | 1.021 [1.017, 1.024] | not gated |

## Table 5: tight shapes, task tree (MLP-sensitivity, not gated)

On the task tree `getMiss` is 1.180 at one thread and 1.146 at four, from 1.146 and 1.128 on the base tree; `getHit`,
`computeIfAbsentHit` and `mixed90To10` move by at most 0.03.

![j4work / pretask by operation, 1 thread: 4 bars, from 1.01× (mixed90To10) to 1.18× (getMiss)](figures/results-2026-11-table-policy-t4-j4work-pretask-1t.svg)

![j4work / pretask by operation, 4 threads: 4 bars, from 1.01× (getHit) to 1.15× (getMiss)](figures/results-2026-11-table-policy-t4-j4work-pretask-4t.svg)

| operation | threads | j4work/pretask | MLP-sensitivity |
|---|--:|--:|---|
| computeIfAbsentHit | 1 | 1.014 [0.993, 1.025] | not gated |
| computeIfAbsentHit | 4 | 1.023 [1.021, 1.025] | not gated |
| getHit | 1 | 1.016 [0.994, 1.024] | not gated |
| getHit | 4 | 1.013 [0.994, 1.018] | not gated |
| getMiss | 1 | 1.180 [1.174, 1.185] | not gated |
| getMiss | 4 | 1.146 [1.132, 1.149] | not gated |
| mixed90To10 | 1 | 1.009 [1.000, 1.024] | not gated |
| mixed90To10 | 4 | 1.017 [1.003, 1.023] | not gated |
