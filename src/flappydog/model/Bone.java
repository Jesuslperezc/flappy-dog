package flappydog.model;

/**
 * Hueso coleccionable (la "moneda" del juego).
 * Se mueve con el escenario y desaparece al juntarlo.
 */
public class Bone {

    public static final int RADIUS = 15;

    private float x;
    private final float y;
    private boolean collected;

    public Bone(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void update(float dx) {
        x -= dx;
    }

    public boolean isOffscreen() {
        return x + RADIUS < -20f;
    }

    public boolean isCollected() {
        return collected;
    }

    public void collect() {
        collected = true;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }
}
