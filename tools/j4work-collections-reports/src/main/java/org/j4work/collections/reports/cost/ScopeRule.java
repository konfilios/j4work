package org.j4work.collections.reports.cost;

import java.util.Set;

/**
 * One scope of the cost counts: which classes and source files of one module belong to it.
 *
 * @param id           the scope id as the data file names it
 * @param module       the module directory below the repository root
 * @param packages     the packages (with dots) the scope covers, each without its sub-packages; empty means every
 *                     package of the module
 * @param topLevelName the simple name of the one top-level type the scope covers, with all its nested types, or
 *                     {@code null} for every type of the packages
 */
public record ScopeRule(String id, String module, Set<String> packages, String topLevelName) {

    /**
     * Whether a type, or a source file of that top-level type, belongs to the scope.
     *
     * @param packageName       the package of the type, with dots
     * @param topLevelSimpleName the simple name of its outermost type
     */
    public boolean covers(String packageName, String topLevelSimpleName) {
        final boolean packageCovered = packages.isEmpty() || packages.contains(packageName);
        return packageCovered && (topLevelName == null || topLevelName.equals(topLevelSimpleName));
    }
}
