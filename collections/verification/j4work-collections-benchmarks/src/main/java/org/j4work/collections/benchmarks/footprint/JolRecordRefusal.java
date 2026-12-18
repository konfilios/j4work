package org.j4work.collections.benchmarks.footprint;

import java.util.Optional;

/**
 * Recognises the one failure of JOL that the space scorecard records instead of propagating. On a JDK 25 JOL walks into
 * the {@code Class} objects a graph reaches and meets a record class (such as {@code ClassValue$Version}), whose field
 * offsets {@code sun.misc.Unsafe} refuses to give: JOL throws a {@link RuntimeException} whose cause chain holds an
 * {@link UnsupportedOperationException} that says so. Any other failure is a real fault and is not recognised.
 */
public final class JolRecordRefusal {

    private static final String RECORD_CLASS_PHRASE = "record class";

    private JolRecordRefusal() {
    }

    /**
     * The message of the {@link UnsupportedOperationException} about a record class that the failure or one of its
     * causes is, or empty when the failure is anything else.
     */
    public static Optional<String> reason(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof UnsupportedOperationException && cause.getMessage() != null
                    && cause.getMessage().contains(RECORD_CLASS_PHRASE)) {
                return Optional.of(cause.getMessage());
            }
        }
        return Optional.empty();
    }
}
