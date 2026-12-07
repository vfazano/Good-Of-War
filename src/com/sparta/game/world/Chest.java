package com.sparta.game.world;

import java.awt.Color;
import java.awt.Graphics2D;

public class Chest {

    public enum Reward {
        HEALTH,
        RAGE,
        BLADE_UPGRADE
    }

    private final int x;
    private final int y;
    private final Reward reward;
    private boolean opened;
    private double glowPhase;

    public Chest(int x, int y, Reward reward) {
        this.x = x;
        this.y = y;
        this.reward = reward;
    }

    public void update() {
        glowPhase += 0.08;
    }

    public void render(Graphics2D g) {
        if (opened) {
            g.setColor(new Color(25, 21, 20, 100));
            g.fillOval(x - 4, y + 20, 48, 12);
            g.setColor(new Color(53, 38, 29));
            g.fillRoundRect(x, y + 10, 38, 15, 4, 4);
            g.setColor(new Color(106, 79, 45));
            g.drawRoundRect(x, y + 10, 38, 15, 4, 4);
            g.setColor(new Color(165, 121, 57));
            g.drawLine(x + 5, y + 18, x + 33, y + 18);
            return;
        }

        int glowAlpha = 24 + (int) ((Math.sin(glowPhase) + 1) * 24);
        Color glowColor = reward == Reward.HEALTH ? new Color(112, 235, 143, glowAlpha)
                : reward == Reward.RAGE ? new Color(255, 104, 49, glowAlpha)
                : new Color(127, 185, 255, glowAlpha);
        g.setColor(glowColor);
        g.fillOval(x - 9, y - 10, 56, 48);

        g.setColor(new Color(25, 21, 20, 105));
        g.fillOval(x - 4, y + 24, 48, 12);
        g.setColor(new Color(91, 48, 28));
        g.fillRoundRect(x, y + 9, 38, 22, 4, 4);
        g.setColor(new Color(154, 96, 42));
        g.fillRoundRect(x, y + 3, 38, 13, 4, 4);
        g.setColor(new Color(225, 178, 76));
        g.drawRoundRect(x, y + 3, 38, 28, 4, 4);
        g.drawLine(x + 3, y + 15, x + 35, y + 15);
        g.setColor(new Color(82, 49, 30));
        g.fillRect(x + 3, y + 21, 32, 3);
        g.setColor(new Color(221, 175, 83));
        g.fillOval(x + 3, y + 19, 4, 4);
        g.fillOval(x + 31, y + 19, 4, 4);
        g.fillRect(x + 17, y + 11, 5, 9);
        g.setColor(new Color(255, 224, 142));
        g.fillOval(x + 18, y + 13, 3, 3);

        if (reward == Reward.HEALTH) {
            g.setColor(new Color(110, 228, 143));
            g.fillRect(x + 11, y + 6, 3, 7);
            g.fillRect(x + 9, y + 8, 7, 3);
        } else if (reward == Reward.RAGE) {
            g.setColor(new Color(255, 119, 49));
            g.fillPolygon(new int[]{x + 27, x + 31, x + 29, x + 34, x + 26},
                    new int[]{y + 13, y + 7, y + 11, y + 12, y + 18}, 5);
        } else {
            g.setColor(new Color(159, 204, 255));
            g.drawLine(x + 25, y + 6, x + 30, y + 12);
            g.drawLine(x + 30, y + 6, x + 25, y + 12);
        }
    }

    public boolean isNear(int playerX, int playerY, int playerWidth, int playerHeight) {
        int playerCenterX = playerX + playerWidth / 2;
        int playerCenterY = playerY + playerHeight / 2;
        return !opened && Math.abs(playerCenterX - (x + 19)) < 62
                && Math.abs(playerCenterY - (y + 15)) < 55;
    }

    public Reward open() {
        if (opened) return null;
        opened = true;
        return reward;
    }

    public boolean isOpened() { return opened; }
    public Reward getReward() { return reward; }
}