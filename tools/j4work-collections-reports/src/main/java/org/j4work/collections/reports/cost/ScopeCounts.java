package org.j4work.collections.reports.cost;

/**
 * The counts of one scope.
 *
 * @param id             the scope id
 * @param classes        the declared types: top-level and nested, no synthetic or anonymous class
 * @param publicMethods  declared methods that are public
 * @param protectedMethods declared methods that are protected
 * @param packagePrivateMethods declared methods with no access modifier
 * @param privateMethods declared methods that are private
 * @param constructors   declared constructors
 * @param codeLines      code lines of the source files of the scope
 */
public record ScopeCounts(String id, int classes, int publicMethods, int protectedMethods, int packagePrivateMethods,
        int privateMethods, int constructors, int codeLines) {

    /**
     * The declared methods: the sum of the four visibilities.
     */
    public int methods() {
        return publicMethods + protectedMethods + packagePrivateMethods + privateMethods;
    }
}
