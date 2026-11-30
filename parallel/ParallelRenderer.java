package parallel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.function.BiConsumer;

public class ParallelRenderer implements Renderer {
    private final int numThreads;
    private final ExecutorService executor;

    public ParallelRenderer() {
        this(Runtime.getRuntime().availableProcessors());
    }

    public ParallelRenderer(int numThreads) {
        this.numThreads = numThreads;
        this.executor = Executors.newFixedThreadPool(numThreads);
    }

    @Override
    public void execute(int start, int end, BiConsumer<Integer, Integer> task) {
        int total = end - start;
        if (total <= 0) return;

        int chunkSize = (int) Math.ceil((double) total / numThreads);
        List<Callable<Void>> tasks = new ArrayList<>();

        for (int i = 0; i < numThreads; i++) {
            int chunkStart = start + i * chunkSize;
            int chunkEnd = Math.min(chunkStart + chunkSize, end);
            if (chunkStart >= end) break;

            tasks.add(() -> {
                task.accept(chunkStart, chunkEnd);
                return null;
            });
        }

        try {
            // Menunggu semua worker thread selesai sebelum frame digambar (Barrier Sync)
            executor.invokeAll(tasks);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void shutdown() {
        executor.shutdown();
    }
}
