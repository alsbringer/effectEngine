package bench;

import core.Canvas;
import core.Effect;
import core.Params;
import effect.ParticleEffect;
import effect.WaveEffect;
import parallel.AdaptiveCachedRenderer;
import parallel.ParallelBatchExporter;
import parallel.ParallelRenderer;
import parallel.Renderer;
import parallel.SerialRenderer;
import parallel.WorkStealingRenderer;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class Benchmark {
    public static void main(String[] args) {
        int frames = 40;
        int cores = Runtime.getRuntime().availableProcessors();
        long maxHeapMb = Runtime.getRuntime().maxMemory() / (1024 * 1024);

        System.out.printf("AUTOMATED CPU RENDERING BENCHMARK | Cores: %d | Max Heap: %d MB | 800x450\n", cores, maxHeapMb);

        String[] scenarios = {
            "1. Light Particle (10K)",
            "2. Heavy Particle (120K)",
            "3. Wave Grid (800x450)"
        };

        List<String[]> csvRows = new ArrayList<>();
        StringBuilder autoInsight = new StringBuilder();

        for (int s = 0; s < scenarios.length; s++) {
            String scenarioName = scenarios[s];
            Params testParams = new Params();
            Effect effect;

            if (s == 0) {
                testParams.setActiveEffect("PARTICLE");
                testParams.setParticleCount(10_000);
                effect = new ParticleEffect();
            } else if (s == 1) {
                testParams.setActiveEffect("PARTICLE");
                testParams.setParticleCount(120_000);
                effect = new ParticleEffect();
            } else {
                testParams.setActiveEffect("WAVE");
                effect = new WaveEffect();
            }

            runRenderScenario(scenarioName, effect, testParams, 800, 450, frames, cores, csvRows, autoInsight);
        }

        System.out.println("AUTO-INSIGHT & QUANTITATIVE CONCLUSION");
        System.out.print(autoInsight);

        // runExportScenario(800, 450, 100, cores);

        exportCsv("benchmark_cli_results.csv", csvRows);
    }

    private static void runRenderScenario(
            String scenarioName,
            Effect effect,
            Params params,
            int w,
            int h,
            int frames,
            int cores,
            List<String[]> csvRows,
            StringBuilder autoInsight) {

        Canvas benchCanvas = new Canvas(w, h);

        Renderer[] renderers = {
            new SerialRenderer(),
            new ParallelRenderer(cores),
            new WorkStealingRenderer(),
            new AdaptiveCachedRenderer()
        };

        String[] modeNames = {
            "Serial (Baseline)",
            "Static Parallel (" + cores + "T)",
            "Work-Stealing (FJ)",
            "Adaptive Cache"
        };

        System.out.printf("\n[Skenario: %s | %d Frames]\n", scenarioName, frames);
        System.out.printf("%-24s | %-12s | %-10s | %-11s | %-12s\n",
                "Renderer Mode", "Avg (ms)", "Est. FPS", "Speedup", "Efficiency");
        System.out.println("-------------------------------------------------------------------------");

        double serialAvgMs = 0.0;
        double bestMs = Double.MAX_VALUE;
        String bestMode = "";

        for (int m = 0; m < renderers.length; m++) {
            Renderer r = renderers[m];

            // Fase JVM Warm-up (15 frame)
            for (int warm = 0; warm < 15; warm++) {
                effect.render(benchCanvas, params, r);
            }

            // Fase Pengukuran (40 frame)
            long start = System.nanoTime();
            for (int f = 0; f < frames; f++) {
                effect.render(benchCanvas, params, r);
            }
            double avgMs = ((System.nanoTime() - start) / 1_000_000.0) / frames;

            if (m == 0) {
                serialAvgMs = avgMs;
            }

            double speedup = serialAvgMs / avgMs;
            double efficiency = (m == 0) ? 100.0 : (speedup / cores) * 100.0;
            double estFps = 1000.0 / avgMs;

            if (avgMs < bestMs) {
                bestMs = avgMs;
                bestMode = modeNames[m];
            }

            System.out.printf("%-24s | %9.3f ms | %8.1f   | %9.2fx | %10.1f%%\n",
                    modeNames[m], avgMs, estFps, speedup, efficiency);

            csvRows.add(new String[]{
                scenarioName,
                modeNames[m],
                String.format("%.3f", avgMs),
                String.format("%.1f", estFps),
                String.format("%.2fx", speedup),
                String.format("%.1f%%", efficiency)
            });

            r.shutdown();
        }

        double maxSpeedup = serialAvgMs / bestMs;
        autoInsight.append(String.format("- %s: Fastest is %s (%.3f ms | %.2fx speedup over Serial).\n",
                scenarioName, bestMode, bestMs, maxSpeedup));
    }

    private static void runExportScenario(int w, int h, int frames, int cores) {
        System.out.printf("BATCH ASSET EXPORT BENCHMARK (%d Frame PNG %dx%d)\n", frames, w, h);

        Params exportParams = new Params();
        exportParams.setActiveEffect("WAVE");

        double serialMs = ParallelBatchExporter.exportSerial(
                new WaveEffect(), exportParams, w, h, frames, "output_serial");
        double parallelMs = ParallelBatchExporter.exportParallel(
                new WaveEffect(), exportParams, w, h, frames, "output_parallel", cores);

        double speedup = serialMs / parallelMs;
        double efficiency = (speedup / cores) * 100.0;

        System.out.printf("Serial Export   : %8.2f ms (%.2f detik)\n", serialMs, serialMs / 1000.0);
        System.out.printf("Parallel Export : %8.2f ms (%.2f detik)\n", parallelMs, parallelMs / 1000.0);
        System.out.printf("Speedup         : %.2fx | Efficiency: %.1f%%\n", speedup, efficiency);
    }

    private static void exportCsv(String fileName, List<String[]> rows) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            pw.println("Workload Scenario,Renderer Mode,Avg Render (ms),Est. FPS,Speedup (x),Efficiency (%)");
            for (String[] row : rows) {
                pw.println(String.join(",", row));
            }
            System.out.println("\nHasil benchmark disimpan ke: " + fileName);
        } catch (IOException e) {
            System.err.println("Gagal menyimpan CSV: " + e.getMessage());
        }
    }
}
