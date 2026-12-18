package org.j4work.collections.reports.cost;

import java.util.List;

/**
 * What the counts need to know about one compiled class.
 *
 * @param internalName the class name with slashes, as the constant pool holds it ({@code java/util/Map$Entry})
 * @param accessFlags  the {@code access_flags} item of the class
 * @param synthetic    whether the compiler marked the class synthetic, by the flag or by the {@code Synthetic}
 *                     attribute
 * @param methods      the methods of the class, in the order of the file
 */
public record ClassFacts(String internalName, int accessFlags, boolean synthetic, List<MethodFacts> methods) {

    private static final int ACCESS_MODULE = 0x8000;
    private static final String PACKAGE_INFO = "package-info";

    /**
     * The package name with dots, empty for the unnamed package.
     */
    public String packageName() {
        final int slash = internalName.lastIndexOf('/');
        return slash < 0 ? "" : internalName.substring(0, slash).replace('/', '.');
    }

    /**
     * The simple name of the outermost class this one is declared in (the class itself when it is top-level).
     */
    public String topLevelName() {
        final String simple = internalName.substring(internalName.lastIndexOf('/') + 1);
        final int dollar = simple.indexOf('$');
        return dollar < 0 ? simple : simple.substring(0, dollar);
    }

    /**
     * Whether this is a type the source declared: not a module descriptor, not a {@code package-info}, not synthetic
     * and not an anonymous class (whose name ends in digits after the last {@code $}).
     */
    public boolean isDeclaredType() {
        if (synthetic || (accessFlags & ACCESS_MODULE) != 0 || PACKAGE_INFO.equals(topLevelName())) {
            return false;
        }
        return !isAnonymous();
    }

    private boolean isAnonymous() {
        final int dollar = internalName.lastIndexOf('$');
        if (dollar < 0 || dollar == internalName.length() - 1) {
            return false;
        }
        return internalName.substring(dollar + 1).chars().allMatch(Character::isDigit);
    }
}
