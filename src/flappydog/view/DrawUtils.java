package flappydog.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/** Utilidades de dibujo compartidas por las pantallas. */
final class DrawUtils {

    private DrawUtils() {
    }

    static Font font(float size, int style) {
        return new Font(Font.SANS_SERIF, style, Math.round(size));
    }

    static Font mono(float size, int style) {
        return new Font(Font.MONOSPACED, style, Math.round(size));
    }

    static void drawText(Graphics2D g, String text, float x, float y,
                         Font font, Color color) {
        g.setFont(font);
        g.setColor(color);
        g.drawString(text, x, y);
    }

    static void drawTextCentered(Graphics2D g, String text, float centerX, float y,
                                 Font font, Color color) {
        g.setFont(font);
        g.setColor(color);
        FontMetrics metrics = g.getFontMetrics(font);
        float x = centerX - metrics.stringWidth(text) / 2f;
        g.drawString(text, x, y);
    }

    static void drawTextRightAligned(Graphics2D g, String text, float rightX, float y,
                                     Font font, Color color) {
        g.setFont(font);
        g.setColor(color);
        FontMetrics metrics = g.getFontMetrics(font);
        g.drawString(text, rightX - metrics.stringWidth(text), y);
    }

    static void drawTextShadowCentered(Graphics2D g, String text, float centerX, float y,
                                       Font font, Color color, Color shadow) {
        g.setFont(font);
        FontMetrics metrics = g.getFontMetrics(font);
        float x = centerX - metrics.stringWidth(text) / 2f;
        g.setColor(shadow);
        g.drawString(text, x + 3f, y + 3f);
        g.setColor(color);
        g.drawString(text, x, y);
    }

    /** Panel redondeado con relleno semitransparente y borde suave. */
    static void drawPanel(Graphics2D g, float x, float y, float w, float h,
                          Color fill, Color border) {
        g.setColor(fill);
        g.fillRoundRect(Math.round(x), Math.round(y), Math.round(w), Math.round(h), 18, 18);
        if (border != null) {
            g.setStroke(new BasicStroke(1.4f));
            g.setColor(border);
            g.drawRoundRect(Math.round(x), Math.round(y), Math.round(w), Math.round(h), 18, 18);
        }
    }

    static String formatTime(long millis) {
        long totalSeconds = Math.max(0L, millis / 1000L);
        long minutes = totalSeconds / 60L;
        long seconds = totalSeconds % 60L;
        return String.format("%02d:%02d", minutes, seconds);
    }

    static String truncate(String text, int maxChars) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxChars) {
            return text;
        }
        return text.substring(0, maxChars - 3) + "...";
    }

    /** Hueso cartoon, centrado en (cx, cy), largo {@code size}, rotado. */
    static void drawBoneIcon(Graphics2D g, float cx, float cy, float size, double angle) {
        Graphics2D copy = (Graphics2D) g.create();
        copy.translate(cx, cy);
        copy.rotate(angle);
        float half = size * 0.5f;
        float lobe = size * 0.19f;
        float lobeY = size * 0.12f;
        float bar = size * 0.18f;

        copy.setColor(new Color(246, 242, 225));
        copy.fill(new Ellipse2D.Float(-half - lobe, -lobeY - lobe, lobe * 2f, lobe * 2f));
        copy.fill(new Ellipse2D.Float(-half - lobe, lobeY - lobe, lobe * 2f, lobe * 2f));
        copy.fill(new Ellipse2D.Float(half - lobe, -lobeY - lobe, lobe * 2f, lobe * 2f));
        copy.fill(new Ellipse2D.Float(half - lobe, lobeY - lobe, lobe * 2f, lobe * 2f));
        copy.fill(new RoundRectangle2D.Float(-half, -bar / 2f, size, bar, 4f, 4f));

        copy.setColor(new Color(198, 180, 140, 200));
        copy.setStroke(new BasicStroke(1.2f));
        copy.draw(new Ellipse2D.Float(-half - lobe, -lobeY - lobe, lobe * 2f, lobe * 2f));
        copy.draw(new Ellipse2D.Float(-half - lobe, lobeY - lobe, lobe * 2f, lobe * 2f));
        copy.draw(new Ellipse2D.Float(half - lobe, -lobeY - lobe, lobe * 2f, lobe * 2f));
        copy.draw(new Ellipse2D.Float(half - lobe, lobeY - lobe, lobe * 2f, lobe * 2f));
        copy.draw(new RoundRectangle2D.Float(-half, -bar / 2f, size, bar, 4f, 4f));
        copy.dispose();
    }
}
