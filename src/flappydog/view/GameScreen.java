package flappydog.view;

import flappydog.model.Bone;
import flappydog.model.GameModel;
import flappydog.model.GameState;
import flappydog.model.Pipe;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.geom.Ellipse2D;

/** Dibuja el mundo del juego: cielo, tuberias, huesos, perro, piso y HUD. */
public final class GameScreen {

    private GameScreen() {
    }

    public static void paint(Graphics2D g, GameModel model, long tickMillis, boolean muted) {
        float groundTop = GameModel.HEIGHT - GameModel.GROUND_HEIGHT;

        drawSky(g, model, tickMillis);
        drawPipes(g, model, groundTop);
        drawBones(g, model, tickMillis);
        drawGround(g, model, groundTop);
        drawDog(g, model, groundTop, tickMillis);
        drawHud(g, model, muted);
    }

    private static void drawSky(Graphics2D g, GameModel model, long tickMillis) {
        GradientPaint sky = new GradientPaint(0f, 0f, new Color(88, 196, 236),
                0f, GameModel.HEIGHT, new Color(196, 238, 255));
        g.setPaint(sky);
        g.fillRect(0, 0, GameModel.WIDTH, GameModel.HEIGHT);

        g.setColor(new Color(255, 244, 180, 140));
        g.fill(new Ellipse2D.Float(GameModel.WIDTH - 92, 52, 64, 64));

        float time = model.getTimeMillis() / 1000f;
        drawCloud(g, wrap(80 + time * 14f, 620) - 100, 118, 1.0f);
        drawCloud(g, wrap(300 + time * 9f, 620) - 100, 236, 0.75f);
        drawCloud(g, wrap(500 + time * 18f, 620) - 100, 70, 0.6f);
    }

    private static void drawPipes(Graphics2D g, GameModel model, float groundTop) {
        for (Pipe pipe : model.getPipes()) {
            int x = Math.round(pipe.getX());
            int width = GameModel.PIPE_WIDTH;
            int gapY = Math.round(pipe.getGapY());
            int gapH = Math.round(pipe.getGapHeight());
            drawPipe(g, x, 0, width, gapY, true);
            int bottomY = gapY + gapH;
            drawPipe(g, x, bottomY, width, Math.round(groundTop) - bottomY, false);
        }
    }

    private static void drawPipe(Graphics2D g, int x, int y, int width, int height,
                                 boolean lipAtBottom) {
        if (height <= 0) {
            return;
        }
        GradientPaint body = new GradientPaint(x, y, new Color(74, 156, 74),
                x + width, y, new Color(42, 116, 52));
        g.setPaint(body);
        g.fillRect(x, y, width, height);
        g.setColor(new Color(30, 85, 40));
        g.setStroke(new BasicStroke(2f));
        g.drawRect(x, y, width, height);
        g.setColor(new Color(160, 225, 140, 120));
        g.fillRect(x + 10, y + 4, 10, height - 8);

        int lipHeight = 24;
        int lipY = lipAtBottom ? y + height - lipHeight : y;
        GradientPaint lip = new GradientPaint(x - 6, lipY, new Color(86, 172, 80),
                x + width + 6, lipY, new Color(48, 128, 56));
        g.setPaint(lip);
        g.fillRoundRect(x - 6, lipY, width + 12, lipHeight, 8, 8);
        g.setColor(new Color(30, 85, 40));
        g.drawRoundRect(x - 6, lipY, width + 12, lipHeight, 8, 8);
    }

    private static void drawBones(Graphics2D g, GameModel model, long tickMillis) {
        for (Bone bone : model.getBones()) {
            if (bone.isCollected()) {
                continue;
            }
            double angle = (tickMillis / 900.0) % (2 * Math.PI);
            float bob = (float) Math.sin(tickMillis / 300.0 + bone.getX() * 0.04) * 3f;
            DrawUtils.drawBoneIcon(g, bone.getX(), bone.getY() + bob, 30f, angle);
        }
    }

    private static void drawGround(Graphics2D g, GameModel model, float groundTop) {
        g.setColor(new Color(125, 78, 42));
        g.fillRect(0, Math.round(groundTop), GameModel.WIDTH, GameModel.GROUND_HEIGHT);
        g.setColor(new Color(96, 168, 62));
        g.fillRect(0, Math.round(groundTop), GameModel.WIDTH, 16);
        g.setColor(new Color(70, 133, 46));
        g.fillRect(0, Math.round(groundTop) + 12, GameModel.WIDTH, 5);

        float offset = -(model.getTimeSeconds() * model.getSpeed()) % 46f;
        if (offset > 0f) {
            offset -= 46f;
        }
        g.setColor(new Color(105, 63, 34));
        for (float x = offset; x < GameModel.WIDTH; x += 46f) {
            g.fillRoundRect(Math.round(x), Math.round(groundTop) + 34, 22, 5, 2, 2);
        }
        g.setColor(new Color(70, 133, 46));
        for (float x = offset + 12f; x < GameModel.WIDTH; x += 46f) {
            g.fill(new Ellipse2D.Float(x, groundTop + 16f, 8f, 10f));
        }
    }

    private static void drawDog(Graphics2D g, GameModel model, float groundTop, long tickMillis) {
        g.setColor(new Color(20, 40, 30, 60));
        g.fill(new Ellipse2D.Float(model.getDog().getX() - 26f, groundTop - 7f, 52f, 12f));
        DogSprite.draw(g, model.getDog().getX(), model.getDog().getY(),
                model.getDog().getVy(), tickMillis, 1f);
    }

    private static void drawHud(Graphics2D g, GameModel model, boolean muted) {
        // Puntaje
        DrawUtils.drawPanel(g, 14f, 14f, 152f, 66f,
                new Color(15, 30, 45, 160), new Color(255, 255, 255, 70));
        DrawUtils.drawText(g, "PUNTOS", 26f, 38f,
                DrawUtils.font(13f, Font.BOLD), new Color(210, 235, 250));
        DrawUtils.drawText(g, String.valueOf(model.getScore()), 26f, 70f,
                DrawUtils.mono(28f, Font.BOLD), Color.WHITE);

        // Huesos
        DrawUtils.drawPanel(g, 14f, 90f, 152f, 42f,
                new Color(15, 30, 45, 160), new Color(255, 255, 255, 70));
        DrawUtils.drawBoneIcon(g, 36f, 111f, 20f, 0.0);
        DrawUtils.drawText(g, "x " + model.getBonesCollected(), 52f, 118f,
                DrawUtils.font(18f, Font.BOLD), new Color(246, 242, 225));

        // Cronometro de supervivencia
        DrawUtils.drawPanel(g, GameModel.WIDTH - 150f, 14f, 136f, 66f,
                new Color(15, 30, 45, 160), new Color(255, 255, 255, 70));
        DrawUtils.drawText(g, "TIEMPO", GameModel.WIDTH - 138f, 38f,
                DrawUtils.font(13f, Font.BOLD), new Color(210, 235, 250));
        DrawUtils.drawText(g, DrawUtils.formatTime(model.getTimeMillis()),
                GameModel.WIDTH - 138f, 70f, DrawUtils.mono(23f, Font.BOLD), Color.WHITE);

        if (muted) {
            DrawUtils.drawText(g, "SILENCIO (M)", 14f, GameModel.HEIGHT - 14f,
                    DrawUtils.font(12f, Font.BOLD), new Color(255, 255, 255, 190));
        }

        // Ayuda inicial
        if (model.getTimeMillis() < 2600L && model.getState() == GameState.PLAYING) {
            float alpha = model.getTimeMillis() < 2000L
                    ? 1f
                    : 1f - (model.getTimeMillis() - 2000f) / 600f;
            DrawUtils.drawPanel(g, 90f, 534f, 300f, 42f,
                    new Color(15, 30, 45, (int) (150 * alpha)),
                    new Color(255, 255, 255, (int) (60 * alpha)));
            Font hintFont = DrawUtils.font(15f, Font.BOLD);
            String hint = "Toca o pulsa ESPACIO para saltar";
            g.setFont(hintFont);
            float hintX = (GameModel.WIDTH - g.getFontMetrics(hintFont).stringWidth(hint)) / 2f;
            g.setColor(new Color(255, 255, 255, (int) (230 * alpha)));
            g.drawString(hint, hintX, 561f);
        }
    }

    private static void drawCloud(Graphics2D g, float x, float y, float scale) {
        g.setColor(new Color(255, 255, 255, 210));
        g.fill(new Ellipse2D.Float(x, y, 54f * scale, 26f * scale));
        g.fill(new Ellipse2D.Float(x + 26f * scale, y - 12f * scale, 40f * scale, 28f * scale));
        g.fill(new Ellipse2D.Float(x + 52f * scale, y + 2f * scale, 44f * scale, 24f * scale));
    }

    private static float wrap(float value, float range) {
        float wrapped = value % range;
        return wrapped < 0f ? wrapped + range : wrapped;
    }
}
