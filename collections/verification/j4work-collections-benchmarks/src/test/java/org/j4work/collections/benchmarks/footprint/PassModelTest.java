package org.j4work.collections.benchmarks.footprint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * The model of a pass is the one the JVM answers for: compact when the compact-header option is on, the default when
 * it is off or when the JVM has no such option.
 */
class PassModelTest {

    private static JvmOptions answering(Set<String> optionsOn) {
        return optionsOn::contains;
    }

    @Test
    void aJvmWithTheOptionOnMeasuresCompact() {
        assertEquals(PassModel.COMPACT, PassModel.of(answering(Set.of(PassModel.COMPACT_HEADERS_OPTION))));
    }

    @Test
    void aJvmWithTheOptionOffMeasuresCurrent() {
        assertEquals(PassModel.CURRENT, PassModel.of(answering(Set.of())));
    }

    @Test
    void anOptionThatTheRealJvmDoesNotHaveIsOff() {
        assertFalse(new HotSpotJvmOptions().isOn("OptionThatNoJvmHas"));
    }

    @Test
    void theOptionNameIsTheOneTheJvmUnderstands() {
        assertEquals("UseCompactObjectHeaders", PassModel.COMPACT_HEADERS_OPTION);
        assertEquals("-XX:+UseCompactObjectHeaders", PassModel.COMPACT.flag());
    }
}
