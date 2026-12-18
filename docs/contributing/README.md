# Contributing

Up: [documentation](../README.md).

This area is for someone who builds, changes or measures the repository. The pages are in the order a first
contribution needs them: how to build it, where its parts live, the rules a change follows and the gates it has to pass,
then the scripts and the way measurements are made and presented. The entry point for newcomers is
[CONTRIBUTING.md](../../CONTRIBUTING.md) at the top of the repository.

| Page | What it answers |
|------|-----------------|
| [Building and verifying](building.md) | What a machine needs to build the repository and what the build runs. |
| [Modules](modules.md) | Every module of the repository, what it is for and what it depends on. |
| [Packages](packages.md) | Every package of the published tree by module, with what it holds. |
| [Readability rules](readability-rules.md) | 22 rules, each with a before and an after from the code and the check that enforces it. |
| [Lint policy](lint-policy.md) | Strict build; a lint never changes behaviour; the disabled checks and why. |
| [Gates](gates.md) | TCK, Lincheck, jcstress, JMH parity, JOL, Checkstyle, Error Prone: what each proves and cannot prove. |
| [Scripts and command-line tools](scripts.md) | Every script under `bin/` and the tools behind them. |
| [Measuring for the scorecard](measuring.md) | What a new scorecard row needs, how a row is measured and merged with the complete run, and the rules every addition follows. |
| [Measurement presentation](measurement-presentation.md) | Charts first, one chart per size class, decimal multiples, the implementation as a column; the pages that follow these conventions. |
| [Node layout](node-layout.md) | Every node class pins size, field offsets and internal holes under the current and compact header layouts. |

## Rules for the documentation

A change that alters a decision, a rule, a gate or a measurement updates the page that describes it in the same commit.
A page says what is: it carries no status of itself and no account of how it came to be.

A report of a measurement is dated and is not rewritten; a new measurement is a new report and a new data file, and the
newer report links to the older one and says what it supersedes. Every claim carries its number or a link to the page
that holds it. A page refers to nothing outside the repository, and every link is relative; the build checks the links.
Prose wraps at 120 columns, which the build checks; tables, fenced code, headings and a line whose only over-length
cause is one unbreakable token are exempt. Measured numbers follow
[measurement presentation](measurement-presentation.md).
