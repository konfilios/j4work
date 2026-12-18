package org.j4work.collections.benchmarks.footprint;

import org.openjdk.jol.datamodel.Model64;
import org.openjdk.jol.datamodel.Model64_Lilliput;
import org.openjdk.jol.layouters.CurrentLayouter;
import org.openjdk.jol.layouters.HotSpotLayouter;
import org.openjdk.jol.layouters.Layouter;

/**
 * The object layouts the scorecard reports under. {@link #CURRENT} asks the running JDK 21 (12-byte object header,
 * 16-byte array header, compressed references). {@link #COMPACT} simulates compact object headers: JOL 0.17's
 * Lilliput model with compressed references, 8-byte alignment and the 8-byte header of the shipped experiment
 * (the third constructor argument false selects it, true selects the 4-byte "ultimate target" header).
 */
public enum HeaderModel {
    CURRENT("default header (12 bytes; arrays 16)"),
    COMPACT("compact headers, simulated (8 bytes; arrays 12)");

    private static final int ALIGNMENT_BYTES = 8;
    private static final int JDK_VERSION = 21;

    private final String label;

    HeaderModel(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /**
     * A layouter that can lay out a described class (JOL's {@code ClassData}), which {@link CurrentLayouter} cannot:
     * for {@link #CURRENT} the HotSpot rules with the standard 64-bit compressed model, which a test shows agrees
     * with {@link CurrentLayouter} on every audited class; for {@link #COMPACT} the same layouter as
     * {@link #newLayouter()}.
     */
    public Layouter newDescribingLayouter() {
        if (this == CURRENT) {
            return new HotSpotLayouter(new Model64(true, true, ALIGNMENT_BYTES), JDK_VERSION);
        }
        return newLayouter();
    }

    /**
     * A fresh layouter; JOL layouters are cheap, the caches live in {@link ModelSizes}.
     */
    public Layouter newLayouter() {
        if (this == CURRENT) {
            return new CurrentLayouter();
        }
        return new HotSpotLayouter(new Model64_Lilliput(true, ALIGNMENT_BYTES, false), JDK_VERSION);
    }
}
