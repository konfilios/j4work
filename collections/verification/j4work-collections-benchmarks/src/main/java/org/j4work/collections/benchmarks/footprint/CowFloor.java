package org.j4work.collections.benchmarks.footprint;

import org.j4work.collections.measurement.format.KeyKind;
import org.j4work.collections.measurement.format.SizeClass;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The computed copy-on-write floor (docs/measurements/scorecard/README.md): the least a read-mostly container can cost,
 * one holder reference plus exact-size arrays, with array headers and alignment taken from JOL's layouters under both
 * header models. Not measured on a built structure, hence "computed". The empty container shares a constant empty
 * array, so EMPTY costs the holder alone. The floor is reported up to MEDIUM only.
 *
 * <p>Layouts: object-keyed set or list {@code Object[n]} (a list is the same array as a set); object-keyed map one
 * interleaved {@code Object[2n]}; primitive set {@code int[n]} or {@code long[n]}; primitive-keyed map the key array
 * plus {@code Object[n]} of values. The holder is either a compressed reference (4 bytes) inside the owner or a
 * separate one-field object.
 */
public final class CowFloor {

    /**
     * The size of a compressed reference inside its owner; both header models use compressed references.
     */
    private static final long REFERENCE_BYTES = 4;
    private static final int PER_ENTRY_SLOTS_IN_MAP = 2;

    private final Map<HeaderModel, ModelSizes> sizes = new EnumMap<>(HeaderModel.class);

    public CowFloor() {
        this(List.of(HeaderModel.values()));
    }

    /**
     * A floor under these models only: a pass of the space scorecard computes it under {@link HeaderModel#CURRENT},
     * the layout of the JVM it runs on.
     */
    public CowFloor(List<HeaderModel> models) {
        for (final HeaderModel model : models) {
            sizes.put(model, new ModelSizes(model));
        }
    }

    /**
     * True if the floor is defined for the key kind (it is not for enum keys).
     */
    public static boolean covers(KeyKind kind, SizeClass sizeClass) {
        return kind != KeyKind.ENUM && sizeClass.fillLevel() <= SizeClass.MEDIUM.fillLevel();
    }

    /**
     * The floor under every model; {@code primitive} selects the arrays of a specialised structure over the
     * reference arrays of a generic one, and {@code holderObject} a separate holder object over an in-owner field.
     */
    public Map<HeaderModel, GraphSize> floor(String family, KeyKind kind, boolean primitive, int count,
            boolean holderObject) {
        final Map<HeaderModel, GraphSize> result = new EnumMap<>(HeaderModel.class);
        for (final HeaderModel model : sizes.keySet()) {
            result.put(model, floorUnder(sizes.get(model), family, kind, primitive, count, holderObject));
        }
        return result;
    }

    private static GraphSize floorUnder(ModelSizes model, String family, KeyKind kind, boolean primitive, int count,
            boolean holderObject) {
        final List<Object> arrays = arrays(family, kind, primitive, count);
        long bytes = REFERENCE_BYTES;
        long objects = arrays.size();
        if (holderObject) {
            bytes = model.sizeOf(new FloorHolder(new Object()));
            objects++;
        }
        for (final Object array : arrays) {
            bytes += model.sizeOf(array);
        }
        return new GraphSize(-1, bytes, -1, objects);
    }

    private static List<Object> arrays(String family, KeyKind kind, boolean primitive, int count) {
        final List<Object> arrays = new ArrayList<>();
        if (count == 0) {
            return arrays;
        }
        final boolean map = "map".equals(family);
        if (primitive && kind == KeyKind.INT) {
            arrays.add(new int[count]);
        } else if (primitive && kind == KeyKind.LONG) {
            arrays.add(new long[count]);
        } else {
            arrays.add(new Object[map ? PER_ENTRY_SLOTS_IN_MAP * count : count]);
        }
        if (map && primitive) {
            arrays.add(new Object[count]);
        }
        return arrays;
    }
}
