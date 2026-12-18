package org.j4work.collections.measurement.format;

import java.util.List;

/**
 * The classes whose fields the narrowing audit lists: what a container allocates. The JDK's counter cell is left out
 * on purpose: it is padded with the JDK-internal contention annotation, which JOL honours for the running JVM but not
 * in a simulated model, so its two layouts would not be comparable.
 */
public final class AuditedClasses {

    private static final List<String> NAMES = List.of(
            "org.j4work.collections.chm.internal.table.ConcurrentHashTable",
            "org.j4work.collections.chm.readable.ObjectObjectConcurrentHashMap",
            "org.j4work.collections.chm.generic.set.ObjectConcurrentHashSet",
            "org.j4work.collections.chm.generic.map.ConcurrentHashMapKeySetView",
            "org.j4work.collections.chm.generic.map.MapNode",
            "org.j4work.collections.chm.generic.map.MapTreeNode",
            "org.j4work.collections.chm.generic.set.SetNode",
            "org.j4work.collections.chm.generic.set.SetTreeNode",
            "org.j4work.collections.chm.internal.bin.TreeBin",
            "org.j4work.collections.chm.internal.bin.ForwardingNode",
            "org.j4work.collections.chm.internal.bin.ReservationNode",
            "org.j4work.collections.chm.internal.table.CounterCell",
            "org.j4work.collections.chm.internal.table.Traverser",
            "org.j4work.collections.reference.chm.ConcurrentHashMap",
            "org.j4work.collections.reference.chm.ConcurrentHashMap$Node",
            "org.j4work.collections.reference.chm.ConcurrentHashMap$TreeNode",
            "org.j4work.collections.reference.chm.ConcurrentHashMap$TreeBin",
            "java.util.HashMap",
            "java.util.HashMap$Node",
            "java.util.HashMap$TreeNode",
            "java.util.LinkedHashMap$Entry",
            "java.util.HashSet",
            "java.util.TreeMap",
            "java.util.TreeMap$Entry",
            "java.util.concurrent.ConcurrentSkipListMap",
            "java.util.concurrent.ConcurrentSkipListMap$Node",
            "java.util.concurrent.ConcurrentSkipListMap$Index",
            "java.util.concurrent.CopyOnWriteArrayList",
            "java.util.concurrent.CopyOnWriteArraySet",
            "java.util.concurrent.ConcurrentHashMap",
            "java.util.concurrent.ConcurrentHashMap$KeySetView",
            "java.util.concurrent.ConcurrentHashMap$ForwardingNode",
            "java.util.concurrent.ConcurrentHashMap$ReservationNode",
            "java.util.concurrent.ConcurrentHashMap$Traverser");

    private AuditedClasses() {
    }

    public static List<String> names() {
        return NAMES;
    }

    /**
     * Who wrote the class: the extracted oracle, j4work, or (everything else audited) the JDK.
     */
    public static Implementation implementationOf(String className) {
        if (className.startsWith("org.j4work.collections.reference.")) {
            return Implementation.EXTRACTED;
        }
        if (className.startsWith("org.j4work.collections.")) {
            return Implementation.J4WORK;
        }
        return Implementation.JDK;
    }
}
