package ui.page;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import core.Canvas;
import core.Effect;
import core.Params;
import effect.ParticleEffect;
import effect.WaveEffect;
import parallel.AdaptiveCachedRenderer;
import parallel.ParallelRenderer;
import parallel.Renderer;
import parallel.SerialRenderer;
import parallel.WorkStealingRenderer;

public class BenchmarkAnalysisPage extends JPanel {
    private final DefaultTableModel tableModel;
    private final JTextArea insightArea;
    private final JButton btnStart;
    private final JButton btnExport;
    private final JLabel statusLabel;
    private final List<String[]> csvRows = new ArrayList<>();
    private final Consumer<Boolean> onBenchmarkStateChange;

    public BenchmarkAnalysisPage(Consumer<Boolean> onBenchmarkStateChange) {
        this.onBenchmarkStateChange = onBenchmarkStateChange;
        setLayout(new BorderLayout());
        setBackground(new Color(0x1E1E1E));

        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(new Color(0x1E1E1E));
        container.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Spesifikasi Mesin
        int cores = Runtime.getRuntime().availableProcessors();
        long maxRamMb = Runtime.getRuntime().maxMemory() / (1024 * 1024);
        JLabel specLabel = new JLabel(String.format(
                "<html><b>Automated CPU Rendering Benchmark</b><br>" +
                        "Detected Hardware: %d Logical CPU Cores | Max JVM Heap: %d MB | Canvas: 800x450</html>",
                cores, maxRamMb));
        specLabel.setForeground(new Color(0xCCCCCC));
        specLabel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        specLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.add(specLabel);
        container.add(Box.createVerticalStrut(12));

        // Strat & Status
        JPanel topAction = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        topAction.setBackground(new Color(0x1E1E1E));
        topAction.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnStart = new JButton("Start Analysis");
        btnStart.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        btnStart.setBackground(new Color(0x0E639C));
        btnStart.setForeground(Color.WHITE);
        btnStart.setFocusPainted(false);

        statusLabel = new JLabel("  Ready. Click 'Start Analysis' to run isolated benchmark.");
        statusLabel.setForeground(new Color(0x4EC9B0));
        statusLabel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        topAction.add(btnStart);
        topAction.add(statusLabel);
        container.add(topAction);
        container.add(Box.createVerticalStrut(12));

        // Tabel Hasil
        String[] cols = { "Workload Scenario", "Renderer Mode", "Avg Render (ms)", "Est. FPS", "Speedup (x)",
                "Efficiency (%)" };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setBackground(new Color(0x252526));
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(0x3E3E42));
        table.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        table.setRowHeight(24);
        table.getTableHeader().setBackground(new Color(0x333337));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 2; i < cols.length; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(600, 315));
        tableScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.add(tableScroll);
        container.add(Box.createVerticalStrut(12));

        // Auto-Insight
        JLabel insightTitle = new JLabel("Auto-Insight & Quantitative Conclusion:");
        insightTitle.setForeground(Color.WHITE);
        insightTitle.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        insightTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.add(insightTitle);
        container.add(Box.createVerticalStrut(5));

        insightArea = new JTextArea(4, 50);
        insightArea.setEditable(false);
        insightArea.setLineWrap(true);
        insightArea.setWrapStyleWord(true);
        insightArea.setBackground(new Color(0x252526));
        insightArea.setForeground(new Color(0xD4D4D4));
        insightArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        insightArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        insightArea.setText("Run benchmark to generate automated performance insights across workloads...");
        insightArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.add(insightArea);
        container.add(Box.createVerticalStrut(12));

        // Export CSV
        btnExport = new JButton("Export Results to CSV");
        btnExport.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        btnExport.setEnabled(false);
        btnExport.setAlignmentX(Component.LEFT_ALIGNMENT);
        container.add(btnExport);

        JScrollPane mainScroll = new JScrollPane(container);
        mainScroll.setBorder(null);
        mainScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(mainScroll, BorderLayout.CENTER);

        btnStart.addActionListener(e -> runBenchmarkSuite());
        btnExport.addActionListener(e -> exportToCsv());
    }

    private void runBenchmarkSuite() {
        if (onBenchmarkStateChange != null)
            onBenchmarkStateChange.accept(true);
        btnStart.setEnabled(false);
        btnExport.setEnabled(false);
        tableModel.setRowCount(0);
        csvRows.clear();

        new SwingWorker<String, Object[]>() {
            @Override
            protected String doInBackground() {
                int cores = Runtime.getRuntime().availableProcessors();
                Canvas benchCanvas = new Canvas(800, 450);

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

                String[] scenarios = {
                        "1. Light Particle (10K)",
                        "2. Heavy Particle (120K)",
                        "3. Wave Grid (800x450)"
                };

                StringBuilder summary = new StringBuilder();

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

                    double serialAvgMs = 0;
                    double bestMs = Double.MAX_VALUE;
                    String bestMode = "";

                    for (int m = 0; m < renderers.length; m++) {
                        publish(new Object[] { "STATUS", "Running " + scenarioName + " -> " + modeNames[m] + "..." });
                        Renderer r = renderers[m];

                        // Fase JVM Warm-up (15 frame)
                        for (int w = 0; w < 15; w++) {
                            effect.render(benchCanvas, testParams, r);
                        }

                        // Fase Pengukuran (40 frame)
                        int frames = 40;
                        long start = System.nanoTime();
                        for (int f = 0; f < frames; f++) {
                            effect.render(benchCanvas, testParams, r);
                        }
                        double avgMs = ((System.nanoTime() - start) / 1_000_000.0) / frames;

                        if (m == 0)
                            serialAvgMs = avgMs;
                        double speedup = serialAvgMs / avgMs;
                        double efficiency = (m == 0) ? 100.0 : (speedup / cores) * 100.0;
                        double estFps = 1000.0 / avgMs;

                        if (avgMs < bestMs) {
                            bestMs = avgMs;
                            bestMode = modeNames[m];
                        }

                        Object[] row = {
                                scenarioName,
                                modeNames[m],
                                String.format("%.3f", avgMs),
                                String.format("%.1f", estFps),
                                String.format("%.2fx", speedup),
                                String.format("%.1f%%", efficiency)
                        };

                        publish(row);
                    }

                    double maxSpeedup = serialAvgMs / bestMs;
                    summary.append(String.format("• %s: Fastest is %s (%.3f ms | %.2fx speedup over Serial).\n",
                            scenarioName, bestMode, bestMs, maxSpeedup));
                }

                for (Renderer r : renderers)
                    r.shutdown();
                return summary.toString();
            }

            @Override
            protected void process(List<Object[]> chunks) {
                for (Object[] item : chunks) {
                    if ("STATUS".equals(item[0])) {
                        statusLabel.setText("  " + item[1]);
                    } else {
                        tableModel.addRow(item);
                        String[] strRow = new String[item.length];

                        for (int i = 0; i < item.length; i++)
                            strRow[i] = item[i].toString();
                        csvRows.add(strRow);
                    }
                }
            }

            @Override
            protected void done() {
                try {
                    insightArea.setText(get());
                    statusLabel.setText("  Benchmark completed successfully!");
                    btnExport.setEnabled(true);
                } catch (Exception ex) {
                    statusLabel.setText("  Error: " + ex.getMessage());
                } finally {
                    if (onBenchmarkStateChange != null)
                        onBenchmarkStateChange.accept(false);
                    btnStart.setEnabled(true);
                }
            }

        }.execute();
    }

    private void exportToCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("benchmark_effect_engine.csv"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(chooser.getSelectedFile()))) {
                pw.println("Workload Scenario,Renderer Mode,Avg Render (ms),Est. FPS,Speedup (x),Efficiency (%)");

                for (String[] row : csvRows) {
                    pw.println(String.join(",", row));
                }

                JOptionPane.showMessageDialog(this, "Benchmark results exported successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Failed to export CSV: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}