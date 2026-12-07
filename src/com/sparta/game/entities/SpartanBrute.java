package com.sparta.game.entities;

import com.sparta.game.combat.AttackType;
import com.sparta.game.combat.DamageInfo;
import com.sparta.game.combat.Hitbox;
import com.sparta.game.core.GameContext;
import com.sparta.game.effects.FloatingText;
import com.sparta.game.effects.SparkParticle;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.geom.Path2D;

/**
 * ============================================================================
 * PILARES DA POO: HERANÇA & POLIMORFISMO
 * ============================================================================
 * Bruto Espartano / Guarda Pretoriano Pesado.
 * Herda de Enemy e SOBRESCREVE o método takeDamage para aplicar sua defesa
 * de armadura pesada (reduz 35% do dano) e resistência a knockback (Hyper-Armor).
 */
public class SpartanBrute extends Enemy {

    private boolean chargingSmash;
    private int smashChargeTimer;

    public SpartanBrute(double x, double y) {
        super(x, y, 82, 110, 150, 360, 82, 1.45);
        this.chargingSmash = false;
        this.smashChargeTimer = 0;
    }

    @Override
    public int getExperienceReward() {
        return 65;
    }

    /**
     * ========================================================================
     * PILAR DA POO: POLIMORFISMO (@Override)
     * ========================================================================
     * O Bruto absorve dano de forma diferente: sua blindagem espartana
     * absorve 35% do impacto e anula recuos leves.
     */
    @Override
    public void takeDamage(DamageInfo info) {
        if (!alive || invulnerableFrames > 0) return;

        // Redução de armadura pesada
        int reducedDamage = (int) (info.getAmount() * 0.65);
        if (reducedDamage < 1) reducedDamage = 1;

        // Aplica o dano encapsulado
        setHealth(this.health - reducedDamage);

        // Hyper-armor: se o golpe não for forte, o recuo é mínimo
        double effectiveKbX = info.canBreakBlock() ? info.getKnockbackX() * 0.5 : info.getKnockbackX() * 0.2;
        this.vx += effectiveKbX;
        this.hitStunFrames = info.canBreakBlock() ? 10 : 4;
        this.invulnerableFrames = 14;
    }

    @Override
    public void updateAI(Player target, GameContext context) {
        double dist = Math.abs((x + width / 2.0) - (target.getX() + target.getWidth() / 2.0));
        facingRight = (target.getX() > x);

        if (chargingSmash) {
            smashChargeTimer++;
            // Faíscas no martelo enquanto carrega o golpe
            int hammerX = facingRight ? (int) (x + width + 10) : (int) (x - 10);
            context.addParticle(new SparkParticle(hammerX, y + 20, (Math.random() - 0.5) * 4, -Math.random() * 3, 15));

            if (smashChargeTimer >= 35) {
                executeHammerSmash(context);
                chargingSmash = false;
                smashChargeTimer = 0;
            }
            return;
        }

        // Se estiver perto, inicia a carga do martelo
        if (dist <= attackRange) {
            if (attackCooldown <= 0 && attackTimer <= 0) {
                chargingSmash = true;
                smashChargeTimer = 0;
                attackCooldown = 110;
            }
        } else if (dist <= detectionRange && attackTimer <= 0) {
            vx = facingRight ? moveSpeed : -moveSpeed;
        }
    }

    private void executeHammerSmash(GameContext context) {
        attacking = true;
        attackTimer = 25;

        int hitWidth = 85;
        int hitX = facingRight ? (int) (x + width) : (int) (x - hitWidth);
        DamageInfo info = new DamageInfo(AttackType.BRUTE_SMASH.getBaseDamage(), AttackType.BRUTE_SMASH,
                (facingRight ? 1 : -1) * 8.0, -5.0, true, false);

        Hitbox hitbox = new Hitbox(hitX, (int) (y + height - 35), hitWidth, 40, info, 14);
        context.addHitbox(hitbox);

        context.getSoundManager().playHeavyImpactSound();
        context.getCamera().triggerShake(6.0, 12);
    }

    @Override
    public void render(Graphics2D g) {
        if (!alive) return;

        Graphics2D g2 = (Graphics2D) g.create();
        int cx = (int) (x + width / 2);
        int cy = (int) y;
        int dir = facingRight ? 1 : -1;

        Color hide = ((int) x / 100) % 3 == 0 ? new Color(112, 67, 48)
                : ((int) x / 100) % 3 == 1 ? new Color(91, 62, 49) : new Color(126, 78, 53);

        // Casco, pernas bovinas e cascos fendidos.
        g2.setColor(new Color(45, 35, 32));
        g2.fillRoundRect(cx - 28, cy + 76, 22, 28, 8, 8);
        g2.fillRoundRect(cx + 6, cy + 76, 22, 28, 8, 8);
        g2.setColor(new Color(30, 25, 24));
        g2.fillPolygon(new int[]{cx - 30, cx - 7, cx - 4, cx - 29},
                new int[]{cy + 97, cy + 97, cy + 108, cy + 108}, 4);
        g2.fillPolygon(new int[]{cx + 4, cx + 28, cx + 30, cx + 7},
                new int[]{cy + 97, cy + 97, cy + 108, cy + 108}, 4);

        // Pelagem desgrenhada e torso largo.
        g2.setColor(hide.darker());
        g2.fillRoundRect(cx - 35, cy + 32, 70, 54, 22, 18);
        g2.setColor(hide);
        g2.fillRoundRect(cx - 30, cy + 34, 60, 47, 19, 17);
        g2.setColor(new Color(67, 43, 35));
        for (int i = -24; i <= 24; i += 12) {
            g2.drawLine(cx + i, cy + 68, cx + i - 4, cy + 83);
        }

        // Ombreiras de bronze e cinturão de couro marcado.
        g2.setColor(new Color(91, 57, 39));
        g2.fillPolygon(new int[]{cx - 37, cx - 19, cx - 14, cx - 35},
                new int[]{cy + 39, cy + 32, cy + 52, cy + 61}, 4);
        g2.fillPolygon(new int[]{cx + 37, cx + 19, cx + 14, cx + 35},
                new int[]{cy + 39, cy + 32, cy + 52, cy + 61}, 4);
        g2.setColor(new Color(177, 127, 55));
        g2.fillRoundRect(cx - 37, cy + 35, 20, 15, 5, 5);
        g2.fillRoundRect(cx + 17, cy + 35, 20, 15, 5, 5);
        g2.setColor(new Color(74, 39, 31));
        g2.fillRect(cx - 29, cy + 76, 58, 9);
        g2.setColor(new Color(202, 159, 78));
        g2.fillOval(cx - 5, cy + 77, 10, 8);

        // Cabeça de touro: focinho, narinas, orelhas e olhos incandescentes.
        g2.setColor(hide.darker());
        g2.fillOval(cx - 27, cy + 8, 54, 40);
        g2.setColor(hide);
        g2.fillOval(cx - 23, cy + 12, 46, 34);
        g2.setColor(new Color(133, 86, 66));
        g2.fillOval(cx - 17, cy + 30, 34, 20);
        g2.setColor(new Color(42, 30, 29));
        g2.fillOval(cx - 10, cy + 38, 4, 3);
        g2.fillOval(cx + 6, cy + 38, 4, 3);
        g2.setColor(new Color(218, 66, 27));
        g2.fillOval(cx + (dir > 0 ? 8 : -13), cy + 22, 6, 4);
        g2.setColor(new Color(77, 52, 42));
        g2.fillPolygon(new int[]{cx - 23, cx - 38, cx - 43, cx - 29},
                new int[]{cy + 17, cy + 11, cy + 28, cy + 31}, 4);
        g2.fillPolygon(new int[]{cx + 23, cx + 38, cx + 43, cx + 29},
                new int[]{cy + 17, cy + 11, cy + 28, cy + 31}, 4);

        // Chifres curvos, com ponta clara, emolduram toda a silhueta.
        g2.setColor(new Color(58, 43, 35));
        g2.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D leftHorn = new Path2D.Double();
        leftHorn.moveTo(cx - 19, cy + 17);
        leftHorn.curveTo(cx - 37, cy + 2, cx - 48, cy - 2, cx - 49, cy - 18);
        Path2D rightHorn = new Path2D.Double();
        rightHorn.moveTo(cx + 19, cy + 17);
        rightHorn.curveTo(cx + 37, cy + 2, cx + 48, cy - 2, cx + 49, cy - 18);
        g2.draw(leftHorn);
        g2.draw(rightHorn);
        g2.setColor(new Color(221, 204, 163));
        g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cx - 48, cy - 12, cx - 49, cy - 18);
        g2.drawLine(cx + 48, cy - 12, cx + 49, cy - 18);

        // Martelo de guerra com cabeça de bronze, maior que o combatente comum.
        int hammerX = cx + (chargingSmash ? (dir * 45) : (dir * 37));
        int hammerY = cy + (chargingSmash ? 4 : 48);
        g2.setColor(new Color(93, 61, 40));
        g2.setStroke(new BasicStroke(7));
        g2.drawLine(hammerX, hammerY - 12, hammerX - dir * 4, hammerY + 51);
        g2.setColor(new Color(65, 58, 56));
        g2.fillRoundRect(hammerX - 18, hammerY - 23, 42, 27, 7, 7);
        g2.setColor(new Color(184, 132, 51));
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(hammerX - 18, hammerY - 23, 42, 27, 7, 7);
        g2.drawLine(hammerX - 5, hammerY - 18, hammerX - 5, hammerY - 2);

        // Barra de vida
        renderMiniHealthBar(g2, cx, cy);

        g2.dispose();
    }

    private void renderMiniHealthBar(Graphics2D g, int cx, int cy) {
        int barW = 46;
        int barH = 5;
        int bx = cx - barW / 2;
        int by = cy - 14;

        g.setColor(Color.BLACK);
        g.fillRect(bx - 1, by - 1, barW + 2, barH + 2);
        g.setColor(new Color(50, 50, 50));
        g.fillRect(bx, by, barW, barH);

        double pct = (double) health / maxHealth;
        g.setColor(new Color(240, 140, 20));
        g.fillRect(bx, by, (int) (barW * pct), barH);
    }
}

