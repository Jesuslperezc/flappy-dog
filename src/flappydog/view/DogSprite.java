package flappydog.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.QuadCurve2D;

/**
 * Dibuja el perro exclusivamente con formas de Java2D (sin imagenes externas).
 * El angulo depende de la velocidad vertical: sube mirando arriba y baja
 * mirando al piso.
 */
public final class DogSprite {

    private DogSprite() {
    }

    public static void draw(Graphics2D g, float x, float y, float vy,
                            long tickMillis, float scale) {
        Graphics2D copy = (Graphics2D) g.create();
        copy.translate(x, y);
        float angle = Math.max(-0.25f, Math.min(0.45f, vy / 1400f));
        copy.rotate(angle);
        copy.scale(scale, scale);

        float legSwing = (float) Math.sin(tickMillis / 90.0) * 2.0f;
        float tailWag = (float) Math.sin(tickMillis / 140.0) * 0.25f;

        // Cola (detrás del cuerpo)
        Graphics2D tail = (Graphics2D) copy.create();
        tail.translate(-20f, -2f);
        tail.rotate(tailWag);
        tail.setColor(new Color(139, 84, 45));
        tail.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        tail.draw(new QuadCurve2D.Float(0f, 0f, -14f, -6f, -18f, -18f));
        tail.dispose();

        // Patas traseras
        copy.setColor(new Color(146, 88, 48));
        copy.fillRoundRect(-20, Math.round(8f + legSwing), 8, Math.round(20f - legSwing), 5, 5);
        copy.fillRoundRect(-8, Math.round(10f - legSwing), 8, Math.round(18f + legSwing), 5, 5);

        // Cuerpo con borde cartoon
        copy.setColor(new Color(169, 104, 58));
        copy.fill(new Ellipse2D.Float(-24f, -15f, 46f, 32f));
        copy.setColor(new Color(120, 70, 35));
        copy.setStroke(new BasicStroke(2.2f));
        copy.draw(new Ellipse2D.Float(-24f, -15f, 46f, 32f));

        // Pecho claro
        copy.setColor(new Color(198, 139, 84));
        copy.fill(new Ellipse2D.Float(-6f, -4f, 20f, 18f));

        // Patas delanteras
        copy.setColor(new Color(169, 104, 58));
        copy.fillRoundRect(4, Math.round(10f - legSwing), 8, Math.round(18f + legSwing), 5, 5);
        copy.fillRoundRect(14, Math.round(8f + legSwing), 8, Math.round(20f - legSwing), 5, 5);

        // Collar
        copy.setColor(new Color(200, 52, 52));
        copy.fillRoundRect(4, -8, 15, 7, 4, 4);
        copy.setColor(new Color(245, 200, 80));
        copy.fill(new Ellipse2D.Float(10f, -7f, 4f, 4f));

        // Cabeza
        copy.setColor(new Color(181, 114, 63));
        copy.fill(new Ellipse2D.Float(2f, -28f, 32f, 28f));
        copy.setColor(new Color(120, 70, 35));
        copy.setStroke(new BasicStroke(2.2f));
        copy.draw(new Ellipse2D.Float(2f, -28f, 32f, 28f));

        // Oreja caida
        Graphics2D ear = (Graphics2D) copy.create();
        ear.translate(11f, -25f);
        ear.rotate(-0.35f + (float) Math.sin(tickMillis / 160.0) * 0.15f);
        ear.setColor(new Color(120, 70, 35));
        ear.fill(new Ellipse2D.Float(-7f, -12f, 14f, 24f));
        ear.dispose();

        // Hocico
        copy.setColor(new Color(235, 200, 160));
        copy.fill(new Ellipse2D.Float(24f, -12f, 20f, 14f));
        copy.setColor(new Color(120, 70, 35));
        copy.setStroke(new BasicStroke(1.8f));
        copy.draw(new Ellipse2D.Float(24f, -12f, 20f, 14f));

        // Lengua (solo cuando sube)
        if (vy < 0f) {
            copy.setColor(new Color(226, 102, 110));
            copy.fill(new Ellipse2D.Float(30f, -4f, 7f, 8f));
        }

        // Nariz
        copy.setColor(new Color(45, 40, 38));
        copy.fill(new Ellipse2D.Float(37f, -11f, 7f, 6f));

        // Boca
        copy.setColor(new Color(90, 55, 35));
        copy.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        copy.draw(new QuadCurve2D.Float(31f, -3f, 34f, -1f, 37f, -3f));

        // Ojo
        copy.setColor(Color.WHITE);
        copy.fill(new Ellipse2D.Float(18f, -21f, 9f, 9f));
        copy.setColor(new Color(35, 30, 28));
        copy.fill(new Ellipse2D.Float(21f, -19f, 4.5f, 4.5f));
        copy.setColor(Color.WHITE);
        copy.fill(new Ellipse2D.Float(22f, -18f, 1.5f, 1.5f));

        copy.dispose();
    }
}
