package org.j4work.collections.benchmarks.subject;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.MapShape;
import org.j4work.collections.measurement.format.ValueKind;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * The input data of one measurement: {@code count} distinct keys of one {@link KeyKind}.
 *
 * <p>Every key, and every value, is its own object, created fresh, so the container is the only thing that can share
 * them. The input data of an {@link KeyKind#INT} or {@link KeyKind#LONG} kind is either <em>boxed</em> (the keys are
 * distinct {@code Integer} or {@code Long} objects, for the generic structures) or <em>primitive</em> (the keys are in
 * an {@code int[]} or {@code long[]}, for the specialised structures). Keys are the only thing that differs between the
 * two: the values of every map row are the same {@code Integer} objects. Boxed keys are 1,000,000 and above: {@code
 * Integer.valueOf} and {@code Long.valueOf} return cached, shared boxes for -128 to 127, which would hide the cost of
 * boxing (dimension A7). String keys are the decimal digits of 10,000,000 plus the index, so all have the same length
 * of eight characters up to 90 million keys. The key and value objects are the <em>payload</em>: the scorecard reports
 * bytes with and without them.
 */
public final class Keys {

    private static final List<EnumKey> ENUM_UNIVERSE = List.of(EnumKey.values());
    private static final int KEY_BASE = 1_000_000;
    private static final int STRING_KEY_BASE = 10_000_000;
    private static final int STRING_VALUE_BASE = 20_000_000;
    private static final int INTEGER_VALUE_BASE = 3_000_000;

    private final KeyKind kind;
    private final boolean primitive;
    private final int count;
    private final Object[] objectKeys;
    private final Object[] values;
    private final int[] intKeys;
    private final long[] longKeys;
    private final int[] intValues;
    private final long[] longValues;
    private final double[] doubleValues;
    /**
     * The key number of slot {@code i} is {@code firstKey + order[i]}; null means {@code firstKey + i}.
     */
    private final int[] order;
    private final int firstKey;
    private final boolean indexValues;
    private final ValueKind valueKind;

    private Keys(KeyKind kind, boolean primitive, int count, int[] order, int firstKey, boolean indexValues,
            ValueKind valueKind) {
        this.valueKind = valueKind;
        this.kind = kind;
        this.primitive = primitive;
        this.count = count;
        this.order = order;
        this.firstKey = firstKey;
        this.indexValues = indexValues;
        this.objectKeys = new Object[primitive ? 0 : count];
        this.values = new Object[count];
        this.intKeys = new int[primitive && kind == KeyKind.INT ? count : 0];
        this.longKeys = new long[primitive && kind == KeyKind.LONG ? count : 0];
        final boolean indexedPrimitiveValues = indexValues && primitive;
        this.intValues = new int[indexedPrimitiveValues && valueKind == ValueKind.INT ? count : 0];
        this.longValues = new long[indexedPrimitiveValues && valueKind == ValueKind.LONG ? count : 0];
        this.doubleValues = new double[indexedPrimitiveValues && valueKind == ValueKind.DOUBLE ? count : 0];
    }

    /**
     * Creates the input data with reference keys (boxed, for the int and long kinds); for {@link KeyKind#ENUM} the
     * count must not exceed the 16 constants.
     */
    public static Keys create(KeyKind kind, int count) {
        return create(kind, count, false);
    }

    /**
     * Creates the input data; {@code primitive} puts int and long keys in arrays instead of boxing them.
     */
    public static Keys create(KeyKind kind, int count, boolean primitive) {
        return create(kind, count, primitive, ValueKind.OBJECT);
    }

    /**
     * Creates the input data of a map shape: for a primitive value kind every value equals its key, as a distinct
     * boxed {@code Integer}, {@code Long} or {@code Double} for a generic map (the specialised maps read the key
     * arrays and store the value as a primitive); the object value kind is as above.
     */
    public static Keys create(KeyKind kind, int count, boolean primitive, ValueKind valueKind) {
        if (primitive && !kind.hasPrimitiveForm()) {
            throw new IllegalArgumentException(kind + " keys have no primitive form");
        }
        if (!MapShape.isAllowed(kind, valueKind)) {
            throw new IllegalArgumentException(kind + " keys with " + valueKind + " values are not a map shape");
        }
        final Keys keys = new Keys(kind, primitive, count, null, 0, false, valueKind);
        for (int index = 0; index < count; index++) {
            keys.fill(index);
        }
        return keys;
    }

    /**
     * The input data of the time scorecard: the keys numbered {@code firstKey} to {@code firstKey + count - 1} placed
     * in slots in the order of a permutation fixed by {@code seed}, and the value of slot {@code i} is the {@code
     * Integer} {@code VALUE_BASE + i} for every kind, so a map hit reveals its own slot (a data dependence for the
     * lookup chain). Two sets of input data of the same kind and count with first keys {@code 0} and {@code count} are
     * disjoint: no key of one equals a key of the other. An enum kind has no such second set (the constants are all
     * used).
     */
    public static Keys createForTime(KeyKind kind, int count, boolean primitive, int firstKey, long seed) {
        return createForTime(kind, count, primitive, firstKey, seed, ValueKind.OBJECT);
    }

    /**
     * The input data of the time scorecard for a map shape: as above, and for a primitive value kind the value of slot
     * {@code i} is {@code VALUE_BASE + i} in that kind, as a boxed {@code Integer}, {@code Long} or {@code Double} for
     * a generic row and as a primitive in {@code intValue}, {@code longValue} or {@code doubleValue} for a row with
     * primitive keys. The boxed value is kept for a primitive row as well, so that the floor of the harness reads the
     * same value for every row of a shape.
     */
    public static Keys createForTime(KeyKind kind, int count, boolean primitive, int firstKey, long seed,
            ValueKind valueKind) {
        if (!MapShape.isAllowed(kind, valueKind)) {
            throw new IllegalArgumentException(kind + " keys with " + valueKind + " values are not a map shape");
        }
        if (primitive && !kind.hasPrimitiveForm()) {
            throw new IllegalArgumentException(kind + " keys have no primitive form");
        }
        if (kind == KeyKind.ENUM) {
            throw new IllegalArgumentException("enum keys have no disjoint second set and are not timed");
        }
        final int[] permutation = new int[count];
        for (int index = 0; index < count; index++) {
            permutation[index] = index;
        }
        final Random random = new Random(seed);
        for (int index = count - 1; index > 0; index--) {
            final int other = random.nextInt(index + 1);
            final int swap = permutation[index];
            permutation[index] = permutation[other];
            permutation[other] = swap;
        }
        final Keys keys = new Keys(kind, primitive, count, permutation, firstKey, true, valueKind);
        for (int index = 0; index < count; index++) {
            keys.fill(index);
        }
        return keys;
    }

    /**
     * The slot a value of the time input data belongs to: the inverse of the value of slot {@code i}.
     */
    public static int slotOfValue(Object value) {
        if (value instanceof Integer integer) {
            return integer - INTEGER_VALUE_BASE;
        }
        return slotOfWideValue(value);
    }

    private static int slotOfWideValue(Object value) {
        if (value instanceof Long wide) {
            return (int) (wide - INTEGER_VALUE_BASE);
        }
        if (value instanceof Double real) {
            return (int) (real - INTEGER_VALUE_BASE);
        }
        throw new IllegalArgumentException("not a value of the time input data: " + value);
    }

    /**
     * The slot an {@code int} value of the time input data belongs to.
     */
    public static int slotOfIntValue(int value) {
        return value - INTEGER_VALUE_BASE;
    }

    /**
     * The slot a {@code long} value of the time input data belongs to.
     */
    public static int slotOfLongValue(long value) {
        return (int) (value - INTEGER_VALUE_BASE);
    }

    /**
     * The slot a {@code double} value of the time input data belongs to; exact, the values are whole numbers below
     * 2^53.
     */
    public static int slotOfDoubleValue(double value) {
        return (int) (value - INTEGER_VALUE_BASE);
    }

    private int keyNumber(int index) {
        return firstKey + (order == null ? index : order[index]);
    }

    private void fill(int index) {
        final int number = keyNumber(index);
        switch (kind) {
            case OBJECT -> {
                objectKeys[index] = String.valueOf(STRING_KEY_BASE + number);
                values[index] = indexValues ? Integer.valueOf(INTEGER_VALUE_BASE + index)
                        : String.valueOf(STRING_VALUE_BASE + index);
            }
            case INT -> {
                if (primitive) {
                    intKeys[index] = KEY_BASE + number;
                } else {
                    objectKeys[index] = Integer.valueOf(KEY_BASE + number);
                }
                values[index] = Integer.valueOf(INTEGER_VALUE_BASE + index);
            }
            case LONG -> {
                if (primitive) {
                    longKeys[index] = KEY_BASE + (long) number;
                } else {
                    objectKeys[index] = Long.valueOf(KEY_BASE + (long) number);
                }
                values[index] = Integer.valueOf(INTEGER_VALUE_BASE + index);
            }
            case ENUM -> {
                objectKeys[index] = ENUM_UNIVERSE.get(index);
                values[index] = Integer.valueOf(INTEGER_VALUE_BASE + index);
            }
            default -> throw new IllegalStateException("unhandled key kind " + kind);
        }
        if (valueKind.hasPrimitiveForm()) {
            fillPrimitiveKindValue(index, number);
        }
    }

    private void fillPrimitiveKindValue(int index, int number) {
        if (!indexValues) {
            values[index] = boxedValueEqualToKey(KEY_BASE + (long) number);
            return;
        }
        final int slotValue = INTEGER_VALUE_BASE + index;
        values[index] = boxedValueEqualToKey(slotValue);
        if (primitive) {
            switch (valueKind) {
                case INT -> intValues[index] = slotValue;
                case LONG -> longValues[index] = slotValue;
                case DOUBLE -> doubleValues[index] = slotValue;
                case OBJECT -> throw new IllegalStateException("object values are not primitive");
            }
        }
    }

    private Object boxedValueEqualToKey(long keyNumber) {
        return switch (valueKind) {
            case INT -> Integer.valueOf((int) keyNumber);
            case LONG -> Long.valueOf(keyNumber);
            case DOUBLE -> Double.valueOf((double) keyNumber);
            case OBJECT -> throw new IllegalStateException("object values are not equal to the key");
        };
    }

    public KeyKind kind() {
        return kind;
    }

    /**
     * Whether the keys are primitive ({@code int[]} or {@code long[]}) rather than reference objects.
     */
    public boolean primitive() {
        return primitive;
    }

    public int count() {
        return count;
    }

    /**
     * The key at the index of an object-keyed or boxed kind.
     */
    public Object key(int index) {
        return objectKeys[index];
    }

    public Object value(int index) {
        return values[index];
    }

    /**
     * The {@code int} value of the slot, for primitive-keyed time input data with {@link ValueKind#INT} values.
     */
    public int intValue(int index) {
        return intValues[index];
    }

    /**
     * The {@code long} value of the slot, for primitive-keyed time input data with {@link ValueKind#LONG} values.
     */
    public long longValue(int index) {
        return longValues[index];
    }

    /**
     * The {@code double} value of the slot, for primitive-keyed time input data with {@link ValueKind#DOUBLE} values.
     */
    public double doubleValue(int index) {
        return doubleValues[index];
    }

    public int intKey(int index) {
        return intKeys[index];
    }

    public long longKey(int index) {
        return longKeys[index];
    }

    /**
     * The identity set of all key and value objects; the walker excludes what only they reach from "structure".
     */
    public Set<Object> payloadRoots() {
        final Set<Object> roots = Collections.newSetFromMap(new IdentityHashMap<>());
        Collections.addAll(roots, objectKeys);
        Collections.addAll(roots, values);
        return roots;
    }
}
