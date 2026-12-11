package flappydog.controller;

import flappydog.model.GameModel;
import flappydog.model.GameState;
import flappydog.persistence.ScoreEntry;
import flappydog.persistence.ScoreRepository;
import flappydog.sound.SoundManager;
import flappydog.view.GamePanel;

import javax.swing.Timer;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador (MVC): conecta la entrada del jugador, el modelo, la vista,
 * la tabla de puntajes y el sonido. El bucle del juego usa javax.swing.Timer
 * a unos 60 FPS y avanza el modelo con el tiempo real (delta time).
 */
public class GameController {

    private final GameModel model;
    private final ScoreRepository repository;
    private final SoundManager sound;

    private GamePanel view;
    private Timer timer;
    private long lastNanos;
    private long tickMillis;

    private boolean gameOverHandled;
    private boolean lastRunRecord;
    private int lastBones;
    private int lastScore;
    private List<ScoreEntry> highScores = new ArrayList<ScoreEntry>();

    public GameController(GameModel model, ScoreRepository repository, SoundManager sound) {
        this.model = model;
        this.repository = repository;
        this.sound = sound;
        this.highScores = repository.load();
    }

    public void setView(GamePanel view) {
        this.view = view;
    }

    /** Arranca el bucle de animacion (una sola vez, al abrir la ventana). */
    public void start() {
        lastNanos = System.nanoTime();
        timer = new Timer(16, event -> tick());
        timer.start();
    }

    public void stop() {
        if (timer != null) {
            timer.stop();
        }
    }

    private void tick() {
        long now = System.nanoTime();
        float dt = (now - lastNanos) / 1_000_000_000f;
        lastNanos = now;
        if (dt > 0.05f) {
            dt = 0.05f;
        }
        if (dt < 0f) {
            dt = 0f;
        }
        tickMillis += (long) (dt * 1000f);

        if (model.getState() == GameState.PLAYING) {
            model.update(dt);
            detectPickups();
            detectGameOver();
        }

        if (view != null) {
            view.setTick(tickMillis);
            view.repaint();
        }
    }

    /** Detecta sonidos de hueso recogido y de punto por tuberia. */
    private void detectPickups() {
        if (model.getBonesCollected() > lastBones) {
            sound.playBone();
            lastBones = model.getBonesCollected();
        }
        if (model.getScore() > lastScore && model.getBonesCollected() == lastBones) {
            sound.playPoint();
        }
        lastScore = model.getScore();
    }

    /** Cuando la partida termina, reproduce el choque y guarda el puntaje. */
    private void detectGameOver() {
        if (model.getState() != GameState.GAME_OVER || gameOverHandled) {
            return;
        }
        gameOverHandled = true;
        sound.playCrash();

        int score = model.getScore();
        lastRunRecord = false;
        if (score > 0 && repository.qualifies(score)) {
            String rawName = view != null ? view.requestName() : null;
            if (rawName != null) {
                List<ScoreEntry> before = repository.load();
                lastRunRecord = before.isEmpty() || score > before.get(0).getScore();
                highScores = repository.add(new ScoreEntry(
                        rawName, score, model.getTimeSeconds(),
                        model.getBonesCollected(), System.currentTimeMillis()));
            }
        }
        if (view != null) {
            view.requestFocusInWindow();
        }
    }

    /** Accion principal: empezar, saltar, reanudar o reintentar. */
    public void primaryAction() {
        switch (model.getState()) {
            case MENU:
                startGame();
                model.flap();
                sound.playJump();
                break;
            case PLAYING:
                model.flap();
                sound.playJump();
                break;
            case PAUSED:
                togglePause();
                break;
            case GAME_OVER:
                startGame();
                break;
            default:
                break;
        }
    }

    public void startGame() {
        model.startGame();
        gameOverHandled = false;
        lastRunRecord = false;
        lastScore = 0;
        lastBones = 0;
        lastNanos = System.nanoTime();
        if (view != null) {
            view.requestFocusInWindow();
        }
    }

    public void togglePause() {
        switch (model.getState()) {
            case PLAYING:
                model.setState(GameState.PAUSED);
                break;
            case PAUSED:
                model.setState(GameState.PLAYING);
                lastNanos = System.nanoTime();
                break;
            default:
                break;
        }
    }

    public void backToMenu() {
        model.setState(GameState.MENU);
        gameOverHandled = false;
        lastRunRecord = false;
        lastScore = 0;
        lastBones = 0;
        if (view != null) {
            view.requestFocusInWindow();
        }
    }

    public void toggleMute() {
        sound.toggleMute();
    }

    public boolean isMuted() {
        return sound.isMuted();
    }

    public List<ScoreEntry> getHighScores() {
        return highScores;
    }

    public boolean isLastRunRecord() {
        return lastRunRecord;
    }
}
