package com.sparta.game.entities;

import com.sparta.game.combat.AttackType;
import com.sparta.game.combat.ComboTracker;
import com.sparta.game.combat.DamageInfo;
import com.sparta.game.combat.Hitbox;
import com.sparta.game.core.GameContext;
import com.sparta.game.core.InputManager;
import com.sparta.game.effects.FireParticle;
import com.sparta.game.effects.FloatingText;
import com.sparta.game.effects.SparkParticle;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;

/**
 * ============================================================================
 * PILARES DA POO: HERANÇA, ENCAPSULAMENTO & POLIMORFISMO
 * ============================================================================
 * Representa o protagonista: um guerreiro espartano errante.
 * Herda de Entity e implementa combate com kopis gêmeas,
 * esquiva com rolamento, bloqueio com escudo e modo de fúria.
 */
public class Player extends Entity {

    // Encapsulamento de recursos
    private int rage;
    private final int maxRage;
    private boolean inRageMode;
    private int rageTimer;
    private int rageDurationBonus;
    private int experience;
    private int level;
    private int pendingLevelUps;
    private int bladeDamageBonus;

    private final ComboTracker comboTracker;

    // Estados de ação do jogador
    private boolean blocking;
    private boolean dodging;
    private int dodgeTimer;
    private static final int DODGE_DURATION = 18;

    private int attackState; // 0 = Idle, 1 = Slash 1, 2 = Slash 2, 3 = Heavy Finisher, 4 = Cyclone
    private int attackTimer;
    private int attackCooldown;

    // Constantes de mobilidade
    private static final double WALK_SPEED = 4.8;
    private static final double RAGE_WALK_SPEED = 6.8;
    private static final double JUMP_FORCE = -12.5;
    private static final int JUMP_BUFFER_DURATION = 8;
    private static final int COYOTE_TIME_DURATION = 8;
    private int jumpBufferFrames;
    private int coyoteFrames;

    public Player(double startX, double startY) {
        super(startX, startY, 44, 68, 100);
        this.rage = 0;
        this.maxRage = 100;
        this.inRageMode = false;
        this.rageTimer = 0;
        this.experience = 0;
        this.level = 1;
        this.pendingLevelUps = 0;
        this.bladeDamageBonus = 0;
        this.rageDurationBonus = 0;
        this.comboTracker = new ComboTracker();
        this.blocking = false;
        this.dodging = false;
    }

    /**
     * ========================================================================
     * PILAR DA POO: POLIMORFISMO (@Override)
     * ========================================================================
     * Sobrescreve update da superclasse Entity, gerenciando inputs, física,
     * combos de ataque e drenagem de fúria.
     */
    @Override
    public void update(GameContext context) {
        InputManager input = context.getInputManager();
        comboTracker.update();

        if (input.isJump()) {
            jumpBufferFrames = JUMP_BUFFER_DURATION;
        } else if (jumpBufferFrames > 0) {
            jumpBufferFrames--;
        }
        if (onGround) {
            coyoteFrames = COYOTE_TIME_DURATION;
        } else if (coyoteFrames > 0) {
            coyoteFrames--;
        }

        // 1. Atualizar Fúria Espartana (Spartan Rage)
        if (inRageMode) {
            rageTimer--;
            // Emite chamas intensas continuamente ao redor de Kratos
            for (int i = 0; i < 4; i++) {
                double px = x + Math.random() * width;
                double py = y + Math.random() * height;
                context.addParticle(new FireParticle(px, py, (Math.random() - 0.5) * 3, -Math.random() * 4, 28, 7f));
            }

            if (rageTimer <= 0) {
                inRageMode = false;
                rage = 0;
            }
        } else if (input.isRage() && rage >= maxRage) {
            activateSpartanRage(context);
        }

        // 2. Esquiva / Rolamento Espartano (Spartan Roll)
        if (dodging) {
            dodgeTimer--;
            invulnerableFrames = 2; // I-frames durante a esquiva
            vx = (facingRight ? 1 : -1) * 8.5;
            if (dodgeTimer <= 0) {
                dodging = false;
            }
        } else if (input.isDodge() && onGround && attackTimer <= 0) {
            dodging = true;
            dodgeTimer = DODGE_DURATION;
            invulnerableFrames = DODGE_DURATION;
            context.getSoundManager().playJumpSound();
        }

        // 3. Bloqueio / Postura de Escudo
        blocking = input.isBlock() && onGround && attackTimer <= 0 && !dodging;

        // 4. Movimentação Horizontal (se não estiver bloqueando ou atacando estático)
        if (!blocking && !dodging && attackState != 4) {
            double currentSpeed = inRageMode ? RAGE_WALK_SPEED : WALK_SPEED;
            if (input.isLeft()) {
                vx = -currentSpeed;
                facingRight = false;
            } else if (input.isRight()) {
                vx = currentSpeed;
                facingRight = true;
            }
        }

        // 5. Pulo
        if (jumpBufferFrames > 0 && coyoteFrames > 0 && !blocking && !dodging) {
            vy = JUMP_FORCE;
            onGround = false;
            jumpBufferFrames = 0;
            coyoteFrames = 0;
            attackTimer = 0;
            attackState = 0;
            context.getSoundManager().playJumpSound();
        }

        // 6. Ataques com as kopis gêmeas.
        handleCombatInputs(context, input);

        // 7. Atualização da física herdada de Entity
        applyPhysics(context.getLevel());
    }

    private void handleCombatInputs(GameContext context, InputManager input) {
        if (attackCooldown > 0) attackCooldown--;

        if (attackTimer > 0) {
            attackTimer--;
            // Geração contínua de partículas de fogo durante o golpe
            boolean heavyAttack = attackState == 4;
            double bladeOffset = heavyAttack ? 62 + 26 : 68 + 35;
            double bladeX = x + width / 2.0 + (facingRight ? bladeOffset : -bladeOffset);
            double bladeY = y + (heavyAttack ? 28 : 23);
            context.addParticle(new FireParticle(bladeX, bladeY, (Math.random() - 0.5) * 3, (Math.random() - 0.5) * 3, 20, 5f));

            if (attackTimer <= 0) {
                attackState = 0; // Volta para Idle
            }
        }

        if (dodging || blocking || attackCooldown > 0) return;

        // Ataque Leve com as Lâminas (Combo de 3 Golpes: J)
        if (input.isLightAttack() && attackTimer <= 4) {
            executeLightAttack(context);
        }
        // Ataque Pesado em Área (Cyclone of Chaos: K)
        else if (input.isHeavyAttack() && attackTimer <= 0) {
            executeCycloneOfChaos(context);
        }
    }

    private void executeLightAttack(GameContext context) {
        int nextCombo = (attackState == 1) ? 2 : (attackState == 2) ? 3 : 1;
        attackState = nextCombo;
        attackTimer = inRageMode ? 12 : 16;
        attackCooldown = inRageMode ? 13 : 18;

        AttackType type = (nextCombo == 1) ? AttackType.LIGHT_SLASH_1 :
                          (nextCombo == 2) ? AttackType.LIGHT_SLASH_2 :
                                             AttackType.LIGHT_SLASH_3;

        int finalDamage = type.getBaseDamage() + bladeDamageBonus;
        if (inRageMode) finalDamage *= 2; // Fúria dobra o poder destrutivo

        double kbX = (facingRight ? 1 : -1) * type.getBaseKnockback();
        DamageInfo damageInfo = new DamageInfo(finalDamage, type, kbX, -3.0, nextCombo == 3, true);

        // Cria a hitbox de alcance das correntes
        int hitWidth = (nextCombo == 3) ? 115 : 100;
        int hitX = facingRight ? (int) (x + width) : (int) (x - hitWidth);
        int hitY = (int) (y + 10);
        Hitbox hitbox = new Hitbox(hitX, hitY, hitWidth, 50, damageInfo, 10);
        context.addHitbox(hitbox);

        context.getSoundManager().playSlashSound();
        if (nextCombo == 3) {
            context.getCamera().triggerShake(4.0, 10);
        }
    }

    private void executeCycloneOfChaos(GameContext context) {
        attackState = 4;
        attackTimer = inRageMode ? 20 : 26;
        attackCooldown = inRageMode ? 24 : 32;

        int finalDamage = AttackType.HEAVY_CYCLONE.getBaseDamage() + bladeDamageBonus;
        if (inRageMode) finalDamage *= 2;

        DamageInfo damageInfo = new DamageInfo(finalDamage, AttackType.HEAVY_CYCLONE, 0, -4.5, true, true);

        // Hitbox circular 360° ao redor de Kratos
        int radius = 100;
        Hitbox hitbox = new Hitbox((int) x - radius / 2, (int) y - 10, width + radius, height + 20, damageInfo, 16);
        context.addHitbox(hitbox);

        context.getSoundManager().playHeavyImpactSound();
        context.getCamera().triggerShake(6.5, 14);

        // Emite anel de partículas de fogo ao redor
        for (int i = 0; i < 18; i++) {
            double angle = (Math.PI * 2 / 18) * i;
            double fvx = Math.cos(angle) * 5;
            double fvy = Math.sin(angle) * 3;
            context.addParticle(new FireParticle(x + width / 2.0, y + height / 2.0, fvx, fvy, 30, 7f));
        }
    }

    public void activateSpartanRage(GameContext context) {
        this.inRageMode = true;
        this.rageTimer = 480 + rageDurationBonus;
        context.getSoundManager().playRageSound();
        context.getCamera().triggerShake(8.0, 20);
        context.addParticle(new FloatingText(x + width / 2.0, y - 25, "SPARTAN RAGE!", new Color(255, 50, 20), 20));
    }

    /**
     * ========================================================================
     * PILAR DA POO: POLIMORFISMO (@Override)
     * ========================================================================
     * Sobrescreve takeDamage com a mecânica de Bloqueio com o Escudo.
     */
    @Override
    public void takeDamage(DamageInfo info) {
        if (!alive || invulnerableFrames > 0 || dodging) return;

        // Se estiver bloqueando e o golpe não quebrar guarda
        if (blocking && !info.canBreakBlock()) {
            this.vx += (facingRight ? -3 : 3); // Pequeno recuo de guarda
            this.invulnerableFrames = 12;
            addRage(15); // Defender com sucesso gera fúria
            return;
        }

        super.takeDamage(info);
        comboTracker.reset(); // Tomar dano zera a sequência de combo
    }

    public void addRage(int amount) {
        this.rage = Math.min(maxRage, this.rage + amount);
    }

    public void restoreHealth(int amount) {
        if (amount <= 0) return;
        if (!alive) alive = true;
        setHealth(this.health + amount);
    }

    public void upgradeBladesFromChest() {
        bladeDamageBonus += 2;
    }

    public void awardExperience(int amount) {
        experience += Math.max(0, amount);
        while (experience >= getExperienceToNextLevel()) {
            experience -= getExperienceToNextLevel();
            level++;
            pendingLevelUps++;
        }
    }

    public void applyLevelUpgrade(int choice) {
        if (pendingLevelUps <= 0) return;
        if (choice == 1) {
            setMaxHealth(getMaxHealth() + 20);
            setHealth(getHealth() + 30);
        } else if (choice == 2) {
            bladeDamageBonus += 3;
        } else if (choice == 3) {
            rageDurationBonus += 120;
        } else {
            return;
        }
        pendingLevelUps--;
    }

    public int getExperienceToNextLevel() {
        return 100 + (level - 1) * 50;
    }

    public int getExperience() { return experience; }
    public int getLevel() { return level; }
    public int getPendingLevelUps() { return pendingLevelUps; }
    public int getRageTimer() { return rageTimer; }
    public int getRageDuration() { return 480 + rageDurationBonus; }
    public int getBladeDamageBonus() { return bladeDamageBonus; }

    /**
     * ========================================================================
     * PILAR DA POO: POLIMORFISMO (@Override)
     * ========================================================================
     * Renderização procedural do guerreiro e de sua couraça branca ornamentada.
     */
    @Override
    public void render(Graphics2D g) {
        if (!alive) {
            renderWarriorFallen(g);
            return;
        }

        // Efeito de piscar ao receber dano
        if (!dodging && invulnerableFrames > 0 && (invulnerableFrames % 4 < 2)) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        // Aura de Fúria Espartana
        if (inRageMode) {
            g2.setColor(new Color(255, 40, 10, 80));
            g2.fillOval((int) x - 12, (int) y - 10, width + 24, height + 18);
        }

        // Direção do personagem
        int dir = facingRight ? 1 : -1;
        int cx = (int) (x + width / 2);
        int cy = (int) y;

        if (dodging) {
            g2.setColor(new Color(207, 183, 142, 100));
            g2.fillOval((int) x - 8, cy + height - 10, width + 16, 13);
            g2.setColor(new Color(231, 205, 157, 145));
            g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int trailDirection = facingRight ? -1 : 1;
            g2.drawLine(cx + trailDirection * 16, cy + height - 15,
                    cx + trailDirection * 36, cy + height - 21);
            g2.drawLine(cx + trailDirection * 13, cy + height - 8,
                    cx + trailDirection * 29, cy + height - 11);

            double progress = (DODGE_DURATION - dodgeTimer) / (double) (DODGE_DURATION - 1);
            g2.rotate(progress * Math.PI * 2, cx, cy + height / 2.0);
        }

        // 1. Pernas, sandalias e grevas de bronze
        g2.setColor(new Color(75, 43, 35));
        g2.fillRoundRect(cx - 13, cy + 47, 10, 18, 4, 4);
        g2.fillRoundRect(cx + 3, cy + 47, 10, 18, 4, 4);
        g2.setColor(new Color(31, 25, 24));
        g2.fillRect(cx - 15, cy + 63, 13, 5);
        g2.fillRect(cx + 2, cy + 63, 13, 5);
        g2.setColor(new Color(184, 129, 43));
        g2.fillPolygon(new int[]{cx - 13, cx - 4, cx - 4, cx - 12},
                       new int[]{cy + 52, cy + 52, cy + 63, cy + 63}, 4);
        g2.fillPolygon(new int[]{cx + 4, cx + 13, cx + 12, cx + 4},
                       new int[]{cy + 52, cy + 52, cy + 63, cy + 63}, 4);
        g2.setColor(new Color(235, 190, 91));
        g2.drawLine(cx - 11, cy + 54, cx - 6, cy + 54);
        g2.drawLine(cx + 6, cy + 54, cx + 11, cy + 54);
        g2.setColor(new Color(93, 73, 52));
        g2.drawLine(cx - 14, cy + 59, cx - 5, cy + 59);
        g2.drawLine(cx + 5, cy + 59, cx + 14, cy + 59);

        // 2. Saiote grego vermelho com pregas, borda dourada e fivela.
        g2.setColor(new Color(83, 27, 29));
        g2.fillPolygon(new int[]{cx - 17, cx + 17, cx + 16, cx + 12, cx + 7, cx,
                cx - 7, cx - 12, cx - 16},
                new int[]{cy + 37, cy + 37, cy + 53, cy + 50, cy + 53, cy + 50,
                cy + 53, cy + 50, cy + 53}, 9);
        g2.setColor(new Color(146, 43, 35));
        for (int pleat = -12; pleat <= 9; pleat += 7) {
            g2.drawLine(cx + pleat, cy + 40, cx + pleat - 1, cy + 49);
        }
        g2.setColor(new Color(202, 151, 59));
        g2.fillRoundRect(cx - 17, cy + 35, 34, 5, 2, 2);
        g2.setColor(new Color(248, 207, 111));
        g2.fillRect(cx - 3, cy + 36, 6, 3);
        g2.setColor(new Color(60, 38, 29));
        g2.drawLine(cx, cy + 40, cx, cy + 47);
        g2.setColor(new Color(225, 175, 83));
        g2.drawLine(cx - 15, cy + 51, cx + 15, cy + 51);
        g2.fillPolygon(new int[]{cx - 15, cx - 11, cx - 15}, new int[]{cy + 48, cy + 51, cy + 54}, 3);
        g2.fillPolygon(new int[]{cx + 15, cx + 11, cx + 15}, new int[]{cy + 48, cy + 51, cy + 54}, 3);

        // 3. Tronco robusto com pele clara.
        g2.setColor(new Color(190, 170, 150));
        g2.fillRoundRect(cx - 21, cy + 16, 42, 25, 12, 10);
        g2.setColor(new Color(232, 218, 198));
        g2.fillRoundRect(cx - 17, cy + 18, 34, 20, 10, 8);
        g2.setColor(new Color(195, 176, 155));
        g2.fillOval(cx - 14, cy + 21, 13, 9);
        g2.fillOval(cx + 1, cy + 21, 13, 9);
        g2.setColor(new Color(178, 157, 137));
        g2.drawLine(cx, cy + 22, cx, cy + 35);
        g2.drawLine(cx - 10, cy + 32, cx - 2, cy + 33);
        g2.drawLine(cx + 2, cy + 33, cx + 10, cy + 32);

        // Bracos claros expostos e braceletes largos de bronze.
        g2.setColor(new Color(220, 202, 181));
        g2.fillRoundRect(cx - 25, cy + 23, 9, 21, 5, 5);
        g2.fillRoundRect(cx + 16, cy + 23, 9, 21, 5, 5);
        g2.setColor(new Color(135, 89, 39));
        g2.fillRoundRect(cx - 26, cy + 34, 11, 9, 3, 3);
        g2.fillRoundRect(cx + 15, cy + 34, 11, 9, 3, 3);
        g2.setColor(new Color(225, 175, 83));
        g2.drawLine(cx - 25, cy + 37, cx - 16, cy + 37);
        g2.drawLine(cx + 16, cy + 37, cx + 25, cy + 37);

        // Ombreiras marfim com filete vermelho e rebites dourados.
        g2.setColor(new Color(103, 91, 79));
        g2.fillRoundRect(cx - 25, cy + 15, 15, 17, 7, 7);
        g2.fillRoundRect(cx + 10, cy + 15, 15, 17, 7, 7);
        g2.setColor(new Color(230, 225, 211));
        g2.fillRoundRect(cx - 23, cy + 16, 12, 14, 6, 6);
        g2.fillRoundRect(cx + 11, cy + 16, 12, 14, 6, 6);
        g2.setColor(new Color(153, 39, 34));
        g2.fillRect(cx - 21, cy + 27, 8, 2);
        g2.fillRect(cx + 13, cy + 27, 8, 2);
        g2.setColor(new Color(211, 165, 79));
        g2.fillOval(cx - 20, cy + 19, 3, 3);
        g2.fillOval(cx + 17, cy + 19, 3, 3);

        // Couraca branca segmentada com filetes vermelhos de motivo meandro.
        g2.setColor(new Color(102, 91, 81));
        g2.fillRoundRect(cx - 19, cy + 17, 38, 23, 8, 8);
        g2.setColor(new Color(229, 224, 211));
        g2.fillRoundRect(cx - 17, cy + 17, 34, 20, 7, 7);
        g2.setColor(new Color(246, 241, 226));
        g2.fillPolygon(new int[]{cx - 14, cx - 7, cx, cx + 7, cx + 14, cx + 11,
                cx + 5, cx, cx - 5, cx - 11},
                new int[]{cy + 19, cy + 17, cy + 20, cy + 17, cy + 19, cy + 33,
                cy + 36, cy + 34, cy + 36, cy + 33}, 10);
        g2.setColor(new Color(153, 39, 34));
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(cx - 11, cy + 23, cx - 5, cy + 23);
        g2.drawLine(cx - 5, cy + 23, cx - 5, cy + 27);
        g2.drawLine(cx - 5, cy + 27, cx, cy + 27);
        g2.drawLine(cx, cy + 27, cx, cy + 23);
        g2.drawLine(cx, cy + 23, cx + 6, cy + 23);
        g2.drawLine(cx + 6, cy + 23, cx + 6, cy + 27);
        g2.drawLine(cx + 6, cy + 27, cx + 11, cy + 27);
        g2.setColor(new Color(191, 145, 71));
        g2.drawLine(cx - 14, cy + 31, cx + 14, cy + 31);

        // Marca de batalha vermelha integrada ao desenho da couraça.
        g2.setColor(new Color(91, 29, 34));
        g2.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cx - 9, cy + 20, cx - 5, cy + 24);
        g2.drawLine(cx - 5, cy + 24, cx + 1, cy + 25);
        g2.drawLine(cx + 1, cy + 25, cx + 6, cy + 30);
        g2.drawLine(cx + 6, cy + 30, cx + 11, cy + 31);
        g2.setColor(new Color(190, 43, 42));
        g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(cx - 9, cy + 19, cx - 5, cy + 23);
        g2.drawLine(cx - 5, cy + 23, cx + 1, cy + 24);
        g2.drawLine(cx + 1, cy + 24, cx + 6, cy + 29);
        g2.drawLine(cx + 6, cy + 29, cx + 11, cy + 30);

        // 4. Rosto raspado com contorno, olhos equilibrados e barba definida.
        g2.setColor(new Color(108, 80, 67));
        g2.fillOval(cx - 12, cy, 24, 23);
        g2.setColor(new Color(196, 174, 151));
        g2.fillOval(cx - 10, cy + 1, 20, 20);
        g2.setColor(new Color(231, 214, 190));
        g2.fillOval(cx - 9, cy + 3, 17, 15);
        g2.setColor(new Color(243, 229, 207));
        g2.drawArc(cx - 7, cy + 2, 14, 8, 20, 140);

        int earX = cx - dir * 10 - 2;
        g2.setColor(new Color(173, 134, 111));
        g2.fillOval(earX, cy + 8, 5, 7);
        g2.setColor(new Color(119, 84, 69));
        g2.drawArc(earX + 1, cy + 9, 3, 5, 285, 180);

        for (int eyeSide = -1; eyeSide <= 1; eyeSide += 2) {
            int eyeCenter = cx + eyeSide * 4;
            g2.setColor(new Color(142, 108, 88));
            g2.fillOval(eyeCenter - 3, cy + 7, 6, 4);
            g2.setColor(new Color(243, 231, 211));
            g2.fillOval(eyeCenter - 2, cy + 8, 4, 2);
            g2.setColor(new Color(70, 50, 42));
            g2.fillOval(eyeCenter + dir - 1, cy + 8, 2, 2);
            g2.setColor(new Color(255, 249, 230));
            g2.fillRect(eyeCenter + dir - 1, cy + 8, 1, 1);
            g2.setColor(new Color(87, 61, 49));
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(eyeCenter - 2, cy + 6, eyeCenter + 2, cy + 5);
        }

        g2.setColor(new Color(167, 130, 105));
        g2.drawLine(cx + dir, cy + 10, cx + dir * 2, cy + 14);
        g2.drawLine(cx + dir * 2, cy + 14, cx + dir, cy + 15);

        g2.setColor(new Color(60, 44, 37));
        g2.fillPolygon(new int[]{cx - 9, cx - 7, cx - 3, cx, cx + 4, cx + 8,
                cx + 10, cx + 8, cx + 6, cx + 3, cx, cx - 4, cx - 7},
                new int[]{cy + 13, cy + 12, cy + 14, cy + 13, cy + 14, cy + 12,
                cy + 15, cy + 20, cy + 23, cy + 25, cy + 23, cy + 24, cy + 20}, 13);
        g2.setColor(new Color(77, 55, 45));
        g2.fillPolygon(new int[]{cx - 6, cx - 1, cx, cx - 3, cx - 6},
                new int[]{cy + 12, cy + 12, cy + 15, cy + 16, cy + 14}, 5);
        g2.fillPolygon(new int[]{cx + 6, cx + 1, cx, cx + 3, cx + 6},
                new int[]{cy + 12, cy + 12, cy + 15, cy + 16, cy + 14}, 5);
        g2.setColor(new Color(126, 91, 70));
        g2.drawLine(cx - 6, cy + 17, cx - 4, cy + 20);
        g2.drawLine(cx + 1, cy + 18, cx + 3, cy + 21);
        g2.drawLine(cx + 6, cy + 16, cx + 5, cy + 19);

        // 5. Braceletes gravados.
        g2.setColor(new Color(130, 87, 34));
        g2.fillRoundRect(cx - 20, cy + 22, 7, 17, 3, 3);
        g2.fillRoundRect(cx + 13, cy + 22, 7, 17, 3, 3);
        g2.setColor(new Color(220, 171, 75));
        g2.drawLine(cx - 19, cy + 24, cx - 14, cy + 24);
        g2.drawLine(cx - 19, cy + 28, cx - 14, cy + 28);
        g2.drawLine(cx + 14, cy + 24, cx + 19, cy + 24);
        g2.drawLine(cx + 14, cy + 28, cx + 19, cy + 28);
        g2.setColor(new Color(67, 58, 51));
        g2.drawLine(cx - 19, cy + 33, cx - 14, cy + 35);
        g2.drawLine(cx + 14, cy + 35, cx + 19, cy + 33);

        // 6. Escudo e armas pessoais do guerreiro.
        if (blocking) {
            renderSpartanShield(g2, cx + dir * 18, cy + 18);
        } else if (attackState > 0) {
            renderTwinKopisAttack(g2, cx, cy, dir);
        } else {
            renderTwinKopisAtWaist(g2, cx, cy, dir);
        }

        g2.dispose();
    }

    private void renderTwinKopisAtWaist(Graphics2D g, int cx, int cy, int dir) {
        renderChain(g, cx - 20, cy + 35, cx - 18, cy + 43, 4);
        renderChain(g, cx + 20, cy + 35, cx + 18, cy + 43, 4);
        renderKopisBlade(g, cx - 25, cy + 43, -1, 18, 9);
        renderKopisBlade(g, cx + 25, cy + 43, 1, 18, 9);
        renderBladeFlame(g, cx - 43, cy + 43, 6);
        renderBladeFlame(g, cx + 43, cy + 43, 6);
    }

    private void renderSpartanShield(Graphics2D g, int sx, int sy) {
        // Escudo redondo grego (Aspis)
        g.setColor(new Color(175, 125, 35));
        g.fillOval(sx - 18, sy, 36, 36);
        g.setColor(new Color(103, 68, 28));
        g.drawOval(sx - 18, sy, 36, 36);
        g.setColor(new Color(225, 178, 78));
        g.drawOval(sx - 14, sy + 4, 28, 28);
        g.fillOval(sx - 4, sy + 14, 8, 8);

        // Emblema solar gravado no escudo.
        g.setColor(new Color(180, 119, 43));
        g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawOval(sx - 8, sy + 8, 16, 16);
        g.drawLine(sx, sy + 6, sx, sy + 26);
        g.drawLine(sx - 10, sy + 16, sx + 10, sy + 16);
        g.setColor(new Color(239, 191, 91));
        g.setStroke(new BasicStroke(1));
        g.drawLine(sx - 13, sy + 18, sx - 10, sy + 18);
        g.drawLine(sx + 10, sy + 18, sx + 13, sy + 18);
    }

    private void renderTwinKopisAttack(Graphics2D g, int cx, int cy, int dir) {
        int bladeLength = attackState == 4 ? 26 : 35;
        int reachX = cx + dir * (attackState == 4 ? 62 : 68);
        int reachY = cy + (attackState == 4 ? 28 : 23);
        g.setColor(new Color(217, 180, 103, 180));
        g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawArc(cx + dir * 8 - 21, cy + 3, 62, 50, dir > 0 ? 205 : -25, 115);

        renderChain(g, cx + dir * 14, cy + 30, reachX - dir * 7, reachY, 7);
        int secondX = cx - dir * 18;
        renderChain(g, cx - dir * 12, cy + 31, secondX + dir * 7, cy + 42, 6);

        renderKopisBlade(g, reachX, reachY, dir, bladeLength, 13);
        renderBladeFlame(g, reachX + dir * (bladeLength - 1), reachY, 12);
        renderKopisBlade(g, secondX, cy + 42, -dir, 19, 10);
        renderBladeFlame(g, secondX - dir * 18, cy + 42, 9);
    }

    private void renderKopisBlade(Graphics2D g, int baseX, int baseY, int dir, int length, int height) {
        int[] localX = {0, 2, 5, 9, 13, length - 3, length, length - 2, length - 6, length - 11, 2};
        int[] localY = {-1, -height / 2, -height / 2 + 1, -height / 3, -height / 5,
                0, 1, height / 3, height, height - 1, 2};
        int[] bladeX = new int[localX.length];
        int[] bladeY = new int[localY.length];
        for (int i = 0; i < localX.length; i++) {
            bladeX[i] = baseX + dir * localX[i];
            bladeY[i] = baseY + localY[i];
        }

        g.setColor(new Color(44, 35, 32));
        g.fillPolygon(bladeX, bladeY, bladeX.length);
        g.setColor(new Color(157, 171, 181));
        g.fillPolygon(bladeX, bladeY, bladeX.length);
        g.setColor(new Color(63, 72, 76));
        g.drawPolygon(bladeX, bladeY, bladeX.length);

        g.setColor(new Color(230, 235, 225));
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(baseX + dir * 4, baseY + height / 2 - 1,
                baseX + dir * (length - 6), baseY + height - 2);
        g.drawLine(baseX + dir * (length - 6), baseY + height - 2,
                baseX + dir * (length - 1), baseY + 1);
        g.setColor(new Color(95, 106, 112));
        g.drawLine(baseX + dir * 5, baseY, baseX + dir * (length - 7), baseY + 1);

        // Pequeno meandro gravado no metal, junto a base da lamina.
        g.setColor(new Color(139, 43, 39));
        g.setStroke(new BasicStroke(1));
        g.drawLine(baseX + dir * 5, baseY - 2, baseX + dir * 7, baseY);
        g.drawLine(baseX + dir * 7, baseY, baseX + dir * 9, baseY - 2);
        g.drawLine(baseX + dir * 9, baseY - 2, baseX + dir * 11, baseY);

        g.setColor(new Color(75, 43, 30));
        g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(baseX - dir * 8, baseY, baseX - dir * 2, baseY);
        g.setColor(new Color(190, 139, 66));
        g.setStroke(new BasicStroke(1));
        g.drawLine(baseX - dir * 6, baseY - 2, baseX - dir * 6, baseY + 2);
        g.drawLine(baseX - dir * 4, baseY - 2, baseX - dir * 4, baseY + 2);
        g.drawLine(baseX - dir, baseY - height / 2 - 1, baseX + dir * 2, baseY + height / 2 + 1);
        g.setColor(new Color(229, 187, 105));
        g.fillOval(baseX - dir * 9 - 1, baseY - 2, 4, 4);
    }

    private void renderChain(Graphics2D g, int x1, int y1, int x2, int y2, int linkCount) {
        g.setColor(new Color(37, 30, 27));
        g.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(x1, y1, x2, y2);
        for (int i = 0; i < linkCount; i++) {
            double t = (i + 1.0) / (linkCount + 1);
            int linkX = (int) Math.round(x1 + (x2 - x1) * t);
            int linkY = (int) Math.round(y1 + (y2 - y1) * t);
            if (i % 2 == 0) {
                g.setColor(new Color(197, 149, 76));
                g.fillOval(linkX - 2, linkY - 2, 5, 4);
                g.setColor(new Color(37, 30, 27));
                g.fillOval(linkX - 1, linkY - 1, 2, 2);
                g.setColor(new Color(238, 198, 117));
                g.drawLine(linkX - 2, linkY - 1, linkX + 1, linkY - 1);
            } else {
                g.setColor(new Color(154, 111, 58));
                g.fillOval(linkX - 2, linkY - 2, 4, 5);
                g.setColor(new Color(37, 30, 27));
                g.fillOval(linkX - 1, linkY - 1, 2, 2);
                g.setColor(new Color(238, 198, 117));
                g.drawLine(linkX - 1, linkY - 2, linkX - 1, linkY + 1);
            }
        }
    }

    private void renderBladeFlame(Graphics2D g, int x, int y, int size) {
        int flicker = (int) Math.round(Math.sin(System.nanoTime() / 120_000_000.0 + x) * 2);
        Color outer = inRageMode ? new Color(195, 32, 14, 220) : new Color(205, 69, 17, 205);
        g.setColor(outer);
        g.fillPolygon(new int[]{x - 5, x - 3, x + flicker, x + 5, x + 4},
                new int[]{y + 3, y - size / 2, y - size + flicker, y - size / 3, y + 3}, 5);
        g.setColor(new Color(255, 142, 35, 225));
        g.fillPolygon(new int[]{x - 3, x - 1, x + flicker, x + 3},
                new int[]{y + 2, y - size / 3, y - size + 2 + flicker, y + 2}, 4);
        g.setColor(new Color(255, 225, 133, 230));
        g.drawLine(x, y, x + flicker, y - Math.max(2, size / 2));
    }

    private void renderWarriorFallen(Graphics2D g) {
        g.setColor(new Color(190, 170, 150));
        g.fillRect((int) x, (int) y + height - 20, height, 20);
        g.setColor(new Color(104, 34, 31));
        g.drawLine((int) x + 10, (int) y + height - 12, (int) x + 35, (int) y + height - 12);
    }

    // Getters e Setters com encapsulamento
    public int getRage() { return rage; }
    public int getMaxRage() { return maxRage; }
    public boolean isInRageMode() { return inRageMode; }
    public ComboTracker getComboTracker() { return comboTracker; }
    public boolean isBlocking() { return blocking; }
}

