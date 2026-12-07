package com.sparta.game.entities;

import com.sparta.game.combat.AttackType;
import com.sparta.game.combat.DamageInfo;
import com.sparta.game.combat.Hitbox;
import com.sparta.game.core.GameContext;
import com.sparta.game.effects.FireParticle;
import com.sparta.game.effects.FloatingText;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * ============================================================================
 * PILARES DA POO: HERANÇA, POLIMORFISMO & ENCAPSULAMENTO
 * ============================================================================
 * Chefe de Fase: Ares, divindade grega da guerra.
 * Herda de Enemy e implementa tres fases de combate,
 * ataque de espada colossal e ondas de choque telúricas no solo.
 */
public class SpartanBoss extends Enemy {

    private int phase;
    private int phaseTransitionTimer;
    private int groundSlamCooldown;

    public SpartanBoss(double x, double y) {
        super(x, y, 108, 142, 420, 520, 105, 2.0);
        this.phase = 1;
        this.groundSlamCooldown = 180;
    }

    @Override
    public int getExperienceReward() {
        return 200;
    }

    /**
     * ========================================================================
     * PILAR DA POO: POLIMORFISMO (@Override)
     * ========================================================================
     * O Chefe possui postura de combate (poise) e resistência na Fase III.
     */
    @Override
    public void takeDamage(DamageInfo info) {
        if (!alive || invulnerableFrames > 0) return;

        int damage = info.getAmount();
        if (phase >= 3) {
            damage = Math.max(1, (int) (damage * 0.85)); // Aura flamejante reduz 15% do dano na Fase III
        }

        setHealth(this.health - damage);
        this.vx += info.getKnockbackX() * 0.2;
        this.hitStunFrames = 3;
        this.invulnerableFrames = 10;
    }

    /**
     * ========================================================================
     * PILAR DA POO: POLIMORFISMO (@Override)
     * ========================================================================
     * IA do Chefe de Fase com transição de fases baseada no percentual de vida.
     */
    @Override
    public void updateAI(Player target, GameContext context) {
        double dist = Math.abs((x + width / 2.0) - (target.getX() + target.getWidth() / 2.0));
        facingRight = (target.getX() > x);

        if (phaseTransitionTimer <= 0) {
            if (phase == 1 && health <= maxHealth * 0.70) {
                enterPhase(2, context);
            } else if (phase == 2 && health <= maxHealth * 0.35) {
                enterPhase(3, context);
            }
        }

        if (phaseTransitionTimer > 0) {
            phaseTransitionTimer--;
            if (phase >= 2) {
                context.addParticle(new FireParticle(x + Math.random() * width, y + Math.random() * height,
                        (Math.random() - 0.5) * 3, -Math.random() * 4, 24, 8f));
            }
            return;
        }

        if (phase >= 2) {
            context.addParticle(new FireParticle(x + Math.random() * width, y + Math.random() * height,
                    (Math.random() - 0.5) * (phase == 3 ? 3 : 2), -Math.random() * 4, 22, phase == 3 ? 8f : 6f));
        }

        if (groundSlamCooldown > 0) groundSlamCooldown--;

        // Ataque Especial: Impacto Telúrico de Choque (Fase 2 ou aleatório)
        if (phase >= 2 && groundSlamCooldown <= 0 && dist < (phase == 3 ? 380 : 260)) {
            executeGroundSlam(context);
            return;
        }

        // Ataque Corpo a Corpo: Corte da Espada Imperial
        if (dist <= attackRange) {
            if (attackCooldown <= 0 && attackTimer <= 0) {
                executeImperialSlash(context);
            }
        } else if (dist <= detectionRange && attackTimer <= 0) {
            vx = facingRight ? moveSpeed : -moveSpeed;
        }
    }

    private void enterPhase(int nextPhase, GameContext context) {
        phase = nextPhase;
        phaseTransitionTimer = 72;
        moveSpeed = phase == 2 ? 2.9 : 3.7;
        groundSlamCooldown = phase == 2 ? 150 : 95;
        context.getCamera().triggerShake(phase == 3 ? 13.0 : 10.0, 32);
        context.getSoundManager().playRageSound();
        String title = phase == 2 ? "ARES: DEUS DA GUERRA" : "ARES: FÚRIA DIVINA";
        context.addParticle(new FloatingText(x + width / 2.0, y - 30, title,
                phase == 3 ? new Color(255, 90, 20) : new Color(255, 30, 20), 26));
    }

    private void executeImperialSlash(GameContext context) {
        attacking = true;
        attackTimer = phase == 3 ? 20 : 26;
        attackCooldown = phase == 3 ? 42 : phase == 2 ? 60 : 85;

        int hitWidth = 95;
        int hitX = facingRight ? (int) (x + width) : (int) (x - hitWidth);
        int damage = (int) (AttackType.BOSS_SLASH.getBaseDamage() * (phase == 3 ? 1.45 : phase == 2 ? 1.2 : 1.0));
        DamageInfo info = new DamageInfo(damage, AttackType.BOSS_SLASH,
                (facingRight ? 1 : -1) * 7.0, -3.5, false, false);

        Hitbox hitbox = new Hitbox(hitX, (int) (y + 15), hitWidth, 55, info, 14);
        context.addHitbox(hitbox);

        context.getSoundManager().playSlashSound();
        context.getCamera().triggerShake(4.5, 10);
    }

    private void executeGroundSlam(GameContext context) {
        attacking = true;
        attackTimer = 35;
        groundSlamCooldown = phase == 3 ? 150 : 210;

        // Onda de choque horizontal no solo em ambas as direções
        int damage = (int) (AttackType.BOSS_SHOCKWAVE.getBaseDamage() * (phase == 3 ? 1.4 : 1.0));
        DamageInfo shockwave = new DamageInfo(damage, AttackType.BOSS_SHOCKWAVE,
                0, -8.0, true, false);

        int shockWidth = phase == 3 ? 360 : 260;
        Hitbox hitbox = new Hitbox((int) (x + width / 2.0 - shockWidth / 2.0), (int) (y + height - 30),
                shockWidth, 35, shockwave, 18);
        context.addHitbox(hitbox);

        context.getSoundManager().playHeavyImpactSound();
        context.getCamera().triggerShake(9.0, 22);

        // Partículas da onda de choque no solo
        int particleCount = phase == 3 ? 34 : 22;
        for (int i = 0; i < particleCount; i++) {
            double angle = (Math.PI / particleCount) * i;
            double pvx = (Math.random() - 0.5) * 8;
            context.addParticle(new FireParticle(x + width / 2.0, y + height - 10, pvx, -Math.random() * 4, 30, 8f));
        }
    }

    @Override
    public void render(Graphics2D g) {
        if (!alive) return;

        Graphics2D g2 = (Graphics2D) g.create();
        int cx = (int) (x + width / 2);
        int cy = (int) y;
        double pulse = (Math.sin(System.nanoTime() / 180_000_000.0) + 1) / 2;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (phase >= 2) {
            int auraPadding = phase == 3 ? 66 : 48;
            int alpha = phase == 3 ? 90 + (int) (pulse * 45) : 55 + (int) (pulse * 30);
            g2.setColor(new Color(255, 72, 22, alpha));
            g2.fillOval(cx - auraPadding, cy + 10, auraPadding * 2, height - 4);
        }

        g2.setColor(new Color(16, 12, 12, 130));
        g2.fillOval(cx - 48, cy + height - 9, 96, 15);

        Graphics2D warrior = (Graphics2D) g2.create();
        warrior.translate(cx, 0);
        warrior.scale(facingRight ? 1 : -1, 1);
        warrior.translate(-cx, 0);

        drawAresCape(warrior, cx, cy);
        drawAresLegsAndKilt(warrior, cx, cy);
        drawAresArmor(warrior, cx, cy, pulse);
        drawAresHelmet(warrior, cx, cy, pulse);
        drawAresSpear(warrior, cx, cy, pulse);

        if (attacking) {
            warrior.setColor(new Color(255, 107, 31, 130));
            warrior.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            warrior.drawArc(cx + 18, cy + 26, 82, 88, 115, 165);
        }

        if (phase == 3) {
            warrior.setColor(new Color(255, 118, 38, 190));
            warrior.fillOval(cx - 8, cy + height - 12, 16, 10);
            warrior.setColor(new Color(255, 211, 108, 175));
            warrior.setStroke(new BasicStroke(2));
            warrior.drawOval(cx - 13, cy + height - 17, 26, 16);
        }

        warrior.dispose();
        g2.dispose();
    }

    private void drawAresCape(Graphics2D g, int cx, int cy) {
        g.setColor(new Color(49, 18, 24));
        g.fillPolygon(new int[]{cx - 18, cx - 36, cx - 49, cx - 43, cx - 27, cx - 17},
                new int[]{cy + 30, cy + 42, cy + 103, cy + 119, cy + 105, cy + 82}, 6);
        g.setColor(new Color(112, 31, 34));
        g.fillPolygon(new int[]{cx - 29, cx - 42, cx - 38, cx - 27, cx - 22},
                new int[]{cy + 49, cy + 99, cy + 108, cy + 92, cy + 67}, 5);
        g.setColor(new Color(185, 122, 57));
        g.setStroke(new BasicStroke(2));
        g.drawLine(cx - 18, cy + 41, cx - 27, cy + 103);
        g.drawLine(cx - 27, cy + 103, cx - 42, cy + 113);
    }

    private void drawAresLegsAndKilt(Graphics2D g, int cx, int cy) {
        g.setColor(new Color(47, 31, 30));
        g.fillPolygon(new int[]{cx - 27, cx - 4, cx - 7, cx - 24},
                new int[]{cy + 90, cy + 91, cy + 130, cy + 132}, 4);
        g.fillPolygon(new int[]{cx + 4, cx + 27, cx + 24, cx + 7},
                new int[]{cy + 91, cy + 90, cy + 132, cy + 130}, 4);
        g.setColor(new Color(111, 40, 34));
        g.fillPolygon(new int[]{cx - 22, cx - 7, cx - 10, cx - 25},
                new int[]{cy + 99, cy + 99, cy + 127, cy + 128}, 4);
        g.fillPolygon(new int[]{cx + 7, cx + 22, cx + 25, cx + 10},
                new int[]{cy + 99, cy + 99, cy + 128, cy + 127}, 4);
        g.setColor(new Color(171, 120, 63));
        g.fillPolygon(new int[]{cx - 27, cx - 7, cx - 10, cx - 26},
                new int[]{cy + 116, cy + 116, cy + 129, cy + 130}, 4);
        g.fillPolygon(new int[]{cx + 7, cx + 27, cx + 26, cx + 10},
                new int[]{cy + 116, cy + 116, cy + 130, cy + 129}, 4);
        g.setColor(new Color(234, 187, 105));
        g.drawLine(cx - 23, cy + 120, cx - 10, cy + 120);
        g.drawLine(cx + 10, cy + 120, cx + 23, cy + 120);
        g.setColor(new Color(32, 24, 23));
        g.fillRoundRect(cx - 32, cy + 127, 30, 11, 5, 5);
        g.fillRoundRect(cx + 2, cy + 127, 30, 11, 5, 5);
        g.setColor(new Color(188, 132, 64));
        g.drawLine(cx - 28, cy + 129, cx - 8, cy + 129);
        g.drawLine(cx + 8, cy + 129, cx + 28, cy + 129);

        g.setColor(new Color(73, 24, 30));
        g.fillPolygon(new int[]{cx - 29, cx + 29, cx + 25, cx + 16, cx + 5,
                cx - 6, cx - 18, cx - 25},
                new int[]{cy + 81, cy + 81, cy + 111, cy + 116, cy + 111,
                cy + 117, cy + 112, cy + 108}, 8);
        g.setColor(new Color(143, 42, 39));
        g.drawLine(cx - 17, cy + 86, cx - 19, cy + 106);
        g.drawLine(cx - 5, cy + 86, cx - 6, cy + 109);
        g.drawLine(cx + 8, cy + 86, cx + 9, cy + 109);
        g.drawLine(cx + 20, cy + 86, cx + 18, cy + 106);
        g.setColor(new Color(195, 145, 71));
        g.fillRect(cx - 31, cy + 80, 62, 7);
        g.setColor(new Color(238, 195, 111));
        g.drawRect(cx - 7, cy + 79, 14, 9);
        g.setColor(new Color(139, 43, 37));
        g.fillOval(cx - 3, cy + 81, 6, 6);
    }

    private void drawAresArmor(Graphics2D g, int cx, int cy, double pulse) {
        g.setColor(new Color(55, 37, 32));
        g.fillRoundRect(cx - 37, cy + 36, 74, 58, 18, 16);
        g.setColor(new Color(133, 45, 37));
        g.fillPolygon(new int[]{cx - 31, cx - 23, cx, cx + 23, cx + 31,
                cx + 25, cx + 17, cx, cx - 17, cx - 25},
                new int[]{cy + 42, cy + 34, cy + 40, cy + 34, cy + 42,
                cy + 72, cy + 88, cy + 92, cy + 88, cy + 72}, 10);
        g.setColor(new Color(182, 102, 54));
        g.drawLine(cx - 24, cy + 43, cx - 13, cy + 73);
        g.drawLine(cx - 13, cy + 73, cx, cy + 82);
        g.drawLine(cx + 24, cy + 43, cx + 13, cy + 73);
        g.drawLine(cx + 13, cy + 73, cx, cy + 82);

        g.setColor(new Color(74, 42, 32));
        g.fillRoundRect(cx - 45, cy + 39, 24, 33, 10, 10);
        g.fillRoundRect(cx + 21, cy + 39, 24, 33, 10, 10);
        g.setColor(new Color(178, 111, 58));
        g.fillPolygon(new int[]{cx - 48, cx - 31, cx - 21, cx - 25, cx - 42},
                new int[]{cy + 43, cy + 33, cy + 42, cy + 57, cy + 61}, 5);
        g.fillPolygon(new int[]{cx + 48, cx + 31, cx + 21, cx + 25, cx + 42},
                new int[]{cy + 43, cy + 33, cy + 42, cy + 57, cy + 61}, 5);
        g.setColor(new Color(229, 179, 97));
        g.drawLine(cx - 42, cy + 43, cx - 31, cy + 38);
        g.drawLine(cx + 42, cy + 43, cx + 31, cy + 38);
        g.setColor(new Color(122, 39, 33));
        g.fillRoundRect(cx - 47, cy + 63, 23, 16, 5, 5);
        g.fillRoundRect(cx + 24, cy + 63, 23, 16, 5, 5);
        g.setColor(new Color(202, 143, 69));
        g.drawLine(cx - 44, cy + 68, cx - 27, cy + 68);
        g.drawLine(cx + 27, cy + 68, cx + 44, cy + 68);

        g.setColor(new Color(67, 39, 31));
        g.fillPolygon(new int[]{cx - 27, cx - 19, cx, cx + 19, cx + 27,
                cx + 21, cx, cx - 21},
                new int[]{cy + 47, cy + 42, cy + 48, cy + 42, cy + 47,
                cy + 75, cy + 83, cy + 75}, 8);
        g.setColor(new Color(190, 132, 67));
        g.setStroke(new BasicStroke(3));
        g.drawLine(cx - 22, cy + 48, cx - 15, cy + 68);
        g.drawLine(cx - 15, cy + 68, cx, cy + 76);
        g.drawLine(cx + 22, cy + 48, cx + 15, cy + 68);
        g.drawLine(cx + 15, cy + 68, cx, cy + 76);
        g.setColor(new Color(244, 191, 105));
        g.fillPolygon(new int[]{cx, cx + 9, cx + 5, cx, cx - 5, cx - 9},
                new int[]{cy + 53, cy + 63, cy + 71, cy + 76, cy + 71, cy + 63}, 6);
        g.setColor(new Color(132, 34, 29));
        g.fillOval(cx - 4, cy + 61, 8, 11);
        g.setColor(new Color(255, 107, 32, 130 + (int) (pulse * 80)));
        g.fillOval(cx - 2, cy + 63, 4, 7);
    }

    private void drawAresHelmet(Graphics2D g, int cx, int cy, double pulse) {
        g.setColor(new Color(78, 35, 29));
        g.fillPolygon(new int[]{cx - 17, cx - 21, cx - 16, cx - 13, cx + 13,
                cx + 16, cx + 21, cx + 17, cx + 12, cx - 12},
                new int[]{cy + 27, cy + 12, cy + 4, cy, cy, cy + 4,
                cy + 12, cy + 27, cy + 33, cy + 33}, 10);
        g.setColor(new Color(182, 121, 62));
        g.fillPolygon(new int[]{cx - 17, cx - 14, cx, cx + 14, cx + 17,
                cx + 12, cx, cx - 12},
                new int[]{cy + 13, cy + 5, cy + 2, cy + 5, cy + 13,
                cy + 25, cy + 29, cy + 25}, 8);
        g.setColor(new Color(239, 191, 105));
        g.setStroke(new BasicStroke(2));
        g.drawArc(cx - 13, cy + 3, 26, 16, 10, 160);

        g.setColor(new Color(48, 28, 27));
        g.fillPolygon(new int[]{cx - 12, cx + 12, cx + 9, cx + 5, cx - 5, cx - 9},
                new int[]{cy + 15, cy + 15, cy + 25, cy + 30, cy + 30, cy + 25}, 6);
        g.setColor(new Color(255, 77 + (int) (pulse * 50), 22));
        g.fillOval(cx - 9, cy + 18, 5, 3);
        g.fillOval(cx + 4, cy + 18, 5, 3);
        g.setColor(new Color(233, 178, 94));
        g.fillPolygon(new int[]{cx - 14, cx - 8, cx - 5, cx - 11},
                new int[]{cy + 17, cy + 20, cy + 31, cy + 27}, 4);
        g.fillPolygon(new int[]{cx + 14, cx + 8, cx + 5, cx + 11},
                new int[]{cy + 17, cy + 20, cy + 31, cy + 27}, 4);

        g.setColor(new Color(105, 32, 29));
        g.fillPolygon(new int[]{cx - 8, cx - 15, cx - 11, cx - 7, cx, cx + 7, cx + 11, cx + 15, cx + 8},
                new int[]{cy + 4, cy - 10, cy - 7, cy - 16, cy - 8,
                cy - 17, cy - 8, cy - 12, cy + 4}, 9);
        g.setColor(new Color(197, 50, 35));
        g.drawLine(cx - 5, cy + 1, cx - 9, cy - 9);
        g.drawLine(cx, cy, cx + 1, cy - 12);
        g.drawLine(cx + 5, cy + 1, cx + 10, cy - 8);
    }

    private void drawAresSpear(Graphics2D g, int cx, int cy, double pulse) {
        int thrust = attacking ? 13 : 0;
        int gripX = cx + 23 + thrust;
        int gripY = cy + 78;
        int tipX = cx + 58 + thrust;
        int tipY = cy + 26;
        g.setColor(new Color(44, 30, 25));
        g.setStroke(new BasicStroke(8, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(gripX, gripY, tipX, tipY);
        g.setColor(new Color(173, 112, 56));
        g.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(gripX, gripY, tipX, tipY);
        g.setColor(new Color(238, 185, 99));
        g.setStroke(new BasicStroke(1));
        g.drawLine(gripX + 2, gripY - 3, tipX + 2, tipY - 3);
        for (int i = 0; i < 4; i++) {
            int wrapX = gripX - i * 5;
            int wrapY = gripY - i * 7;
            g.setColor(new Color(218, 164, 83));
            g.drawLine(wrapX - 2, wrapY - 2, wrapX + 3, wrapY + 2);
        }

        g.setColor(new Color(55, 31, 26));
        g.fillPolygon(new int[]{tipX - 12, tipX - 8, tipX - 3, tipX + 13,
                tipX + 7, tipX + 5, tipX - 3, tipX - 9},
                new int[]{tipY + 7, tipY - 9, tipY - 17, tipY - 25,
                tipY - 5, tipY + 9, tipY + 17, tipY + 13}, 8);
        g.setColor(new Color(190, 137, 67));
        g.fillPolygon(new int[]{tipX - 8, tipX - 3, tipX + 10, tipX + 4,
                tipX + 2, tipX - 5},
                new int[]{tipY + 5, tipY - 8, tipY - 21, tipY - 3,
                tipY + 10, tipY + 12}, 6);
        g.setColor(new Color(255, 191, 85));
        g.drawLine(tipX + 4, tipY - 17, tipX + 1, tipY + 5);
        g.setColor(new Color(255, 85, 24, 130 + (int) (pulse * 80)));
        g.fillOval(tipX - 4, tipY - 5, 16, 25);
        g.setColor(new Color(255, 206, 101));
        g.fillOval(tipX + 1, tipY + 1, 6, 11);
    }

    public boolean isEnraged() {
        return phase >= 2;
    }

    public int getPhase() {
        return phase;
    }
}

