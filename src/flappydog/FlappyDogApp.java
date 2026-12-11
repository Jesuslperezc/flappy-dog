package flappydog;

import flappydog.controller.GameController;
import flappydog.model.GameModel;
import flappydog.persistence.ScoreRepository;
import flappydog.sound.SoundManager;
import flappydog.view.GamePanel;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/** Punto de entrada: arma el MVC y muestra la ventana del juego. */
public class FlappyDogApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                createAndShowGui();
            }
        });
    }

    private static void createAndShowGui() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Si el look & feel del sistema falla, se usa el de Metal.
        }

        ScoreRepository repository = new ScoreRepository();
        SoundManager sound = new SoundManager();
        GameModel model = new GameModel();
        GameController controller = new GameController(model, repository, sound);
        GamePanel panel = new GamePanel(model, controller);
        controller.setView(panel);

        JFrame frame = new JFrame("Flappy Dog");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setResizable(true);
        frame.setMinimumSize(new Dimension(360, 540));
        frame.setIconImage(createIcon());
        frame.setContentPane(panel);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        panel.requestFocusInWindow();
        controller.start();
    }

    /** Icono de la ventana dibujado por codigo: cabeza de perro. */
    private static Image createIcon() {
        BufferedImage icon = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = icon.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(181, 114, 63));
        g.fillOval(8, 16, 48, 44);
        g.setColor(new Color(120, 70, 35));
        g.fillOval(10, 2, 18, 26);
        g.fillOval(36, 2, 18, 26);
        g.setColor(new Color(235, 200, 160));
        g.fillOval(22, 34, 26, 20);
        g.setColor(new Color(45, 40, 38));
        g.fillOval(32, 38, 10, 8);
        g.setColor(Color.WHITE);
        g.fillOval(14, 30, 8, 8);
        g.setColor(new Color(35, 30, 28));
        g.fillOval(17, 32, 4, 4);
        g.dispose();
        return icon;
    }
}
