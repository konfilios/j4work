package org.j4work.collections.eclipse.jackson3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntLongConcurrentHashMap;
import org.junit.jupiter.api.Test;
import tools.jackson.core.Version;
import tools.jackson.core.util.VersionUtil;
import tools.jackson.databind.json.JsonMapper;

class J4workCollectionsEclipseModuleTest {

    @Test
    void theNameIsTheNameOfTheClass() {
        assertEquals("J4workCollectionsEclipseModule", new J4workCollectionsEclipseModule().getModuleName());
    }

    @Test
    void theVersionConstantIsTheVersionOfTheProject() {
        final String projectVersion = System.getProperty("j4work.project.version");
        assertNotNull(projectVersion, "the surefire configuration of the pom sets j4work.project.version");
        assertEquals(projectVersion, J4workCollectionsEclipseModule.VERSION_TEXT);
        final Version expected =
                VersionUtil.parseVersion(
                        projectVersion, "org.j4work.collections", "j4work-collections-eclipse-jackson3");
        assertEquals(expected, new J4workCollectionsEclipseModule().version());
    }

    @Test
    void findAndAddModulesFindsTheModule() {
        final JsonMapper mapper = JsonMapper.builder().findAndAddModules().build();
        final EclipseIntLongConcurrentHashMap map = new EclipseIntLongConcurrentHashMap();
        map.put(1, 2L);
        assertEquals("{\"1\":2}", mapper.writeValueAsString(map));
        assertEquals(map, mapper.readValue("{\"1\":2}", EclipseIntLongConcurrentHashMap.class));
    }

    @Test
    void twoInstancesRegisterOnce() {
        final JsonMapper mapper = JsonMapper.builder()
                .addModule(new J4workCollectionsEclipseModule())
                .addModule(new J4workCollectionsEclipseModule())
                .build();
        assertEquals("{}", mapper.writeValueAsString(new EclipseIntLongConcurrentHashMap()));
    }
}
