package org.j4work.collections.primitive.stream;

import java.util.function.Function;
import java.util.stream.BaseStream;

/**
 * One intermediate operation of a primitive stream, applicable to a JDK stream and to an enhanced one alike.
 *
 * @param name what the operation is, for the failure message
 * @param resultType the type the enhanced stream must return for it
 * @param operation applies the operation to a stream of the kit's primitive type
 */
record StreamCase(String name, Class<?> resultType, Function<BaseStream<?, ?>, BaseStream<?, ?>> operation) {

    @Override
    public String toString() {
        return name;
    }
}
