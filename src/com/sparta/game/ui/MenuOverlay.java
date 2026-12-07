package com.sparta.game.ui;

import com.sparta.game.core.GameState;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.io.File;
import javax.swing.ImageIcon;

/**
 * ============================================================================
 * TELAS DE ESTADO: MENU INICIAL, GAME OVER, VITÓRIA & PAUSA
 * ============================================================================
 */
public class MenuOverlay {

    private final Font titleFont;
    private final Font subtitleFont;
    private final Font buttonFont;
    private final Font detailFont;
    private final Image menuBackground;
    private double animTimer;
    private int selectedOption;
    private MenuScreen menuScreen;

    private enum MenuScreen {
        MAIN,
        HOW_TO_PLAY,
        GAME_RULES
    }

    public MenuOverlay() {
        this.titleFont = new Font("Georgia", Font.BOLD, 42);
        this.subtitleFont = new Font("Georgia", Font.BOLD, 22);
        this.buttonFont = new Font("Arial", Font.BOLD, 18);
        this.detailFont = new Font("Arial", Font.PLAIN, 13);
        this.animTimer = 0;
        this.selectedOption = 0;
        this.menuScreen = MenuScreen.MAIN;

        File backgroundFile = new File("GAME\\Guerreiro em Chamas_ Good of War.gif");
        if (!backgroundFile.isFile()) {
            throw new IllegalStateException("GIF do menu não encontrado: "
                    + backgroundFile.getAbsolutePath());
        }
        ImageIcon backgroundIcon = new ImageIcon(backgroundFile.getAbsolutePath());
        if (backgroundIcon.getIconWidth() <= 0 || backgroundIcon.getIconHeight() <= 0) {
            throw new IllegalStateException("Não foi possível carregar o GIF do menu: "
                    + backgroundFile.getAbsolutePath());
        }
        this.menuBackground = backgroundIcon.getImage();
    }

    public void update() {
        animTimer += 0.05;
    }

    public void moveSelection(int direction) {
        if (menuScreen == MenuScreen.MAIN) {
            selectedOption = (selectedOption + direction + 3) % 3;
        }
    }

    public boolean confirmSelection() {
        if (menuScreen != MenuScreen.MAIN) {
            return false;
        }
        if (selectedOption == 0) {
            return true;
        }
        menuScreen = selectedOption == 1 ? MenuScreen.HOW_TO_PLAY : MenuScreen.GAME_RULES;
        return false;
    }

    public void goBack() {
        if (menuScreen != MenuScreen.MAIN) {
            menuScreen = MenuScreen.MAIN;
        }
    }

    public void render(Graphics2D g, GameState state, int screenWidth, int screenHeight, int maxCombo,
            int stageNumber, Component observer) {
        switch (state) {
            case MENU:
                if (menuScreen == MenuScreen.MAIN) {
                    renderStartMenu(g, screenWidth, screenHeight, observer);
                } else if (menuScreen == MenuScreen.HOW_TO_PLAY) {
                    renderHowToPlay(g, screenWidth, screenHeight, observer);
                } else {
                    renderGameRules(g, screenWidth, screenHeight, observer);
                }
                break;
            case PAUSED:
                renderPauseMenu(g, screenWidth, screenHeight);
                break;
            case LEVEL_UP:
                renderLevelUp(g, screenWidth, screenHeight);
                break;
            case STAGE_CLEAR:
                renderStageClear(g, screenWidth, screenHeight, stageNumber);
                break;
            case GAME_OVER:
                renderGameOver(g, screenWidth, screenHeight);
                break;
            case VICTORY:
                renderVictory(g, screenWidth, screenHeight, maxCombo);
                break;
            default:
                break;
        }
    }

    private void renderStartMenu(Graphics2D g, int width, int height, Component observer) {
        drawAnimatedBackground(g, width, height, observer);
        g.setPaint(new GradientPaint(0, 0, new Color(5, 4, 5, 205),
                width * 0.76f, 0, new Color(8, 5, 5, 5)));
        g.fillRect(0, 0, width, height);
        g.setColor(new Color(9, 6, 8, 90));
        g.fillRect(0, height - 155, width, 155);

        g.setFont(detailFont);
        g.setColor(new Color(224, 181, 111));
        g.drawString("UMA JORNADA DE ESPARTA", 76, 254);
        g.setColor(new Color(194, 146, 70, 180));
        g.fillRect(76, 265, 290, 1);

        String[] options = {"INICIAR JOGO", "COMO JOGAR", "REGRAS E PROJETO"};
        for (int i = 0; i < options.length; i++) {
            int y = 316 + i * 48;
            boolean selected = i == selectedOption;
            g.setFont(selected ? subtitleFont : buttonFont);
            g.setColor(selected ? new Color(255, 218, 133) : new Color(224, 211, 192));
            if (selected) {
                float pulse = (float) ((Math.sin(animTimer * 3) + 1.0) * 0.5);
                g.setColor(new Color(255, (int) (185 + pulse * 55), 93));
                g.drawString("›", 75, y);
            }
            g.drawString(options[i], 100, y);
        }

        g.setFont(detailFont);
        g.setColor(new Color(229, 218, 200));
        g.drawString("↑ / ↓ ou W / S  •  ENTER seleciona", 76, height - 32);
    }

    private void renderHowToPlay(Graphics2D g, int width, int height, Component observer) {
        drawSubmenuBackground(g, width, height, observer, "COMO JOGAR");
        String[][] controls = {
            {"A / D ou ← / →", "Movimentar o guerreiro"},
            {"W / ↑ / Espaço", "Pular"},
            {"J ou Z", "Ataque leve — combo de três golpes"},
            {"K ou X", "Ataque pesado em área"},
            {"L ou C", "Esquivar"},
            {"U ou Shift", "Bloquear com o escudo"},
            {"I", "Ativar a Fúria Espartana"},
            {"E", "Abrir baús próximos"},
            {"1 / 2 / 3", "Escolher melhoria ao subir de nível"},
            {"P ou Esc", "Pausar / retomar durante a partida"}
        };
        int firstY = 157;
        for (int i = 0; i < controls.length; i++) {
            int y = firstY + i * 27;
            g.setFont(buttonFont);
            g.setColor(new Color(246, 207, 123));
            g.drawString(controls[i][0], 135, y);
            g.setFont(detailFont);
            g.setColor(new Color(239, 230, 215));
            g.drawString(controls[i][1], 350, y);
        }
        drawBackHint(g, width, height);
    }

    private void renderGameRules(Graphics2D g, int width, int height, Component observer) {
        drawSubmenuBackground(g, width, height, observer, "REGRAS E PROJETO");
        String[][] sections = {
            {"OBJETIVO", "Atravesse quatro arenas, derrote as tropas inimigas e enfrente Ares no Olimpo."},
            {"REGRAS DE JOGO", "Inimigos concedem XP; baús podem ser abertos com E; ao subir de nível, escolha"},
            {"", "uma melhoria com 1, 2 ou 3. Preserve sua vida e use ataques, esquiva e bloqueio."},
            {"ABSTRAÇÃO", "Entity, Enemy, Particle e Combatant definem modelos e contratos do jogo."},
            {"ENCAPSULAMENTO", "Os estados internos são protegidos e acessados por métodos controlados."},
            {"HERANÇA", "Player e inimigos reutilizam a estrutura comum de Entity."},
            {"POLIMORFISMO", "A lista de inimigos permite que cada tipo execute seu próprio comportamento."},
            {"TECNOLOGIA", "Projeto acadêmico feito em Java com Swing, AWT e renderização Graphics2D."}
        };
        int firstY = 151;
        for (int i = 0; i < sections.length; i++) {
            int y = firstY + i * 35;
            if (!sections[i][0].isEmpty()) {
                g.setFont(buttonFont);
                g.setColor(new Color(246, 207, 123));
                g.drawString(sections[i][0], 112, y);
            }
            g.setFont(detailFont);
            g.setColor(new Color(239, 230, 215));
            g.drawString(sections[i][1], 280, y);
        }
        drawBackHint(g, width, height);
    }

    private void drawAnimatedBackground(Graphics2D g, int width, int height, Component observer) {
        Object previousInterpolation = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(menuBackground, 0, 0, width, height, observer);
        if (previousInterpolation != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, previousInterpolation);
        }
    }

    private void drawSubmenuBackground(Graphics2D g, int width, int height, Component observer, String title) {
        drawAnimatedBackground(g, width, height, observer);
        g.setColor(new Color(5, 4, 6, 205));
        g.fillRect(0, 0, width, height);
        int x = 58;
        int y = 48;
        int panelWidth = width - 116;
        int panelHeight = height - 96;
        g.setColor(new Color(20, 14, 14, 232));
        g.fillRect(x, y, panelWidth, panelHeight);
        g.setColor(new Color(183, 137, 65));
        g.setStroke(new BasicStroke(2));
        g.drawRect(x, y, panelWidth, panelHeight);
        g.setColor(new Color(246, 207, 123));
        g.setFont(titleFont);
        g.drawString(title, x + 48, y + 58);
        g.setColor(new Color(183, 137, 65, 180));
        g.fillRect(x + 48, y + 73, panelWidth - 96, 1);
    }

    private void drawBackHint(Graphics2D g, int width, int height) {
        g.setFont(detailFont);
        g.setColor(new Color(235, 218, 190));
        String hint = "ESC para voltar";
        g.drawString(hint, (width - g.getFontMetrics().stringWidth(hint)) / 2, height - 68);
    }

    private void renderLevelUp(Graphics2D g, int width, int height) {
        g.setColor(new Color(12, 9, 10, 235));
        g.fillRect(0, 0, width, height);
        g.setFont(titleFont);
        g.setColor(new Color(255, 211, 92));
        String title = "NOVO NIVEL";
        g.drawString(title, (width - g.getFontMetrics().stringWidth(title)) / 2, 150);

        g.setFont(detailFont);
        g.setColor(new Color(225, 215, 198));
        String prompt = "Escolha uma melhoria permanente";
        g.drawString(prompt, (width - g.getFontMetrics().stringWidth(prompt)) / 2, 185);

        String[] upgrades = {"[1] VITALIDADE", "+20 vida maxima e recupera 30 HP",
                             "[2] LAMINAS", "+3 de dano em todos os golpes",
                             "[3] FURIA", "+2 segundos no modo Furia"};
        int cardWidth = 250;
        int cardHeight = 116;
        int gap = 18;
        int startX = (width - (cardWidth * 3 + gap * 2)) / 2;
        for (int i = 0; i < 3; i++) {
            int x = startX + i * (cardWidth + gap);
            g.setColor(new Color(39, 29, 24));
            g.fillRect(x, 220, cardWidth, cardHeight);
            g.setColor(new Color(190, 140, 50));
            g.drawRect(x, 220, cardWidth, cardHeight);
            g.setFont(subtitleFont);
            g.setColor(new Color(255, 211, 92));
            String label = upgrades[i * 2];
            g.drawString(label, x + (cardWidth - g.getFontMetrics().stringWidth(label)) / 2, 260);
            g.setFont(detailFont);
            g.setColor(Color.WHITE);
            String detail = upgrades[i * 2 + 1];
            g.drawString(detail, x + (cardWidth - g.getFontMetrics().stringWidth(detail)) / 2, 294);
        }
    }

    private void renderStageClear(Graphics2D g, int width, int height, int stageNumber) {
        g.setColor(new Color(12, 9, 10, 235));
        g.fillRect(0, 0, width, height);
        g.setFont(titleFont);
        g.setColor(new Color(255, 211, 92));
        String title = "AREA CONQUISTADA";
        g.drawString(title, (width - g.getFontMetrics().stringWidth(title)) / 2, height / 2 - 60);
        g.setFont(subtitleFont);
        g.setColor(Color.WHITE);
        String next = stageNumber < 4 ? "Pressione [ENTER] para seguir para a proxima arena" : "A batalha final espera por voce";
        g.drawString(next, (width - g.getFontMetrics().stringWidth(next)) / 2, height / 2 + 8);
    }

    private void renderGameOver(Graphics2D g, int width, int height) {
        g.setColor(new Color(40, 5, 5, 235));
        g.fillRect(0, 0, width, height);

        g.setFont(titleFont);
        g.setColor(new Color(255, 30, 20));
        String title = "VOCÊ CAIU EM BATALHA";
        int tw = g.getFontMetrics().stringWidth(title);
        g.drawString(title, (width - tw) / 2, height / 2 - 40);

        g.setFont(subtitleFont);
        g.setColor(new Color(220, 200, 200));
        String sub = "O submundo de Hades reclama sua alma...";
        int sw = g.getFontMetrics().stringWidth(sub);
        g.drawString(sub, (width - sw) / 2, height / 2 + 10);

        g.setFont(buttonFont);
        g.setColor(new Color(255, 220, 50));
        String restart = "Pressione [R] para Renascer e Lutar Novamente";
        int rw = g.getFontMetrics().stringWidth(restart);
        g.drawString(restart, (width - rw) / 2, height / 2 + 75);
    }

    private void renderVictory(Graphics2D g, int width, int height, int maxCombo) {
        g.setColor(new Color(10, 25, 15, 235));
        g.fillRect(0, 0, width, height);

        g.setFont(titleFont);
        g.setColor(new Color(255, 215, 50));
        String title = "VITÓRIA! ESPARTA PREVALECE!";
        int tw = g.getFontMetrics().stringWidth(title);
        g.drawString(title, (width - tw) / 2, height / 2 - 60);

        g.setFont(subtitleFont);
        g.setColor(Color.WHITE);
        String sub = "Ares e suas legiões foram derrotados!";
        int sw = g.getFontMetrics().stringWidth(sub);
        g.drawString(sub, (width - sw) / 2, height / 2 - 10);

        g.setFont(buttonFont);
        g.setColor(new Color(255, 140, 30));
        String combo = "Maior Combo Realizado: " + maxCombo + " Golpes Consecutivos!";
        int cw = g.getFontMetrics().stringWidth(combo);
        g.drawString(combo, (width - cw) / 2, height / 2 + 35);

        g.setFont(buttonFont);
        g.setColor(new Color(100, 255, 120));
        String restart = "Pressione [R] para Reiniciar o Desafio";
        int rw = g.getFontMetrics().stringWidth(restart);
        g.drawString(restart, (width - rw) / 2, height / 2 + 90);
    }

    private void renderPauseMenu(Graphics2D g, int width, int height) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, width, height);

        g.setFont(titleFont);
        g.setColor(Color.WHITE);
        String title = "JOGO PAUSADO";
        int tw = g.getFontMetrics().stringWidth(title);
        g.drawString(title, (width - tw) / 2, height / 2 - 20);

        g.setFont(buttonFont);
        g.setColor(new Color(255, 215, 60));
        String resume = "Pressione [P] para Continuar";
        int rw = g.getFontMetrics().stringWidth(resume);
        g.drawString(resume, (width - rw) / 2, height / 2 + 35);
    }
}

