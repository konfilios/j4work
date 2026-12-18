package org.j4work.collections.measurement.format;

/**
 * The value kinds a map row can be measured with. Only a map has values; a set and a list have no value kind. A
 * primitive value kind exists only together with a primitive key kind (see {@link MapShape}): no library measured here
 * has an object-keyed map with primitive values.
 */
public enum ValueKind {
    OBJECT("object values", "separate objects, one per entry, as stated for the key kind"),
    INT("int values", "int values equal to the key, stored as primitives by the specialised maps and as distinct "
            + "boxed Integer objects by the generic maps"),
    LONG("long values", "long values equal to the key, stored as primitives by the specialised maps and as distinct "
            + "boxed Long objects by the generic maps"),
    DOUBLE("double values", "double values equal to the key, stored as primitives by the specialised maps and as "
            + "distinct boxed Double objects by the generic maps");

    private final String label;
    private final String inputData;

    ValueKind(String label, String inputData) {
        this.label = label;
        this.inputData = inputData;
    }

    public String label() {
        return label;
    }

    /**
     * The input data of the value kind, as stated in the rendered page.
     */
    public String inputData() {
        return inputData;
    }

    /**
     * Whether a specialised map stores this kind of value as a primitive.
     */
    public boolean hasPrimitiveForm() {
        return this != OBJECT;
    }
}
