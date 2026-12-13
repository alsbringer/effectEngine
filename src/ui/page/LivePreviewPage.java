package ui.page;

import core.Canvas;
import core.Params;
import effect.ParticleEffect;
import effect.WaveEffect;
import parallel.AdaptiveCachedRenderer;
import parallel.ParallelRenderer;
import parallel.Renderer;
import parallel.SerialRenderer;
import parallel.WorkStealingRenderer;

import javax.swing.*;
import java.awt.*;

public class LivePreviewPage extends JPanel {
    private final Canvas canvas;
    private final Params params;
    private final Timer loopTimer;
    private final WaveEffect waveEffect = new WaveEffect();
    private final ParticleEffect particleEffect = new ParticleEffect();

    private final Renderer serialRenderer = new SerialRenderer();
    private final Renderer parallelRenderer = new ParallelRenderer();
    private final Renderer workStealingRenderer = new WorkStealingRenderer();
    private final Renderer adaptiveRenderer = new AdaptiveCachedRenderer();

    private double lastFrameMs = 0;

    public LivePreviewPage(Params params) {
        this.params = params;
        setLayout(new BorderLayout());
        setBackground(Color.BLACK);

        this.canvas = new Canvas(800, 450);
        canvas.clear(Color.BLACK.getRGB());

        // Area Gambar Tengah
        JPanel renderSurface = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Insets in = getInsets();
                int panelW = getWidth() - (in.left + in.right);
                int panelH = getHeight() - (in.top + in.bottom);
                double scale = Math.min((double) panelW / canvas.getWidth(), (double) panelH / canvas.getHeight());
                int targetW = (int) (canvas.getWidth() * scale);
                int targetH = (int) (canvas.getHeight() * scale);
                int targetX = in.left + (panelW - targetW) / 2;
                int targetY = in.top + (panelH - targetH) / 2;

                g.drawImage(canvas.toImage(), targetX, targetY, targetW, targetH, null);

                // Telemetry Bar
                g.setColor(Color.GREEN);
                g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
                double fps = lastFrameMs > 0 ? Math.min(999.0, 1000.0 / lastFrameMs) : 60.0;
                g.drawString(String.format("Mode: %s | Effect: %s | Render: %.2f ms | Est. FPS: %.1f",
                        params.getRenderMode(), params.getActiveEffect(), lastFrameMs, fps), 15, 22);
            }
        };
        renderSurface.setBackground(Color.BLACK);
        renderSurface.setBorder(BorderFactory.createEmptyBorder(35, 20, 15, 20));
        add(renderSurface, BorderLayout.CENTER);

        // Panel Bawah: 4 Radio Button Mode Renderer
        JPanel modeBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        modeBar.setBackground(new Color(0x252526));
        modeBar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0x3E3E42)));

        ButtonGroup group = new ButtonGroup();
        JRadioButton rbSerial = createModeRadio("Serial (1T)", Params.MODE_SERIAL, true);
        JRadioButton rbParallel = createModeRadio("Static Parallel", Params.MODE_PARALLEL, false);
        JRadioButton rbSteal = createModeRadio("Work-Stealing", Params.MODE_WORK_STEALING, false);
        JRadioButton rbAdaptive = createModeRadio("Adaptive Cache", Params.MODE_ADAPTIVE, false);

        group.add(rbSerial);
        group.add(rbParallel);
        group.add(rbSteal);
        group.add(rbAdaptive);

        modeBar.add(rbSerial);
        modeBar.add(rbParallel);
        modeBar.add(rbSteal);
        modeBar.add(rbAdaptive);
        add(modeBar, BorderLayout.SOUTH);

        loopTimer = new Timer(16, e -> {
            Renderer active = getSelectedRenderer();
            long startTime = System.nanoTime();
            if ("PARTICLE".equals(params.getActiveEffect())) {
                particleEffect.render(canvas, params, active);
            } else {
                waveEffect.render(canvas, params, active);
            }
            lastFrameMs = (System.nanoTime() - startTime) / 1_000_000.0;
            renderSurface.repaint();
        });
        loopTimer.start();
    }

    private JRadioButton createModeRadio(String label, String modeConst, boolean selected) {
        JRadioButton rb = new JRadioButton(label, selected);
        rb.setBackground(new Color(0x252526));
        rb.setForeground(Color.WHITE);
        rb.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        rb.setFocusPainted(false);
        rb.addActionListener(e -> params.setRenderMode(modeConst));
        return rb;
    }

    private Renderer getSelectedRenderer() {
        switch (params.getRenderMode()) {
            case Params.MODE_PARALLEL: return parallelRenderer;
            case Params.MODE_WORK_STEALING: return workStealingRenderer;
            case Params.MODE_ADAPTIVE: return adaptiveRenderer;
            default: return serialRenderer;
        }
    }

    public void pauseRender() {
        if (loopTimer.isRunning()) loopTimer.stop();
    }

    public void resumeRender() {
        if (!loopTimer.isRunning()) loopTimer.start();
    }
}
