package flappydog.model;

/**
 * El perro protagonista: solo conoce su fisica (gravedad e impulso).
 * La vista decide como dibujarlo a partir de su velocidad.
 */
public class Dog {

    /** Radio de la caja de colision (mas pequeno que el dibujo, para ser justo). */
    public static final float HIT_RADIUS = 17f;

    private final float x;
    private float y;
    private float vy;

    private final float gravity = 1900f;
    private final float jumpSpeed = -520f;
    private final float maxFallSpeed = 980f;

    public Dog(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void reset(float startY) {
        this.y = startY;
        this.vy = 0f;
    }

    public void flap() {
        this.vy = jumpSpeed;
    }

    /**
     * Avanza la fisica del perro.
     *
     * @param dt segundos transcurridos desde el ultimo frame
     */
    public void update(float dt) {
        vy += gravity * dt;
        if (vy > maxFallSpeed) {
            vy = maxFallSpeed;
        }
        y += vy * dt;
        if (y < -30f) { // no desaparece del todo por arriba
            y = -30f;
            vy = 0f;
        }
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getVy() {
        return vy;
    }
}
