package com.sparta.game.world;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Point2D;

/**
 * Tocha/Brazeiro do templo de Esparta com efeito de luz dinâmica.
 */
public class Torch {

    private final int x;
    private final int y;
    private double flickerTimer;

    public Torch(int x, int y) {
        this.x = x;
        this.y = y;
        this.flickerTimer = Math.random() * 100;
    }

    public void update() {
        flickerTimer += 0.15;
    }

    public void render(Graphics2D g) {
        g.setColor(new Color(22, 18, 17, 100));
        g.fillOval(x - 16, y + 20, 32, 8);

        // Pedestal entalhado e braseiro de bronze.
        g.setColor(new Color(91, 60, 36));
        g.fillPolygon(new int[]{x - 5, x + 5, x + 8, x + 5, x - 5, x - 8},
                new int[]{y - 1, y - 1, y + 18, y + 22, y + 22, y + 18}, 6);
        g.setColor(new Color(174, 122, 57));
        g.fillRect(x - 9, y + 2, 18, 4);
        g.fillRect(x - 11, y + 17, 22, 5);
        g.setColor(new Color(220, 174, 91));
        g.drawLine(x - 4, y + 7, x + 4, y + 7);
        g.drawLine(x - 5, y + 13, x + 5, y + 13);
        g.fillOval(x - 3, y + 9, 6, 4);
        g.setColor(new Color(76, 48, 30));
        g.fillPolygon(new int[]{x - 12, x - 8, x + 8, x + 12, x + 8, x - 8},
                new int[]{y - 6, y - 13, y - 13, y - 6, y - 2, y - 2}, 6);
        g.setColor(new Color(203, 151, 68));
        g.drawLine(x - 9, y - 8, x + 9, y - 8);

        // Chamas animadas
        double wobble = Math.sin(flickerTimer) * 3;
        int flameHeight = (int) (14 + Math.cos(flickerTimer * 1.5) * 4);

        // Brilho difuso da luz da tocha
        int lightRadius = (int) (70 + Math.sin(flickerTimer * 2) * 8);
        Point2D center = new Point2D.Float(x, y - 6);
        float[] dist = {0.0f, 1.0f};
        Color[] colors = {new Color(255, 140, 20, 60), new Color(0, 0, 0, 0)};
        RadialGradientPaint p = new RadialGradientPaint(center, lightRadius, dist, colors);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(p);
        g2.fillOval(x - lightRadius, (y - 6) - lightRadius, lightRadius * 2, lightRadius * 2);
        g2.dispose();

        // Chama externa, núcleo claro e brasas.
        g.setColor(new Color(194, 44, 13));
        int[] px1 = {x - 10, x - 6, (int) (x + wobble), x + 8, x + 10};
        int[] py1 = {y - 7, y - flameHeight / 2, y - flameHeight, y - flameHeight / 2, y - 7};
        g.fillPolygon(px1, py1, px1.length);

        g.setColor(new Color(255, 141, 27));
        int[] px2 = {x - 6, x - 3, (int) (x + wobble * 0.5), x + 5, x + 6};
        int[] py2 = {y - 7, y - flameHeight / 2, y - (int) (flameHeight * 0.72), y - flameHeight / 2, y - 7};
        g.fillPolygon(px2, py2, px2.length);
        g.setColor(new Color(255, 227, 120));
        g.fillOval((int) (x + wobble * 0.35) - 2, y - 12, 4, 8);
        g.setColor(new Color(255, 186, 57, 210));
        g.fillOval(x - 12, y - flameHeight - 4, 3, 3);
        g.fillOval(x + 9, y - flameHeight / 2 - 3, 2, 2);
    }

    public int getX() { return x; }
    public int getY() { return y; }
}

