package com.sparta.game.world;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ============================================================================
 * PILAR DA POO: ENCAPSULAMENTO & ABSTRAÇÃO
 * ============================================================================
 * Representa as quatro arenas da jornada mitológica.
 * Gerencia a lista de plataformas, tochas e a renderização do cenário mitológico.
 */
public class Level {

    private final int width;
    private final int height;
    private final int stageNumber;
    private final List<Platform> platforms;
    private final List<Torch> torches;
    private final List<Chest> chests;

    public Level(int width, int height) {
        this(width, height, 1);
    }

    public Level(int width, int height, int stageNumber) {
        this.width = width;
        this.height = height;
        this.stageNumber = stageNumber;
        this.platforms = new ArrayList<Platform>();
        this.torches = new ArrayList<Torch>();
        this.chests = new ArrayList<Chest>();

        buildStage();
    }

    private void buildStage() {
        // Chão principal contínuo
        platforms.add(new Platform(0, 520, width, 180, true));

        if (stageNumber == 1) {
            platforms.add(new Platform(260, 410, 220, 24, false));
            platforms.add(new Platform(600, 330, 260, 24, false));
            platforms.add(new Platform(1020, 420, 240, 24, false));
            platforms.add(new Platform(1380, 320, 280, 24, false));
            platforms.add(new Platform(1780, 410, 220, 24, false));
            torches.add(new Torch(120, 520));
            torches.add(new Torch(370, 410));
            torches.add(new Torch(730, 330));
            torches.add(new Torch(1140, 420));
            torches.add(new Torch(1520, 320));
            torches.add(new Torch(1890, 410));
            chests.add(new Chest(820, 486, Chest.Reward.HEALTH));
        } else if (stageNumber == 2) {
            platforms.add(new Platform(200, 425, 190, 24, false));
            platforms.add(new Platform(500, 350, 230, 24, false));
            platforms.add(new Platform(850, 285, 200, 24, false));
            platforms.add(new Platform(1140, 405, 250, 24, false));
            platforms.add(new Platform(1510, 325, 210, 24, false));
            platforms.add(new Platform(1830, 430, 180, 24, false));
            torches.add(new Torch(100, 520));
            torches.add(new Torch(600, 350));
            torches.add(new Torch(950, 285));
            torches.add(new Torch(1260, 405));
            torches.add(new Torch(1620, 325));
            torches.add(new Torch(1980, 520));
            chests.add(new Chest(710, 486, Chest.Reward.RAGE));
            chests.add(new Chest(1560, 291, Chest.Reward.BLADE_UPGRADE));
        } else if (stageNumber == 3) {
            platforms.add(new Platform(180, 445, 190, 24, false));
            platforms.add(new Platform(470, 370, 220, 24, false));
            platforms.add(new Platform(790, 430, 200, 24, false));
            platforms.add(new Platform(1110, 330, 230, 24, false));
            platforms.add(new Platform(1450, 405, 220, 24, false));
            platforms.add(new Platform(1780, 320, 220, 24, false));
            platforms.add(new Platform(2090, 410, 190, 24, false));
            torches.add(new Torch(110, 520));
            torches.add(new Torch(560, 370));
            torches.add(new Torch(900, 430));
            torches.add(new Torch(1210, 330));
            torches.add(new Torch(1540, 405));
            torches.add(new Torch(1880, 320));
            torches.add(new Torch(2190, 410));
            chests.add(new Chest(680, 486, Chest.Reward.HEALTH));
            chests.add(new Chest(1630, 486, Chest.Reward.RAGE));
        } else {
            platforms.add(new Platform(230, 400, 180, 24, false));
            platforms.add(new Platform(520, 325, 210, 24, false));
            platforms.add(new Platform(850, 410, 190, 24, false));
            platforms.add(new Platform(1130, 345, 230, 24, false));
            platforms.add(new Platform(1470, 285, 220, 24, false));
            platforms.add(new Platform(1790, 390, 220, 24, false));
            platforms.add(new Platform(2110, 330, 180, 24, false));
            platforms.add(new Platform(2410, 410, 180, 24, false));
            torches.add(new Torch(100, 520));
            torches.add(new Torch(320, 400));
            torches.add(new Torch(620, 325));
            torches.add(new Torch(950, 410));
            torches.add(new Torch(1240, 345));
            torches.add(new Torch(1570, 285));
            torches.add(new Torch(1900, 390));
            torches.add(new Torch(2220, 330));
            torches.add(new Torch(2500, 410));
            chests.add(new Chest(650, 486, Chest.Reward.HEALTH));
            chests.add(new Chest(1690, 486, Chest.Reward.BLADE_UPGRADE));
            chests.add(new Chest(2310, 486, Chest.Reward.RAGE));
        }
    }

    public void update() {
        for (Torch t : torches) {
            t.update();
        }
        for (Chest chest : chests) {
            chest.update();
        }
    }

    public void render(Graphics2D g, int cameraX) {
        // Cada arena tem uma paleta propria para reforcar sua identidade.
        Color skyTop = stageNumber == 1 ? new Color(74, 105, 139)
                : stageNumber == 2 ? new Color(38, 42, 59)
                : stageNumber == 3 ? new Color(24, 13, 30) : new Color(83, 135, 179);
        Color skyBottom = stageNumber == 1 ? new Color(216, 170, 116)
                : stageNumber == 2 ? new Color(119, 86, 66)
                : stageNumber == 3 ? new Color(111, 44, 43) : new Color(245, 208, 139);
        GradientPaint skyGrad = new GradientPaint(0, 0, skyTop, 0, height, skyBottom);
        g.setPaint(skyGrad);
        g.fillRect(cameraX, 0, 1280, height);

        drawFarScenery(g, cameraX);

        // Colunatas gregas monumentais, agora em primeiro plano.
        for (int x = 80; x < width; x += 320) {
            drawGreekColumn(g, x);
        }

        // Friso de templo superior ao fundo
        g.setColor(new Color(45, 38, 35));
        g.fillRect(0, 60, width, 30);
        g.setColor(new Color(160, 140, 110));
        g.fillRect(0, 90, width, 8);

        // 5. Renderizar plataformas
        for (Platform p : platforms) {
            p.render(g);
        }

        for (Chest chest : chests) {
            chest.render(g);
        }

        // 6. Renderizar tochas acesas
        for (Torch t : torches) {
            t.render(g);
        }
    }

    private void drawFarScenery(Graphics2D g, int cameraX) {
        Graphics2D far = (Graphics2D) g.create();
        far.translate(cameraX * 0.78, 0);

        if (stageNumber == 1) {
            drawSun(far, 1000, 116, 46, new Color(255, 222, 164, 170));
            drawAthensSilhouette(far);
        } else if (stageNumber == 2) {
            drawSun(far, 1000, 110, 34, new Color(202, 187, 153, 100));
            drawMountainRange(far, new Color(42, 48, 60, 210), 235, 0);
            drawPandoraTemple(far);
        } else if (stageNumber == 3) {
            drawHadesScenery(far);
        } else {
            drawSun(far, 1010, 105, 58, new Color(255, 235, 184, 145));
            drawMountainRange(far, new Color(117, 153, 176, 175), 265, 1);
            drawOlympusSilhouette(far);
        }
        far.dispose();
    }

    private void drawSun(Graphics2D g, int x, int y, int radius, Color color) {
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 35));
        g.fillOval(x - radius - 18, y - radius - 18, (radius + 18) * 2, (radius + 18) * 2);
        g.setColor(color);
        g.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        g.setColor(new Color(255, 235, 192, 90));
        g.drawOval(x - radius - 8, y - radius - 8, (radius + 8) * 2, (radius + 8) * 2);
    }

    private void drawAthensSilhouette(Graphics2D g) {
        drawMountainRange(g, new Color(88, 98, 111, 130), 260, 1);
        g.setColor(new Color(57, 64, 77, 185));
        for (int x = -160; x < 1450; x += 190) {
            int base = 419 + (x % 4) * 3;
            int buildingWidth = 110 + (x % 3) * 12;
            g.fillRect(x, base - 75, buildingWidth, 75);
            g.fillRect(x + 13, base - 97, 30, 22);
            g.fillRect(x + 62, base - 91, 24, 16);
            g.fillPolygon(new int[]{x - 5, x + buildingWidth / 2, x + buildingWidth + 5},
                    new int[]{base - 75, base - 94, base - 75}, 3);
            g.setColor(new Color(211, 168, 111, 95));
            for (int column = 0; column < 4; column++) {
                g.fillRect(x + 10 + column * 23, base - 34, 7, 34);
            }
            g.setColor(new Color(57, 64, 77, 185));
        }

        // Acrópole em destaque acima da cidade.
        g.setColor(new Color(48, 53, 65, 220));
        g.fillRect(430, 253, 390, 125);
        g.fillRect(405, 242, 440, 16);
        g.fillPolygon(new int[]{390, 625, 860}, new int[]{244, 179, 244}, 3);
        g.setColor(new Color(193, 159, 111, 170));
        for (int x = 444; x < 812; x += 42) {
            g.fillRect(x, 264, 13, 112);
        }
        g.setColor(new Color(255, 219, 164, 90));
        g.drawLine(500, 198, 545, 243);
        g.drawLine(650, 191, 670, 241);
    }

    private void drawMountainRange(Graphics2D g, Color color, int baseY, int variant) {
        g.setColor(color);
        for (int x = -300; x < 1500; x += 260) {
            int peak = baseY - ((x / 260 + variant) % 3) * 34;
            int[] xs = {x, x + 110, x + 260};
            int[] ys = {baseY + 110, peak, baseY + 110};
            g.fillPolygon(xs, ys, 3);
            if (stageNumber == 2 || stageNumber == 4) {
                g.setColor(new Color(220, 226, 218, 120));
                g.fillPolygon(new int[]{x + 87, x + 110, x + 133},
                        new int[]{peak + 23, peak, peak + 24}, 3);
                g.setColor(color);
            }
        }
    }

    private void drawPandoraTemple(Graphics2D g) {
        g.setColor(new Color(41, 38, 43, 210));
        g.fillPolygon(new int[]{-100, 170, 390, 625, 860, 1100, 1400},
                new int[]{412, 344, 371, 294, 360, 318, 410}, 7);
        g.setColor(new Color(55, 48, 48, 225));
        g.fillRect(290, 252, 700, 160);
        g.fillRect(250, 239, 780, 18);
        g.fillPolygon(new int[]{236, 640, 1044}, new int[]{239, 112, 239}, 3);
        g.fillPolygon(new int[]{393, 640, 887}, new int[]{220, 149, 220}, 3);
        g.setColor(new Color(124, 95, 70, 190));
        for (int x = 320; x <= 940; x += 62) {
            g.fillRect(x, 263, 21, 148);
            g.fillRect(x - 5, 257, 31, 8);
        }
        g.setColor(new Color(30, 27, 31, 220));
        g.fillRect(558, 298, 164, 114);
        g.fillRect(488, 280, 300, 10);
        g.setColor(new Color(195, 126, 62, 100));
        g.drawLine(639, 113, 639, 238);
        g.drawLine(400, 219, 881, 219);
        g.setColor(new Color(24, 22, 27, 180));
        g.fillPolygon(new int[]{285, 365, 404, 355}, new int[]{258, 261, 411, 411}, 4);
        g.fillPolygon(new int[]{955, 1000, 1030, 990}, new int[]{256, 265, 411, 411}, 4);
    }

    private void drawHadesScenery(Graphics2D g) {
        drawMountainRange(g, new Color(34, 24, 38, 215), 275, 2);
        g.setColor(new Color(74, 26, 34, 205));
        g.fillRect(-120, 359, 1520, 82);
        g.setColor(new Color(212, 73, 36, 185));
        g.fillRect(-120, 375, 1520, 21);
        g.setColor(new Color(250, 148, 61, 110));
        for (int x = -100; x < 1450; x += 125) {
            g.drawLine(x, 381 + (x % 4) * 2, x + 48, 381 + (x % 4) * 2);
        }
        g.setColor(new Color(30, 23, 31, 220));
        for (int x = -130; x < 1450; x += 260) {
            g.fillPolygon(new int[]{x, x + 76, x + 114, x + 185},
                    new int[]{420, 209, 328, 420}, 4);
            g.fillRect(x + 34, 311, 100, 108);
            g.fillRect(x + 24, 300, 120, 12);
            g.setColor(new Color(106, 49, 49, 190));
            g.fillOval(x + 74, 339, 13, 25);
            g.setColor(new Color(30, 23, 31, 220));
        }
        g.setColor(new Color(127, 220, 183, 155));
        for (int x = 50; x < 1320; x += 210) {
            g.fillOval(x, 284 + (x % 5) * 8, 5, 5);
            g.fillOval(x + 18, 301 + (x % 3) * 7, 3, 3);
        }
        g.setColor(new Color(245, 110, 45, 110));
        for (int x = 40; x < 1350; x += 185) {
            g.fillPolygon(new int[]{x, x + 8, x + 4}, new int[]{437, 437, 403 - (x % 3) * 8}, 3);
        }
    }

    private void drawOlympusSilhouette(Graphics2D g) {
        g.setColor(new Color(230, 229, 212, 110));
        for (int x = -120; x < 1400; x += 230) {
            g.fillOval(x, 125 + (x % 3) * 8, 235, 48);
            g.fillOval(x + 54, 105 + (x % 4) * 7, 155, 44);
        }
        g.setColor(new Color(218, 210, 178, 195));
        g.fillRect(112, 265, 1040, 150);
        g.fillRect(82, 247, 1100, 20);
        g.fillPolygon(new int[]{62, 632, 1202}, new int[]{248, 132, 248}, 3);
        g.setColor(new Color(247, 229, 180, 195));
        for (int x = 145; x < 1120; x += 82) {
            g.fillRect(x, 273, 25, 142);
            g.fillRect(x - 7, 267, 39, 9);
        }
        g.setColor(new Color(110, 146, 170, 150));
        g.fillRect(514, 292, 236, 123);
        g.setColor(new Color(246, 218, 152, 120));
        g.drawLine(385, 154, 490, 247);
        g.drawLine(635, 122, 638, 245);
        g.drawLine(872, 161, 804, 245);
        g.setColor(new Color(199, 178, 136, 170));
        for (int x = 250; x < 1100; x += 70) {
            g.drawLine(x, 415, x - 27, 445);
        }
    }

    private void drawGreekColumn(Graphics2D g, int x) {
        // Base da coluna
        g.setColor(new Color(65, 58, 52));
        g.fillRect(x - 24, 490, 48, 30);
        g.setColor(new Color(90, 80, 72));
        g.fillRect(x - 20, 480, 40, 10);

        // Corpo da coluna canelada
        g.setColor(new Color(80, 70, 65));
        g.fillRect(x - 16, 90, 32, 390);

        // Caneluras verticais
        g.setColor(new Color(55, 48, 44));
        g.drawLine(x - 10, 90, x - 10, 480);
        g.drawLine(x - 3, 90, x - 3, 480);
        g.drawLine(x + 4, 90, x + 4, 480);
        g.drawLine(x + 11, 90, x + 11, 480);

        // Capitel dórico
        g.setColor(new Color(100, 90, 80));
        g.fillRect(x - 22, 80, 44, 12);
        g.setColor(new Color(130, 120, 105));
        g.fillRect(x - 26, 70, 52, 10);
    }

    public List<Platform> getPlatforms() {
        return Collections.unmodifiableList(platforms);
    }

    public List<Chest> getChests() {
        return Collections.unmodifiableList(chests);
    }

    public int getStageNumber() {
        return stageNumber;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}

