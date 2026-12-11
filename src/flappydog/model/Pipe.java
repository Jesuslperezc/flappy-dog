package flappydog.model;

/**
 * Tuberia con un hueco en el medio. Se dibuja como dos rectangulos
 * (arriba y abajo) y la colision se calcula contra ambos.
 */
public class Pipe {

    private final int width;
    private final float gapY;      // borde superior del hueco
    private final float gapHeight;  // alto del hueco
    private float x;
    private boolean scored;

    public Pipe(float x, float gapY, float gapHeight, int width) {
        this.x = x;
        this.gapY = gapY;
        this.gapHeight = gapHeight;
        this.width = width;
    }

    public void update(float dx) {
        x -= dx;
    }

    public boolean isOffscreen() {
        return x + width < -20f;
    }

    /** Devuelve true la primera vez que el perro pasa la tuberia. */
    public boolean isPassedBy(float dogX) {
        return !scored && x + width < dogX;
    }

    public void markScored() {
        scored = true;
    }

    /** Colision circulo-rectangulo contra los dos cuerpos de la tuberia. */
    public boolean collides(float cx, float cy, float r, float groundTop) {
        if (circleRect(cx, cy, r, x, 0f, width, gapY)) {
            return true;
        }
        float bottomTop = gapY + gapHeight;
        return circleRect(cx, cy, r, x, bottomTop, width, groundTop - bottomTop);
    }

    private static boolean circleRect(float cx, float cy, float r,
                                     float rx, float ry, float rw, float rh) {
        if (rh <= 0f) {
            return false;
        }
        float nearestX = clamp(cx, rx, rx + rw);
        float nearestY = clamp(cy, ry, ry + rh);
        float dx = cx - nearestX;
        float dy = cy - nearestY;
        return dx * dx + dy * dy <= r * r;
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }

    public float getX() {
        return x;
    }

    public float getGapY() {
        return gapY;
    }

    public float getGapHeight() {
        return gapHeight;
    }

    public int getWidth() {
        return width;
    }
}
