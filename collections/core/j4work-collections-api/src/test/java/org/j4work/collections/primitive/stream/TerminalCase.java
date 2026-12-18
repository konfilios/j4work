package org.j4work.collections.primitive.stream;

import java.util.function.Function;
import java.util.stream.BaseStream;

/**
 * One terminal operation of a primitive stream, with a result that compares by {@code equals}.
 *
 * @param name what the operation is, for the failure message
 * @param operation applies the operation to a stream of the kit's primitive type
 */
record TerminalCase(String name, Function<BaseStream<?, ?>, Object> operation) {

    @Override
    public String toString() {
        return name;
    }
}
