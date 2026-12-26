# j4work-collections documentation

j4work-collections makes the JDK's concurrent data structures readable, verifiable and recomposable by a competent
developer without giving up their guarantees or their speed. It contains a readable rewrite of the JDK's
`ConcurrentHashMap` (`ObjectObjectConcurrentHashMap` in the module `j4work-collections-chm-readable`, proven against a
verbatim copy of the JDK 21 class), a shared
hash-table core, a map-free `ObjectConcurrentHashSet` that is smaller and faster than the JDK's key set, and primitive
maps and sets built on the same core, and sorted primitive maps and sets, skip lists of `int` and `long` keys. The full
statement is in [mission and principles](design/mission-and-principles.md). The front page of the repository is the
[README](../README.md); this page is the contents of everything under `docs/`, and each area has an index page of its
own.

- [Using the library](using/README.md): which class to pick for a need, and what is published API and what the
  stability promise covers.
- [How it works](how-it-works/README.md): the reference manual of the map and the set by anatomy, with generated
  figures, the order in which to read the code and an interactive player.
- [Design](design/README.md): the decisions behind the code, each with its reasons.
- [Measurements](measurements/README.md): the benchmark method, the scorecard and the dated
  reports of the benchmark runs. The recorded data behind every number is in the [measurements
  directory](../data/README.md) at the top of the repository.
- [Contributing](contributing/README.md): the rules a change follows, the gates it passes, and the modules, packages,
  scripts and build of the repository.
- [Glossary](glossary.md): the terms of the project, one meaning each.
