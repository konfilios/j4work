# Space scorecard: sets

Deep sizes measured with JOL 0.17 on JDK 21.0.12.1, run `space-fixture`.

**Which set is cheapest in memory, and what decides it?** One page per comparison, each with one question.

Up: [space scorecard](../README.md). Other families: [maps](../maps/README.md), [lists](../lists/README.md). Data:
[space-fixture.json](../../../../../data/scorecard/space-fixture.json).

## The pages

- [object keys](object-keys.md): Which set costs least for object keys, at each size?
- [what clear() leaves behind](cleared.md): How much does a set keep after clear(), for each key kind?
- [hand-stated facts per row](facts.md): What does a lookup touch in each set, and what decides its bytes at ONE?

Int and long keys are compared as primitives against boxing: the specialised structures take the key as a primitive, the
generic structures box it, and both are rows of the same page. The boxing baseline is a row, not a group.

## What this means for the code

- A new container is added as a row, its metadata in `org.j4work.collections.measurement.format` and its factories in
  `org.j4work.collections.benchmarks.subject`, and regenerated here in the same commit.
