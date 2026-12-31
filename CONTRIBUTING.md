# Contributing

Up: [README](README.md).

Thank you for looking. This page says what a change needs before it can be merged.

## Before you start

Open an issue first for anything larger than a fix, so that the design is agreed before the work is done. The
project is built to a small set of written rules, and a change that does not follow them is asked to:

- [mission and principles](docs/design/mission-and-principles.md);
- [readability rules](docs/contributing/readability-rules.md) and the
  [lint policy](docs/contributing/lint-policy.md);
- [gates](docs/contributing/gates.md): what a change must pass;
- [published API and stability](docs/using/published-api-and-stability.md): what may not change without
  a deprecation.

A vulnerability is not reported in an issue: the [security policy](SECURITY.md) says how to report one.

## Build and test

    ./mvnw verify

must pass. It runs the JSR166 tests, the concurrency tests, Checkstyle in fail mode, the strict compile and the
checks of the documentation. See [building](docs/contributing/building.md) for the requirements.

- The primitive maps and sets, the functional interfaces and the test arms of the ported JDK tests are generated; the
  generator is not part of this repository. Propose a change to one of them in the generated file, and we carry it into
  the generator. The pages, figures and interactive data of the manual are generated from the real classes by a
  generator that is not part of this repository either; propose a change to one of them in the file, and we carry it
  into the generator.
- Recorded measurement data (everything under `data/`, and the experiment reports under
  `docs/measurements/experiments/`) is never edited. A new measurement is a new file, and `bin/scorecard-space.sh` and `bin/scorecard-time.sh` move
  the file a new run supersedes to the directory given with `--superseded-to` instead of deleting it.
- A performance claim needs a measurement made by the [benchmark method](docs/measurements/method.md).

## Licence of your contribution

A contribution is licensed under the licence of the module it changes: GNU GPL version 2 with the Classpath
Exception for `j4work-collections`, `j4work-collections-chm-readable` and `j4work-collections-chm-reference`, which
derive from OpenJDK, and the Apache License 2.0 for everything else. There is no contributor licence agreement to sign.

Every commit carries a sign-off line, `Signed-off-by: Your Name <your address>`, which `git commit -s` adds. With
it you certify the [Developer Certificate of Origin](https://developercertificate.org/), version 1.1: in short,
that you wrote the change or have the right to submit it under the licence above.

## How a pull request is handled

A pull request is reviewed here. GitHub runs the full build for every pull request. Before it is merged, it is
built in full and, where the change touches a measured path, measured. Your commit is merged with you as its author.
