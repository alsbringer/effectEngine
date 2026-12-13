package core;

import parallel.Renderer;

public interface Effect {
    void update(Canvas canvas, Params params);
    void render(Canvas canvas, Params params, Renderer renderer);
}
