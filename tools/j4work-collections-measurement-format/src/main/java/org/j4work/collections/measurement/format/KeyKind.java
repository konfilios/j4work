package org.j4work.collections.measurement.format;

/**
 * The key kinds a row can be measured with (dimension group F of the framework). A generic structure stores
 * references, so its bytes are the same for any reference key; ints and longs are kinds only because the specialised
 * structures take them as primitives. On the {@link #INT} and {@link #LONG} kinds the generic structures are measured
 * with boxed keys, as the baseline the specialised structures are read against.
 */
public enum KeyKind {
    OBJECT("object keys", "distinct String keys of equal length (8 characters), values are separate Strings"),
    INT("int keys", "int keys of 1,000,000 and above: the specialised structures take them as primitives, the "
            + "generic structures as distinct boxed Integer objects outside the box cache; values (maps) are Integer "
            + "objects for every row"),
    LONG("long keys", "long keys of 1,000,000 and above: the specialised structures take them as primitives, the "
            + "generic structures as distinct boxed Long objects outside the box cache; values (maps) are Integer "
            + "objects for every row"),
    ENUM("enum keys", "the constants of a 16-constant enum; no more than 16 entries exist");

    private final String label;
    private final String inputData;

    KeyKind(String label, String inputData) {
        this.label = label;
        this.inputData = inputData;
    }

    public String label() {
        return label;
    }

    /**
     * The input data of the key kind, as stated in the rendered page.
     */
    public String inputData() {
        return inputData;
    }

    /**
     * Whether a specialised structure can take this kind of key as a primitive.
     */
    public boolean hasPrimitiveForm() {
        return this == INT || this == LONG;
    }
}
