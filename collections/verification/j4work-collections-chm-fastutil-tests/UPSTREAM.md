# Upstream provenance

Every file under `upstream/` is a pristine copy of a file of the fastutil source, fetched unmodified.
`bin/check-upstream.sh` (given this directory) fails if a copy differs from the hash below or if a file is under
`upstream/` without a row.

| Field | Value |
|-------|-------|
| Repository | https://github.com/vigna/fastutil |
| Tag | `8.5.19` (commit `46316b125eeb75fe42ab0bfed6e25bf756de8117`) |
| Why this tag | It is the version of fastutil the adapters are built against (`fastutil-core` in the root `pom.xml`) |
| Fetched | 2026-12-08 |
| Licence | Apache License, Version 2.0 (`upstream/LICENSE-2.0`) |

| Local file | Upstream path | sha256 |
|------------|---------------|--------|
| `upstream/java/it/unimi/dsi/fastutil/ints/Int2IntMapGenericTest.java` | `test/it/unimi/dsi/fastutil/ints/Int2IntMapGenericTest.java` | `f7ce3479429c79b67fc50841ca63add20ae03224f46831de49f6aa5f526f4fc2` |
| `upstream/java/it/unimi/dsi/fastutil/ints/Int2ObjectMapGenericTest.java` | `test/it/unimi/dsi/fastutil/ints/Int2ObjectMapGenericTest.java` | `cc4dc1ec3d3a8b33a27d1b216a3cfbff65cf6fd3ab5d907c1375cf63143ec99a` |
| `upstream/LICENSE-2.0` | `LICENSE-2.0` | `cfc7749b96f63bd31c3c42b5c471bf756814053e847c10f3eb003417bc523d30` |

## What is not copied

The binders of fastutil's own classes (`Int2IntMapGenericAVLTest`, `...OpenHashTest` and their siblings for the
object-valued maps) are not copied. Each one only names a fastutil class and calls its legacy `main` method, so none
of them tests anything of ours; the two binders in `src/test/java` take their place.

The tests of concrete classes (`Int2IntOpenHashMapTest`, `Int2IntLinkedOpenHashMapTest`, `IntOpenHashSetTest` and the
like) are not copied. They are written against the fields and the extra methods of one fastutil class, such as
`trim`, and say nothing about another implementation of the interface.

The kinds that upstream does not test through a generic base are not copied because there is nothing to bind: fastutil
has no parameterised test for the maps with long keys, for the maps with long or double values, or for the sets. The
small set and object-map tests it has call fastutil's static factories and bind no implementation.
