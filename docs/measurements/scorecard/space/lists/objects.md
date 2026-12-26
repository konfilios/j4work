# Lists: instance sizes

Deep sizes measured with JOL 0.17 on JDK 21.0.13.1 with the default headers and on JDK 25.0.5.1 with compact object
headers, run `space-c9db66c731cd`.

**How many bytes is each object a list allocates?**

Up: [lists](README.md), [space scorecard](../README.md). Other families: [maps](../maps/README.md),
[sets](../sets/README.md). Data: [space-c9db66c731cd.json](../../../../../data/scorecard/space-c9db66c731cd.json).

Bytes of one instance, from JOL's layout of the class (alignment padding included): under the default header on JDK 21,
and measured on JDK 25 with compact object headers (`-XX:+UseCompactObjectHeaders`), which is the tick on each bar.
Classes that serve both maps and sets, such as the shared table core, are listed on both families' pages.

| implementation | class | Default header | Compact headers (JDK 25) |
|----------------|-------|---------------:|-------------------------:|
| JDK | `java.util.concurrent.CopyOnWriteArrayList` | 24 | 16 |
