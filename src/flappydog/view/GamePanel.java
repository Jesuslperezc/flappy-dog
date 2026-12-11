package flappydog.view;

import flappydog.controller.GameController;
import flappydog.model.GameModel;
import flappydog.model.GameState;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Vista principal: escala el lienzo logico de 480x720 a la ventana y dibuja
 * la pantalla que corresponde segun el estado del modelo.
 */
public class GamePanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final Color OUTSIDE = new Color(12, 24, 36);

    private final GameModel model;
    private final GameController controller;
    private long tickMillis;

    public GamePanel(GameModel model, GameController controller) {
        this.model = model;
        this.controller = controller;
        setPreferredSize(new Dimension(GameModel.WIDTH, GameModel.HEIGHT));
        setBackground(OUTSIDE);
        setFocusable(true);
        setDoubleBuffered(true);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                requestFocusInWindow();
                controller.primaryAction();
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                switch (event.getKeyCode()) {
                    case KeyEvent.VK_SPACE:
                    case KeyEvent.VK_UP:
                    case KeyEvent.VK_W:
                    case KeyEvent.VK_ENTER:
                        event.consume();
                        controller.primaryAction();
                        break;
                    case KeyEvent.VK_P:
                        controller.togglePause();
                        break;
                    case KeyEvent.VK_ESCAPE:
                        if (model.getState() == GameState.GAME_OVER) {
                            controller.backToMenu();
                        } else {
                            controller.togglePause();
                        }
                        break;
                    case KeyEvent.VK_M:
                        controller.toggleMute();
                        break;
                    default:
                        break;
                }
            }
        });

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent event) {
                // Si la ventana pierde el foco en mitad de una partida, se pausa.
                if (model.getState() == GameState.PLAYING) {
                    controller.togglePause();
                }
            }
        });
    }

    public void setTick(long tickMillis) {
        this.tickMillis = tickMillis;
    }

    /** Pide el nombre para la tabla de puntajes (lo invoca el controlador). */
    public String requestName() {
        return (String) JOptionPane.showInputDialog(
                this,
                "Entraste al top 10 con " + model.getScore() + " puntos.\n"
                        + "Escribe tu nombre:",
                "Flappy Dog - Nuevo puntaje",
                JOptionPane.PLAIN_MESSAGE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

            int width = getWidth();
            int height = getHeight();
            double scale = Math.min(width / (double) GameModel.WIDTH,
                    height / (double) GameModel.HEIGHT);
            double offsetX = (width - GameModel.WIDTH * scale) / 2.0;
            double offsetY = (height - GameModel.HEIGHT * scale) / 2.0;

            g2.translate(offsetX, offsetY);
            g2.scale(scale, scale);
            g2.setClip(0, 0, GameModel.WIDTH, GameModel.HEIGHT);

            switch (model.getState()) {
                case MENU:
                    MenuScreen.paint(g2, controller.getHighScores(), controller.isMuted(), tickMillis);
                    break;
                case PLAYING:
                    GameScreen.paint(g2, model, tickMillis, controller.isMuted());
                    break;
                case PAUSED:
                    GameScreen.paint(g2, model, tickMillis, controller.isMuted());
                    drawPauseOverlay(g2);
                    break;
                case GAME_OVER:
                    GameScreen.paint(g2, model, tickMillis, controller.isMuted());
                    GameOverScreen.paint(g2, model, controller.getHighScores(),
                            controller.isLastRunRecord(), tickMillis);
                    break;
                default:
                    break;
            }
        } finally {
            g2.dispose();
        }
    }

    private void drawPauseOverlay(Graphics2D g) {
        g.setColor(new Color(8, 16, 26, 160));
        g.fillRect(0, 0, GameModel.WIDTH, GameModel.HEIGHT);
        DrawUtils.drawTextCentered(g, "PAUSA", 240, 340,
                DrawUtils.font(52f, Font.BOLD), Color.WHITE);
        DrawUtils.drawTextCentered(g, "Pulsa P o ESC para continuar", 240, 384,
                DrawUtils.font(17f, Font.PLAIN), new Color(210, 230, 245));
        DrawUtils.drawTextCentered(g, "M: sonido " + (controller.isMuted() ? "OFF" : "ON"),
                240, 410, DrawUtils.font(13f, Font.PLAIN),
                new Color(210, 230, 245, 200));
    }
}
