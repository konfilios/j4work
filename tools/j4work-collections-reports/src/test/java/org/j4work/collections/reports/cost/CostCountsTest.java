package org.j4work.collections.reports.cost;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.j4work.collections.reports.RepositoryRoot;
import org.j4work.collections.reports.cli.cost.CostCountTool;
import org.junit.jupiter.api.Test;

/**
 * The committed counts of the cost data file equal a fresh count of the compiled classes and the sources, and the
 * counts obey the facts that a wrong counting rule would break. The compiled classes are those of the modules the
 * reactor has built before this module; a run that did not build them fails with the name of the missing directory.
 */
class CostCountsTest {

    private static final Pattern TYPE_DECLARATION = Pattern.compile(
            "^\\s*(?:@\\w+\\s+)*(?:(?:public|protected|private|static|final|abstract|sealed)\\s+)*"
                    + "(?:class|interface|enum|record)\\s+\\w+");
    private static final Path PAGE = Path.of("docs", "design", "readable-form-counts.md");
    private static final Path JDK_SOURCE = Path.of("collections", "reference", "j4work-collections-chm-reference",
            "src", "main", "java", "org", "j4work", "collections", "reference", "chm", "ConcurrentHashMap.java");

    private static Map<String, List<Integer>> committed() throws IOException {
        return CostCountsFile.numbers();
    }

    @Test
    void theCommittedFileEqualsAFreshCount() throws IOException {
        final String fresh = CostCountsJson.render(CostCountTool.countAll(RepositoryRoot.path()));
        final String committed = CostCountsFile.text();
        assertEquals(fresh, committed, "data/cost/cost-counts.json is not a fresh count; run bin/cost-counts.sh");
    }

    @Test
    void theCommittedPageEqualsARenderingOfTheCommittedFile() throws IOException {
        final String rendered = CostCountsPage.render(CostCountsFile.scopes());
        final String committed = Files.readString(RepositoryRoot.resolve(PAGE.toString()));
        assertEquals(rendered, committed, PAGE + " is not a rendering of the data file; run bin/cost-counts.sh");
    }

    @Test
    void everyScopeIsInTheFileAndTheVisibilitiesSumToTheMethods() throws IOException {
        final Map<String, List<Integer>> scopes = committed();
        assertEquals(CostScopes.all().size(), scopes.size());
        for (final Map.Entry<String, List<Integer>> scope : scopes.entrySet()) {
            final List<Integer> numbers = scope.getValue();
            final int sum = numbers.get(2) + numbers.get(3) + numbers.get(4) + numbers.get(5);
            assertEquals(numbers.get(1).intValue(), sum,
                    "the visibilities of " + scope.getKey() + " do not sum to its methods");
        }
    }

    @Test
    void theChmModuleIsTheSumOfItsPackageScopes() throws IOException {
        final Map<String, List<Integer>> scopes = committed();
        final List<Integer> module = scopes.get("chm-module");
        for (int column = 0; column < module.size(); column++) {
            int sum = 0;
            for (final ScopeRule rule : CostScopes.packageScopes()) {
                sum += scopes.get(rule.id()).get(column);
            }
            final int index = column;
            assertEquals(module.get(index).intValue(), sum, "column " + index + " of chm-module (classes, methods, "
                    + "public, protected, packagePrivate, private, constructors, codeLines)");
        }
    }

    @Test
    void theJdkScopeHasTheTypesTheSourceDeclares() throws IOException {
        final List<String> lines = Files.readAllLines(RepositoryRoot.resolve(JDK_SOURCE.toString()));
        final long declarations = lines.stream().filter(line -> TYPE_DECLARATION.matcher(line).find()).count();
        assertTrue(declarations > 1, "the declaration pattern found " + declarations + " types in the JDK source");
        assertEquals(declarations, committed().get("jdk").get(0).longValue());
    }
}
