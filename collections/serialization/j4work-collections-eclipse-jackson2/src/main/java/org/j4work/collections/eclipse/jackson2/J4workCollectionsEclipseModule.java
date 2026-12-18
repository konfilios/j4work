package org.j4work.collections.eclipse.jackson2;

import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.util.VersionUtil;
import com.fasterxml.jackson.databind.Module;

/**
 * The Jackson 2 module of the concurrent hash maps and sets of the Eclipse Collections adapters with primitive keys.
 *
 * <p>Ten classes are handled: {@code EclipseIntIntConcurrentHashMap}, {@code EclipseIntLongConcurrentHashMap},
 * {@code EclipseIntDoubleConcurrentHashMap}, {@code EclipseIntObjectConcurrentHashMap}, the four maps of the same
 * kinds with {@code long} keys, {@code EclipseIntConcurrentHashSet} and {@code EclipseLongConcurrentHashSet}. A map
 * is written as a JSON object whose field names are the keys, and a set as a JSON array. The keys, the elements and
 * the primitive values are never boxed. A class is written when it is one of the ten or a subclass of one; a map or
 * a set is read only into exactly the class that is asked for, constructed with its constructor without arguments.
 * The table policy of a collection is not part of the JSON.
 *
 * <p>The JSON is the one that Jackson's own Eclipse Collections module writes, and both modules may be registered
 * with one mapper. When a key occurs twice in the input of a map, the last value is kept, and a JSON {@code null} as
 * the value of an object-valued map is stored, as for the maps of Eclipse Collections. Without this module Jackson
 * writes these classes as beans (a map as {@code {"empty":false}}) and refuses to read them. The other classes and
 * interfaces of Eclipse Collections stay with Jackson's own module, and the generic adapters need no module: Jackson
 * handles them as a {@code java.util.Map} and a {@code java.util.Set}.
 *
 * <p>Register it with {@code JsonMapper.builder().addModule(new J4workCollectionsEclipseModule())}, or let
 * {@code findAndAddModules()} discover it.
 */
public class J4workCollectionsEclipseModule extends Module {

    /**
     * The version of this artifact, which the version test compares with the version of the project.
     */
    static final String VERSION_TEXT = "1.0.0";

    private static final String MODULE_NAME = "J4workCollectionsEclipseModule";

    private static final String GROUP_ID = "org.j4work.collections";

    private static final String ARTIFACT_ID = "j4work-collections-eclipse-jackson2";

    private static final Version VERSION = VersionUtil.parseVersion(VERSION_TEXT, GROUP_ID, ARTIFACT_ID);

    /**
     * Creates the module; the service loader and {@code addModule} both use this constructor.
     */
    public J4workCollectionsEclipseModule() {
        super();
    }

    @Override
    public String getModuleName() {
        return MODULE_NAME;
    }

    @Override
    public Version version() {
        return VERSION;
    }

    @Override
    public void setupModule(SetupContext context) {
        context.addSerializers(new J4workCollectionsEclipseSerializers());
        context.addDeserializers(new J4workCollectionsEclipseDeserializers());
    }
}
