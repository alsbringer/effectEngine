package parallel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;

public class AdaptiveCachedRenderer implements Renderer {
    private final int numThreads;
    private final ExecutorService executor;
    private double lastExecMs = 0.0;
    private static final double ADAPTIVE_THRESHOLD_MS = 2.5;

    public AdaptiveCachedRenderer() {
        this.numThreads = Runtime.getRuntime().availableProcessors();
        this.executor = Executors.newFixedThreadPool(numThreads);
    }

    @Override
    public void execute(int start, int end, BiConsumer<Integer, Integer> task) {
        int total = end - start;
        if (total <= 0) return;

        long t0 = System.nanoTime();
        boolean useAdaptiveSkip = (lastExecMs > ADAPTIVE_THRESHOLD_MS && total > 500);

        int chunkSize = (int) Math.ceil((double) total / numThreads);
        List<Callable<Void>> tasks = new ArrayList<>();

        for (int i = 0; i < numThreads; i++) {
            int chunkStart = start + i * chunkSize;
            int chunkEnd = Math.min(chunkStart + chunkSize, end);
            if (chunkStart >= end) break;

            tasks.add(() -> {
                if (!useAdaptiveSkip) {
                    // Beban ringan
                    task.accept(chunkStart, chunkEnd);
                } else {
                    // Beban berat
                    for (int idx = chunkStart; idx < chunkEnd; idx += 2) {
                        task.accept(idx, idx + 1);
                    }
                }
                return null;
            });
        }

        try {
            executor.invokeAll(tasks);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        lastExecMs = (System.nanoTime() - t0) / 1_000_000.0;
    }

    @Override
    public void shutdown() {
        executor.shutdown();
    }
}
