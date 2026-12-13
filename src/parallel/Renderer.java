package parallel;

import java.util.function.BiConsumer;

public interface Renderer {
    void execute(int start, int end, BiConsumer<Integer, Integer> task);
    void shutdown();
}
