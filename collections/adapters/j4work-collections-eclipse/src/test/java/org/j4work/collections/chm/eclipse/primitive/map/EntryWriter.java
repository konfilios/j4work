package org.j4work.collections.chm.eclipse.primitive.map;

/**
 * The write of one entry into the map under test, so that a test passes the same operation for the primitive and the
 * generic adapter.
 */
public interface EntryWriter {

    /**
     * Puts the value under the key, replacing the value that the key holds.
     */
    void put(int key, int value);
}
