package org.j4work.collections.measurement.format;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;

/**
 * The one rule for the run id of a recorded data file: the kind of the file, a hyphen, and the first twelve
 * hexadecimal digits of the SHA-256 of the file's body written by {@link MiniJson#write(Object)}. The body is the
 * document without its {@code runId} field. The recorders write the id and the readers that verify a file recompute
 * it, so both sides call this class and the rule exists once.
 */
public final class RunIds {

    private static final int DIGITS = 12;

    private RunIds() {
    }

    /**
     * The run id of a body.
     *
     * @param kind the kind of the file, such as {@code time} or {@code footprint}: the part before the hyphen
     * @param body the document without its {@code runId} field, in the order it is written
     * @return the kind, a hyphen and twelve lower-case hexadecimal digits
     */
    public static String of(String kind, Map<String, Object> body) {
        try {
            final byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(MiniJson.write(body).getBytes(StandardCharsets.UTF_8));
            return kind + "-" + HexFormat.of().formatHex(digest).substring(0, DIGITS);
        } catch (NoSuchAlgorithmException missing) {
            throw new IllegalStateException("SHA-256 is required by the JDK specification, but missing", missing);
        }
    }
}
