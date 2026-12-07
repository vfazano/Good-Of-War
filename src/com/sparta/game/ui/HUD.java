package com.sparta.game.ui;

import com.sparta.game.combat.ComboTracker;
import com.sparta.game.entities.Player;
import com.sparta.game.entities.SpartanBoss;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

/**
 * ============================================================================
 * INTERFACE DE USUÁRIO (HUD) — TEMA GOD OF WAR
 * ============================================================================
 * Renderiza o brasão do guerreiro, seus medidores, combos e a barra do chefe.
 */
public class HUD {

    private final Font greekTitleFont;
    private final Font textFont;
    private final Font comboFont;

    public HUD() {
        this.greekTitleFont = new Font("Georgia", Font.BOLD, 18);
        this.textFont = new Font("Arial", Font.BOLD, 12);
        this.comboFont = new Font("Impact", Font.ITALIC, 26);
    }

    public void render(Graphics2D g, Player player, SpartanBoss boss, int stageNumber,
                       boolean chestNearby, int screenWidth, int screenHeight) {
        // 1. Barra de Vida de Kratos
        renderPlayerHealthBar(g, player);

        // 2. Medidor de Fúria Espartana (Spartan Rage)
        renderRageMeter(g, player);

        renderProgress(g, player);
        renderStageLabel(g, stageNumber, screenWidth);

        // 3. Mostrador de Combos estilizado
        renderComboDisplay(g, player.getComboTracker());

        // 4. Barra monumental de Chefe (se o chefe estiver vivo)
        if (boss != null && boss.isAlive()) {
            renderBossHealthBar(g, boss, screenWidth);
        }

        // 5. Guia sutil de controles no rodapé
        renderControlsHelp(g, screenWidth, screenHeight);
        if (chestNearby) {
            g.setFont(textFont);
            g.setColor(new Color(255, 220, 120));
            String prompt = "[E] ABRIR BAU";
            g.drawString(prompt, (screenWidth - g.getFontMetrics().stringWidth(prompt)) / 2, screenHeight - 38);
        }
    }

    private void renderProgress(Graphics2D g, Player player) {
        int x = 82;
        int y = 73;
        int barW = 156;
        g.setColor(new Color(20, 18, 19, 210));
        g.fillRoundRect(x, y, barW, 5, 4, 4);
        g.setColor(new Color(85, 140, 205));
        double progress = (double) player.getExperience() / player.getExperienceToNextLevel();
        g.fillRoundRect(x, y, (int) (barW * progress), 5, 4, 4);
        g.setFont(textFont);
        g.setColor(new Color(225, 214, 188));
        g.drawString("NIVEL " + player.getLevel() + "   XP " + player.getExperience()
                + " / " + player.getExperienceToNextLevel(), x, y + 17);
    }

    private void renderStageLabel(Graphics2D g, int stageNumber, int screenWidth) {
        String[] names = {"", "ATENAS", "TEMPLO DE PANDORA", "CAMINHO DE HADES", "MONTE OLIMPO"};
        String label = stageNumber >= 1 && stageNumber < names.length ? names[stageNumber] : "ARENA";
        g.setFont(greekTitleFont);
        g.setColor(new Color(235, 205, 143));
        int textWidth = g.getFontMetrics().stringWidth(label);
        g.drawString(label, screenWidth - textWidth - 24, 24);
    }

    private void renderPlayerHealthBar(Graphics2D g, Player player) {
        int panelX = 75;
        int panelY = 12;
        int panelW = 177;
        int panelH = 58;
        int x = 84;
        int barW = 154;

        g.setColor(new Color(17, 15, 17, 218));
        g.fillRoundRect(panelX, panelY, panelW, panelH, 12, 12);
        g.setColor(new Color(176, 132, 66, 220));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(panelX, panelY, panelW, panelH, 12, 12);
        renderWarriorCrest(g, 16, 16, 54);

        g.setFont(textFont);
        g.setColor(new Color(245, 229, 194));
        g.drawString("VIDA", x, 23);
        String healthText = player.getHealth() + " / " + player.getMaxHealth();
        int textWidth = g.getFontMetrics().stringWidth(healthText);
        g.drawString(healthText, x + barW - textWidth, 23);

        int barY = 27;
        int barH = 12;
        g.setColor(new Color(48, 20, 21));
        g.fillRoundRect(x, barY, barW, barH, 5, 5);
        double hpPct = (double) player.getHealth() / player.getMaxHealth();
        int healthWidth = (int) (barW * Math.max(0, Math.min(1, hpPct)));
        g.setColor(new Color(70, 177, 82));
        g.fillRoundRect(x, barY, healthWidth, barH, 5, 5);
        g.setColor(new Color(153, 229, 132, 150));
        g.drawLine(x + 4, barY + 2, x + Math.max(4, healthWidth - 4), barY + 2);
    }

    private void renderRageMeter(Graphics2D g, Player player) {
        int x = 84;
        int barX = 120;
        int y = 45;
        int barW = 118;
        int barH = 8;

        g.setFont(textFont);
        g.setColor(new Color(245, 229, 194));
        g.drawString("FURIA", x, y + 7);
        g.setColor(new Color(38, 27, 24));
        g.fillRoundRect(barX, y, barW, barH, 4, 4);

        double ragePct = player.isInRageMode()
            ? (double) player.getRageTimer() / player.getRageDuration()
            : (double) player.getRage() / player.getMaxRage();
        Color rageColor = player.isInRageMode() ? new Color(239, 51, 28) : new Color(217, 126, 48);
        int rageWidth = (int) (barW * Math.max(0, Math.min(1, ragePct)));
        g.setColor(rageColor);
        g.fillRoundRect(barX, y, rageWidth, barH, 4, 4);
        g.setColor(new Color(255, 211, 135, 150));
        g.drawLine(barX + 3, y + 1, barX + Math.max(3, rageWidth - 3), y + 1);

        if (player.getRage() >= player.getMaxRage() && !player.isInRageMode()) {
            g.setColor(new Color(255, 222, 130));
            g.drawOval(barX + barW - 8, y - 2, 11, 11);
        } else if (player.isInRageMode()) {
            g.setFont(textFont);
            g.setColor(new Color(255, 235, 205));
            g.drawString(((player.getRageTimer() + 59) / 60) + "s", barX + barW - 20, y + 7);
        }
    }

    private void renderWarriorCrest(Graphics2D g, int x, int y, int size) {
        g.setColor(new Color(12, 10, 10, 150));
        g.fillOval(x + 2, y + 3, size, size);
        g.setColor(new Color(48, 35, 29));
        g.fillOval(x, y, size, size);
        g.setColor(new Color(203, 158, 82));
        g.setStroke(new BasicStroke(3));
        g.drawOval(x + 1, y + 1, size - 3, size - 3);
        g.setColor(new Color(103, 133, 69));
        g.fillOval(x + 7, y + 7, size - 14, size - 14);
        g.setColor(new Color(210, 178, 112));
        g.setStroke(new BasicStroke(1));
        g.drawOval(x + 9, y + 9, size - 18, size - 18);

        int cx = x + size / 2;
        int cy = y + size / 2;
        g.setColor(new Color(121, 34, 30));
        g.fillPolygon(new int[]{cx, cx + 13, cx + 10, cx, cx - 10, cx - 13},
                new int[]{cy - 17, cy - 8, cy + 7, cy + 17, cy + 7, cy - 8}, 6);
        g.setColor(new Color(226, 186, 101));
        g.drawPolygon(new int[]{cx, cx + 13, cx + 10, cx, cx - 10, cx - 13},
                new int[]{cy - 17, cy - 8, cy + 7, cy + 17, cy + 7, cy - 8}, 6);
        g.setColor(new Color(239, 208, 127));
        g.fillOval(cx - 4, cy - 4, 8, 8);
        g.setColor(new Color(91, 62, 38));
        for (int i = -1; i <= 1; i++) {
            g.drawLine(cx + i * 5, cy - 8, cx + i * 5, cy + 7);
        }
    }

    private void renderComboDisplay(Graphics2D g, ComboTracker tracker) {
        int count = tracker.getComboCount();
        if (count < 2) return;

        int x = 32;
        int y = 105;

        g.setFont(comboFont);
        g.setColor(tracker.getStyleColor());
        g.drawString(count + " GOLPES", x, y);

        String styleRank = tracker.getStyleRank();
        if (!styleRank.isEmpty()) {
            g.setFont(new Font("Impact", Font.PLAIN, 18));
            g.setColor(Color.WHITE);
            g.drawString(styleRank, x, y + 20);
        }

        // Barra de decaimento do temporizador do combo
        int meterW = 120;
        g.setColor(new Color(60, 60, 60));
        g.fillRect(x, y + 26, meterW, 4);
        g.setColor(tracker.getStyleColor());
        g.fillRect(x, y + 26, (int) (meterW * tracker.getTimerPercentage()), 4);
    }

    private void renderBossHealthBar(Graphics2D g, SpartanBoss boss, int screenWidth) {
        int barW = 440;
        int barH = 18;
        int x = (screenWidth - barW) / 2;
        int y = 30;

        // Moldura grega
        g.setColor(new Color(20, 15, 15, 230));
        g.fillRect(x - 6, y - 20, barW + 12, barH + 28);
        g.setColor(new Color(210, 160, 40));
        g.setStroke(new BasicStroke(2));
        g.drawRect(x - 6, y - 20, barW + 12, barH + 28);

        // Título do Chefe
        g.setFont(greekTitleFont);
        g.setColor(new Color(255, 215, 100));
        String title = boss.getPhase() == 3 ? "ARES — FÚRIA DIVINA"
            : boss.getPhase() == 2 ? "ARES — DEUS DA GUERRA"
            : "ARES, DEUS DA GUERRA";
        int strW = g.getFontMetrics().stringWidth(title);
        g.drawString(title, (screenWidth - strW) / 2, y - 4);

        // Barra de Vida
        g.setColor(new Color(70, 10, 10));
        g.fillRect(x, y, barW, barH);

        double pct = (double) boss.getHealth() / boss.getMaxHealth();
        g.setColor(boss.isEnraged() ? new Color(255, 40, 20) : new Color(200, 30, 30));
        g.fillRect(x, y, (int) (barW * pct), barH);

        g.setFont(textFont);
        g.setColor(Color.WHITE);
        String hpText = boss.getHealth() + " / " + boss.getMaxHealth();
        int hpW = g.getFontMetrics().stringWidth(hpText);
        g.drawString(hpText, (screenWidth - hpW) / 2, y + 14);
    }

    private void renderControlsHelp(Graphics2D g, int screenWidth, int screenHeight) {
        g.setFont(new Font("Arial", Font.PLAIN, 11));
        g.setColor(new Color(230, 230, 230, 170));
        String help = "[A/D] Mover | [W] Pular | [J] Golpe | [K] Ciclone | [L] Esquiva | [U] Bloquear | [I] Furia | [E] Bau | [P] Pausa";
        int textW = g.getFontMetrics().stringWidth(help);
        g.drawString(help, screenWidth - textW - 16, screenHeight - 14);
    }
}

