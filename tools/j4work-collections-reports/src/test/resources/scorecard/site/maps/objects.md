# Maps: instance sizes

Deep sizes measured with JOL 0.17 on JDK 21.0.12.1, run `space-fixture`.

**How many bytes is each object a map allocates?**

Up: [maps](README.md), [space scorecard](../README.md). Other families: [sets](../sets/README.md),
[lists](../lists/README.md). Data: [space-fixture.json](../../../../../data/scorecard/space-fixture.json).

Bytes of one instance, from JOL's layout of the class (alignment padding included): under the default header on JDK 21,
and measured on JDK 25 with compact object headers (`-XX:+UseCompactObjectHeaders`), which is the tick on each bar.
Classes that serve both maps and sets, such as the shared table core, are listed on both families' pages.

![Instance size of one object, default header, 2 classes: from 32 B (HashMap$Node) to 48 B (HashMap). A tick on a bar marks the same structure on JDK 25 with compact object headers (-XX:+UseCompactObjectHeaders), measured.](figures/objects-instance-sizes.svg)

| implementation | class | Default header | Compact headers (JDK 25) |
|----------------|-------|---------------:|-------------------------:|
| JDK | `java.util.HashMap` | 48 | 40 |
| JDK | `java.util.HashMap$Node` | 32 | 24 |
