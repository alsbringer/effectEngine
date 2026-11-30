package effect;

import core.Canvas;
import core.Effect;
import core.Params;
import parallel.Renderer;
import java.util.Random;

public class ParticleEffect implements Effect {
    private Particle[] particles;
    private int currentCount = -1;

    private void initParticles(int count, int w, int h) {
        this.currentCount = count;
        particles = new Particle[count];
        Random rand = new Random();
        double cx = w / 2.0;
        double cy = h / 2.0;
        double baseRadius = Math.min(w, h) * 0.25;

        for (int i = 0; i < count; i++) {
            double angle = rand.nextDouble() * Math.PI * 2;
            double dist = baseRadius + (rand.nextGaussian() * 25.0);
            double x = cx + Math.cos(angle) * dist;
            double y = cy + Math.sin(angle) * dist;
            
            double speed = 2.0 + rand.nextDouble();
            double vx = -Math.sin(angle) * speed;
            double vy = Math.cos(angle) * speed;
            particles[i] = new Particle(x, y, vx, vy);
        }
    }

    @Override
    public void update(Canvas canvas, Params params) {
        if (particles == null || currentCount != params.getParticleCount()) {
            initParticles(params.getParticleCount(), canvas.getWidth(), canvas.getHeight());
        }
    }

    @Override
    public void render(Canvas canvas, Params params, Renderer renderer) {
        update(canvas, params);

        int w = canvas.getWidth();
        int h = canvas.getHeight();
        int[] pixels = canvas.getPixels();
        int colorRGB = params.getColor().getRGB();

        // 1. Efek Motion Trail (peluruhan alpha)
        renderer.execute(0, h, (startY, endY) -> {
            for (int y = startY; y < endY; y++) {
                int row = y * w;
                for (int x = 0; x < w; x++) {
                    int c = pixels[row + x];
                    int r = (int) (((c >> 16) & 0xFF) * 0.88);
                    int g = (int) (((c >> 8) & 0xFF) * 0.88);
                    int b = (int) ((c & 0xFF) * 0.88);
                    pixels[row + x] = (r << 16) | (g << 8) | b;
                }
            }
        });

        // 2. Simulasi Cincin Vortex (gaya radial ke radius cincin + gaya tangensial)
        double cx = w / 2.0;
        double cy = h / 2.0;
        double targetRadius = Math.min(w, h) * 0.24;

        renderer.execute(0, particles.length, (startIdx, endIdx) -> {
            for (int i = startIdx; i < endIdx; i++) {
                Particle p = particles[i];
                double dx = p.x - cx;
                double dy = p.y - cy;
                double dist = Math.sqrt(dx * dx + dy * dy) + 0.001;

                // Menjaga partikel mengorbit membentuk cincin berlubang di tengah
                double radialDiff = targetRadius - dist;
                double nx = dx / dist;
                double ny = dy / dist;

                // Gaya radial + gaya tangensial berputar
                p.vx += (nx * radialDiff * 0.015) - (ny * 0.25);
                p.vy += (ny * radialDiff * 0.015) + (nx * 0.25);

                // Redaman kecepatan agar orbit stabil
                p.vx *= 0.96;
                p.vy *= 0.96;

                p.x += p.vx;
                p.y += p.vy;

                int px = (int) p.x;
                int py = (int) p.y;
                if (px >= 0 && px < w && py >= 0 && py < h) {
                    pixels[py * w + px] = colorRGB;
                }
            }
        });
    }
}
