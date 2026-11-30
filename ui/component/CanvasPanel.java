package ui.component;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.Timer;

import core.Canvas;
import core.Params;
import effect.ParticleEffect;
import effect.WaveEffect;
import parallel.ParallelRenderer;
import parallel.Renderer;
import parallel.SerialRenderer;

public class CanvasPanel extends JPanel {
    private Canvas canvas;
    private Params params;
    private Timer loopTimer;
    private WaveEffect waveEffect = new WaveEffect();
    private ParticleEffect particleEffect = new ParticleEffect();

    private Renderer serialRenderer = new SerialRenderer();
    private Renderer parallelRenderer = new ParallelRenderer();
    private double lastFrameMs = 0;

    public CanvasPanel(Params params) {
        setBackground(Color.BLACK);
        // Resolusi dinaikkan sedikit (misal 800x450) agar beban komputasi paralel
        // terasa
        this.canvas = new Canvas(800, 450);
        this.params = params;
        canvas.clear(Color.BLACK.getRGB());

        setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        loopTimer = new Timer(16, e -> {
            Renderer activeRenderer = params.isParallel() ? parallelRenderer : serialRenderer;

            long startTime = System.nanoTime();
            if ("PARTICLE".equals(params.getActiveEffect())) {
                particleEffect.render(canvas, params, activeRenderer);
            } else {
                waveEffect.render(canvas, params, activeRenderer);
            }
            long endTime = System.nanoTime();
            lastFrameMs = (endTime - startTime) / 1_000_000.0;

            repaint();
        });

        loopTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (canvas == null)
            return;
        Insets in = getInsets();

        int panelW = getWidth() - (in.left + in.right);
        int panelH = getHeight() - (in.top + in.bottom);
        int canvasW = canvas.getWidth();
        int canvasH = canvas.getHeight();

        double scale = Math.min((double) panelW / canvasW, (double) panelH / canvasH);
        int targetW = (int) (canvasW * scale);
        int targetH = (int) (canvasH * scale);
        int targetX = in.left + (panelW - targetW) / 2;
        int targetY = in.top + (panelH - targetH) / 2;

        g.drawImage(canvas.toImage(), targetX, targetY, targetW, targetH, null);

        // Tampilkan HUD Metrik Performa untuk kebutuhan demo & screenshot laporan
        g.setColor(Color.GREEN);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
        String mode = params.isParallel() ? "PARALLEL (" + Runtime.getRuntime().availableProcessors() + " Threads)"
                : "SERIAL (1 Thread)";
        double fps = lastFrameMs > 0 ? Math.min(60.0, 1000.0 / lastFrameMs) : 60.0;
        g.drawString(String.format("Mode: %s | Effect: %s | Render: %.2f ms | Est. FPS: %.1f",
                mode, params.getActiveEffect(), lastFrameMs, fps), 20, 25);
    }
}
