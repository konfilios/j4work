# Maps: built for many small tables

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-4b82e8f1ee48`.

**What does a map built for many small tables cost at EMPTY, ONE, TINY and SMALL, and what does dropping the cached
views save?**

Up: [maps](README.md), [space scorecard](../README.md). Other families: [sets](../sets/README.md),
[lists](../lists/README.md). Data: [space-4b82e8f1ee48.json](../../../../../data/scorecard/space-4b82e8f1ee48.json).

The `SMALL` policy gives the first table two slots instead of sixteen. This page measures what that buys for object
keys, next to what dropping the three cached view references of the map (`keySet`, `values`, `entrySet`) saves:
`ViewlessConcurrentHashMap` builds its views on every call and has no field for them, and the rule that decides whether
it is worth having is written below. The measure is **structure bytes**, because the copy-on-write floor is defined only
for structure. The map rows are measured; the floor rows are computed.

Reading the charts: each is one [size class](../../size-classes.md), one header model; the first section is the running
JDK 21 layout and the second is the same rows measured on JDK 25 with compact object headers
(`-XX:+UseCompactObjectHeaders`); the charts of the first carry a tick at the figure of the second.

## Structure bytes, default headers, measured (12 bytes; arrays 16)

![Structure bytes at EMPTY (0 entries), object keys, default headers, measured (12 bytes; arrays 16): 6 rows, from 4 B (COW floor: map, holder reference (computed)) to 64 B (ObjectObjectConcurrentHashMap(SMALL)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/small-policy-current-empty.svg)

![Structure bytes at ONE (1 entry), object keys, default headers, measured (12 bytes; arrays 16): 6 rows, from 28 B (COW floor: map, holder reference (computed)) to 176 B (ObjectObjectConcurrentHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/small-policy-current-one.svg)

![Structure bytes at TINY (4 entries), object keys, default headers, measured (12 bytes; arrays 16): 6 rows, from 52 B (COW floor: map, holder reference (computed)) to 272 B (ObjectObjectConcurrentHashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/small-policy-current-tiny.svg)

![Structure bytes at SMALL (16 entries), object keys, default headers, measured (12 bytes; arrays 16): 6 rows, from 148 B (COW floor: map, holder reference (computed)) to 720 B (ObjectObjectConcurrentHashMap(SMALL)). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/small-policy-current-small.svg)

| implementation | class | EMPTY | ONE | TINY | SMALL |
|----------------|-------|------:|------:|------:|------:|
| j4work | ObjectObjectConcurrentHashMap | 64 | 176 | 272 | 720 |
| j4work | ObjectObjectConcurrentHashMap(SMALL) | 64 | 120 | 240 | 720 |
| j4work | ViewlessConcurrentHashMap | 48 | 160 | 256 | 704 |
| j4work | ViewlessConcurrentHashMap(SMALL) | 48 | 104 | 224 | 704 |
| floor | COW floor: map, holder reference (computed) | 4 | 28 | 52 | 148 |
| floor | COW floor: map, holder object (computed) | 16 | 40 | 64 | 160 |

## Structure bytes, compact headers, measured (8 bytes; arrays 12)

![Structure bytes at EMPTY (0 entries), object keys, compact headers, measured (8 bytes; arrays 12): 6 rows, from 4 B (COW floor: map, holder reference (computed)) to 56 B (ObjectObjectConcurrentHashMap(SMALL))](figures/small-policy-compact-empty.svg)

![Structure bytes at ONE (1 entry), object keys, compact headers, measured (8 bytes; arrays 12): 6 rows, from 28 B (COW floor: map, holder reference (computed)) to 160 B (ObjectObjectConcurrentHashMap)](figures/small-policy-compact-one.svg)

![Structure bytes at TINY (4 entries), object keys, compact headers, measured (8 bytes; arrays 12): 6 rows, from 52 B (COW floor: map, holder reference (computed)) to 232 B (ObjectObjectConcurrentHashMap)](figures/small-policy-compact-tiny.svg)

![Structure bytes at SMALL (16 entries), object keys, compact headers, measured (8 bytes; arrays 12): 6 rows, from 148 B (COW floor: map, holder reference (computed)) to 584 B (ObjectObjectConcurrentHashMap(SMALL))](figures/small-policy-compact-small.svg)

| implementation | class | EMPTY | ONE | TINY | SMALL |
|----------------|-------|------:|------:|------:|------:|
| j4work | ObjectObjectConcurrentHashMap | 56 | 160 | 232 | 584 |
| j4work | ObjectObjectConcurrentHashMap(SMALL) | 56 | 104 | 200 | 584 |
| j4work | ViewlessConcurrentHashMap | 48 | 152 | 224 | 576 |
| j4work | ViewlessConcurrentHashMap(SMALL) | 48 | 96 | 192 | 576 |
| floor | COW floor: map, holder reference (computed) | 4 | 28 | 52 | 148 |
| floor | COW floor: map, holder object (computed) | 16 | 40 | 64 | 160 |

## Dropping the three cached views

The map object carries three transient references to its cached views, one 4-byte field each. They are null until a view
method is first called, so a map that never asks for a view pays them and gets nothing. `ViewlessConcurrentHashMap` has
no such fields. The table gives the instance size of the two map objects, measured, and what the saving is of the
structure of the map built with the `SMALL` policy and holding one entry.

| measure | default header | compact headers (JDK 25) |
|---------|---------------:|-------------------------:|
| instance of ObjectObjectConcurrentHashMap (B) | 64 | 56 |
| instance of ViewlessConcurrentHashMap (B) | 48 | 48 |
| bytes saved per map (B) | 16 | 8 |
| ObjectObjectConcurrentHashMap(SMALL) holding one entry, structure bytes (B) | 120 | 104 |
| saving as a share of that structure | 13.3% | 7.7% |

**The decision rule.** The viewless map is built only if, under the default header (12 bytes), it saves at least one
8-byte alignment word at EMPTY (the instance is strictly smaller after alignment) **and** the saving is at least 10% of
the structure bytes of the SMALL-policy map holding one entry. The rule first named the total bytes, keys and values
included; it was re-ruled on the structure bytes, which are what the map owns and what the copy-on-write floor is
defined in.

**Verdict.** The instance shrinks by 16 B, at least one alignment word, and the saving is 13.3% of the structure of the
SMALL-policy map at ONE (120 B), at least the 10% the rule asks. The rule is **met**. The class is built, and the
viewless rows above are the real class.

## The set, for comparison

The set has no cached view fields: it is what a layer without them costs. It is a different family from the maps above
and is shown as numbers only, never on a chart with them. Structure bytes, object keys.

| implementation | class | header | EMPTY | ONE | TINY | SMALL |
|----------------|-------|--------|------:|------:|------:|------:|
| j4work | ObjectConcurrentHashSet | current | 48 | 152 | 224 | 576 |
| j4work | ObjectConcurrentHashSet | compact | 48 | 152 | 224 | 576 |
| j4work | ObjectConcurrentHashSet(SMALL) | current | 48 | 96 | 192 | 576 |
| j4work | ObjectConcurrentHashSet(SMALL) | compact | 48 | 96 | 192 | 576 |
