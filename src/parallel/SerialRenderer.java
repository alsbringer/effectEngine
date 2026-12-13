package parallel;

import java.util.function.BiConsumer;

public class SerialRenderer implements Renderer {
    @Override
    public void execute(int start, int end, BiConsumer<Integer, Integer> task) {
        // Dieksekusi berurutan oleh 1 thread saja
        task.accept(start, end);
    }

    @Override
    public void shutdown() {
        // Tidak ada thread pool yang perlu ditutup
    }
}
