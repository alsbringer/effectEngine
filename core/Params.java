package core;

import java.awt.Color;

public class Params {
    // GLOBAL
    private String activeEffect = "WAVE";
    private boolean parallel = false;
    private Color color = Color.CYAN;

    // WAVE
    private double waveSpeed = 0.25;

    // PARTICLE
    private int particleCount = 15000;

    // --- Getter & Setter ---
    public String getActiveEffect() { return activeEffect; }
    public void setActiveEffect(String activeEffect) { this.activeEffect = activeEffect; }

    public boolean isParallel() { return parallel; }
    public void setParallel(boolean parallel) { this.parallel = parallel; }

    public Color getColor() { return color; }
    public void setColor(Color color) { this.color = color; }

    public double getWaveSpeed() { return waveSpeed; }
    public void setWaveSpeed(double waveSpeed) { this.waveSpeed = waveSpeed; }

    public int getParticleCount() { return particleCount; }
    public void setParticleCount(int particleCount) { this.particleCount = particleCount; }
}
