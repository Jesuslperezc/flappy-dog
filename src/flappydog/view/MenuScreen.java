package flappydog.view;

import flappydog.model.GameModel;
import flappydog.persistence.ScoreEntry;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.geom.Ellipse2D;
import java.util.List;

/** Pantalla de menu: titulo, perro, ayuda y tabla de los mejores puntajes. */
public final class MenuScreen {

    private MenuScreen() {
    }

    public static void paint(Graphics2D g, List<ScoreEntry> scores, boolean muted, long tickMillis) {
        GradientPaint sky = new GradientPaint(0f, 0f, new Color(88, 196, 236),
                0f, GameModel.HEIGHT, new Color(200, 240, 255));
        g.setPaint(sky);
        g.fillRect(0, 0, GameModel.WIDTH, GameModel.HEIGHT);

        // Sol
        g.setColor(new Color(255, 244, 180, 150));
        g.fill(new Ellipse2D.Float(GameModel.WIDTH - 100, 44, 68, 68));

        // Nubes con deriva lenta
        drawCloud(g, wrap(40 + tickMillis * 0.018f, 620) - 100, 96, 1.1f);
        drawCloud(g, wrap(230 + tickMillis * 0.012f, 620) - 100, 200, 0.8f);
        drawCloud(g, wrap(420 + tickMillis * 0.022f, 620) - 100, 62, 0.65f);

        // Titulo
        Font title = DrawUtils.font(57f, Font.BOLD);
        DrawUtils.drawTextShadowCentered(g, "FLAPPY DOG", 240, 150, title,
                Color.WHITE, new Color(20, 60, 80, 150));
        DrawUtils.drawTextCentered(g, "El perrito que trota entre tuberias", 240, 186,
                DrawUtils.font(16f, Font.PLAIN), new Color(24, 66, 92));

        // Perro
        DogSprite.draw(g, 240, 268, 0f, tickMillis, 1.45f);

        // Prompt pulsante
        float pulse = 0.55f + 0.45f * (float) Math.sin(tickMillis / 320.0);
        Font promptFont = DrawUtils.font(18f, Font.BOLD);
        String prompt = "Pulsa ENTER o haz clic para jugar";
        g.setFont(promptFont);
        FontMetrics metrics = g.getFontMetrics(promptFont);
        float promptX = (GameModel.WIDTH - metrics.stringWidth(prompt)) / 2f;
        g.setColor(new Color(20, 60, 80, (int) (150 * pulse)));
        g.drawString(prompt, promptX + 2f, 330f);
        g.setColor(new Color(255, 255, 255, (int) (255 * pulse)));
        g.drawString(prompt, promptX, 328f);

        // Panel de puntajes (se achica si todavia no hay partidas guardadas)
        float panelHeight = scores.isEmpty() ? 120f : 326f;
        DrawUtils.drawPanel(g, 60, 350, 360, panelHeight,
                new Color(18, 40, 60, 175), new Color(255, 255, 255, 80));
        DrawUtils.drawTextCentered(g, "MEJORES PUNTUACIONES", 240, 382,
                DrawUtils.font(17f, Font.BOLD), new Color(255, 226, 130));
        if (scores.isEmpty()) {
            DrawUtils.drawTextCentered(g, "Aún no hay puntajes. Sé el primero!", 240, 428,
                    DrawUtils.font(14f, Font.PLAIN), new Color(215, 235, 245));
        } else {
            drawScoreRows(g, scores, 60f, 406f);
        }

        // Ayuda inferior
        DrawUtils.drawTextCentered(g, "M: sonido " + (muted ? "OFF" : "ON")
                        + "    P/ESC: pausa", 240, 703,
                DrawUtils.font(12f, Font.PLAIN), new Color(24, 66, 92, 210));
    }

    private static void drawScoreRows(Graphics2D g, List<ScoreEntry> scores,
                                      float panelX, float startY) {
        Font headerFont = DrawUtils.font(11f, Font.BOLD);
        Color headerColor = new Color(175, 212, 235);
        g.setFont(headerFont);
        g.setColor(headerColor);
        g.drawString("JUGADOR", panelX + 46, startY - 4);
        DrawUtils.drawTextRightAligned(g, "PTS", panelX + 276, startY - 4, headerFont, headerColor);
        DrawUtils.drawTextRightAligned(g, "TIEMPO", panelX + 346, startY - 4, headerFont, headerColor);

        int shown = Math.min(10, scores.size());
        for (int i = 0; i < shown; i++) {
            ScoreEntry entry = scores.get(i);
            float rowY = startY + 22 + i * 23;
            boolean top = i == 0;
            Color mainColor = top ? new Color(255, 215, 90) : Color.WHITE;
            Font nameFont = DrawUtils.font(13f, top ? Font.BOLD : Font.PLAIN);
            g.setColor(mainColor);
            g.setFont(nameFont);
            g.drawString((i + 1) + ".", panelX + 16, rowY);
            g.drawString(DrawUtils.truncate(entry.getName(), 14), panelX + 46, rowY);
            DrawUtils.drawTextRightAligned(g, String.valueOf(entry.getScore()),
                    panelX + 276, rowY, nameFont, mainColor);
            DrawUtils.drawTextRightAligned(g,
                    DrawUtils.formatTime(entry.getTimeSeconds() * 1000L),
                    panelX + 346, rowY, DrawUtils.mono(13f, Font.PLAIN),
                    new Color(210, 230, 245));
        }
    }

    private static void drawCloud(Graphics2D g, float x, float y, float scale) {
        g.setColor(new Color(255, 255, 255, 215));
        g.fill(new Ellipse2D.Float(x, y, 54f * scale, 26f * scale));
        g.fill(new Ellipse2D.Float(x + 26f * scale, y - 12f * scale, 40f * scale, 28f * scale));
        g.fill(new Ellipse2D.Float(x + 52f * scale, y + 2f * scale, 44f * scale, 24f * scale));
    }

    private static float wrap(float value, float range) {
        float wrapped = value % range;
        return wrapped < 0f ? wrapped + range : wrapped;
    }
}
