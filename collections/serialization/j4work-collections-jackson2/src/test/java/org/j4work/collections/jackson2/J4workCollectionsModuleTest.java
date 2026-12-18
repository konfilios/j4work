package org.j4work.collections.jackson2;

import java.io.IOException;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.util.VersionUtil;
import com.fasterxml.jackson.databind.json.JsonMapper;
import org.j4work.collections.chm.primitive.map.IntLongConcurrentHashMap;
import org.j4work.collections.primitive.map.IntLongMap;
import org.junit.jupiter.api.Test;

class J4workCollectionsModuleTest {

    @Test
    void theNameIsTheNameOfTheClass() throws IOException {
        assertEquals("J4workCollectionsModule", new J4workCollectionsModule().getModuleName());
    }

    @Test
    void theVersionConstantIsTheVersionOfTheProject() throws IOException {
        final String projectVersion = System.getProperty("j4work.project.version");
        assertNotNull(projectVersion, "the surefire configuration of the pom sets j4work.project.version");
        assertEquals(projectVersion, J4workCollectionsModule.VERSION_TEXT);
        final Version expected =
                VersionUtil.parseVersion(projectVersion, "org.j4work.collections", "j4work-collections-jackson2");
        assertEquals(expected, new J4workCollectionsModule().version());
    }

    @Test
    void findAndAddModulesFindsTheModule() throws IOException {
        final JsonMapper mapper = JsonMapper.builder().findAndAddModules().build();
        final IntLongMap map = new IntLongConcurrentHashMap();
        map.put(1, 2L);
        assertEquals("{\"1\":2}", mapper.writeValueAsString(map));
        assertEquals(map, mapper.readValue("{\"1\":2}", IntLongMap.class));
    }

    @Test
    void twoInstancesRegisterOnce() throws IOException {
        final JsonMapper mapper = JsonMapper.builder()
                .addModule(new J4workCollectionsModule())
                .addModule(new J4workCollectionsModule())
                .build();
        assertEquals("{}", mapper.writeValueAsString(new IntLongConcurrentHashMap()));
    }
}
