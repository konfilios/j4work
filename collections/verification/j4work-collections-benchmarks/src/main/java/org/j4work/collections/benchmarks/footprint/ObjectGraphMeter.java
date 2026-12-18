package org.j4work.collections.benchmarks.footprint;

import org.j4work.collections.chm.TablePolicy;
import org.j4work.collections.benchmarks.subject.RawFields;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Walks the object graph of a container and sums instance sizes under every header model at once. JOL's own graph
 * walker cannot lay out under a simulated model (its {@code GraphLayout} always uses the running JVM), so this walker
 * does the traversal and asks a JOL layouter for each size. With {@link HeaderModel#CURRENT} it must agree with
 * {@code GraphLayout.totalSize()}; a unit test and the generator check that.
 *
 * <p>Not walked and not counted, because they are shared per-JVM singletons and not part of any container:
 * {@code Class} and class loader objects, enum constants, arrays of enum constants (the key universe that
 * {@code EnumMap} and {@code EnumSet} share) and the {@code TablePolicy} of a j4work table (one policy object is
 * shared by every table built with it; the table's reference to it is a field and is counted).
 *
 * <p>Objects reachable from a payload root (a key or value object) are counted in the total but not in the structure.
 */
public final class ObjectGraphMeter {

    private final Map<HeaderModel, ModelSizes> sizes = new EnumMap<>(HeaderModel.class);
    private final Map<Class<?>, long[]> offsetsByClass = new HashMap<>();

    public ObjectGraphMeter() {
        this(List.of(HeaderModel.values()));
    }

    /**
     * A meter that sums under these models only: a pass of the space scorecard measures under {@link
     * HeaderModel#CURRENT} alone, the layout of the JVM it runs on.
     */
    public ObjectGraphMeter(List<HeaderModel> models) {
        for (final HeaderModel model : models) {
            sizes.put(model, new ModelSizes(model));
        }
    }

    /**
     * Measures the graph rooted at {@code root}; {@code payloadRoots} compares by identity.
     */
    public Map<HeaderModel, GraphSize> measure(Object root, Set<Object> payloadRoots) {
        final Map<HeaderModel, long[]> sums = new EnumMap<>(HeaderModel.class);
        for (final HeaderModel model : sizes.keySet()) {
            sums.put(model, new long[GraphSizeFields.COUNT]);
        }
        final Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        final Deque<Object> structure = new ArrayDeque<>();
        final Deque<Object> payload = new ArrayDeque<>();
        visited.add(root);
        structure.push(root);
        while (!structure.isEmpty() || !payload.isEmpty()) {
            final boolean inPayload = structure.isEmpty();
            final Object current = inPayload ? payload.pop() : structure.pop();
            addSizes(sums, current, inPayload);
            pushChildren(current, inPayload, payloadRoots, visited, structure, payload);
        }
        final Map<HeaderModel, GraphSize> result = new EnumMap<>(HeaderModel.class);
        sums.forEach((model, sum) -> result.put(model, GraphSizeFields.toRecord(sum)));
        return result;
    }

    /**
     * The {@code Class} objects the graph reaches, which {@link #measure} leaves out. A container that keeps a field
     * updater (Scala's {@code TrieMap} does) reaches its classes, and a walker that follows them, as JOL's does,
     * counts the whole class metadata of the JVM behind them; the cross-check against JOL subtracts what these
     * classes reach.
     */
    public Set<Object> reachedClasses(Object root) {
        final Set<Object> classes = Collections.newSetFromMap(new IdentityHashMap<>());
        final Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        final Deque<Object> pending = new ArrayDeque<>();
        visited.add(root);
        pending.push(root);
        while (!pending.isEmpty()) {
            final Object parent = pending.pop();
            final Class<?> type = parent.getClass();
            final List<Object> children = new ArrayList<>();
            if (type.isArray()) {
                if (!type.getComponentType().isPrimitive()) {
                    children.addAll(Arrays.asList((Object[]) parent));
                }
            } else {
                for (final long offset : offsetsByClass.computeIfAbsent(type, RawFields::referenceOffsets)) {
                    children.add(RawFields.readAt(parent, offset));
                }
            }
            for (final Object child : children) {
                if (child instanceof Class<?>) {
                    classes.add(child);
                } else if (child != null && !isSharedSingleton(child) && visited.add(child)) {
                    pending.push(child);
                }
            }
        }
        return classes;
    }

    private void addSizes(Map<HeaderModel, long[]> sums, Object object, boolean inPayload) {
        for (final HeaderModel model : sizes.keySet()) {
            GraphSizeFields.add(sums.get(model), sizes.get(model).sizeOf(object), inPayload);
        }
    }

    private void pushChildren(Object parent, boolean parentInPayload, Set<Object> payloadRoots, Set<Object> visited,
            Deque<Object> structure, Deque<Object> payload) {
        final Class<?> type = parent.getClass();
        if (type.isArray()) {
            if (!type.getComponentType().isPrimitive()) {
                for (final Object element : (Object[]) parent) {
                    pushChild(element, parentInPayload, payloadRoots, visited, structure, payload);
                }
            }
            return;
        }
        for (final long offset : offsetsByClass.computeIfAbsent(type, RawFields::referenceOffsets)) {
            pushChild(RawFields.readAt(parent, offset), parentInPayload, payloadRoots, visited, structure, payload);
        }
    }

    private void pushChild(Object child, boolean parentInPayload, Set<Object> payloadRoots, Set<Object> visited,
            Deque<Object> structure, Deque<Object> payload) {
        if (child == null || isSharedSingleton(child)) {
            return;
        }
        if (!visited.add(child)) {
            return;
        }
        if (parentInPayload || payloadRoots.contains(child)) {
            payload.push(child);
        } else {
            structure.push(child);
        }
    }

    private static boolean isSharedSingleton(Object object) {
        if (object instanceof Class || object instanceof ClassLoader || object instanceof Enum
                || object instanceof TablePolicy) {
            return true;
        }
        final Class<?> type = object.getClass();
        return type.isArray() && Enum.class.isAssignableFrom(type.getComponentType());
    }
}
