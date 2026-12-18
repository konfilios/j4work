package org.j4work.collections.eclipse.jackson2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import org.j4work.collections.chm.eclipse.primitive.map.EclipseIntLongConcurrentHashMap;
import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.util.VersionUtil;
import com.fasterxml.jackson.databind.json.JsonMapper;

class J4workCollectionsEclipseModuleTest {

    @Test
    void theNameIsTheNameOfTheClass() throws IOException {
        assertEquals("J4workCollectionsEclipseModule", new J4workCollectionsEclipseModule().getModuleName());
    }

    @Test
    void theVersionConstantIsTheVersionOfTheProject() throws IOException {
        final String projectVersion = System.getProperty("j4work.project.version");
        assertNotNull(projectVersion, "the surefire configuration of the pom sets j4work.project.version");
        assertEquals(projectVersion, J4workCollectionsEclipseModule.VERSION_TEXT);
        final Version expected =
                VersionUtil.parseVersion(
                        projectVersion, "org.j4work.collections", "j4work-collections-eclipse-jackson2");
        assertEquals(expected, new J4workCollectionsEclipseModule().version());
    }

    @Test
    void findAndAddModulesFindsTheModule() throws IOException {
        final JsonMapper mapper = JsonMapper.builder().findAndAddModules().build();
        final EclipseIntLongConcurrentHashMap map = new EclipseIntLongConcurrentHashMap();
        map.put(1, 2L);
        assertEquals("{\"1\":2}", mapper.writeValueAsString(map));
        assertEquals(map, mapper.readValue("{\"1\":2}", EclipseIntLongConcurrentHashMap.class));
    }

    @Test
    void twoInstancesRegisterOnce() throws IOException {
        final JsonMapper mapper = JsonMapper.builder()
                .addModule(new J4workCollectionsEclipseModule())
                .addModule(new J4workCollectionsEclipseModule())
                .build();
        assertEquals("{}", mapper.writeValueAsString(new EclipseIntLongConcurrentHashMap()));
    }
}
