package org.j4work.collections.measurement.format;

import java.util.Locale;

/**
 * The shape of a map: the kind of its keys and the kind of its values. The shape decides which page a map row is
 * compared on and which classes of the other libraries are its counterparts. A primitive value kind is allowed only
 * with a primitive key kind.
 *
 * @param keyKind   the kind of the keys
 * @param valueKind the kind of the values
 */
public record MapShape(KeyKind keyKind, ValueKind valueKind) {

    private static final String OBJECT_VALUED_SUFFIX = "-keys";
    private static final String PRIMITIVE_VALUED_INFIX = "-keys-";
    private static final String PRIMITIVE_VALUED_SUFFIX = "-values";
    private static final String TOKEN_SEPARATOR = "-";
    /**
     * The key kind and the value kind of a primitive-valued token.
     */
    private static final int PRIMITIVE_VALUED_TOKEN_PARTS = 2;

    /**
     * Refuses a shape with primitive values and keys that have no primitive form.
     */
    public MapShape {
        if (!isAllowed(keyKind, valueKind)) {
            throw new IllegalArgumentException("a map with " + keyKind.label() + " and " + valueKind.label()
                    + " is not a shape: a primitive value kind needs a primitive key kind");
        }
    }

    /**
     * Whether a map can have this kind of keys and this kind of values.
     */
    public static boolean isAllowed(KeyKind keyKind, ValueKind valueKind) {
        return !valueKind.hasPrimitiveForm() || keyKind.hasPrimitiveForm();
    }

    /**
     * The id of the shape for file names and data keys. The object-valued shapes keep the ids the pages carry today
     * ({@code object-keys}, {@code int-keys}, {@code long-keys}); a primitive-valued shape names both kinds, as in
     * {@code int-keys-long-values}.
     */
    public String id() {
        final String key = keyKind.name().toLowerCase(Locale.ROOT);
        if (valueKind == ValueKind.OBJECT) {
            return keysId(keyKind);
        }
        return key + PRIMITIVE_VALUED_INFIX + valueKind.name().toLowerCase(Locale.ROOT)
                + PRIMITIVE_VALUED_SUFFIX;
    }

    /**
     * The id of the cells of a row that has no value kind (a set or a list): the id of the object-valued shape of the
     * same keys, such as {@code int-keys}.
     */
    public static String keysId(KeyKind keyKind) {
        return keyKind.name().toLowerCase(Locale.ROOT) + OBJECT_VALUED_SUFFIX;
    }

    /**
     * The token of the shape in the second part of a time cell: the key kind name for an object-valued shape ({@code
     * OBJECT}, {@code INT}, {@code LONG}, as the recorded cells carry it), and the key kind and the value kind joined
     * by a hyphen for a primitive-valued shape ({@code INT-LONG}).
     */
    public String toToken() {
        if (valueKind == ValueKind.OBJECT) {
            return keyKind.name();
        }
        return keyKind.name() + TOKEN_SEPARATOR + valueKind.name();
    }

    /**
     * The shape of a token written by {@link #toToken()}; a token that names no shape is refused, naming it.
     */
    public static MapShape fromToken(String token) {
        final String[] parts = token.split(TOKEN_SEPARATOR, -1);
        try {
            if (parts.length == 1) {
                return new MapShape(KeyKind.valueOf(parts[0]), ValueKind.OBJECT);
            }
            if (parts.length == PRIMITIVE_VALUED_TOKEN_PARTS && parts[1].length() > 0
                    && ValueKind.valueOf(parts[1]).hasPrimitiveForm()) {
                return new MapShape(KeyKind.valueOf(parts[0]), ValueKind.valueOf(parts[1]));
            }
        } catch (IllegalArgumentException unknown) {
            throw new IllegalArgumentException("not a map shape token: '" + token + "'", unknown);
        }
        throw new IllegalArgumentException("not a map shape token: '" + token + "'");
    }
}
