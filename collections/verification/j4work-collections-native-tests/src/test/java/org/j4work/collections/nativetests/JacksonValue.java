package org.j4work.collections.nativetests;

/**
 * A value class of the application, used as the value of an object map in {@link JacksonRoundTripTest}. Jackson reads
 * and writes it through reflection, so the native image needs the metadata of this class, which is the application's
 * part and is in the {@code reachability-metadata.json} of this module.
 */
record JacksonValue(String label, int weight) {
}
