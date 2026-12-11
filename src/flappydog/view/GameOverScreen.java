package flappydog.view;

import flappydog.model.GameModel;
import flappydog.persistence.ScoreEntry;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;

/** Pantalla final: estadisticas de la partida, top 5 y opciones. */
public final class GameOverScreen {

    private GameOverScreen() {
    }

    public static void paint(Graphics2D g, GameModel model, List<ScoreEntry> scores,
                             boolean record, long tickMillis) {
        g.setColor(new Color(8, 16, 26, 150));
        g.fillRect(0, 0, GameModel.WIDTH, GameModel.HEIGHT);

        DrawUtils.drawPanel(g, 46f, 104f, 388f, 508f,
                new Color(16, 30, 48, 240), new Color(255, 255, 255, 90));

        DrawUtils.drawTextCentered(g, "GAME OVER", 240f, 166f,
                DrawUtils.font(44f, Font.BOLD), new Color(255, 92, 92));

        if (record) {
            float pulse = 0.65f + 0.35f * (float) Math.sin(tickMillis / 240.0);
            g.setColor(new Color(255, 214, 64, (int) (255 * pulse)));
            DrawUtils.drawTextCentered(g, "¡NUEVO RECORD!", 240f, 200f,
                    DrawUtils.font(19f, Font.BOLD), new Color(255, 214, 64, (int) (255 * pulse)));
        }

        drawStat(g, "Puntos", String.valueOf(model.getScore()), 240f);
        drawStat(g, "Huesos", String.valueOf(model.getBonesCollected()), 282f);
        drawStat(g, "Tiempo", DrawUtils.formatTime(model.getTimeMillis()), 324f);

        DrawUtils.drawTextCentered(g, "MEJORES PUNTUACIONES", 240f, 380f,
                DrawUtils.font(15f, Font.BOLD), new Color(255, 226, 130));
        drawTopFive(g, scores, 46f, 404f);

        DrawUtils.drawTextCentered(g, "ENTER o clic: reintentar    ·    ESC: menú", 240f, 566f,
                DrawUtils.font(13f, Font.PLAIN), new Color(215, 235, 245));
        DrawUtils.drawTextCentered(g, "Tabla guardada en scores.dat", 240f, 588f,
                DrawUtils.font(11f, Font.PLAIN), new Color(160, 195, 215));
    }

    private static void drawStat(Graphics2D g, String label, String value, float y) {
        DrawUtils.drawText(g, label, 90f, y,
                DrawUtils.font(14f, Font.PLAIN), new Color(170, 205, 225));
        DrawUtils.drawTextRightAligned(g, value, 390f, y,
                DrawUtils.font(20f, Font.BOLD), Color.WHITE);
        g.setColor(new Color(255, 255, 255, 28));
        g.fillRect(76, (int) (y + 10f), 328, 1);
    }

    private static void drawTopFive(Graphics2D g, List<ScoreEntry> scores,
                                   float panelX, float startY) {
        if (scores.isEmpty()) {
            DrawUtils.drawTextCentered(g, "Aún no hay puntajes registrados", 240f,
                    startY + 34f, DrawUtils.font(13f, Font.PLAIN),
                    new Color(190, 215, 230));
            return;
        }
        int shown = Math.min(5, scores.size());
        for (int i = 0; i < shown; i++) {
            ScoreEntry entry = scores.get(i);
            float rowY = startY + i * 24f;
            boolean top = i == 0;
            Color mainColor = top ? new Color(255, 215, 90) : Color.WHITE;
            Font nameFont = DrawUtils.font(12f, top ? Font.BOLD : Font.PLAIN);
            g.setColor(mainColor);
            g.setFont(nameFont);
            g.drawString((i + 1) + ".", panelX + 18f, rowY);
            g.drawString(DrawUtils.truncate(entry.getName(), 13), panelX + 42f, rowY);
            DrawUtils.drawTextRightAligned(g, String.valueOf(entry.getScore()),
                    panelX + 280f, rowY, nameFont, mainColor);
            DrawUtils.drawTextRightAligned(g,
                    DrawUtils.formatTime(entry.getTimeSeconds() * 1000L),
                    panelX + 342f, rowY, DrawUtils.mono(12f, Font.PLAIN),
                    new Color(205, 225, 240));
        }
    }
}
