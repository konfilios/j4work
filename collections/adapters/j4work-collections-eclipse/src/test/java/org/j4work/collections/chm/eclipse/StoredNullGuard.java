package org.j4work.collections.chm.eclipse;

import java.nio.charset.StandardCharsets;
import org.jspecify.annotations.Nullable;

/**
 * Fails a test when the stand-in for null that the object-valued adapters keep in their tables is seen outside them.
 * The stand-in is a class that stays inside the adapters' package; the tests recognise it by its simple name, so that
 * they need no access to it. A user function, predicate or procedure of a test passes each argument through
 * {@link #check(Object)}, so that a stand-in handed to user code fails the step that handed it. The elements of a
 * result are checked by {@link ResultForms}, which has no form for the class, and the bytes of a serialized map by
 * {@link #checkBytes(byte[])}.
 */
public final class StoredNullGuard {

    private static final String STAND_IN_NAME = "StoredNull";

    private StoredNullGuard() {
    }

    /**
     * Returns the argument unchanged, or fails with an {@link AssertionError} if it is the stand-in for null.
     */
    public static <T extends @Nullable Object> T check(T argument) {
        if (argument != null && STAND_IN_NAME.equals(argument.getClass().getSimpleName())) {
            throw new AssertionError("the stand-in for null was handed to user code: " + argument.getClass().getName());
        }
        return argument;
    }

    /**
     * Fails with an {@link AssertionError} if the bytes name the class of the stand-in for null.
     */
    public static void checkBytes(byte[] bytes) {
        final String text = new String(bytes, StandardCharsets.ISO_8859_1);
        if (text.contains(STAND_IN_NAME)) {
            throw new AssertionError("a serialized map names the class of the stand-in for null");
        }
    }
}
