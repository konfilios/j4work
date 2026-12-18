# Space scorecard: lists

Deep sizes measured with JOL 0.17 on JDK 21.0.12.1, run `space-fixture`.

**Which list is cheapest in memory, and what decides it?** One page per comparison, each with one question.

Up: [space scorecard](../README.md). Other families: [maps](../maps/README.md), [sets](../sets/README.md). Data:
[space-fixture.json](../../../../../data/scorecard/space-fixture.json).

## The pages

- [object keys](object-keys.md): Which list costs least for object keys, at each size?
- [what clear() leaves behind](cleared.md): How much does a list keep after clear(), for each key kind?
- [hand-stated facts per row](facts.md): What does a lookup touch in each list, and what decides its bytes at ONE?

A list stores references, and no specialised primitive list is measured, so there is no int or long page: reference keys
cost the same as on the object keys page.

## What this means for the code

- A new container is added as a row, its metadata in `org.j4work.collections.measurement.format` and its factories in
  `org.j4work.collections.benchmarks.subject`, and regenerated here in the same commit.
