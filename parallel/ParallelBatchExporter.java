package parallel;

import core.Canvas;
import core.Effect;
import core.Params;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ParallelBatchExporter {

    // Export secara SERIAL (1 Thread) sebagai pembanding benchmark
    public static double exportSerial(Effect effect, Params params, int width, int height, int totalFrames, String outputDir) {
        File dir = new File(outputDir);
        if (!dir.exists()) dir.mkdirs();

        Canvas canvas = new Canvas(width, height);
        Renderer renderer = new SerialRenderer();

        long startTime = System.nanoTime();
        for (int i = 0; i < totalFrames; i++) {
            effect.render(canvas, params, renderer);
            File outFile = new File(dir, String.format("frame_%04d.png", i));
            try {
                ImageIO.write(canvas.toImage(), "PNG", outFile);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return (System.nanoTime() - startTime) / 1_000_000.0;
    }

    // Export secara PARALLEL (Task Parallelism menggunakan FixedThreadPool)
    public static double exportParallel(Effect effect, Params params, int width, int height, int totalFrames, String outputDir, int numThreads) {
        File dir = new File(outputDir);
        if (!dir.exists()) dir.mkdirs();

        Canvas canvas = new Canvas(width, height);
        Renderer renderer = new ParallelRenderer(numThreads);
        ExecutorService ioPool = Executors.newFixedThreadPool(numThreads);
        List<Future<?>> futures = new ArrayList<>();

        long startTime = System.nanoTime();

        for (int i = 0; i < totalFrames; i++) {
            // 1. Render fisika frame ke-i
            effect.render(canvas, params, renderer);

            // 2. Salin snapshot piksel frame ke-i agar aman ditulis secara paralel oleh worker thread
            BufferedImage snapshot = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            snapshot.setRGB(0, 0, width, height, canvas.getPixels().clone(), 0, width);

            final int frameIndex = i;
            // 3. Submit tugas encoding PNG & Disk I/O ke Thread Pool (Task Parallelism)
            futures.add(ioPool.submit(() -> {
                File outFile = new File(dir, String.format("frame_%04d.png", frameIndex));
                try {
                    ImageIO.write(snapshot, "PNG", outFile);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }));
        }

        // Tunggu seluruh worker thread selesai menyimpan semua file PNG
        for (Future<?> f : futures) {
            try {
                f.get();
            } catch (InterruptedException | ExecutionException e) {
                e.printStackTrace();
            }
        }

        ioPool.shutdown();
        renderer.shutdown();

        return (System.nanoTime() - startTime) / 1_000_000.0;
    }
}
