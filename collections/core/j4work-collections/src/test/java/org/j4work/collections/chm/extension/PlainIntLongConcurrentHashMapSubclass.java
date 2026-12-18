package org.j4work.collections.chm.extension;

import org.j4work.collections.chm.primitive.map.IntLongConcurrentHashMap;

/**
 * A plain subclass of {@link IntLongConcurrentHashMap} that declares no {@code writeReplace} and so has no serial
 * form: writing it to a stream must fail with a {@code NotSerializableException} that names this class.
 */
public class PlainIntLongConcurrentHashMapSubclass extends IntLongConcurrentHashMap {

    private static final long serialVersionUID = 1L;
}
