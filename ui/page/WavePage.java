package ui.page;

import javax.swing.*;
import java.awt.*;

import core.Effect;
import core.Params;
import ui.component.InputColor;
import ui.component.InputLayout;

public class WavePage extends JPanel {
    public WavePage(Params params) {
        setBackground(new Color(0x1E1E1E));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Input Warna (langsung ubah Params)
        add(new InputColor("Warna Gelombang", params.getColor(), params::setColor));
        add(Box.createRigidArea(new Dimension(0, 15)));

        // 2. Slider Kecepatan Tetesan Air
        InputLayout speedPanel = new InputLayout();
        JLabel speedLabel = new JLabel("Frekuensi Riak");
        speedLabel.setForeground(Color.WHITE);
        JSlider speedSlider = new JSlider(1, 100, (int) (params.getWaveSpeed() * 100));
        speedSlider.setOpaque(false);
        speedSlider.addChangeListener(e -> params.setWaveSpeed(speedSlider.getValue() / 100.0));
        speedPanel.add(speedLabel, BorderLayout.WEST);
        speedPanel.add(speedSlider, BorderLayout.EAST);
        add(speedPanel);
        add(Box.createRigidArea(new Dimension(0, 15)));

        // 3. Sakelar Serial vs Parallel
        InputLayout modePanel = new InputLayout();
        JLabel modeLabel = new JLabel("Engine Paralel (Multi-Thread)");
        modeLabel.setForeground(Color.WHITE);
        JCheckBox parallelCheck = new JCheckBox("Aktif", params.isParallel());
        parallelCheck.setForeground(Color.CYAN);
        parallelCheck.setOpaque(false);
        parallelCheck.addActionListener(e -> params.setParallel(parallelCheck.isSelected()));
        modePanel.add(modeLabel, BorderLayout.WEST);
        modePanel.add(parallelCheck, BorderLayout.EAST);
        add(modePanel);

                // 4. Tombol Batch Export 60 Frame PNG
        JButton exportBtn = new JButton("Export 60 Frame PNG (Parallel)");
        exportBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        exportBtn.addActionListener(e -> {
            exportBtn.setEnabled(false);
            exportBtn.setText("Exporting...");
            new Thread(() -> {
                Effect active = "PARTICLE".equals(params.getActiveEffect()) ? new effect.ParticleEffect() : new effect.WaveEffect();
                int threads = Runtime.getRuntime().availableProcessors();
                double ms = parallel.ParallelBatchExporter.exportParallel(active, params, 800, 450, 60, "exported_assets", threads);
                SwingUtilities.invokeLater(() -> {
                    exportBtn.setEnabled(true);
                    exportBtn.setText("Export 60 Frame PNG (Parallel)");
                    JOptionPane.showMessageDialog(this, String.format("Berhasil export 60 frame PNG dalam %.2f detik!", ms / 1000.0));
                });
            }).start();
        });
        add(Box.createRigidArea(new Dimension(0, 15)));
        add(exportBtn);

    }
}
