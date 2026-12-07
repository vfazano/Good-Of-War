package com.sparta.game.world;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * ============================================================================
 * PILAR DA POO: ENCAPSULAMENTO
 * ============================================================================
 * Plataforma sólida de pedra / mármore espartano para colisão de entidades.
 */
public class Platform {

    private final Rectangle bounds;
    private final boolean isFloor;

    public Platform(int x, int y, int width, int height, boolean isFloor) {
        this.bounds = new Rectangle(x, y, width, height);
        this.isFloor = isFloor;
    }

    public void render(Graphics2D g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(new GradientPaint(bounds.x, bounds.y, new Color(111, 101, 88),
                bounds.x, bounds.y + bounds.height, new Color(43, 39, 38)));
        g2.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);

        g2.setPaint(new GradientPaint(bounds.x, bounds.y, new Color(235, 222, 194),
                bounds.x, bounds.y + 8, new Color(138, 119, 89)));
        g2.fillRect(bounds.x, bounds.y, bounds.width, 8);
        g2.setColor(new Color(247, 232, 199, 170));
        g2.drawLine(bounds.x, bounds.y, bounds.x + bounds.width, bounds.y);

        int tileWidth = isFloor ? 72 : 48;
        int rowHeight = isFloor ? 34 : Math.max(12, bounds.height / 2);
        g2.setColor(new Color(35, 32, 31, 125));
        for (int row = 1; row * rowHeight < bounds.height - 5; row++) {
            int y = bounds.y + row * rowHeight;
            g2.drawLine(bounds.x, y, bounds.x + bounds.width, y);
        }
        for (int x = bounds.x + tileWidth; x < bounds.x + bounds.width; x += tileWidth) {
            int offset = isFloor && ((x / tileWidth) % 2 != 0) ? rowHeight / 2 : 0;
            g2.drawLine(x, bounds.y + 8 + offset, x, bounds.y + bounds.height - 5);
            g2.setColor(new Color(177, 154, 119, 100));
            g2.drawLine(x + 1, bounds.y + 9 + offset, x + 1, bounds.y + bounds.height - 7);
            g2.setColor(new Color(35, 32, 31, 125));
        }

        if (!isFloor) {
            g2.setColor(new Color(151, 117, 69));
            for (int x = bounds.x + 8; x < bounds.x + bounds.width - 12; x += 24) {
                g2.drawRect(x, bounds.y + 11, 12, Math.max(5, bounds.height - 15));
            }
        } else {
            g2.setColor(new Color(30, 27, 27, 150));
            for (int x = bounds.x + 36; x < bounds.x + bounds.width; x += 173) {
                int crackY = bounds.y + 52 + (x % 41);
                g2.drawLine(x, crackY, x + 9, crackY + 5);
                g2.drawLine(x + 9, crackY + 5, x + 15, crackY + 2);
                g2.setColor(new Color(178, 159, 128, 100));
                g2.drawLine(x, crackY + 1, x + 8, crackY + 6);
                g2.setColor(new Color(30, 27, 27, 150));
            }
        }

        g2.setColor(new Color(28, 24, 24, 190));
        g2.fillRect(bounds.x, bounds.y + bounds.height - 5, bounds.width, 5);
        g2.setColor(new Color(173, 148, 106, 115));
        g2.drawLine(bounds.x, bounds.y + 8, bounds.x + bounds.width, bounds.y + 8);
        g2.dispose();
    }

    public Rectangle getBounds() {
        return new Rectangle(bounds);
    }

    public boolean isFloor() {
        return isFloor;
    }
}

