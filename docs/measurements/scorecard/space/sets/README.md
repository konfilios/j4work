# Space scorecard: sets

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-4b82e8f1ee48`.

**Which set is cheapest in memory, and what decides it?** One page per comparison, each with one question.

Up: [space scorecard](../README.md). Other families: [maps](../maps/README.md), [lists](../lists/README.md). Data:
[space-4b82e8f1ee48.json](../../../../../data/scorecard/space-4b82e8f1ee48.json).

## The pages

- [object keys](object-keys.md): Which set costs least for object keys, at each size?
- [int keys](int-keys.md): Which set costs least for int keys, boxed or primitive, at each size?
- [long keys](long-keys.md): Which set costs least for long keys, boxed or primitive, at each size?
- [enum keys](enum-keys.md): Which set costs least for enum keys?
- [what clear() leaves behind](cleared.md): How much does a set keep after clear(), for each key kind?
- [instance sizes](objects.md): How many bytes is each object a set allocates?
- [hand-stated facts per row](facts.md): What does a lookup touch in each set, and what decides its bytes at ONE?

Int and long keys are compared as primitives against boxing: the specialised structures take the key as a primitive, the
generic structures box it, and both are rows of the same page. The boxing baseline is a row, not a group.

## What this means for the code

- A new container is added as a row, its metadata in `org.j4work.collections.measurement.format` and its factories in
  `org.j4work.collections.benchmarks.subject`, and regenerated here in the same commit.
