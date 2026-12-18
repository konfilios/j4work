package org.j4work.collections.reports.scorecard.space;

import org.j4work.collections.reports.RepositoryRoot;
import org.j4work.collections.measurement.format.LegacyNames;
import org.j4work.collections.measurement.format.MiniJson;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class HiddenDecisionsMarkdownTest {

    private static Object emptyAudit() {
        return MiniJson.parse("{\"classes\": []}");
    }

    private static Object fixture() throws IOException {
        final String resource = "/scorecard/fixture-run.json";
        try (InputStream stream = HiddenDecisionsMarkdownTest.class.getResourceAsStream(resource)) {
            return MiniJson.parse(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    @Test
    void placeholdersAreFilledInFromTheRunFile() throws IOException {
        final String template = "run={{run}} one={{s JDK HashMap;OBJECT;ONE}} "
                + "compact={{s JDK HashMap;OBJECT;ONE;COMPACT}} total={{t JDK HashMap;OBJECT;ONE}}\n"
                + "slots={{slots JDK HashMap;OBJECT;ONE}} "
                + "diff={{sdiff JDK HashMap;floor COW floor: map, holder reference (computed);OBJECT;ONE}}\n"
                + "ratio={{sratio JDK HashMap;floor COW floor: map, holder reference (computed);OBJECT;ONE}} "
                + "cleared={{cleared JDK HashMap;OBJECT;MEDIUM}}\n"
                + "exact={{xcleared JDK HashMap;OBJECT;MEDIUM}} xs={{xs JDK HashMap;OBJECT;ONE}} "
                + "node={{inst java.util.HashMap$Node}}";

        final String page = HiddenDecisionsMarkdown.render(fixture(), emptyAudit(), template);

        assertEquals("run=space-fixture one=160 B compact=144 B total=256 B\n"
                + "slots=16 diff=+132 B\n"
                + "ratio=5.71× cleared=8.26 KB\n"
                + "exact=8,256 xs=160 node=32 B", page);
    }

    @Test
    void aPlaceholderNamingAMissingCellFailsTheRender() throws IOException {
        final Object run = fixture();

        assertThrows(IllegalArgumentException.class,
                () -> HiddenDecisionsMarkdown.render(run, emptyAudit(), "{{s NoSuchRow;OBJECT;ONE}}"));
        assertThrows(IllegalArgumentException.class,
                () -> HiddenDecisionsMarkdown.render(run, emptyAudit(), "{{s JDK HashMap;OBJECT;NOT_A_CLASS}}"));
        assertThrows(IllegalArgumentException.class,
                () -> HiddenDecisionsMarkdown.render(run, emptyAudit(), "{{nofunction x}}"));
    }

    @Test
    void theShippedTemplateRendersWithoutAnyPlaceholderLeftOver() throws IOException {
        final Path data = RepositoryRoot.resolve("data", "scorecard");
        final Path runFile = data.resolve(committedRunFile(data));
        final Object run = MiniJson.parse(LegacyNames.read(runFile));
        final Path auditFile = data.resolve(committedAuditFile(data));
        final Object audit = MiniJson.parse(LegacyNames.read(auditFile));

        final String page = HiddenDecisionsMarkdown.render(run, audit, HiddenDecisionsMarkdown.template());

        assertEquals(-1, page.indexOf("{{"));
    }

    private static String committedAuditFile(Path data) throws IOException {
        try (Stream<Path> files = Files.list(data)) {
            return files.map(path -> path.getFileName().toString()).filter(name -> name.startsWith("narrowing-"))
                    .findFirst().orElseThrow(() -> new IllegalStateException("no committed narrowing audit file"));
        }
    }

    private static String committedRunFile(Path data) throws IOException {
        try (Stream<Path> files = Files.list(data)) {
            return files.map(path -> path.getFileName().toString()).filter(name -> name.startsWith("space-"))
                    .findFirst().orElseThrow(() -> new IllegalStateException("no committed space run file"));
        }
    }
}
