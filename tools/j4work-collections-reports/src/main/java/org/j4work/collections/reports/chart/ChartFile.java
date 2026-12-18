package org.j4work.collections.reports.chart;

/**
 * A figure a page generator produces: the file name stem, the alternative text, and the SVG.
 *
 * @param name the file name without the extension: {@code <page-stem>-<section>-<class>}
 * @param desc the alt text, at least 40 characters, also the {@code <desc>} element of the SVG
 * @param svg  the complete file content
 */
public record ChartFile(String name, String desc, String svg) {

    private static final int MINIMUM_ALT_LENGTH = 40;

    public ChartFile {
        if (desc.length() < MINIMUM_ALT_LENGTH) {
            throw new IllegalArgumentException("alt text of " + name + " has " + desc.length() + " characters, at "
                    + "least " + MINIMUM_ALT_LENGTH + " are required");
        }
    }

    /**
     * The file name with its extension.
     */
    public String fileName() {
        return name + ".svg";
    }

    /**
     * The image reference a page puts directly above the chart's reference table.
     */
    public String markdown() {
        return "![" + desc + "](figures/" + fileName() + ")";
    }
}
