package org.j4work.collections.eclipse.jackson3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.util.List;
import java.util.stream.Stream;
import org.eclipse.collections.api.map.primitive.MutableIntLongMap;
import org.eclipse.collections.impl.map.mutable.primitive.IntLongHashMap;
import org.j4work.collections.chm.eclipse.generic.map.EclipseObjectObjectConcurrentHashMap;
import org.j4work.collections.chm.eclipse.generic.set.EclipseObjectConcurrentHashSet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JacksonModule;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.datatype.eclipsecollections.EclipseCollectionsModule;

/**
 * Jackson's own Eclipse Collections module and this one are registered together, in both orders: the ten adapter
 * classes are written with the same JSON as by this module alone and read back equal, and the classes and interfaces
 * of Eclipse Collections itself stay with Jackson's module.
 */
class BesideJacksonEclipseModuleTest {

    private static JsonMapper mapperOf(JacksonModule... modules) {
        return JsonMapper.builder().addModules(modules).build();
    }

    private final JsonMapper ours = mapperOf(new J4workCollectionsEclipseModule());

    private final JsonMapper jacksons = mapperOf(new EclipseCollectionsModule());

    private final JsonMapper jacksonsThenOurs =
            mapperOf(new EclipseCollectionsModule(), new J4workCollectionsEclipseModule());

    private final JsonMapper oursThenJacksons =
            mapperOf(new J4workCollectionsEclipseModule(), new EclipseCollectionsModule());

    static Stream<Arguments> kinds() {
        return EclipseKindsJsonTest.kinds().map(arguments -> Arguments.of(arguments.get()[0], arguments.get()[1],
                arguments.get()[2]));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("kinds")
    void everyClassIsWrittenAndReadAsByThisModuleAlone(String name, Class<?> kind, String json) {
        final Object expected = ours.readValue(json, kind);
        final String expectedJson = ours.writeValueAsString(expected);
        for (final JsonMapper both : List.of(jacksonsThenOurs, oursThenJacksons)) {
            final Object read = both.readValue(json, kind);
            assertInstanceOf(kind, read, name);
            assertEquals(expected, read, name);
            assertEquals(ours.readTree(expectedJson), both.readTree(both.writeValueAsString(read)), name);
        }
    }

    @Test
    void eclipsesOwnClassesAndInterfacesStayWithJacksonsModule() {
        final String json = "{\"1\":10,\"2\":20}";
        final IntLongHashMap expectedClass = jacksons.readValue(json, IntLongHashMap.class);
        final MutableIntLongMap expectedInterface = jacksons.readValue(json, MutableIntLongMap.class);
        assertEquals(2, expectedClass.size());
        for (final JsonMapper both : List.of(jacksonsThenOurs, oursThenJacksons)) {
            assertEquals(expectedClass, both.readValue(json, IntLongHashMap.class));
            final MutableIntLongMap viaInterface = both.readValue(json, MutableIntLongMap.class);
            assertEquals(expectedInterface, viaInterface);
            assertEquals(expectedInterface.getClass(), viaInterface.getClass());
            assertEquals(jacksons.readTree(jacksons.writeValueAsString(expectedClass)),
                    both.readTree(both.writeValueAsString(expectedClass)));
        }
    }

    @Test
    void theGenericAdaptersRoundTripWithAndWithoutThisModule() {
        final EclipseObjectObjectConcurrentHashMap<String, Integer> map = new EclipseObjectObjectConcurrentHashMap<>();
        map.put("a", 1);
        map.put("b", 2);
        final EclipseObjectConcurrentHashSet<String> set = new EclipseObjectConcurrentHashSet<>();
        set.add("x");
        set.add("y");
        for (final JsonMapper mapper : List.of(JsonMapper.builder().build(), ours, jacksonsThenOurs)) {
            final String mapJson = mapper.writeValueAsString(map);
            assertEquals(ours.readTree("{\"a\":1,\"b\":2}"), ours.readTree(mapJson));
            assertEquals(map, mapper.readValue(mapJson,
                    new TypeReference<EclipseObjectObjectConcurrentHashMap<String, Integer>>() { }));
            final String setJson = mapper.writeValueAsString(set);
            assertEquals(ours.readTree("[\"x\",\"y\"]").size(), ours.readTree(setJson).size());
            assertEquals(set,
                    mapper.readValue(setJson, new TypeReference<EclipseObjectConcurrentHashSet<String>>() { }));
        }
    }
}
