package org.j4work.collections.benchmarks.footprint;

import org.j4work.collections.measurement.format.SizeClass;
import java.util.Locale;

/**
 * The named origins from which what {@code clear()} leaves behind is measured: the container is filled to the origin's
 * fill level, cleared, and measured. What a table retains after use depends on how big it got, so the origin is part of
 * the name ("cleared from MEDIUM (256)"). The cleared cells never enter the least-squares fit.
 */
public enum ClearedFrom {
    MEDIUM(SizeClass.MEDIUM),
    LARGE(SizeClass.LARGE),
    HUGE(SizeClass.HUGE);

    private final SizeClass origin;

    ClearedFrom(SizeClass origin) {
        this.origin = origin;
    }

    /**
     * The size class whose fill level the container reaches before it is cleared.
     */
    public SizeClass origin() {
        return origin;
    }

    /**
     * The insertions made before the clear.
     */
    public int fillLevel() {
        return origin.fillLevel();
    }

    /**
     * The printed name: {@code cleared from MEDIUM (256)}.
     */
    public String label() {
        return String.format(Locale.ROOT, "cleared from %s (%,d)", name(), fillLevel());
    }
}
