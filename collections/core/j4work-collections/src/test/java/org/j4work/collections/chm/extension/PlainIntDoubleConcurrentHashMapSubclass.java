package org.j4work.collections.chm.extension;

import org.j4work.collections.chm.primitive.map.IntDoubleConcurrentHashMap;

/**
 * A plain subclass of {@link IntDoubleConcurrentHashMap} that declares no {@code writeReplace} and so has no serial
 * form: writing it to a stream must fail with a {@code NotSerializableException} that names this class.
 */
public class PlainIntDoubleConcurrentHashMapSubclass extends IntDoubleConcurrentHashMap {

    private static final long serialVersionUID = 1L;
}
