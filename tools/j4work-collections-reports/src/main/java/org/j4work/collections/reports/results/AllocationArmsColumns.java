package org.j4work.collections.reports.results;

/**
 * The positions of the four columns that a table of the kind {@code allocation-arms} must have.
 *
 * @param operation the column of the operation
 * @param threads the column of the thread count
 * @param arm the column of the arm
 * @param bytes the column of the bytes allocated per operation
 */
record AllocationArmsColumns(int operation, int threads, int arm, int bytes) {
}
