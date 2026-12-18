package org.j4work.collections.reports.scorecard.space;

/**
 * A class whose instance size under the default headers differs between the JDK of the standard measurement and the
 * compact JDK.
 *
 * @param className          the name of the class
 * @param baseline           the bytes of an instance on the JDK of the standard measurement
 * @param compactJdkStandard the bytes of an instance on the compact JDK with the default headers
 */
public record SpaceInstanceSizeDifference(String className, long baseline, long compactJdkStandard) {
}
