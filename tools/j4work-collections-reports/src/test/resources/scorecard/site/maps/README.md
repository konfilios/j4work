# Space scorecard: maps

Deep sizes measured with JOL 0.17 on JDK 21.0.12.1, run `space-fixture`.

**Which map is cheapest in memory, and what decides it?** One page per comparison, each with one question.

Up: [space scorecard](../README.md). Other families: [sets](../sets/README.md), [lists](../lists/README.md). Data:
[space-fixture.json](../../../../../data/scorecard/space-fixture.json).

## The pages

- [object keys](object-keys.md): Which map costs least for object keys, at each size?
- [int keys, object values](int-keys.md): Which map costs least for int keys, object values, boxed or primitive, at each
  size?
- [what clear() leaves behind](cleared.md): How much does a map keep after clear(), for each key kind?
- [instance sizes](objects.md): How many bytes is each object a map allocates?
- [hand-stated facts per row](facts.md): What does a lookup touch in each map, and what decides its bytes at ONE?

## The map pages by key kind and value kind

| keys | object values | int values | long values | double values |
|------|------|------|------|------|
| object keys | [object-keys](object-keys.md) | - | - | - |
| int keys | [int-keys](int-keys.md) | - | - | - |
| long keys | - | - | - | - |
| enum keys | - | - | - | - |

Int and long keys are compared as primitives against boxing: the specialised structures take the key as a primitive, the
generic structures box it, and both are rows of the same page. The boxing baseline is a row, not a group.

## What this means for the code

- A new container is added as a row, its metadata in `org.j4work.collections.measurement.format` and its factories in
  `org.j4work.collections.benchmarks.subject`, and regenerated here in the same commit.
