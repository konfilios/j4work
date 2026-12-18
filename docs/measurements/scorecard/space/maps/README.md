# Space scorecard: maps

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-4b82e8f1ee48`.

**Which map is cheapest in memory, and what decides it?** One page per comparison, each with one question.

Up: [space scorecard](../README.md). Other families: [sets](../sets/README.md), [lists](../lists/README.md). Data:
[space-4b82e8f1ee48.json](../../../../../data/scorecard/space-4b82e8f1ee48.json).

## The pages

- [object keys](object-keys.md): Which map costs least for object keys, at each size?
- [int keys, object values](int-keys.md): Which map costs least for int keys, object values, boxed or primitive, at each
  size?
- [int keys, int values](int-keys-int-values.md): Which map costs least for int keys, int values, boxed or primitive, at
  each size?
- [int keys, long values](int-keys-long-values.md): Which map costs least for int keys, long values, boxed or primitive,
  at each size?
- [int keys, double values](int-keys-double-values.md): Which map costs least for int keys, double values, boxed or
  primitive, at each size?
- [long keys, object values](long-keys.md): Which map costs least for long keys, object values, boxed or primitive, at
  each size?
- [long keys, int values](long-keys-int-values.md): Which map costs least for long keys, int values, boxed or primitive,
  at each size?
- [long keys, long values](long-keys-long-values.md): Which map costs least for long keys, long values, boxed or
  primitive, at each size?
- [long keys, double values](long-keys-double-values.md): Which map costs least for long keys, double values, boxed or
  primitive, at each size?
- [enum keys](enum-keys.md): Which map costs least for enum keys?
- [what clear() leaves behind](cleared.md): How much does a map keep after clear(), for each key kind?
- [what clear() leaves behind, int keys with primitive values](cleared-int-keys-primitive-values.md): How much does a
  map keep after clear(), for int keys with primitive values?
- [what clear() leaves behind, long keys with primitive values](cleared-long-keys-primitive-values.md): How much does a
  map keep after clear(), for long keys with primitive values?
- [built for many small tables](small-policy.md): What does a map built for many small tables cost at EMPTY, ONE, TINY
  and SMALL, and what does dropping the cached views save?
- [instance sizes](objects.md): How many bytes is each object a map allocates?
- [hand-stated facts per row](facts.md): What does a lookup touch in each map, and what decides its bytes at ONE?

## The map pages by key kind and value kind

| keys | object values | int values | long values | double values |
|------|------|------|------|------|
| object keys | [object-keys](object-keys.md) | - | - | - |
| int keys | [int-keys](int-keys.md) | [int-keys-int-values](int-keys-int-values.md) | [int-keys-long-values](int-keys-long-values.md) | [int-keys-double-values](int-keys-double-values.md) |
| long keys | [long-keys](long-keys.md) | [long-keys-int-values](long-keys-int-values.md) | [long-keys-long-values](long-keys-long-values.md) | [long-keys-double-values](long-keys-double-values.md) |
| enum keys | [enum-keys](enum-keys.md) | - | - | - |

Int and long keys are compared as primitives against boxing: the specialised structures take the key as a primitive, the
generic structures box it, and both are rows of the same page. The boxing baseline is a row, not a group.

## What this means for the code

- A new container is added as a row, its metadata in `org.j4work.collections.measurement.format` and its factories in
  `org.j4work.collections.benchmarks.subject`, and regenerated here in the same commit.
