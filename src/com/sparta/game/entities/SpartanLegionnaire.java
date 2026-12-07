package com.sparta.game.entities;

import com.sparta.game.combat.AttackType;
import com.sparta.game.combat.DamageInfo;
import com.sparta.game.combat.Hitbox;
import com.sparta.game.core.GameContext;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * ============================================================================
 * PILARES DA POO: HERANÇA & POLIMORFISMO
 * ============================================================================
 * Soldado Legionário de Esparta. Herda de Enemy e implementa
 * comportamento tático de perseguição ágil e estocada com lança.
 */
public class SpartanLegionnaire extends Enemy {

    private int spearThrustFrames;

    public SpartanLegionnaire(double x, double y) {
        super(x, y, 38, 64, 45, 340, 55, 2.8);
    }

    @Override
    public int getExperienceReward() {
        return 35;
    }

    /**
     * ========================================================================
     * POLIMORFISMO: Implementação da IA específica do Legionário
     * ========================================================================
     */
    @Override
    public void updateAI(Player target, GameContext context) {
        double dist = Math.abs((x + width / 2.0) - (target.getX() + target.getWidth() / 2.0));
        facingRight = (target.getX() > x);

        // Se estiver dentro da área de ataque
        if (dist <= attackRange) {
            if (attackCooldown <= 0 && attackTimer <= 0) {
                executeSpearThrust(context);
            }
        }
        // Se estiver no raio de detecção, persegue Kratos
        else if (dist <= detectionRange && attackTimer <= 0) {
            vx = facingRight ? moveSpeed : -moveSpeed;
        }
    }

    private void executeSpearThrust(GameContext context) {
        attacking = true;
        attackTimer = 22;
        attackCooldown = 75;

        // Cria a hitbox de dano da lança espartana
        int hitWidth = 60;
        int hitX = facingRight ? (int) (x + width) : (int) (x - hitWidth);
        DamageInfo info = new DamageInfo(AttackType.ENEMY_STRIKE.getBaseDamage(), AttackType.ENEMY_STRIKE,
                (facingRight ? 1 : -1) * 4.0, -2.0, false, false);

        Hitbox hitbox = new Hitbox(hitX, (int) y + 20, hitWidth, 24, info, 12);
        context.addHitbox(hitbox);
        context.getSoundManager().playSlashSound();
    }

    /**
     * ========================================================================
     * POLIMORFISMO: Renderização do Legionário Espartano
     * ========================================================================
     */
    @Override
    public void render(Graphics2D g) {
        if (!alive) return;

        Graphics2D g2 = (Graphics2D) g.create();
        int cx = (int) (x + width / 2);
        int cy = (int) y;
        int dir = facingRight ? 1 : -1;

        // 1. Grevas, sandalias e joelheiras.
        g2.setColor(new Color(60, 40, 20));
        g2.fillRoundRect(cx - 10, cy + 43, 8, 18, 3, 3);
        g2.fillRoundRect(cx + 2, cy + 43, 8, 18, 3, 3);
        g2.setColor(new Color(185, 137, 54));
        g2.fillRect(cx - 9, cy + 47, 6, 9);
        g2.fillRect(cx + 3, cy + 47, 6, 9);
        g2.setColor(new Color(42, 33, 29));
        g2.fillRect(cx - 11, cy + 60, 10, 4);
        g2.fillRect(cx + 1, cy + 60, 10, 4);

        // 2. Túnica de couro, tiras e couraça de bronze com relevo.
        g2.setColor(new Color(75, 38, 35));
        g2.fillPolygon(new int[]{cx - 14, cx + 14, cx + 12, cx - 12},
                new int[]{cy + 33, cy + 33, cy + 47, cy + 47}, 4);
        g2.setColor(new Color(146, 38, 31));
        for (int strip = -9; strip <= 6; strip += 5) {
            g2.fillPolygon(new int[]{cx + strip, cx + strip + 4, cx + strip + 3, cx + strip},
                    new int[]{cy + 35, cy + 35, cy + 46, cy + 46}, 4);
        }
        g2.setColor(new Color(151, 105, 47));
        g2.fillRoundRect(cx - 13, cy + 18, 26, 18, 5, 5);
        g2.setColor(new Color(205, 162, 76));
        g2.drawLine(cx - 8, cy + 21, cx + 8, cy + 21);
        g2.drawLine(cx, cy + 23, cx, cy + 32);
        g2.setColor(new Color(79, 56, 38));
        g2.fillOval(cx - 3, cy + 26, 6, 6);

        // 3. Elmo com protetores de bochecha e penacho curto.
        g2.setColor(new Color(168, 119, 49));
        g2.fillOval(cx - 10, cy + 2, 20, 18);
        g2.fillPolygon(new int[]{cx - 10, cx - 5, cx - 6, cx - 12},
                new int[]{cy + 10, cy + 15, cy + 23, cy + 19}, 4);
        g2.fillPolygon(new int[]{cx + 10, cx + 5, cx + 6, cx + 12},
                new int[]{cy + 10, cy + 15, cy + 23, cy + 19}, 4);

        // Abertura dos olhos e nariz.
        g2.setColor(new Color(42, 32, 29));
        g2.fillRect(cx - 6, cy + 9, 12, 4);
        g2.fillRect(cx - 2, cy + 13, 4, 5);
        g2.setColor(new Color(234, 173, 75));
        g2.drawLine(cx - 8, cy + 7, cx + 8, cy + 7);

        // Penacho de crina vermelha.
        g2.setColor(new Color(173, 34, 29));
        g2.fillPolygon(new int[]{cx - 5, cx - 4, cx, cx + 5, cx + 4},
                new int[]{cy + 5, cy - 5, cy - 11, cy - 5, cy + 5}, 5);

        // 4. Lança de madeira com ponta de ferro e contrapeso.
        g2.setColor(new Color(101, 69, 38));
        int spearReach = attacking ? (dir * 45) : (dir * 15);
        g2.fillRect(cx + dir * 8, cy + 22, spearReach, 3);

        g2.setColor(new Color(205, 207, 198));
        g2.fillPolygon(new int[]{cx + dir * 8 + spearReach, cx + dir * 8 + spearReach + dir * 15,
                cx + dir * 8 + spearReach}, new int[]{cy + 18, cy + 23, cy + 28}, 3);
        g2.setColor(new Color(145, 105, 54));
        g2.fillOval(cx - dir * 12, cy + 21, 5, 5);

        // 5. Barra de vida individual sobre o inimigo
        renderMiniHealthBar(g2, cx, cy);

        g2.dispose();
    }

    private void renderMiniHealthBar(Graphics2D g, int cx, int cy) {
        int barW = 34;
        int barH = 4;
        int bx = cx - barW / 2;
        int by = cy - 12;

        g.setColor(Color.BLACK);
        g.fillRect(bx - 1, by - 1, barW + 2, barH + 2);
        g.setColor(new Color(60, 60, 60));
        g.fillRect(bx, by, barW, barH);

        double pct = (double) health / maxHealth;
        g.setColor(new Color(220, 40, 40));
        g.fillRect(bx, by, (int) (barW * pct), barH);
    }
}

