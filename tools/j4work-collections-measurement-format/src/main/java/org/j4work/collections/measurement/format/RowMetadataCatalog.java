package org.j4work.collections.measurement.format;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * The facts of every public built-in row of the scorecards, in print order: JDK baseline, j4work, oracle,
 * third-party, then the JDK's immutable copies; and, after them, the rows that providers add
 * ({@link RowMetadataProvider}). Every fact of a row is stated here once; the measuring side keeps only the row key
 * and the factories. The order is that of the measured catalogue, which the recorded space file follows.
 */
public final class RowMetadataCatalog {

    private static final Set<KeyKind> GENERIC_KINDS = EnumSet.of(KeyKind.OBJECT, KeyKind.INT, KeyKind.LONG);
    private static final Set<KeyKind> OBJECT_KINDS = EnumSet.of(KeyKind.OBJECT);
    private static final Set<KeyKind> INT_KINDS = EnumSet.of(KeyKind.INT);
    private static final Set<KeyKind> LONG_KINDS = EnumSet.of(KeyKind.LONG);
    private static final Set<KeyKind> ENUM_KINDS = EnumSet.of(KeyKind.ENUM);
    private static final String SKIP_LIST_NOTE = "The index towers are random coin flips (one element in eight "
            + "starts a tower); another run gives a structure of about the same size.";
    private static final RowSelections TIME = RowSelections.NONE.withTimeScorecard();

    /**
     * No limit: the row is measured at every size class.
     */
    private static final int UNLIMITED = Integer.MAX_VALUE;
    /**
     * Linear-scan arrays stop at the MEDIUM size class (256 entries).
     */
    private static final int ARRAY_LIMIT = 256;
    /**
     * Copy-on-write containers copy the whole array per write, so building them is quadratic: stop at LARGE.
     */
    private static final int COPY_ON_WRITE_LIMIT = 65_536;
    /**
     * The key universe of the enum-keyed rows: the 16 constants of the enum.
     */
    private static final int ENUM_UNIVERSE = 16;

    private RowMetadataCatalog() {
    }

    /**
     * The built-in rows only, in print order.
     */
    public static List<RowMetadata> builtIns() {
        final List<RowMetadata> rows = new ArrayList<>();
        rows.addAll(jdk1());
        rows.addAll(jdk2());
        rows.addAll(jdk3());
        rows.addAll(jdk4());
        rows.addAll(j4work1());
        rows.addAll(j4work2());
        rows.addAll(j4work3());
        rows.addAll(j4workIntSkipLists());
        rows.addAll(j4workLongSkipLists());
        rows.addAll(oracle());
        rows.addAll(fastutil1());
        rows.addAll(fastutil2());
        rows.addAll(eclipse());
        rows.addAll(jctools());
        rows.addAll(scala());
        rows.addAll(immutable());
        return List.copyOf(rows);
    }

    /**
     * The rows of the catalogue: the built-in rows, then the rows of every provider, each after its anchor.
     */
    public static List<RowMetadata> all() {
        List<RowMetadata> merged = builtIns();
        for (final RowMetadataProvider provider : RowMetadataProviders.all()) {
            merged = Anchored.merge(merged, provider.rows(), RowMetadata::key, "row");
        }
        return merged;
    }

    /**
     * The row of exactly this key: the implementation label, a space and the name, as in {@link RowMetadata#key()}.
     */
    public static RowMetadata byKey(String key) {
        return all().stream().filter(row -> row.key().equals(key)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("no scorecard row with the key " + key));
    }

    /**
     * The keys of the built-in rows of this family that the time scorecard measures, in catalogue order.
     */
    public static List<String> timeScorecardKeys(String family) {
        return builtIns().stream().filter(row -> row.family().equals(family) && row.selections().timeScorecard())
                .map(RowMetadata::key).toList();
    }

    /**
     * The keys of the built-in rows drawn on the radar chart of this family and key kind, in catalogue order.
     */
    public static List<String> radarKeys(String family, KeyKind kind) {
        return builtIns().stream().filter(row -> row.family().equals(family)
                && row.selections().radarKinds().contains(kind)).map(RowMetadata::key).toList();
    }

    /**
     * The keys of the built-in map rows drawn on the radar chart of a primitive-valued shape: the rows selected for the
     * time scorecard that are measured in that shape, in catalogue order, without the sorted rows: the radar charts of
     * these shapes compare hash maps, and a skip list is read against its own kind. A radar chart carries at most four
     * of them.
     * The radar charts of the object-valued shapes are chosen by {@link RowSelections#radarKinds()} instead.
     */
    public static List<String> radarKeys(MapShape shape) {
        if (shape.valueKind() == ValueKind.OBJECT) {
            throw new IllegalArgumentException("the radar rows of the object-valued shape " + shape.id()
                    + " are chosen by the key kinds of the rows, not by the shape");
        }
        return builtIns().stream().filter(row -> row.selections().timeScorecard() && row.shapes().contains(shape)
                        && !IterationFacts.sorted(row))
                .map(RowMetadata::key).toList();
    }

    /**
     * The built-in rows drawn on a chart of the README, in the order of their bars.
     */
    public static List<RowMetadata> readmeRows(ReadmeChart chart) {
        return builtIns().stream().filter(row -> row.selections().positionOn(chart) != RowSelections.NOT_ON_CHART)
                .sorted(Comparator.comparingInt(row -> row.selections().positionOn(chart))).toList();
    }

    private static List<RowMetadata> jdk1() {
        return List.of(
                new RowMetadata(Implementation.JDK, "HashMap", "map", GENERIC_KINDS, UNLIMITED,
                        true, false, false,
                        "4: map, table, node, key",
                        "constant DEFAULT_INITIAL_CAPACITY = 16 slots on first put; constructor argument",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.OBJECT, KeyKind.INT, KeyKind.LONG)),
                new RowMetadata(Implementation.JDK, "HashMap(1)", "map", GENERIC_KINDS, UNLIMITED,
                        true, false, false,
                        "4: map, table, node, key",
                        "constructor argument 1: a 1-slot table on first put, doubled to 2 by the first insertion",
                        ""),
                new RowMetadata(Implementation.JDK, "LinkedHashMap", "map", GENERIC_KINDS, UNLIMITED,
                        true, false, false,
                        "4: map, table, node, key",
                        "as HashMap; each node also carries before and after links",
                        ""),
                new RowMetadata(Implementation.JDK, "TreeMap", "map", GENERIC_KINDS, UNLIMITED,
                        true, false, false,
                        "container + about log2(n) entries + key",
                        "structural: one entry object per key, no table",
                        "")
                        .withSelections(TIME),
                new RowMetadata(Implementation.JDK, "ConcurrentHashMap", "map", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "4: map, table, node, key",
                        "constant DEFAULT_CAPACITY = 16 slots on first put; constructor argument",
                        "")
                        .withValueKinds(ValueKind.OBJECT, ValueKind.INT, ValueKind.LONG, ValueKind.DOUBLE)
                        .withSelections(TIME
                                .withRadar(KeyKind.OBJECT, KeyKind.INT, KeyKind.LONG)
                                .withReadme(ReadmeChart.SMALL_MAPS, 1)
                                .withReadme(ReadmeChart.MAP_LOOKUPS, 1)
                                .withReadme(ReadmeChart.PRIMITIVE_MAPS, 1)
                                .withReadme(ReadmeChart.LONG_OBJECT_MAPS, 1)),
                new RowMetadata(Implementation.JDK, "ConcurrentHashMap(1)", "map", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "4: map, table, node, key",
                        "constructor argument 1: sized by tableSizeFor(1 + 0 + 1) = 2 slots",
                        ""),
                new RowMetadata(Implementation.JDK, "ConcurrentSkipListMap", "map", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "container + about 2 x log2(n) index and node objects + key",
                        "structural: head index and base head node, one node per key plus index nodes",
                        "The index levels are random coin flips; the generator pins the thread's random seed so "
                                + "the figures repeat, and another seed gives a structure of about the same size.")
                        .withValueKinds(ValueKind.OBJECT, ValueKind.INT, ValueKind.LONG, ValueKind.DOUBLE)
                        .withSelections(TIME),
                new RowMetadata(Implementation.JDK, "Hashtable", "map", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "4: map, table, entry, key",
                        "constant: 11 slots allocated at construction, even when empty",
                        ""),
                new RowMetadata(Implementation.JDK,
                        "Collections.synchronizedMap(HashMap)",
                        "map", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "5: wrapper, map, table, node, key",
                        "as HashMap, plus a wrapper object and a mutex reference",
                        ""));
    }

    private static List<RowMetadata> jdk2() {
        return List.of(
                new RowMetadata(Implementation.JDK, "IdentityHashMap", "map", GENERIC_KINDS, UNLIMITED,
                        true, false, false,
                        "2: map, table (keys compared by reference, the key object is not read)",
                        "constant DEFAULT_CAPACITY = 32 entries (a 64-element array) allocated at construction",
                        ""),
                new RowMetadata(Implementation.JDK, "WeakHashMap", "map", GENERIC_KINDS, UNLIMITED,
                        true, false, false,
                        "4: map, table, entry, key (reached through a reference object)",
                        "constant DEFAULT_INITIAL_CAPACITY = 16 slots allocated at construction, plus a reference "
                                + "queue",
                        ""),
                new RowMetadata(Implementation.JDK, "EnumMap", "map", ENUM_KINDS, ENUM_UNIVERSE,
                        true, false, false,
                        "2: map, vals (index by ordinal)",
                        "structural: one value slot per enum constant, allocated at construction",
                        "The key universe array shared by all EnumMaps is not counted."),
                new RowMetadata(Implementation.JDK, "HashSet", "set", GENERIC_KINDS, UNLIMITED,
                        true, false, false,
                        "5: set, map, table, node, key",
                        "as HashMap: 16 slots on first add; constructor argument",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.OBJECT, KeyKind.INT, KeyKind.LONG)),
                new RowMetadata(Implementation.JDK, "HashSet(1)", "set", GENERIC_KINDS, UNLIMITED,
                        true, false, false,
                        "5: set, map, table, node, key",
                        "constructor argument 1: a 1-slot table on first add, doubled to 2 by the first insertion",
                        ""),
                new RowMetadata(Implementation.JDK, "LinkedHashSet", "set", GENERIC_KINDS, UNLIMITED,
                        true, false, false,
                        "5: set, map, table, node, key",
                        "as HashSet; each node also carries before and after links",
                        ""),
                new RowMetadata(Implementation.JDK, "TreeSet", "set", GENERIC_KINDS, UNLIMITED,
                        true, false, false,
                        "container + map + about log2(n) entries + key",
                        "structural: set, map and one entry per key, no table",
                        "")
                        .withSelections(TIME),
                new RowMetadata(Implementation.JDK, "ConcurrentHashMap.newKeySet()", "set", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "5: view, map, table, node, key",
                        "as ConcurrentHashMap: 16 slots on first add",
                        "")
                        .withSelections(TIME
                                .withRadar(KeyKind.OBJECT, KeyKind.INT, KeyKind.LONG)
                                .withReadme(ReadmeChart.SMALL_SETS, 1)
                                .withReadme(ReadmeChart.SET_CONTAINS, 1)
                                .withReadme(ReadmeChart.SET_BYTES_PER_ELEMENT, 1)),
                new RowMetadata(Implementation.JDK, "ConcurrentSkipListSet", "set", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "container + map + about 2 x log2(n) index and node objects + key",
                        "structural: set, map, head index and base head node",
                        "The index levels are random coin flips; the generator pins the thread's random seed so "
                                + "the figures repeat, and another seed gives a structure of about the same size.")
                        .withSelections(TIME));
    }

    private static List<RowMetadata> jdk3() {
        return List.of(
                new RowMetadata(Implementation.JDK,
                        "CopyOnWriteArraySet (weak floor: 2-3 objects)",
                        "set", GENERIC_KINDS, COPY_ON_WRITE_LIMIT,
                        true, true, false,
                        "linear scan of the elements: set, list, array, then the keys",
                        "structural: an exact-size array, rebuilt on every write; the empty array is a shared "
                                + "constant of the wrapped list",
                        ""),
                new RowMetadata(Implementation.JDK, "EnumSet", "set", ENUM_KINDS, ENUM_UNIVERSE,
                        true, false, false,
                        "1: the set holds the membership bits",
                        "structural: one long of membership bits for up to 64 constants",
                        "The key universe array shared by all EnumSets is not counted."),
                new RowMetadata(Implementation.JDK, "BitSet (dense: bit i for entry i)", "set", INT_KINDS, UNLIMITED,
                        true, false, false,
                        "2: set, words",
                        "constant: a 64-bit word array of 1 word at construction, grown to the largest bit",
                        "Bits 0 to n-1, not the 1,000,000-and-above keys of the other int rows: a bit set stores "
                                + "a dense universe, and a sparse key would cost a word array as long as the key's "
                                + "magnitude.")
                        .withNoCounterpart("no counterpart for long keys: BitSet is indexed by int"),
                new RowMetadata(Implementation.JDK, "ArrayList", "list", OBJECT_KINDS, UNLIMITED,
                        true, false, false,
                        "linear scan of the elements: list, array, then the keys",
                        "constant DEFAULT_CAPACITY = 10 on first add; a shared empty array before that",
                        ""),
                new RowMetadata(Implementation.JDK, "LinkedList", "list", OBJECT_KINDS, UNLIMITED,
                        true, false, false,
                        "linear scan of the elements: list, then a node per element",
                        "structural: one node per element, nothing when empty",
                        ""),
                new RowMetadata(Implementation.JDK,
                        "CopyOnWriteArrayList (weak floor: 2-3 objects)",
                        "list", OBJECT_KINDS, COPY_ON_WRITE_LIMIT,
                        true, true, false,
                        "linear scan of the elements: list, array, then the keys",
                        "structural: an exact-size array, rebuilt on every write",
                        ""),
                new RowMetadata(Implementation.JDK, "Vector", "list", OBJECT_KINDS, UNLIMITED,
                        true, true, false,
                        "linear scan of the elements: list, array, then the keys",
                        "constant: 10 slots allocated at construction, even when empty",
                        ""),
                new RowMetadata(Implementation.JDK, "ConcurrentLinkedQueue", "list", OBJECT_KINDS, UNLIMITED,
                        true, true, false,
                        "linear scan of the elements: queue, then a node per element",
                        "structural: one dummy node at construction",
                        ""));
    }

    private static List<RowMetadata> jdk4() {
        return List.of(
                new RowMetadata(Implementation.JDK, "ConcurrentLinkedDeque", "list", OBJECT_KINDS, UNLIMITED,
                        true, true, false,
                        "linear scan of the elements: deque, then a node per element",
                        "structural: one dummy node at construction",
                        ""));
    }

    private static List<RowMetadata> j4work1() {
        return List.of(
                new RowMetadata(Implementation.J4WORK, "ObjectObjectConcurrentHashMap", "map", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "4: map, table, node, key",
                        "policy initialTableLength = 16 (the default) slots on first put; constructor argument",
                        "")
                        .withSelections(TIME
                                .withRadar(KeyKind.OBJECT, KeyKind.INT, KeyKind.LONG)
                                .withReadme(ReadmeChart.MAP_LOOKUPS, 3)),
                new RowMetadata(Implementation.J4WORK, "ObjectObjectConcurrentHashMap(1)", "map", GENERIC_KINDS,
                        UNLIMITED,
                        true, true, false,
                        "4: map, table, node, key",
                        "constructor argument 1: sized as the JDK class (2 slots at ONE)",
                        ""),
                new RowMetadata(Implementation.J4WORK, "ObjectObjectConcurrentHashMap(SMALL)", "map", GENERIC_KINDS,
                        UNLIMITED,
                        true, true, false,
                        "4: map, table, node, key",
                        "policy initialTableLength = 2",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.OBJECT)),
                new RowMetadata(Implementation.J4WORK,
                        "ObjectObjectConcurrentHashMap(shrink-on-clear)",
                        "map", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "4: map, table, node, key",
                        "policy initialTableLength = 16 (the default) slots on first put; constructor argument",
                        ""),
                new RowMetadata(Implementation.J4WORK, "ViewlessConcurrentHashMap", "map", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "4: map, table, node, key",
                        "policy initialTableLength = 16 (the default) slots on first put; constructor argument",
                        "")
                        .withSelections(TIME),
                new RowMetadata(Implementation.J4WORK,
                        "ViewlessConcurrentHashMap(SMALL)",
                        "map", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "4: map, table, node, key",
                        "policy initialTableLength = 2",
                        "")
                        .withSelections(RowSelections.NONE.withReadme(ReadmeChart.SMALL_MAPS, 3)),
                new RowMetadata(Implementation.J4WORK,
                        "ViewlessConcurrentHashMap(shrink-on-clear)",
                        "map", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "4: map, table, node, key",
                        "policy initialTableLength = 16 (the default) slots on first put; constructor argument",
                        ""),
                new RowMetadata(Implementation.J4WORK, "ObjectObjectConcurrentHashMap.newKeySet()", "set",
                        GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "5: view, map, table, node, key",
                        "as the map: the policy's 16 slots on first add",
                        ""));
    }

    private static List<RowMetadata> j4work2() {
        return List.of(
                new RowMetadata(Implementation.J4WORK, "ObjectConcurrentHashSet", "set", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "4: set, table, node, key",
                        "policy initialTableLength = 16 (the default) slots on first add; constructor argument",
                        "")
                        .withSelections(TIME
                                .withRadar(KeyKind.OBJECT)
                                .withReadme(ReadmeChart.SMALL_SETS, 3)
                                .withReadme(ReadmeChart.SET_CONTAINS, 3)
                                .withReadme(ReadmeChart.SET_BYTES_PER_ELEMENT, 3)),
                new RowMetadata(Implementation.J4WORK, "ObjectConcurrentHashSet(1)", "set", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "4: set, table, node, key",
                        "constructor argument 1: sized as the map (2 slots at ONE)",
                        ""),
                new RowMetadata(Implementation.J4WORK, "ObjectConcurrentHashSet(SMALL)", "set", GENERIC_KINDS,
                        UNLIMITED,
                        true, true, false,
                        "4: set, table, node, key",
                        "policy initialTableLength = 2",
                        ""),
                new RowMetadata(Implementation.J4WORK,
                        "ObjectConcurrentHashSet(shrink-on-clear)",
                        "set", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "4: set, table, node, key",
                        "policy initialTableLength = 16 (the default) slots on first add; constructor argument",
                        ""),
                new RowMetadata(Implementation.J4WORK, "IntObjectConcurrentHashMap", "map", INT_KINDS, UNLIMITED,
                        true, true, false,
                        "3: map, table, node",
                        "policy initialTableLength = 16 (the default) slots on first put; constructor argument",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.INT)),
                new RowMetadata(Implementation.J4WORK, "IntObjectConcurrentHashMap(SMALL)", "map", INT_KINDS, UNLIMITED,
                        true, true, false,
                        "3: map, table, node",
                        "policy initialTableLength = 2",
                        ""),
                new RowMetadata(Implementation.J4WORK,
                        "IntObjectConcurrentHashMap(shrink-on-clear)",
                        "map", INT_KINDS, UNLIMITED,
                        true, true, false,
                        "3: map, table, node",
                        "policy initialTableLength = 16 (the default) slots on first put; constructor argument",
                        ""),
                new RowMetadata(Implementation.J4WORK, "IntIntConcurrentHashMap", "map", INT_KINDS, UNLIMITED,
                        true, true, false,
                        "3: map, table, node",
                        "policy initialTableLength = 16 (the default) slots on first put; constructor argument",
                        "")
                        .withValueKinds(ValueKind.INT)
                        .withSelections(TIME.withReadme(ReadmeChart.PRIMITIVE_MAPS, 2)),
                new RowMetadata(Implementation.J4WORK, "IntLongConcurrentHashMap", "map", INT_KINDS, UNLIMITED,
                        true, true, false,
                        "3: map, table, node",
                        "policy initialTableLength = 16 (the default) slots on first put; constructor argument",
                        "")
                        .withValueKinds(ValueKind.LONG)
                        .withSelections(TIME),
                new RowMetadata(Implementation.J4WORK, "IntDoubleConcurrentHashMap", "map", INT_KINDS, UNLIMITED,
                        true, true, false,
                        "3: map, table, node",
                        "policy initialTableLength = 16 (the default) slots on first put; constructor argument",
                        "")
                        .withValueKinds(ValueKind.DOUBLE)
                        .withSelections(TIME),
                new RowMetadata(Implementation.J4WORK, "IntConcurrentHashSet", "set", INT_KINDS, UNLIMITED,
                        true, true, false,
                        "3: set, table, node",
                        "policy initialTableLength = 16 (the default) slots on first add; constructor argument",
                        "")
                        .withSelections(TIME
                                .withRadar(KeyKind.INT)
                                .withReadme(ReadmeChart.SMALL_SETS, 4)
                                .withReadme(ReadmeChart.SET_CONTAINS, 4)
                                .withReadme(ReadmeChart.SET_BYTES_PER_ELEMENT, 4)));
    }

    private static List<RowMetadata> j4work3() {
        return List.of(
                new RowMetadata(Implementation.J4WORK, "LongObjectConcurrentHashMap", "map", LONG_KINDS, UNLIMITED,
                        true, true, false,
                        "3: map, table, node",
                        "policy initialTableLength = 16 (the default) slots on first put; constructor argument",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.LONG)
                                .withReadme(ReadmeChart.LONG_OBJECT_MAPS, 2)),
                new RowMetadata(Implementation.J4WORK,
                        "LongObjectConcurrentHashMap(SMALL)",
                        "map", LONG_KINDS, UNLIMITED,
                        true, true, false,
                        "3: map, table, node",
                        "policy initialTableLength = 2",
                        ""),
                new RowMetadata(Implementation.J4WORK, "LongIntConcurrentHashMap", "map", LONG_KINDS, UNLIMITED,
                        true, true, false,
                        "3: map, table, node",
                        "policy initialTableLength = 16 (the default) slots on first put; constructor argument",
                        "")
                        .withValueKinds(ValueKind.INT)
                        .withSelections(TIME),
                new RowMetadata(Implementation.J4WORK, "LongLongConcurrentHashMap", "map", LONG_KINDS, UNLIMITED,
                        true, true, false,
                        "3: map, table, node",
                        "policy initialTableLength = 16 (the default) slots on first put; constructor argument",
                        "")
                        .withValueKinds(ValueKind.LONG)
                        .withSelections(TIME.withReadme(ReadmeChart.PRIMITIVE_MAPS, 3)),
                new RowMetadata(Implementation.J4WORK, "LongDoubleConcurrentHashMap", "map", LONG_KINDS, UNLIMITED,
                        true, true, false,
                        "3: map, table, node",
                        "policy initialTableLength = 16 (the default) slots on first put; constructor argument",
                        "")
                        .withValueKinds(ValueKind.DOUBLE)
                        .withSelections(TIME),
                new RowMetadata(Implementation.J4WORK, "LongConcurrentHashSet", "set", LONG_KINDS, UNLIMITED,
                        true, true, false,
                        "3: set, table, node",
                        "policy initialTableLength = 16 (the default) slots on first add; constructor argument",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.LONG)
                                .withReadme(ReadmeChart.SET_BYTES_PER_ELEMENT, 5)));
    }

    private static List<RowMetadata> j4workIntSkipLists() {
        return List.of(
                new RowMetadata(Implementation.J4WORK, "IntIntConcurrentSkipListMap", "map", INT_KINDS, UNLIMITED,
                        true, true, false,
                        "container + the index and node objects on the search path, no key object",
                        "structural: the container, and from the first insertion a head node and a head index",
                        SKIP_LIST_NOTE)
                        .withValueKinds(ValueKind.INT)
                        .withSelections(TIME),
                new RowMetadata(Implementation.J4WORK, "IntLongConcurrentSkipListMap", "map", INT_KINDS, UNLIMITED,
                        true, true, false,
                        "container + the index and node objects on the search path, no key object",
                        "structural: the container, and from the first insertion a head node and a head index",
                        SKIP_LIST_NOTE)
                        .withValueKinds(ValueKind.LONG)
                        .withSelections(TIME),
                new RowMetadata(Implementation.J4WORK, "IntDoubleConcurrentSkipListMap", "map", INT_KINDS, UNLIMITED,
                        true, true, false,
                        "container + the index and node objects on the search path, no key object",
                        "structural: the container, and from the first insertion a head node and a head index",
                        SKIP_LIST_NOTE)
                        .withValueKinds(ValueKind.DOUBLE)
                        .withSelections(TIME),
                new RowMetadata(Implementation.J4WORK, "IntObjectConcurrentSkipListMap", "map", INT_KINDS, UNLIMITED,
                        true, true, false,
                        "container + the index and node objects on the search path, no key object",
                        "structural: the container, and from the first insertion a head node and a head index",
                        SKIP_LIST_NOTE)
                        .withValueKinds(ValueKind.OBJECT)
                        .withSelections(TIME),
                new RowMetadata(Implementation.J4WORK, "IntConcurrentSkipListSet", "set", INT_KINDS, UNLIMITED,
                        true, true, false,
                        "container + the index and node objects on the search path, no key object",
                        "structural: the container, and from the first insertion a head node and a head index",
                        SKIP_LIST_NOTE)
                        .withSelections(TIME));
    }

    private static List<RowMetadata> j4workLongSkipLists() {
        return List.of(
                new RowMetadata(Implementation.J4WORK, "LongIntConcurrentSkipListMap", "map", LONG_KINDS, UNLIMITED,
                        true, true, false,
                        "container + the index and node objects on the search path, no key object",
                        "structural: the container, and from the first insertion a head node and a head index",
                        SKIP_LIST_NOTE)
                        .withValueKinds(ValueKind.INT)
                        .withSelections(TIME),
                new RowMetadata(Implementation.J4WORK, "LongLongConcurrentSkipListMap", "map", LONG_KINDS, UNLIMITED,
                        true, true, false,
                        "container + the index and node objects on the search path, no key object",
                        "structural: the container, and from the first insertion a head node and a head index",
                        SKIP_LIST_NOTE)
                        .withValueKinds(ValueKind.LONG)
                        .withSelections(TIME),
                new RowMetadata(Implementation.J4WORK, "LongDoubleConcurrentSkipListMap", "map", LONG_KINDS, UNLIMITED,
                        true, true, false,
                        "container + the index and node objects on the search path, no key object",
                        "structural: the container, and from the first insertion a head node and a head index",
                        SKIP_LIST_NOTE)
                        .withValueKinds(ValueKind.DOUBLE)
                        .withSelections(TIME),
                new RowMetadata(Implementation.J4WORK, "LongObjectConcurrentSkipListMap", "map", LONG_KINDS, UNLIMITED,
                        true, true, false,
                        "container + the index and node objects on the search path, no key object",
                        "structural: the container, and from the first insertion a head node and a head index",
                        SKIP_LIST_NOTE)
                        .withValueKinds(ValueKind.OBJECT)
                        .withSelections(TIME),
                new RowMetadata(Implementation.J4WORK, "LongConcurrentSkipListSet", "set", LONG_KINDS, UNLIMITED,
                        true, true, false,
                        "container + the index and node objects on the search path, no key object",
                        "structural: the container, and from the first insertion a head node and a head index",
                        SKIP_LIST_NOTE)
                        .withSelections(TIME));
    }

    private static List<RowMetadata> oracle() {
        return List.of(
                new RowMetadata(Implementation.EXTRACTED, "ConcurrentHashMap", "map", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "4: map, table, node, key",
                        "constant DEFAULT_CAPACITY = 16 slots on first put; constructor argument",
                        ""),
                new RowMetadata(Implementation.EXTRACTED,
                        "ConcurrentHashMap.newKeySet()",
                        "set", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "5: view, map, table, node, key",
                        "as the map: 16 slots on first add",
                        ""));
    }

    private static List<RowMetadata> fastutil1() {
        return List.of(
                new RowMetadata(Implementation.FASTUTIL, "Object2ObjectOpenHashMap", "map", GENERIC_KINDS, UNLIMITED,
                        true, false, false,
                        "3: map, key array, key",
                        "constant DEFAULT_INITIAL_SIZE = 16 expected entries: 33-slot key and value arrays (32 "
                                + "and the null-key slot)",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.OBJECT)),
                new RowMetadata(Implementation.FASTUTIL, "ObjectOpenHashSet", "set", GENERIC_KINDS, UNLIMITED,
                        true, false, false,
                        "3: set, key array, key",
                        "constant DEFAULT_INITIAL_SIZE = 16 expected entries: a 33-slot key array (32 and the "
                                + "null-key slot)",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.OBJECT)),
                new RowMetadata(Implementation.FASTUTIL,
                        "Object2ObjectArrayMap (linear scan)",
                        "map", GENERIC_KINDS, ARRAY_LIMIT,
                        true, false, false,
                        "linear scan: map, key array, then the keys",
                        "structural: exact-size key and value arrays",
                        ""),
                new RowMetadata(Implementation.FASTUTIL,
                        "ObjectArraySet (linear scan)",
                        "set", GENERIC_KINDS, ARRAY_LIMIT,
                        true, false, false,
                        "linear scan: set, array, then the keys",
                        "structural: exact-size array",
                        ""),
                new RowMetadata(Implementation.FASTUTIL, "Int2ObjectOpenHashMap", "map", INT_KINDS, UNLIMITED,
                        true, false, false,
                        "3: map, key array (hit), value array",
                        "constant DEFAULT_INITIAL_SIZE = 16 expected entries: 33-slot int and value arrays",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.INT)),
                new RowMetadata(Implementation.FASTUTIL, "Int2IntOpenHashMap", "map", INT_KINDS, UNLIMITED,
                        true, false, false,
                        "3: map, key array (hit), value array",
                        "constant DEFAULT_INITIAL_SIZE = 16 expected entries: 33-slot int and int arrays",
                        "")
                        .withValueKinds(ValueKind.INT)
                        .withSelections(TIME),
                new RowMetadata(Implementation.FASTUTIL, "Int2LongOpenHashMap", "map", INT_KINDS, UNLIMITED,
                        true, false, false,
                        "3: map, key array (hit), value array",
                        "constant DEFAULT_INITIAL_SIZE = 16 expected entries: 33-slot int and long arrays",
                        "")
                        .withValueKinds(ValueKind.LONG)
                        .withSelections(TIME),
                new RowMetadata(Implementation.FASTUTIL, "Int2DoubleOpenHashMap", "map", INT_KINDS, UNLIMITED,
                        true, false, false,
                        "3: map, key array (hit), value array",
                        "constant DEFAULT_INITIAL_SIZE = 16 expected entries: 33-slot int and double arrays",
                        "")
                        .withValueKinds(ValueKind.DOUBLE)
                        .withSelections(TIME),
                new RowMetadata(Implementation.FASTUTIL, "IntOpenHashSet", "set", INT_KINDS, UNLIMITED,
                        true, false, false,
                        "2: set, key array",
                        "constant DEFAULT_INITIAL_SIZE = 16 expected entries: a 33-slot int array",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.INT)),
                new RowMetadata(Implementation.FASTUTIL,
                        "Int2ObjectArrayMap (linear scan)",
                        "map", INT_KINDS, ARRAY_LIMIT,
                        true, false, false,
                        "linear scan: map, key array, value array",
                        "structural: exact-size int and value arrays",
                        ""),
                new RowMetadata(Implementation.FASTUTIL, "IntArraySet (linear scan)", "set", INT_KINDS, ARRAY_LIMIT,
                        true, false, false,
                        "linear scan: set, int array",
                        "structural: exact-size int array",
                        ""));
    }

    private static List<RowMetadata> fastutil2() {
        return List.of(
                new RowMetadata(Implementation.FASTUTIL, "Long2ObjectOpenHashMap", "map", LONG_KINDS, UNLIMITED,
                        true, false, false,
                        "3: map, key array (hit), value array",
                        "constant DEFAULT_INITIAL_SIZE = 16 expected entries: 33-slot long and value arrays",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.LONG)),
                new RowMetadata(Implementation.FASTUTIL, "Long2IntOpenHashMap", "map", LONG_KINDS, UNLIMITED,
                        true, false, false,
                        "3: map, key array (hit), value array",
                        "constant DEFAULT_INITIAL_SIZE = 16 expected entries: 33-slot long and int arrays",
                        "")
                        .withValueKinds(ValueKind.INT)
                        .withSelections(TIME),
                new RowMetadata(Implementation.FASTUTIL, "Long2LongOpenHashMap", "map", LONG_KINDS, UNLIMITED,
                        true, false, false,
                        "3: map, key array (hit), value array",
                        "constant DEFAULT_INITIAL_SIZE = 16 expected entries: 33-slot long and long arrays",
                        "")
                        .withValueKinds(ValueKind.LONG)
                        .withSelections(TIME),
                new RowMetadata(Implementation.FASTUTIL, "Long2DoubleOpenHashMap", "map", LONG_KINDS, UNLIMITED,
                        true, false, false,
                        "3: map, key array (hit), value array",
                        "constant DEFAULT_INITIAL_SIZE = 16 expected entries: 33-slot long and double arrays",
                        "")
                        .withValueKinds(ValueKind.DOUBLE)
                        .withSelections(TIME),
                new RowMetadata(Implementation.FASTUTIL, "LongOpenHashSet", "set", LONG_KINDS, UNLIMITED,
                        true, false, false,
                        "2: set, key array",
                        "constant DEFAULT_INITIAL_SIZE = 16 expected entries: a 33-slot long array",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.LONG)),
                new RowMetadata(Implementation.FASTUTIL,
                        "Long2ObjectArrayMap (linear scan)",
                        "map", LONG_KINDS, ARRAY_LIMIT,
                        true, false, false,
                        "linear scan: map, key array, value array",
                        "structural: exact-size long and value arrays",
                        ""),
                new RowMetadata(Implementation.FASTUTIL, "LongArraySet (linear scan)", "set", LONG_KINDS, ARRAY_LIMIT,
                        true, false, false,
                        "linear scan: set, long array",
                        "structural: exact-size long array",
                        ""));
    }

    private static List<RowMetadata> eclipse() {
        return List.of(
                new RowMetadata(Implementation.ECLIPSE, "UnifiedMap", "map", GENERIC_KINDS, UNLIMITED,
                        true, false, false,
                        "3: map, table (key and value interleaved), key",
                        "constant DEFAULT_INITIAL_CAPACITY = 8 expected entries: 16 buckets, key and value "
                                + "interleaved, allocated at construction",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.OBJECT)),
                new RowMetadata(Implementation.ECLIPSE, "UnifiedSet", "set", GENERIC_KINDS, UNLIMITED,
                        true, false, false,
                        "3: set, table, key",
                        "default constructor: a 16-slot table allocated at construction",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.OBJECT)),
                new RowMetadata(Implementation.ECLIPSE, "IntObjectHashMap", "map", INT_KINDS, UNLIMITED,
                        true, false, false,
                        "3: map, key array (hit), value array",
                        "constant DEFAULT_INITIAL_CAPACITY = 8 expected entries: 16-slot key and value arrays "
                                + "allocated at construction",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.INT)),
                new RowMetadata(Implementation.ECLIPSE, "IntIntHashMap", "map", INT_KINDS, UNLIMITED,
                        true, false, false,
                        "2: map, key and value array (interleaved, hit)",
                        "constant DEFAULT_INITIAL_CAPACITY = 8 expected entries: "
                                + "16 slots, key and value interleaved in one int array, allocated at construction",
                        "")
                        .withValueKinds(ValueKind.INT)
                        .withSelections(TIME),
                new RowMetadata(Implementation.ECLIPSE, "IntLongHashMap", "map", INT_KINDS, UNLIMITED,
                        true, false, false,
                        "3: map, key array (hit), value array",
                        "constant DEFAULT_INITIAL_CAPACITY = 8 expected entries: "
                                + "16-slot int key and long value arrays allocated at construction",
                        "")
                        .withValueKinds(ValueKind.LONG)
                        .withSelections(TIME),
                new RowMetadata(Implementation.ECLIPSE, "IntDoubleHashMap", "map", INT_KINDS, UNLIMITED,
                        true, false, false,
                        "3: map, key array (hit), value array",
                        "constant DEFAULT_INITIAL_CAPACITY = 8 expected entries: "
                                + "16-slot int key and double value arrays allocated at construction",
                        "")
                        .withValueKinds(ValueKind.DOUBLE)
                        .withSelections(TIME),
                new RowMetadata(Implementation.ECLIPSE, "IntHashSet", "set", INT_KINDS, UNLIMITED,
                        true, false, false,
                        "2: set, table",
                        "constant DEFAULT_INITIAL_CAPACITY = 16: a 16-slot int table allocated at construction",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.INT)),
                new RowMetadata(Implementation.ECLIPSE, "LongObjectHashMap", "map", LONG_KINDS, UNLIMITED,
                        true, false, false,
                        "3: map, key array (hit), value array",
                        "constant DEFAULT_INITIAL_CAPACITY = 8 expected entries: 16-slot key and value arrays "
                                + "allocated at construction",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.LONG)),
                new RowMetadata(Implementation.ECLIPSE, "LongIntHashMap", "map", LONG_KINDS, UNLIMITED,
                        true, false, false,
                        "3: map, key array (hit), value array",
                        "constant DEFAULT_INITIAL_CAPACITY = 8 expected entries: "
                                + "16-slot long key and int value arrays allocated at construction",
                        "")
                        .withValueKinds(ValueKind.INT)
                        .withSelections(TIME),
                new RowMetadata(Implementation.ECLIPSE, "LongLongHashMap", "map", LONG_KINDS, UNLIMITED,
                        true, false, false,
                        "2: map, key and value array (interleaved, hit)",
                        "constant DEFAULT_INITIAL_CAPACITY = 8 expected entries: "
                                + "16 slots, key and value interleaved in one long array, allocated at construction",
                        "")
                        .withValueKinds(ValueKind.LONG)
                        .withSelections(TIME),
                new RowMetadata(Implementation.ECLIPSE, "LongDoubleHashMap", "map", LONG_KINDS, UNLIMITED,
                        true, false, false,
                        "3: map, key array (hit), value array",
                        "constant DEFAULT_INITIAL_CAPACITY = 8 expected entries: "
                                + "16-slot long key and double value arrays allocated at construction",
                        "")
                        .withValueKinds(ValueKind.DOUBLE)
                        .withSelections(TIME),
                new RowMetadata(Implementation.ECLIPSE, "LongHashSet", "set", LONG_KINDS, UNLIMITED,
                        true, false, false,
                        "2: set, table",
                        "constant DEFAULT_INITIAL_CAPACITY = 16: a 16-slot long table allocated at construction",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.LONG)));
    }

    private static List<RowMetadata> jctools() {
        return List.of(
                new RowMetadata(Implementation.JCTOOLS, "NonBlockingHashMap", "map", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "3: map, key-value array, key",
                        "constant MIN_SIZE = 8 requested entries; the empty map holds a 66-element key-value array",
                        "An empty map already holds 13 objects: three concurrent counter tables (a 144-byte long "
                                + "array each), a 144-byte int array and the key-value array.")
                        .withSelections(TIME
                                .withRadar(KeyKind.OBJECT, KeyKind.INT)
                                .withReadme(ReadmeChart.SMALL_MAPS, 2)
                                .withReadme(ReadmeChart.MAP_LOOKUPS, 2)),
                new RowMetadata(Implementation.JCTOOLS, "NonBlockingHashSet", "set", GENERIC_KINDS, UNLIMITED,
                        true, true, false,
                        "4: set, map, key-value array, key",
                        "as the map, plus the wrapping set object",
                        "")
                        .withSelections(TIME
                                .withRadar(KeyKind.OBJECT, KeyKind.INT, KeyKind.LONG)
                                .withReadme(ReadmeChart.SMALL_SETS, 2)
                                .withReadme(ReadmeChart.SET_CONTAINS, 2)
                                .withReadme(ReadmeChart.SET_BYTES_PER_ELEMENT, 2)),
                new RowMetadata(Implementation.JCTOOLS, "NonBlockingHashMapLong", "map", LONG_KINDS, UNLIMITED,
                        true, true, false,
                        "3: map, key array (hit), value array",
                        "constant MIN_SIZE = 16 requested entries",
                        "")
                        .withNoCounterpart("no counterpart for int keys: JCTools has no int-keyed hash map")
                        .withSelections(TIME.withRadar(KeyKind.LONG)
                                .withReadme(ReadmeChart.LONG_OBJECT_MAPS, 3)),
                new RowMetadata(Implementation.JCTOOLS,
                        "NonBlockingSetInt (dense bit set)",
                        "set", INT_KINDS, UNLIMITED,
                        true, true, false,
                        "2: set, bit words",
                        "structural: bit words that grow with the largest key",
                        "Bits 0 to n-1 like the BitSet row: a non-blocking bit set stores a dense universe.")
                        .withNoCounterpart("no counterpart for long keys: JCTools has no long-keyed bit set"));
    }

    private static List<RowMetadata> scala() {
        return List.of(
                new RowMetadata(Implementation.SCALA, "TrieMap", "map", OBJECT_KINDS, UNLIMITED,
                        true, true, true,
                        "about 5: map, root indirection node, branch node (one level per five hash bits), entry "
                                + "node, key",
                        "structural: a root indirection node and an empty branch node, no table",
                        "")
                        .withSelections(TIME.withRadar(KeyKind.OBJECT)));
    }

    private static List<RowMetadata> immutable() {
        return List.of(
                new RowMetadata(Implementation.JDK, "Map.copyOf (immutable)", "map", GENERIC_KINDS, UNLIMITED,
                        false, true, false,
                        "3: map, array of key and value pairs, key",
                        "structural: exact-size open-addressing array; the empty map is a shared constant",
                        ""),
                new RowMetadata(Implementation.JDK, "Set.copyOf (immutable)", "set", GENERIC_KINDS, UNLIMITED,
                        false, true, false,
                        "3: set, array, key",
                        "structural: exact-size open-addressing array; the empty set is a shared constant",
                        ""));
    }
}
