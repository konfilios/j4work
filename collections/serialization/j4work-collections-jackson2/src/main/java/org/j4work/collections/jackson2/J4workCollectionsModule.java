package org.j4work.collections.jackson2;

import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.util.VersionUtil;
import com.fasterxml.jackson.databind.Module;

/**
 * The Jackson 2 module of the concurrent primitive maps and sets of this library.
 *
 * <p>A map with {@code int} or {@code long} keys is written as a JSON object whose field names are the keys, and a
 * set of {@code int} or {@code long} elements as a JSON array. The keys, the elements and the primitive values are
 * never boxed. Every implementation of the interfaces of the primitive collections is written; a map or a set is read
 * only into the concurrent hash class of its kind, from the interface, the concurrent interface or that class, and a
 * sorted map or set into the concurrent skip list class of its kind, from the sorted interface, the concurrent sorted
 * interface or that class. The table policy of a collection is not part of the JSON: the collection that is read has
 * the default policy.
 *
 * <p>Register it with {@code JsonMapper.builder().addModule(new J4workCollectionsModule())}, or let
 * {@code findAndAddModules()} discover it. A map or a set of objects is not handled here: Jackson handles it as a
 * {@code java.util.Map} or a {@code java.util.Set}.
 */
public class J4workCollectionsModule extends Module {

    /**
     * The version of this artifact, which the version test compares with the version of the project.
     */
    static final String VERSION_TEXT = "1.1.0";

    private static final String MODULE_NAME = "J4workCollectionsModule";

    private static final String GROUP_ID = "org.j4work.collections";

    private static final String ARTIFACT_ID = "j4work-collections-jackson2";

    private static final Version VERSION = VersionUtil.parseVersion(VERSION_TEXT, GROUP_ID, ARTIFACT_ID);

    /**
     * Creates the module; the service loader and {@code addModule} both use this constructor.
     */
    public J4workCollectionsModule() {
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
        context.addSerializers(new J4workCollectionsSerializers());
        context.addDeserializers(new J4workCollectionsDeserializers());
        context.addDeserializers(new J4workSortedCollectionsDeserializers());
    }
}
