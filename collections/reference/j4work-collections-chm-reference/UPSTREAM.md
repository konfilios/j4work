# Upstream provenance

Every file under `upstream/` is a pristine copy of the OpenJDK source, fetched unmodified.

| Field | Value |
|-------|-------|
| Repository | https://github.com/openjdk/jdk21u |
| Tag | `jdk-21.0.12.1+1` (commit `eac07229cf6cacc8a22eb79f4929e7fed61338b7`) |
| Why this tag | It is the build of the JDK this project is verified on: `java -version` reports `21.0.12.1+1` |
| Raw URL pattern | `https://raw.githubusercontent.com/openjdk/jdk21u/jdk-21.0.12.1+1/<path>` |
| Fetched | 2026-11-06 |
| Licence | GPL v2 with the Classpath Exception (`LICENSE`, `ADDITIONAL_LICENSE_INFO`) |

| Local file | Upstream path | sha256 |
|------------|---------------|--------|
| `upstream/ConcurrentHashMap.java` | `src/java.base/share/classes/java/util/concurrent/ConcurrentHashMap.java` | `de689f0134336b0fa5471227f35abdfb34084ffdb6a6913436b91bad27354914` |
| `upstream/LICENSE` | `LICENSE` | `4b9abebc4338048a7c2dc184e9f800deb349366bdf28eb23c2677a77b4c87726` |
| `upstream/ADDITIONAL_LICENSE_INFO` | `ADDITIONAL_LICENSE_INFO` | `a69bce275ba7a3570af6579cb0f55682cd75fedfcd49e0e8e9022270c447c916` |
| `upstream/tck/Collection8Test.java` | `test/jdk/java/util/concurrent/tck/Collection8Test.java` | `80f992f17a03f6d2246455becccb4d21413eb3fcb94e28cbae850f38b327620b` |
| `upstream/tck/CollectionImplementation.java` | `test/jdk/java/util/concurrent/tck/CollectionImplementation.java` | `fda3b5dd98ad5d8ef3a07c71fd70893e8e134df75877e7e43768a2c019612ed9` |
| `upstream/tck/CollectionTest.java` | `test/jdk/java/util/concurrent/tck/CollectionTest.java` | `acf16db0b98e8da3a75e2df7f166dc91f1ed4d6b403eedd2626278fc4de3d1e0` |
| `upstream/tck/ConcurrentHashMap8Test.java` | `test/jdk/java/util/concurrent/tck/ConcurrentHashMap8Test.java` | `fc66f4e126065644ed5ca066de45c3b6230ae68290ed1d4a71971ecad2608f41` |
| `upstream/tck/ConcurrentHashMapTest.java` | `test/jdk/java/util/concurrent/tck/ConcurrentHashMapTest.java` | `cdad55cd9d07a591867e4bc2639ae911b39e15b45329f5aecb53417e89b2de98` |
| `upstream/tck/Item.java` | `test/jdk/java/util/concurrent/tck/Item.java` | `a82228c77bdb8c90928dff9e4eacd8ca046067d2333c61c3d84957bd80b9744c` |
| `upstream/tck/JSR166TestCase.java` | `test/jdk/java/util/concurrent/tck/JSR166TestCase.java` | `90c40ef1788391dbbc47ad79fa8ac6e2ce1113c4752230b0d5b3f86b98a37fbf` |
| `upstream/tck/MapImplementation.java` | `test/jdk/java/util/concurrent/tck/MapImplementation.java` | `f40c21e9b3088cb18263a663d726567ca3d20e48e9a88d073e0ca65b31e37bfb` |
| `upstream/tck/MapTest.java` | `test/jdk/java/util/concurrent/tck/MapTest.java` | `037c18de16364aee5741ec3f9eec194e9e9ea7f22508d36c23a5ce2c7d210e13` |

## What is derived from what

* `src/main/java/org/j4work/collections/reference/chm/ConcurrentHashMap.java` is `upstream/ConcurrentHashMap.java`
  with only the compile-enabling local modifications listed in `LOCAL-MODIFICATIONS.md`. Run this module's
  `bin/diff-upstream.sh` to see every hunk; each must carry a `J4WORK-LOCAL-MODIFICATION` marker.
* The files in each arm below `collections/core/j4work-collections/src/test/generated/tck` are the files in
  `upstream/tck/` with a `package` line, the `ConcurrentHashMap` import turned into the class of the arm
  (`J4WORK-INDIRECTION`) and, in `JSR166TestCase`, the all-classes suite trimmed to the ported tests (`J4WORK-TRIM`).
  Two files there are not from upstream: `ConcurrentHashMapViewsTest` in every arm, and `ObjectConcurrentHashSetTest` in
  the `j4work` arm.

## Refactor baseline

`src/main/java/org/j4work/collections/reference/chm/` is the verbatim extraction and stays that way for good: it is
the reference oracle (the `extracted` arm), and `bin/diff-upstream.sh` applies to it only.

`src/main/java/org/j4work/collections/chm/` (the `j4work` arm) starts from the extraction as it was made:
`ConcurrentHashMap.java` and `CounterProbe.java` were copied from the extracted package (the `jdk-21.0.12.1+1` source
with its compile-enabling local modifications), with the package line changed. The arm is the code that is refactored;
it is not diffed against upstream.

Step 1 of that refactor is the mechanical un-nesting: every `static` nested type of `ConcurrentHashMap` is now its own
top-level, package-private file in `...collections.chm` (text moved and dedented, the `static` modifier dropped, the
outer's statics reached through `import static`), carrying the Oracle licence header and a
`// J4WORK: un-nested from java.util.concurrent.ConcurrentHashMap (jdk-21.0.12.1+1)` line. The one rename:
`ConcurrentHashMap.KeySetView`, the only public nested type, is the public top-level `ConcurrentHashMapKeySetView`.
`NoNestedClassesTest` keeps it that way.
