package org.j4work.collections.chm;

/**
 * Starts the platform threads of the concurrency tests. It stands in for {@code Thread.ofPlatform().start(...)}, which
 * does not exist on a Java 17 runtime, where the tests of this module also run.
 */
public class PlatformThreads {

    private PlatformThreads() {
    }

    /**
     * Starts a new non-daemon platform thread that runs {@code body}, and returns it.
     */
    public static Thread start(Runnable body) {
        final Thread thread = new Thread(body);
        thread.start();
        return thread;
    }
}
