# Upstream provenance

Every file under `upstream/` is a pristine copy of a file of the Eclipse Collections source, fetched unmodified.
`bin/check-upstream.sh` (given this directory) fails if a copy differs from the hash below or if a file is under `upstream/` without a row.

| Field | Value |
|-------|-------|
| Repository | https://github.com/eclipse/eclipse-collections |
| Tag | `13.0.0` (commit `cff067d4fb8b306f394a140d043ec6ee1666093d`) |
| Why this tag | It is the version of Eclipse Collections the adapters are built against (the property `eclipse-collections.version` of the root `pom.xml`) |
| Fetched | 2026-12-03 |
| Licence | Eclipse Public License v1.0 or Eclipse Distribution License v1.0 (`upstream/LICENSE-EPL-1.0.txt`, `upstream/LICENSE-EDL-1.0.txt`, `upstream/NOTICE.md`) |

| Local file | Upstream path | sha256 |
|------------|---------------|--------|
| `upstream/java/org/eclipse/collections/impl/block/function/NegativeIntervalFunction.java` | `unit-tests/src/test/java/org/eclipse/collections/impl/block/function/NegativeIntervalFunction.java` | `8e1b30cac012e847b302f968af7c9117c1f94ab6dede5b52bb890361a3e99165` |
| `upstream/java/org/eclipse/collections/impl/IntegerWithCast.java` | `unit-tests/src/test/java/org/eclipse/collections/impl/IntegerWithCast.java` | `59fc7802b01220143836c029d9bfb1e31266ee86dc80476bdf1a87ff1d500add` |
| `upstream/java/org/eclipse/collections/impl/map/MapIterableTestCase.java` | `unit-tests/src/test/java/org/eclipse/collections/impl/map/MapIterableTestCase.java` | `8f8a1ee10c49a73b3e85c281caf260a2e7018dd17d5c88fbb1e3866d5f5946d6` |
| `upstream/java/org/eclipse/collections/impl/map/mutable/ConcurrentHashMapTestCase.java` | `unit-tests/src/test/java/org/eclipse/collections/impl/map/mutable/ConcurrentHashMapTestCase.java` | `1ec96829372e0e5dd50ddf1f00f11ab245555b27b475e4b09ee0963f1f542116` |
| `upstream/java/org/eclipse/collections/impl/map/mutable/MutableMapIterableTestCase.java` | `unit-tests/src/test/java/org/eclipse/collections/impl/map/mutable/MutableMapIterableTestCase.java` | `3ad3ff8b5841c950857ea2139f62f6428e6fa3c3ac79dfa874d934d193a74c23` |
| `upstream/java/org/eclipse/collections/impl/map/mutable/MutableMapTestCase.java` | `unit-tests/src/test/java/org/eclipse/collections/impl/map/mutable/MutableMapTestCase.java` | `441cb59f397d5aa3dac939ec7e3b41e60df17eddce880f381bd366960746fd52` |
| `upstream/java/org/eclipse/collections/impl/math/IntegerSum.java` | `unit-tests/src/test/java/org/eclipse/collections/impl/math/IntegerSum.java` | `c833298c04884c21a492fb95f28939a670351b0a0ae5039f745b1e09d6224d30` |
| `upstream/java/org/eclipse/collections/impl/math/Sum.java` | `unit-tests/src/test/java/org/eclipse/collections/impl/math/Sum.java` | `7945de1151d776958ac2d7b23d79653cfb027c5d4e0f7fda55977787e83bc90b` |
| `upstream/java/org/eclipse/collections/impl/math/SumProcedure.java` | `unit-tests/src/test/java/org/eclipse/collections/impl/math/SumProcedure.java` | `6417f140ea58fe356ad58805c7f2647c5f2f13215d5c23d4ee200b7b07c14d5e` |
| `upstream/java/org/eclipse/collections/impl/test/domain/Key.java` | `unit-tests/src/test/java/org/eclipse/collections/impl/test/domain/Key.java` | `e78a57d179de29a677d5f944aead50d0988034e526409cbe6092c91c32b8a91e` |
| `upstream/LICENSE-EDL-1.0.txt` | `LICENSE-EDL-1.0.txt` | `47265c58c98e690bc9235656600be65af938f71f9ec056f8bf84f56f88b8a0ff` |
| `upstream/LICENSE-EPL-1.0.txt` | `LICENSE-EPL-1.0.txt` | `44277b2bec6093e4ac313afec251a4de599d24c4e768f8574d95b13a9d2d97b5` |
| `upstream/NOTICE.md` | `NOTICE.md` | `9b21d8f9f5fed46f860ecdaf8354859a706c86502e059b8bc3dea4b77e6d8eab` |
| `upstream/java/org/eclipse/collections/test/CollisionsTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/CollisionsTestCase.java` | `5137173f421914be54aea29644ec44b2f7116581a8c8a6e20eda632c1bbf96e1` |
| `upstream/java/org/eclipse/collections/test/IterableTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/IterableTestCase.java` | `1b653ac8c1d6dde7f5a39d30054fab9286db4e681cbb4896522d6c6256fd7770` |
| `upstream/java/org/eclipse/collections/test/MutableUnorderedIterableTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/MutableUnorderedIterableTestCase.java` | `b67177d2c323d40ffa62318dae894aa7ba4cbd58549fb99266b4236e6c85d81e` |
| `upstream/java/org/eclipse/collections/test/NoDetectOptionalNullTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/NoDetectOptionalNullTestCase.java` | `842e97d82eda87c9c6ec5a75cea5ece6ab501639628b289f44c146e1edc76091` |
| `upstream/java/org/eclipse/collections/test/RichIterableTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/RichIterableTestCase.java` | `4b8c92f54f0a895e2268e7c85cf6777006864ee691df5a86fdddcccc1bd17b84` |
| `upstream/java/org/eclipse/collections/test/RichIterableWithDuplicatesTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/RichIterableWithDuplicatesTestCase.java` | `4e920571dc1760065acbbcdc017266d266fb0961c3f636d0d0e0f8e2cf986d3b` |
| `upstream/java/org/eclipse/collections/test/UnorderedIterableTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/UnorderedIterableTestCase.java` | `5e57102800eebb8eb4fc3d9d790bf36387fe17e254e5593cde8a05fe7545f82d` |
| `upstream/java/org/eclipse/collections/test/bag/TransformsToBagTrait.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/bag/TransformsToBagTrait.java` | `c9ff1b42cbdc277f2189036374ed0ba4d7bb77b007b58a208b56cf8e27bd2c71` |
| `upstream/java/org/eclipse/collections/test/map/MapIterableTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/map/MapIterableTestCase.java` | `556e564106a76a1a682d7e39ff863aad3394b3730fc92e1d762c40ab7e3f8f48` |
| `upstream/java/org/eclipse/collections/test/map/UnsortedMapIterableTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/map/UnsortedMapIterableTestCase.java` | `10dd642be6f0d7f7c281b9d521bf2d9c4f71f7249951c1584fc398428ba15189` |
| `upstream/java/org/eclipse/collections/test/map/mutable/MapTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/map/mutable/MapTestCase.java` | `f4e754b5db4f839ad049428024283054e36c981c0720cf46861a20813a6003e0` |
| `upstream/java/org/eclipse/collections/test/map/mutable/MutableMapIterableTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/map/mutable/MutableMapIterableTestCase.java` | `547e2ad32d822fdb15a67d0b4b1ed95dddcfdad33b76fe1132d7d297b0bca129` |
| `upstream/java/org/eclipse/collections/test/map/mutable/MutableMapTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/map/mutable/MutableMapTestCase.java` | `489e1758eff5eca39fd935c4e08dc395add80644ca56b6222a5f987773063cd9` |
| `upstream/java/org/eclipse/collections/impl/AbstractRichIterableTestCase.java` | `unit-tests/src/test/java/org/eclipse/collections/impl/AbstractRichIterableTestCase.java` | `418bf86fd34f7e0b9e17f003068f165b3bf873264643bb3e7ba18ede59a4a46f` |
| `upstream/java/org/eclipse/collections/impl/ThrowingAppendable.java` | `unit-tests/src/test/java/org/eclipse/collections/impl/ThrowingAppendable.java` | `ab6e90cbcdc4c1a90bfc8fe3074e28e22383db0ff6ac6113ba5bcd9d2a50eab0` |
| `upstream/java/org/eclipse/collections/impl/collection/mutable/AbstractCollectionTestCase.java` | `unit-tests/src/test/java/org/eclipse/collections/impl/collection/mutable/AbstractCollectionTestCase.java` | `39becba46181ee54443490db90138f14585ba352bd091d17ceb79e2f88f2eccb` |
| `upstream/java/org/eclipse/collections/impl/set/mutable/AbstractMutableSetTestCase.java` | `unit-tests/src/test/java/org/eclipse/collections/impl/set/mutable/AbstractMutableSetTestCase.java` | `d70acd8f2b55f34bce1f02c3ba2adc134d6c19f33f9c830993f5a156875488e4` |
| `upstream/java/org/eclipse/collections/test/CollectionTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/CollectionTestCase.java` | `55b40d8bf82992114a455d9e6d844c5326f85b73e53dcb1df99b64a3a4c259cc` |
| `upstream/java/org/eclipse/collections/test/RichIterableUniqueTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/RichIterableUniqueTestCase.java` | `5b6adc166443e1de14b2fd661faf50c34618c0568962882b55117d70f1853b7d` |
| `upstream/java/org/eclipse/collections/test/collection/mutable/MutableCollectionTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/collection/mutable/MutableCollectionTestCase.java` | `a72fa81cd0db02afdda0bb56a960d616153e1c9ba963eb9cba705d5ec5737c3e` |
| `upstream/java/org/eclipse/collections/test/collection/mutable/MutableCollectionUniqueTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/collection/mutable/MutableCollectionUniqueTestCase.java` | `d3963a7c3832f13dde885312155632b68ec8a6ec0d3ec7d855201543f3068fd4` |
| `upstream/java/org/eclipse/collections/test/set/SetIterableTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/set/SetIterableTestCase.java` | `738b624e84ea8c62f9bd3eabdcff05d4ce2986000b233756a5e874225a61ae34` |
| `upstream/java/org/eclipse/collections/test/set/SetTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/set/SetTestCase.java` | `7fe039dd136a6460c95a31f759869bbae5220d5df0feb81d04f9a618624a5b58` |
| `upstream/java/org/eclipse/collections/test/set/TransformsToUnsortedSetTrait.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/set/TransformsToUnsortedSetTrait.java` | `071aa17ae7cc99493c6af60010cf1190a51b7d81fe8f18ef2e3829bb790ebd9d` |
| `upstream/java/org/eclipse/collections/test/set/UnsortedSetIterableTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/set/UnsortedSetIterableTestCase.java` | `6de242730131b994be22aa746b2a626e34cf4bda274e864f8b2647b3dcf4f682` |
| `upstream/java/org/eclipse/collections/test/set/UnsortedSetLikeTestTrait.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/set/UnsortedSetLikeTestTrait.java` | `7c46c4449289b704c6887e1d5ebd9761ecbb00001fb195aa780c972da210881b` |
| `upstream/java/org/eclipse/collections/test/set/mutable/MutableSetTestCase.java` | `unit-tests-java8/src/test/java/org/eclipse/collections/test/set/mutable/MutableSetTestCase.java` | `0a3b0558a2a30b71a395ae1db3f59db254e6d0109d345a5a0caf6b27391a9a68` |

## What is not copied

The classes of `unit-tests/src/test` that the four abstract classes of the map chain (`MapIterableTestCase`,
`MutableMapIterableTestCase`, `MutableMapTestCase`, `ConcurrentHashMapTestCase`) need and that no published artifact
carries are copied; everything else they use comes from `eclipse-collections-api`, `eclipse-collections` and
`eclipse-collections-testutils`. Eclipse's concrete `ConcurrentHashMapTest` is not copied: it tests Eclipse's own class
through its static factories and through operations only that class has. The concrete class of this module,
`EclipseObjectObjectConcurrentHashMapTest`, takes its place and repeats the tests that Eclipse's concrete classes
override.

The four files `AbstractRichIterableTestCase`, `AbstractCollectionTestCase`, `AbstractMutableSetTestCase` and
`ThrowingAppendable` under `upstream/java/org/eclipse/collections/impl` are the chain that Eclipse's `UnifiedSetTest`
extends, and the one support class that the chain needs and no published artifact carries. Eclipse's concrete
`UnifiedSetTest` is not copied; the concrete class `EclipseObjectConcurrentHashSetTest` takes its place and repeats the
tests that it overrides and the tests that it adds, except the three that need the private table of `UnifiedSet`,
`BatchIterable` or `trimToSize()`.

The files under `upstream/java/org/eclipse/collections/test` come from Eclipse's second suite, the module
`unit-tests-java8`: the interfaces that `MutableMapTestCase`, `NoDetectOptionalNullTestCase` and `MutableSetTestCase`
extend, transitively, and nothing else of that module. Its concrete classes are not copied; the concrete class
`EclipseObjectObjectConcurrentHashMapTraitTest` takes the place of `ConcurrentMutableHashMapTest` and repeats its
factories and its two hooks, and the concrete class `EclipseObjectConcurrentHashSetTraitTest` takes the place of
`UnifiedSetTest` and repeats its `newWith`.
