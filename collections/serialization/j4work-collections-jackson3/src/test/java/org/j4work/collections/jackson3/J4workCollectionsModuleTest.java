package org.j4work.collections.jackson3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.j4work.collections.chm.primitive.map.IntLongConcurrentHashMap;
import org.j4work.collections.primitive.map.IntLongMap;
import org.junit.jupiter.api.Test;
import tools.jackson.core.Version;
import tools.jackson.core.util.VersionUtil;
import tools.jackson.databind.json.JsonMapper;

class J4workCollectionsModuleTest {

    @Test
    void theNameIsTheNameOfTheClass() {
        assertEquals("J4workCollectionsModule", new J4workCollectionsModule().getModuleName());
    }

    @Test
    void theVersionConstantIsTheVersionOfTheProject() {
        final String projectVersion = System.getProperty("j4work.project.version");
        assertNotNull(projectVersion, "the surefire configuration of the pom sets j4work.project.version");
        assertEquals(projectVersion, J4workCollectionsModule.VERSION_TEXT);
        final Version expected =
                VersionUtil.parseVersion(projectVersion, "org.j4work.collections", "j4work-collections-jackson3");
        assertEquals(expected, new J4workCollectionsModule().version());
    }

    @Test
    void findAndAddModulesFindsTheModule() {
        final JsonMapper mapper = JsonMapper.builder().findAndAddModules().build();
        final IntLongMap map = new IntLongConcurrentHashMap();
        map.put(1, 2L);
        assertEquals("{\"1\":2}", mapper.writeValueAsString(map));
        assertEquals(map, mapper.readValue("{\"1\":2}", IntLongMap.class));
    }

    @Test
    void twoInstancesRegisterOnce() {
        final JsonMapper mapper = JsonMapper.builder()
                .addModule(new J4workCollectionsModule())
                .addModule(new J4workCollectionsModule())
                .build();
        assertEquals("{}", mapper.writeValueAsString(new IntLongConcurrentHashMap()));
    }
}
