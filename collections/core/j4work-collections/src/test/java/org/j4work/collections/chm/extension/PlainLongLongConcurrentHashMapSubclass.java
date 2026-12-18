package org.j4work.collections.chm.extension;

import org.j4work.collections.chm.primitive.map.LongLongConcurrentHashMap;

/**
 * A plain subclass of {@link LongLongConcurrentHashMap} that declares no {@code writeReplace} and so has no serial
 * form: writing it to a stream must fail with a {@code NotSerializableException} that names this class.
 */
public class PlainLongLongConcurrentHashMapSubclass extends LongLongConcurrentHashMap {

    private static final long serialVersionUID = 1L;
}
