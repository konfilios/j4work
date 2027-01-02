# j4work-collections-chm-fastutil-tests

fastutil's own parameterised tests of an int-keyed map, run against the adapters of `j4work-collections-fastutil`.
fastutil has two such tests. `Int2IntMapGenericTest` runs against `FastutilInt2IntConcurrentHashMap` and
`FastutilInt2IntConcurrentSkipListMap`, and `Int2ObjectMapGenericTest` against `FastutilInt2ObjectConcurrentHashMap` and
`FastutilInt2ObjectConcurrentSkipListMap`, each through a binder in `src/test/java` that supplies the map and switches
on every capability the base knows (`KEY_SET_MODIFY` and `ITERATOR_MODIFY`). The other kinds of map have no test
upstream.

## The rule

The copies under `upstream/` are never edited, and no test of them is ignored, filtered or run with a capability
switched off. A test that fails or is skipped against an adapter is a finding about the adapter or a documented
difference, decided one test at a time, not something the binder hides.

The tests are JUnit 4 and run through `junit-vintage-engine`. The surefire include pattern names the binders
(`**/*UpstreamTest.java`) rather than the bases, which are abstract and annotated `@Ignore` upstream.

## Licence

The files under `upstream/` are made available under the Apache License, Version 2.0, as fastutil is: see
`upstream/LICENSE-2.0`. The binders are under the same licence.

## Checking the copies

`bin/check-upstream.sh <this directory>` needs no build: it fails if a file under `upstream/` differs from the hash in
[`UPSTREAM.md`](UPSTREAM.md), if a row names a missing file or if a file has no row. The tests run with the module's own build, for
example `./mvnw -pl :j4work-collections-chm-fastutil-tests -am verify` from the repository root.
