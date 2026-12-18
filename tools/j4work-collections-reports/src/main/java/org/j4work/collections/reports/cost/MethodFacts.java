package org.j4work.collections.reports.cost;

/**
 * What the counts need to know about one method of a compiled class.
 *
 * @param name        the method name as the class file spells it ({@code <init>} for a constructor)
 * @param accessFlags the {@code access_flags} item of the method
 * @param synthetic   whether the compiler marked it synthetic, by the flag or by the {@code Synthetic} attribute
 */
public record MethodFacts(String name, int accessFlags, boolean synthetic) {

    private static final int ACCESS_PUBLIC = 0x0001;
    private static final int ACCESS_PRIVATE = 0x0002;
    private static final int ACCESS_PROTECTED = 0x0004;
    private static final int ACCESS_BRIDGE = 0x0040;

    /**
     * Whether the method is one the source declared and that is not a constructor or a static initialiser: neither
     * synthetic, nor a bridge, nor named {@code <init>} or {@code <clinit>}.
     */
    public boolean isDeclaredMethod() {
        return !synthetic && !isBridge() && !isConstructor() && !"<clinit>".equals(name);
    }

    /**
     * Whether the method is a constructor the source declared (or the compiler's default one, which is not synthetic).
     */
    public boolean isDeclaredConstructor() {
        return !synthetic && isConstructor();
    }

    /**
     * The visibility of the method: {@code public}, {@code protected}, {@code private} or {@code packagePrivate}.
     */
    public String visibility() {
        if ((accessFlags & ACCESS_PUBLIC) != 0) {
            return "public";
        }
        if ((accessFlags & ACCESS_PROTECTED) != 0) {
            return "protected";
        }
        if ((accessFlags & ACCESS_PRIVATE) != 0) {
            return "private";
        }
        return "packagePrivate";
    }

    private boolean isBridge() {
        return (accessFlags & ACCESS_BRIDGE) != 0;
    }

    private boolean isConstructor() {
        return "<init>".equals(name);
    }
}
