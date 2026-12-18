package org.j4work.collections.reports.scorecard.space;

/**
 * The four numbers of a cell under one header model.
 *
 * @param totalBytes       the bytes of everything the structure holds, entries included
 * @param structureBytes   the bytes of the structure alone, without the keys and values it was given
 * @param totalObjects     the objects of everything the structure holds
 * @param structureObjects the objects of the structure alone, or -1 where the number does not apply
 */
public record SpaceSize(long totalBytes, long structureBytes, long totalObjects, long structureObjects) {

    /**
     * One of the four numbers: 0 the total bytes, 1 the structure bytes, 2 the total objects, 3 the structure objects.
     */
    public long number(int which) {
        return switch (which) {
            case 0 -> totalBytes;
            case 1 -> structureBytes;
            case 2 -> totalObjects;
            case 3 -> structureObjects;
            default -> throw new IllegalArgumentException("a size has four numbers, 0 to 3, not " + which);
        };
    }
}
