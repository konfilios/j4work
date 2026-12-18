package org.j4work.collections.eclipse.jackson2;

import com.fasterxml.jackson.core.io.NumberInput;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.util.ClassUtil;
import java.io.IOException;

/**
 * Parses the field name of a JSON object as the key of a primitive map, and reports a name that is not a number the
 * way Jackson does for the key of a {@code java.util.Map<Integer, ...>}: through the problem handlers of the
 * deserialization context, which may supply a replacement key, and otherwise as an exception that names the field
 * name.
 */
class NumberKeys {

    private static final String EMPTY_NAME_PROBLEM = "not a valid representation (empty String)";

    private static final String MALFORMED_NAME_PROBLEM = "not a valid representation, problem: (%s) %s";

    private NumberKeys() {
    }

    /**
     * Returns the field name as an {@code int} key.
     */
    static int parseInt(DeserializationContext context, String name) throws IOException {
        if (name.isEmpty()) {
            return replacement(context, Integer.class, name, EMPTY_NAME_PROBLEM).intValue();
        }
        try {
            return NumberInput.parseInt(name);
        } catch (NumberFormatException exception) {
            return malformed(context, Integer.class, name, exception).intValue();
        }
    }

    /**
     * Returns the field name as a {@code long} key.
     */
    static long parseLong(DeserializationContext context, String name) throws IOException {
        if (name.isEmpty()) {
            return replacement(context, Long.class, name, EMPTY_NAME_PROBLEM).longValue();
        }
        try {
            return NumberInput.parseLong(name);
        } catch (NumberFormatException exception) {
            return malformed(context, Long.class, name, exception).longValue();
        }
    }

    private static Number malformed(
            DeserializationContext context, Class<?> keyClass, String name, NumberFormatException exception)
            throws IOException {
        return replacement(
                context,
                keyClass,
                name,
                MALFORMED_NAME_PROBLEM,
                exception.getClass().getName(),
                ClassUtil.exceptionMessage(exception));
    }

    /**
     * Asks the problem handlers for a key to use in place of the field name. The context checks that a replacement
     * has the boxed type of the key, and throws when no handler supplies one; a handler that answers {@code null}
     * is refused here, because a primitive map has no null key.
     */
    private static Number replacement(
            DeserializationContext context, Class<?> keyClass, String name, String problem, Object... arguments)
            throws IOException {
        final Object replacement = context.handleWeirdKey(keyClass, name, problem, arguments);
        if (replacement == null) {
            return context.reportInputMismatch(
                    keyClass, "Cannot use `null` as a key of a primitive map (replacement for String \"%s\")", name);
        }
        return (Number) replacement;
    }
}
