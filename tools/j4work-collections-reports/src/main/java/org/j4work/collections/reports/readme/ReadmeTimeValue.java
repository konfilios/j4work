package org.j4work.collections.reports.readme;

/**
 * One average time per operation of the time run, read from a segment that is assessed under the load rule.
 *
 * @param nanoseconds the score in nanoseconds
 * @param segment     the id of the segment the cell is from
 */
public record ReadmeTimeValue(double nanoseconds, String segment) {
}
