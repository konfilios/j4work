package org.j4work.collections.measurement.format;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The raw file of one segment: JSON Lines, a header line first, then one line per cell as soon as the cell finishes,
 * and a last line {@code {"end":true,...}} when the segment is complete. A process killed at the end of a window leaves
 * a valid prefix (at worst one torn last line, which the reader ignores and a resume cuts off), and a resumed run
 * appends to it; nothing already measured is rewritten. When a cell appears twice (a failed cell run again), the later
 * line wins.
 */
public final class TimeRawFile {

    /**
     * The header fields a resumed run must repeat exactly, or it would mix two measurements in one file. The rows of a
     * filtered run are one: a file of other rows, or of all of them, is not continued.
     */
    private static final List<String> RESUME_FIELDS = List.of("schema", "segment", "forks", "jvmArgs", "commit",
            "warmup", "measurement", "cellCount", "rows");

    private TimeRawFile() {
    }

    /**
     * What a raw file holds.
     *
     * @param header   the first line
     * @param cells    the cells, in file order, a later line replacing an earlier one of the same cell
     * @param end      the last line, or null when the segment is not complete
     * @param tornTail whether a last line was cut short and ignored
     */
    public record Contents(Map<String, Object> header, List<TimeCellResult> cells, Map<String, Object> end,
            boolean tornTail) {

        /**
         * The cells that need no second run: everything that ended with a verdict a rerun would repeat.
         */
        public Set<String> settledCells() {
            final Set<String> settled = new LinkedHashSet<>();
            for (final TimeCellResult cell : cells) {
                if (cell.status() != TimeCellResult.Status.FAILED) {
                    settled.add(cell.cell());
                }
            }
            return settled;
        }
    }

    /**
     * Reads a raw file; a line that is not JSON is an error naming the file and line, except a torn last line.
     */
    public static Contents read(Path file) throws IOException {
        final String text = LegacyNames.read(file);
        final String[] lines = text.isEmpty() ? new String[0] : text.split("\n", -1);
        final boolean endsWithNewline = text.endsWith("\n");
        final int count = endsWithNewline ? lines.length - 1 : lines.length;
        Map<String, Object> header = null;
        Map<String, Object> end = null;
        boolean torn = false;
        final Map<String, TimeCellResult> byCell = new LinkedHashMap<>();
        for (int number = 0; number < count; number++) {
            final boolean last = number == count - 1;
            final Map<?, ?> json;
            try {
                json = (Map<?, ?>) MiniJson.parse(lines[number]);
            } catch (RuntimeException broken) {
                if (last && !endsWithNewline) {
                    torn = true;
                    break;
                }
                throw new IllegalArgumentException(file + " line " + (number + 1) + " is not a JSON object: "
                        + broken.getMessage(), broken);
            }
            if (number == 0) {
                header = copy(json);
            } else if (json.containsKey("end")) {
                end = copy(json);
            } else {
                final TimeCellResult cell = TimeCellResult.fromJson(json);
                byCell.remove(cell.cell());
                byCell.put(cell.cell(), cell);
            }
        }
        if (header == null) {
            throw new IllegalArgumentException(file + " has no header line");
        }
        return new Contents(header, new ArrayList<>(byCell.values()), end, torn);
    }

    private static Map<String, Object> copy(Map<?, ?> json) {
        final Map<String, Object> copy = new LinkedHashMap<>();
        json.forEach((key, value) -> copy.put(String.valueOf(key), value));
        return copy;
    }

    /**
     * Starts a new file with its header; an existing file is an error (a resume names it explicitly).
     */
    public static Writer create(Path file, Map<String, Object> header) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        final Writer writer = new Writer(file, FileChannel.open(file, StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE));
        writer.line(header);
        return writer;
    }

    /**
     * Continues a file: it must hold a segment of the same header (the fields in {@link #RESUME_FIELDS}) and must not
     * be complete; a torn last line is cut off. The cells already in it are in the returned writer's {@link
     * Writer#existing()}.
     */
    public static Writer resume(Path file, Map<String, Object> header) throws IOException {
        final Contents contents = read(file);
        if (contents.end() != null) {
            throw new IllegalStateException(file + " is complete; there is nothing to resume");
        }
        for (final String field : RESUME_FIELDS) {
            if (!String.valueOf(contents.header().get(field)).equals(String.valueOf(header.get(field)))) {
                throw new IllegalStateException("cannot resume " + file + ": " + field + " was "
                        + contents.header().get(field) + " and is now " + header.get(field));
            }
        }
        final FileChannel channel = FileChannel.open(file, StandardOpenOption.WRITE);
        if (contents.tornTail()) {
            final byte[] bytes = Files.readAllBytes(file);
            int keep = bytes.length;
            while (keep > 0 && bytes[keep - 1] != '\n') {
                keep--;
            }
            channel.truncate(keep);
        }
        channel.position(channel.size());
        return new Writer(file, channel, contents);
    }

    /**
     * Appends lines to a raw file, each in one write.
     */
    public static final class Writer implements AutoCloseable {

        private final Path file;
        private final FileChannel channel;
        private final Contents existing;

        private Writer(Path file, FileChannel channel) {
            this(file, channel, null);
        }

        private Writer(Path file, FileChannel channel, Contents existing) {
            this.file = file;
            this.channel = channel;
            this.existing = existing;
        }

        /**
         * What the file held when it was resumed; null for a new file.
         */
        public Contents existing() {
            return existing;
        }

        public Path file() {
            return file;
        }

        /**
         * Appends the cell.
         */
        public void append(TimeCellResult result) throws IOException {
            line(result.toJson());
        }

        /**
         * Appends the closing line, which says how the segment ended.
         */
        public void finish(Map<String, Object> end) throws IOException {
            final Map<String, Object> line = new LinkedHashMap<>();
            line.put("end", Boolean.TRUE);
            line.putAll(end);
            line(line);
        }

        private void line(Map<String, Object> json) throws IOException {
            final byte[] bytes = (MiniJson.writeLine(json) + "\n").getBytes(StandardCharsets.UTF_8);
            final java.nio.ByteBuffer buffer = java.nio.ByteBuffer.wrap(bytes);
            while (buffer.hasRemaining()) {
                channel.write(buffer);
            }
            channel.force(false);
        }

        @Override
        public void close() throws IOException {
            channel.close();
        }
    }
}
