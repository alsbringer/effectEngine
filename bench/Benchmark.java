package bench;

import core.Canvas;
import core.Effect;
import core.Params;
import effect.ParticleEffect;
import effect.WaveEffect;
import parallel.ParallelBatchExporter;
import parallel.ParallelRenderer;
import parallel.Renderer;
import parallel.SerialRenderer;

public class Benchmark {
    public static void main(String[] args) {
        int frames = 100;
        int cores = Runtime.getRuntime().availableProcessors();
        System.out.println("=== BENCHMARK SISTEM PARALEL (" + cores + " Logical Cores) ===");

        // 1. Uji Wave Ripple 1920x1080
        runTest("Wave Ripple (1920x1080)", new WaveEffect(), 1920, 1080, frames, cores);

        // 2. Uji Particle System 800x600
        runTest("Particle System (15.000 Partikel)", new ParticleEffect(), 800, 600, frames, cores);
    }

    private static void runTest(String name, Effect effect, int w, int h, int frames, int cores) {
        Params params = new Params();
        Canvas canvas = new Canvas(w, h);

        Renderer serial = new SerialRenderer();
        Renderer parallel = new ParallelRenderer(cores);

        // Warm-up JVM
        for (int i = 0; i < 10; i++)
            effect.render(canvas, params, serial);

        // Test Serial
        long startSerial = System.nanoTime();
        for (int i = 0; i < frames; i++) {
            effect.render(canvas, params, serial);
        }
        double timeSerialMs = (System.nanoTime() - startSerial) / 1_000_000.0;
        double avgSerial = timeSerialMs / frames;

        // Test Parallel
        long startParallel = System.nanoTime();
        for (int i = 0; i < frames; i++) {
            effect.render(canvas, params, parallel);
        }
        double timeParallelMs = (System.nanoTime() - startParallel) / 1_000_000.0;
        double avgParallel = timeParallelMs / frames;

        double speedup = timeSerialMs / timeParallelMs;

        System.out.printf("\n[Skenario: %s]\n", name);
        System.out.printf("Serial   : Total = %.2f ms | Rata-rata = %.2f ms/frame (%.1f FPS)\n",
                timeSerialMs, avgSerial, 1000.0 / avgSerial);
        System.out.printf("Parallel : Total = %.2f ms | Rata-rata = %.2f ms/frame (%.1f FPS)\n",
                timeParallelMs, avgParallel, 1000.0 / avgParallel);
        System.out.printf("Speedup  : %.2fx lebih cepat\n", speedup);

        // 3. Uji Batch Asset Export (100 Frame PNG 800x600)
        System.out.println("\n[Skenario: Batch Asset Export (100 Frame PNG 800x600)]");
        Params exportParams = new Params();
        double exportSerialMs = ParallelBatchExporter.exportSerial(
                new WaveEffect(), exportParams, 800, 600, 100, "output_serial");
        double exportParallelMs = ParallelBatchExporter.exportParallel(
                new WaveEffect(), exportParams, 800, 600, 100, "output_parallel", cores);

        System.out.printf("Serial   : Total = %.2f detik (%.2f ms)\n", exportSerialMs / 1000.0, exportSerialMs);
        System.out.printf("Parallel : Total = %.2f detik (%.2f ms)\n", exportParallelMs / 1000.0, exportParallelMs);
        System.out.printf("Speedup  : %.2fx lebih cepat\n", exportSerialMs / exportParallelMs);

        parallel.shutdown();
    }
}
