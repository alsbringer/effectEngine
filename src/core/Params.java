package core;

import java.awt.Color;

public class Params {
    public static final String MODE_SERIAL = "SERIAL";
    public static final String MODE_PARALLEL = "PARALLEL";
    public static final String MODE_WORK_STEALING = "WORK_STEALING";
    public static final String MODE_ADAPTIVE = "ADAPTIVE";

    // GLOBAL
    private String activeEffect = "WAVE";
    private String renderMode = MODE_SERIAL;
    private Color color = Color.CYAN;

    // WAVE
    private double waveSpeed = 0.25;

    // PARTICLE
    private int particleCount = 15000;

    // Getter & Setter
    public String getActiveEffect() { return activeEffect; }
    public void setActiveEffect(String activeEffect) { this.activeEffect = activeEffect; }

    public String getRenderMode() { return renderMode; }
    public void setRenderMode(String renderMode) { this.renderMode = renderMode; }

    public boolean isParallel() { return !MODE_SERIAL.equals(renderMode); }
    public void setParallel(boolean parallel) {
        this.renderMode = parallel ? MODE_PARALLEL : MODE_SERIAL;
    }

    public Color getColor() { return color; }
    public void setColor(Color color) { this.color = color; }

    public double getWaveSpeed() { return waveSpeed; }
    public void setWaveSpeed(double waveSpeed) { this.waveSpeed = waveSpeed; }

    public int getParticleCount() { return particleCount; }
    public void setParticleCount(int particleCount) { this.particleCount = particleCount; }
}
