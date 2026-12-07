package com.sparta.game.core;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * ============================================================================
 * PILAR DA POO: ENCAPSULAMENTO
 * ============================================================================
 * Gerencia o estado das teclas de forma encapsulada, fornecendo flags para
 * pressionamento contínuo e gatilhos de pulso único (justPressed).
 */
public class InputManager implements KeyListener {

    private final boolean[] keys = new boolean[256];
    private final boolean[] justPressed = new boolean[256];

    private boolean left;
    private boolean right;
    private boolean jump;
    private boolean lightAttack;
    private boolean heavyAttack;
    private boolean dodge;
    private boolean block;
    private boolean rage;
    private boolean interact;
    private boolean restart;
    private boolean pause;
    private boolean upgradeHealth;
    private boolean upgradeDamage;
    private boolean upgradeRage;
    private boolean menuUp;
    private boolean menuDown;
    private boolean menuConfirm;
    private boolean menuBack;

    public synchronized void update() {
        left = isDown(KeyEvent.VK_A) || isDown(KeyEvent.VK_LEFT);
        right = isDown(KeyEvent.VK_D) || isDown(KeyEvent.VK_RIGHT);
        jump = wasJustPressed(KeyEvent.VK_W) || wasJustPressed(KeyEvent.VK_UP) || wasJustPressed(KeyEvent.VK_SPACE);
        lightAttack = wasJustPressed(KeyEvent.VK_J) || wasJustPressed(KeyEvent.VK_Z);
        heavyAttack = wasJustPressed(KeyEvent.VK_K) || wasJustPressed(KeyEvent.VK_X);
        dodge = wasJustPressed(KeyEvent.VK_L) || wasJustPressed(KeyEvent.VK_C);
        block = isDown(KeyEvent.VK_U) || isDown(KeyEvent.VK_SHIFT);
        rage = wasJustPressed(KeyEvent.VK_I);
        interact = wasJustPressed(KeyEvent.VK_E);
        restart = wasJustPressed(KeyEvent.VK_R) || wasJustPressed(KeyEvent.VK_ENTER);
        pause = wasJustPressed(KeyEvent.VK_P) || wasJustPressed(KeyEvent.VK_ESCAPE);
        upgradeHealth = wasJustPressed(KeyEvent.VK_1);
        upgradeDamage = wasJustPressed(KeyEvent.VK_2);
        upgradeRage = wasJustPressed(KeyEvent.VK_3);
        menuUp = wasJustPressed(KeyEvent.VK_UP) || wasJustPressed(KeyEvent.VK_W);
        menuDown = wasJustPressed(KeyEvent.VK_DOWN) || wasJustPressed(KeyEvent.VK_S);
        menuConfirm = wasJustPressed(KeyEvent.VK_ENTER) || wasJustPressed(KeyEvent.VK_SPACE);
        menuBack = wasJustPressed(KeyEvent.VK_ESCAPE) || wasJustPressed(KeyEvent.VK_BACK_SPACE);

        // Limpa o buffer de pulso único
        for (int i = 0; i < justPressed.length; i++) {
            justPressed[i] = false;
        }
    }

    private boolean isDown(int keyCode) {
        if (keyCode >= 0 && keyCode < keys.length) {
            return keys[keyCode];
        }
        return false;
    }

    private boolean wasJustPressed(int keyCode) {
        if (keyCode >= 0 && keyCode < justPressed.length) {
            return justPressed[keyCode];
        }
        return false;
    }

    @Override
    public synchronized void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code >= 0 && code < keys.length) {
            if (!keys[code]) {
                justPressed[code] = true;
            }
            keys[code] = true;
        }
    }

    @Override
    public synchronized void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code >= 0 && code < keys.length) {
            keys[code] = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // Não utilizado para controle de gameplay em tempo real
    }

    public boolean isLeft() { return left; }
    public boolean isRight() { return right; }
    public boolean isJump() { return jump; }
    public boolean isLightAttack() { return lightAttack; }
    public boolean isHeavyAttack() { return heavyAttack; }
    public boolean isDodge() { return dodge; }
    public boolean isBlock() { return block; }
    public boolean isRage() { return rage; }
    public boolean isInteract() { return interact; }
    public boolean isRestart() { return restart; }
    public boolean isPause() { return pause; }
    public boolean isUpgradeHealth() { return upgradeHealth; }
    public boolean isUpgradeDamage() { return upgradeDamage; }
    public boolean isUpgradeRage() { return upgradeRage; }
    public boolean isMenuUp() { return menuUp; }
    public boolean isMenuDown() { return menuDown; }
    public boolean isMenuConfirm() { return menuConfirm; }
    public boolean isMenuBack() { return menuBack; }
}

