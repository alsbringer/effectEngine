package effect;

import core.Canvas;
import core.Effect;
import core.Params;
import parallel.Renderer;
import java.util.Random;

public class WaveEffect implements Effect {
    private int width, height;
    private float[] buffer1;
    private float[] buffer2;
    private final Random random = new Random();
    private int tick = 0;

    private void initBuffers(int w, int h) {
        this.width = w;
        this.height = h;
        this.buffer1 = new float[w * h];
        this.buffer2 = new float[w * h];
    }

    @Override
    public void update(Canvas canvas, Params params) {
        int w = canvas.getWidth();
        int h = canvas.getHeight();
        if (buffer1 == null || width != w || height != h) {
            initBuffers(w, h);
        }

        tick++;
        int interval = Math.max(1, (int) (15.0 * (1.05 - params.getWaveSpeed())));
        if (tick % interval == 0) {
            int rx = 10 + random.nextInt(Math.max(1, w - 20));
            int ry = 10 + random.nextInt(Math.max(1, h - 20));
            // Buat area tetesan 3x3 piksel dengan amplitudo besar agar terlihat jelas
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    buffer1[(ry + dy) * w + (rx + dx)] = 2500.0f;
                }
            }
        }
    }

    @Override
    public void render(Canvas canvas, Params params, Renderer renderer) {
        update(canvas, params);

        int[] pixels = canvas.getPixels();
        int baseColor = params.getColor().getRGB();
        int baseR = (baseColor >> 16) & 0xFF;
        int baseG = (baseColor >> 8) & 0xFF;
        int baseB = baseColor & 0xFF;
        float damping = 0.985f; // Redaman lebih halus agar riak menjalar jauh

        renderer.execute(1, height - 1, (startY, endY) -> {
            for (int y = startY; y < endY; y++) {
                int rowOffset = y * width;
                for (int x = 1; x < width - 1; x++) {
                    int i = rowOffset + x;
                    float val = ((buffer1[i - 1] + buffer1[i + 1] +
                                  buffer1[i - width] + buffer1[i + width]) / 2.0f) - buffer2[i];
                    val *= damping;
                    buffer2[i] = val;

                    // Kontras tinggi agar puncak & lembah gelombang terlihat jelas
                    float intensity = Math.max(0.0f, Math.min(1.0f, 0.25f + (val / 350.0f)));
                    int r = (int) (baseR * intensity);
                    int g = (int) (baseG * intensity);
                    int b = (int) (baseB * intensity);
                    pixels[i] = (r << 16) | (g << 8) | b;
                }
            }
        });

        float[] temp = buffer1;
        buffer1 = buffer2;
        buffer2 = temp;
    }
}
