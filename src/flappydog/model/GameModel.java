package flappydog.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Corazon del juego (MVC puro, sin Swing): estado, fisica, colisiones,
 * puntaje, cronometro y generacion de tuberias/huesos.
 *
 * Unidades: pixeles del lienzo logico de 480x720 y segundos.
 */
public class GameModel {

    public static final int WIDTH = 480;
    public static final int HEIGHT = 720;
    public static final int GROUND_HEIGHT = 90;

    public static final int DOG_X = 140;
    public static final int PIPE_WIDTH = 86;
    public static final int PIPE_SPACING = 280;

    public static final int POINTS_PIPE = 10;
    public static final int POINTS_BONE = 5;

    public static final int BASE_SPEED = 190;
    public static final int MAX_SPEED = 340;

    private final Random random = new Random();
    private final Dog dog = new Dog(DOG_X, HEIGHT / 2f);
    private final List<Pipe> pipes = new ArrayList<Pipe>();
    private final List<Bone> bones = new ArrayList<Bone>();

    private GameState state = GameState.MENU;
    private int score;
    private int bonesCollected;
    private int pipesSpawned;
    private long timeMillis;
    private float speed = BASE_SPEED;
    private float lastGapY = HEIGHT / 2f - 60f;

    public GameState getState() {
        return state;
    }

    public void setState(GameState state) {
        this.state = state;
    }

    public Dog getDog() {
        return dog;
    }

    public List<Pipe> getPipes() {
        return Collections.unmodifiableList(pipes);
    }

    public List<Bone> getBones() {
        return Collections.unmodifiableList(bones);
    }

    public int getScore() {
        return score;
    }

    public int getBonesCollected() {
        return bonesCollected;
    }

    public long getTimeMillis() {
        return timeMillis;
    }

    public int getTimeSeconds() {
        return (int) (timeMillis / 1000L);
    }

    public float getSpeed() {
        return speed;
    }

    public int getPipesSpawned() {
        return pipesSpawned;
    }

    /** Empieza una partida nueva desde cero. */
    public void startGame() {
        pipes.clear();
        bones.clear();
        score = 0;
        bonesCollected = 0;
        pipesSpawned = 0;
        timeMillis = 0;
        speed = BASE_SPEED;
        lastGapY = HEIGHT / 2f - 60f;
        dog.reset(HEIGHT / 2f - 40f);
        state = GameState.PLAYING;
        spawnPipe();
    }

    public void flap() {
        if (state == GameState.PLAYING) {
            dog.flap();
        }
    }

    /**
     * Avanza la simulacion. Se llama una vez por frame con el delta real.
     *
     * @param dt segundos transcurridos (se limita a 0.05 s para evitar saltos)
     */
    public void update(float dt) {
        if (state != GameState.PLAYING || dt <= 0f) {
            return;
        }
        if (dt > 0.05f) {
            dt = 0.05f;
        }

        timeMillis += (long) (dt * 1000f);
        speed = Math.min(MAX_SPEED, BASE_SPEED + pipesSpawned * 2.5f);
        float dx = speed * dt;

        dog.update(dt);

        Iterator<Pipe> pipeIt = pipes.iterator();
        while (pipeIt.hasNext()) {
            Pipe pipe = pipeIt.next();
            pipe.update(dx);
            if (pipe.isPassedBy(dog.getX())) {
                pipe.markScored();
                score += POINTS_PIPE;
            }
            if (pipe.isOffscreen()) {
                pipeIt.remove();
            }
        }

        Iterator<Bone> boneIt = bones.iterator();
        while (boneIt.hasNext()) {
            Bone bone = boneIt.next();
            bone.update(dx);
            if (!bone.isCollected() && collidesWithBone(bone)) {
                bone.collect();
                bonesCollected++;
                score += POINTS_BONE;
            }
            if (bone.isOffscreen()) {
                boneIt.remove();
            }
        }

        float groundTop = HEIGHT - GROUND_HEIGHT;
        if (dog.getY() + Dog.HIT_RADIUS > groundTop) {
            gameOver(groundTop);
            return;
        }
        for (Pipe pipe : pipes) {
            if (pipe.collides(dog.getX(), dog.getY(), Dog.HIT_RADIUS, groundTop)) {
                gameOver(groundTop);
                return;
            }
        }

        // Genera la siguiente tuberia cuando la ultima dejo suficiente espacio.
        Pipe last = pipes.isEmpty() ? null : pipes.get(pipes.size() - 1);
        if (last == null || last.getX() <= WIDTH - PIPE_SPACING) {
            spawnPipe();
        }
    }

    private void gameOver(float groundTop) {
        // Deja al perro apoyado en el piso para que la pantalla final se vea bien.
        if (dog.getY() + Dog.HIT_RADIUS > groundTop) {
            dog.reset(groundTop - Dog.HIT_RADIUS);
        }
        state = GameState.GAME_OVER;
    }

    private void spawnPipe() {
        float gap = Math.max(158f, 188f - pipesSpawned * 1.2f);
        float minY = 70f;
        float maxY = HEIGHT - GROUND_HEIGHT - gap - 70f;
        // Limita el salto vertical entre huecos consecutivos para que sea justo.
        float center = lastGapY + (random.nextFloat() - 0.5f) * 400f;
        float gapY = clamp(center, minY, maxY);
        lastGapY = gapY;

        float x = pipes.isEmpty() ? WIDTH + 80f : WIDTH + 10f;
        pipes.add(new Pipe(x, gapY, gap, PIPE_WIDTH));
        pipesSpawned++;

        // Un hueso entre esta tuberia y la anterior (o a la vista si es la primera).
        float boneX = x - 150f;
        if (boneX < WIDTH - 20f) {
            float minYBone = 120f;
            float maxYBone = HEIGHT - GROUND_HEIGHT - 120f;
            float boneY = minYBone + random.nextFloat() * (maxYBone - minYBone);
            bones.add(new Bone(boneX, boneY));
        }
    }

    private boolean collidesWithBone(Bone bone) {
        float dx = dog.getX() - bone.getX();
        float dy = dog.getY() - bone.getY();
        float reach = Dog.HIT_RADIUS + Bone.RADIUS;
        return dx * dx + dy * dy <= reach * reach;
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
