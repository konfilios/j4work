package org.j4work.collections.benchmarks.footprint;

import com.sun.management.HotSpotDiagnosticMXBean;
import java.lang.management.ManagementFactory;

/**
 * The options of the running HotSpot JVM, asked through its diagnostic bean.
 */
public final class HotSpotJvmOptions implements JvmOptions {

    @Override
    public boolean isOn(String optionName) {
        final HotSpotDiagnosticMXBean diagnostics = ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class);
        try {
            return Boolean.parseBoolean(diagnostics.getVMOption(optionName).getValue());
        } catch (IllegalArgumentException absent) {
            // the JVM names no such option (a JDK before the option existed): the option is not on
            return false;
        }
    }
}
