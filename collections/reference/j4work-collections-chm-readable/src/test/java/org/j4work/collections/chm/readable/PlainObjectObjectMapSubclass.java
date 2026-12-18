package org.j4work.collections.chm.readable;

/**
 * A plain subclass of {@link ObjectObjectConcurrentHashMap} that declares no
 * {@code writeReplace} and so has no serial form: writing it to a stream must fail
 * with a {@code NotSerializableException} that names this class.
 */
public class PlainObjectObjectMapSubclass extends ObjectObjectConcurrentHashMap<String, Integer> {

    private static final long serialVersionUID = 1L;
}
