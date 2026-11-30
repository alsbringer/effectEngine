package ui.page;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;

import core.Effect;
import core.Params;
import ui.component.InputColor;
import ui.component.InputLayout;

public class ParticlePage extends JPanel {
    public ParticlePage(Params params) {
        setBackground(new Color(0x1E1E1E));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. Input Warna Partikel
        add(new InputColor("Warna Partikel", params.getColor(), params::setColor));
        add(Box.createRigidArea(new Dimension(0, 15)));

        // 2. Slider Jumlah Partikel (2.000 - 50.000)
        InputLayout countPanel = new InputLayout();
        JLabel countLabel = new JLabel("Partikel (" + params.getParticleCount() + ")");
        countLabel.setForeground(Color.WHITE);
        JSlider countSlider = new JSlider(2000, 50000, params.getParticleCount());
        countSlider.setOpaque(false);
        countSlider.addChangeListener(e -> {
            int val = countSlider.getValue();
            countLabel.setText("Partikel (" + val + ")");
            params.setParticleCount(val);
        });
        countPanel.add(countLabel, BorderLayout.WEST);
        countPanel.add(countSlider, BorderLayout.EAST);
        add(countPanel);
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
                Effect active = "PARTICLE".equals(params.getActiveEffect()) ? new effect.ParticleEffect()
                        : new effect.WaveEffect();
                int threads = Runtime.getRuntime().availableProcessors();
                double ms = parallel.ParallelBatchExporter.exportParallel(active, params, 800, 450, 60,
                        "exported_assets", threads);
                SwingUtilities.invokeLater(() -> {
                    exportBtn.setEnabled(true);
                    exportBtn.setText("Export 60 Frame PNG (Parallel)");
                    JOptionPane.showMessageDialog(this,
                            String.format("Berhasil export 60 frame PNG dalam %.2f detik!", ms / 1000.0));
                });
            }).start();
        });
        add(Box.createRigidArea(new Dimension(0, 15)));
        add(exportBtn);

    }
}
