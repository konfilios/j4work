package org.j4work.collections.chm.eclipse.generic.map;

import java.util.ArrayList;
import java.util.List;
import java.util.Spliterator;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.FutureTask;
import java.util.function.Consumer;

/**
 * Runs the entries of a map through a list of consumers in parallel, for the parallel methods of
 * {@link EclipseObjectObjectConcurrentHashMap} that Eclipse's own {@code ConcurrentHashMap} has. The entries come from
 * a spliterator that the map offers, which is cut into pieces without copying the map: each piece is a range of the
 * table, and an entry present for the whole call is in exactly one piece. There are as many parts as there are
 * consumers; part {@code i} walks the pieces {@code i}, {@code i + count}, {@code i + 2 * count} and so on, and hands
 * each entry to consumer {@code i} only. Each part is a task on the executor, and the call returns when every task has
 * finished.
 *
 * <p>Kind: helper of the map class, not published.
 */
class ConcurrentHashMapParallelParts {

    private ConcurrentHashMapParallelParts() {
    }

    /**
     * Hands every entry of the spliterator to exactly one of the consumers, the consumers working in parallel on the
     * executor. With a single consumer the calling thread walks the whole spliterator and the executor is not used, as
     * Eclipse's own methods do. When a part fails, the call still waits for all the others and then throws a
     * {@code RuntimeException} named after the operation, whose cause is the {@code ExecutionException} of the first
     * part in list order that failed.
     *
     * @param operation the name of the calling method, for the message of a failure
     * @param whole the entries, not yet touched by anyone else
     * @param consumers one consumer per part
     * @param executor the executor that runs the parts
     * @throws IllegalArgumentException if the list of consumers is empty
     */
    static <T> void run(
            String operation, Spliterator<T> whole, List<? extends Consumer<? super T>> consumers, Executor executor) {
        final int partCount = consumers.size();
        if (partCount == 0) {
            throw new IllegalArgumentException("consumers must not be empty, but was an empty list");
        }
        if (partCount == 1) {
            whole.forEachRemaining(consumers.get(0));
            return;
        }
        final List<Spliterator<T>> pieces = cut(whole, partCount);
        final List<FutureTask<Void>> tasks = new ArrayList<>(partCount);
        for (int part = 0; part < partCount; part++) {
            final FutureTask<Void> task = new FutureTask<>(walk(pieces, part, partCount, consumers.get(part)), null);
            tasks.add(task);
            executor.execute(task);
        }
        awaitAll(operation, tasks);
    }

    /**
     * Splits the spliterator into at least {@code wanted} pieces, or into as many as it will split into. The pieces
     * are disjoint and together hold every entry of the spliterator.
     */
    private static <T> List<Spliterator<T>> cut(Spliterator<T> whole, int wanted) {
        final List<Spliterator<T>> pieces = new ArrayList<>();
        pieces.add(whole);
        boolean anySplit = true;
        while (anySplit && pieces.size() < wanted) {
            anySplit = splitEachOnce(pieces, wanted);
        }
        return pieces;
    }

    /**
     * Asks each piece that exists now to split once, and appends what is split off; returns whether any piece split.
     * It stops asking as soon as there are enough pieces.
     */
    private static <T> boolean splitEachOnce(List<Spliterator<T>> pieces, int wanted) {
        final int existing = pieces.size();
        boolean anySplit = false;
        for (int index = 0; index < existing && pieces.size() < wanted; index++) {
            final Spliterator<T> splitOff = pieces.get(index).trySplit();
            if (splitOff != null) {
                pieces.add(splitOff);
                anySplit = true;
            }
        }
        return anySplit;
    }

    private static <T> Runnable walk(
            List<Spliterator<T>> pieces, int part, int partCount, Consumer<? super T> consumer) {
        return () -> {
            for (int index = part; index < pieces.size(); index += partCount) {
                pieces.get(index).forEachRemaining(consumer);
            }
        };
    }

    /**
     * Waits for every task, also after one has failed, so that no part is still running when the call returns, which
     * is the guarantee of the parallel methods: the caller may read what the parts wrote as soon as the call returns.
     */
    private static void awaitAll(String operation, List<FutureTask<Void>> tasks) {
        ExecutionException firstFailure = null;
        for (final FutureTask<Void> task : tasks) {
            try {
                task.get();
            } catch (ExecutionException failure) {
                firstFailure = firstFailure == null ? failure : firstFailure;
            } catch (InterruptedException interruption) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(operation + " failed", interruption);
            }
        }
        if (firstFailure != null) {
            throw new RuntimeException(operation + " failed", firstFailure);
        }
    }
}
