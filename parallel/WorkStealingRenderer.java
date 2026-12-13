package parallel;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;
import java.util.function.BiConsumer;

public class WorkStealingRenderer implements Renderer {
    private final ForkJoinPool forkJoinPool;
    private static final int MIN_GRANULARITY = 64;

    public WorkStealingRenderer() {
        this.forkJoinPool = new ForkJoinPool(Runtime.getRuntime().availableProcessors());
    }

    @Override
    public void execute(int start, int end, BiConsumer<Integer, Integer> task) {
        int total = end - start;
        if (total <= 0)
            return;

        int threshold = Math.max(MIN_GRANULARITY, total / (forkJoinPool.getParallelism() * 8));
        forkJoinPool.invoke(new RenderTask(start, end, threshold, task));
    }

    @Override
    public void shutdown() {
        forkJoinPool.shutdown();
    }

    private static class RenderTask extends RecursiveAction {
        private final int start;
        private final int end;
        private final int threshold;
        private final BiConsumer<Integer, Integer> task;

        RenderTask(int start, int end, int threshold, BiConsumer<Integer, Integer> task) {
            this.start = start;
            this.end = end;
            this.threshold = threshold;
            this.task = task;
        }

        @Override
        protected void compute() {
            if ((end - start) <= threshold) {
                task.accept(start, end);
            } else {
                int mid = start + (end - start) / 2;
                RenderTask left = new RenderTask(start, mid, threshold, task);
                RenderTask right = new RenderTask(mid, end, threshold, task);
                invokeAll(left, right);
            }
        }
    }
}
