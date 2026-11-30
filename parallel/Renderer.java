package parallel;

import java.util.function.BiConsumer;

public interface Renderer {
    // Membagi tugas komputasi dari indeks start hingga end (baris Y atau indeks partikel)
    void execute(int start, int end, BiConsumer<Integer, Integer> task);
    void shutdown();
}
