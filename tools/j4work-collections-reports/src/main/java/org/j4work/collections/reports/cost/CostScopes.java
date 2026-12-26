package org.j4work.collections.reports.cost;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The scopes of the cost counts. The eight package scopes of the chm module partition it: every type of the module is
 * in exactly one of them. {@code primitive-shared} holds the key-typed nodes, iterators and spliterators of
 * {@code chm.internal.primitive} and the collectors of {@code chm.primitive}, which the primitive maps and the
 * primitive sets use alike, so they split between neither.
 */
public final class CostScopes {

    /**
     * The module directory that holds the hash map packages. It holds other packages too, so the directory is not the
     * scope {@code chm-module}, which covers only the packages of the eight package scopes.
     */
    public static final String CHM_MODULE = "collections/core/j4work-collections";

    private static final String BASE = "org.j4work.collections.chm";

    private CostScopes() {
    }

    /**
     * Every scope, in the order of the specification.
     */
    public static List<ScopeRule> all() {
        final List<ScopeRule> all = new ArrayList<>(packageScopes());
        all.add(new ScopeRule("jdk", "collections/reference/j4work-collections-chm-reference",
                Set.of("org.j4work.collections.reference.chm"), "ConcurrentHashMap"));
        all.add(new ScopeRule("chm-module", CHM_MODULE, hashMapPackages(), null));
        all.add(wholeModule("eclipse-module", "collections/adapters/j4work-collections-eclipse"));
        all.add(wholeModule("fastutil-module", "collections/adapters/j4work-collections-fastutil"));
        all.add(wholeModule("primitive-module", "collections/core/j4work-collections-api"));
        all.add(wholeModule("function-module", "function/j4work-function"));
        return List.copyOf(all);
    }

    /**
     * The eight scopes that partition the chm module.
     */
    public static List<ScopeRule> packageScopes() {
        return List.of(
                chmPackages("generic-map", BASE + ".generic.map"),
                chmPackages("table", BASE + ".internal.table"),
                chmPackages("bin", BASE + ".internal.bin"),
                chmPackages("shared", BASE, BASE + ".internal.collection"),
                chmPackages("generic-set", BASE + ".generic.set"),
                chmPackages("primitive-map", BASE + ".primitive.map"),
                chmPackages("primitive-set", BASE + ".primitive.set"),
                chmPackages("primitive-shared", BASE + ".internal.primitive", BASE + ".primitive"));
    }

    private static Set<String> hashMapPackages() {
        final Set<String> packages = new LinkedHashSet<>();
        for (final ScopeRule scope : packageScopes()) {
            packages.addAll(scope.packages());
        }
        return Set.copyOf(packages);
    }

    private static ScopeRule chmPackages(String id, String... packages) {
        return new ScopeRule(id, CHM_MODULE, Set.of(packages), null);
    }

    private static ScopeRule wholeModule(String id, String module) {
        return new ScopeRule(id, module, Set.of(), null);
    }
}
