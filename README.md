# 🏛️ Good of War — Jogo 2D em Java Puro

<div align="center">
  <img src="./Guerreiro%20em%20Chamas_%20Good%20of%20War.gif" alt="Good of War — Guerreiro em Chamas" width="100%">
  <br>
  <img src="https://img.shields.io/badge/GOOD%20OF%20WAR-GUERREIRO%20EM%20CHAMAS-8B0000?style=for-the-badge&labelColor=240606" alt="Good of War — Guerreiro em Chamas">
  <p><strong>⚔️ FORJE SUA LENDA · DOMINE A ARENA ⚔️</strong></p>
</div>

> **Projeto Acadêmico SENAI** — Disciplina: Programação Orientada a Objetos (POO)

Um jogo de ação hack-and-slash 2D side-scroller inspirado na franquia God of War, desenvolvido inteiramente em **Java puro** (Swing + AWT + Java Sound API), sem bibliotecas ou engines externas.

## 😄 Por que "Good of War"?

O nome é uma brincadeira com **God of War**: trocamos *God* por *Good* e fazemos aquela tradução propositalmente errada para **"O Bom de Guerra"**. É uma zoeira para lembrar o meme — não é erro de digitação; esse é o espírito descontraído do projeto! 😄

---

## 📸 Visão Geral

- **Protagonista:** Guerreiro espartano careca e barbado, couraça branca com meandros vermelhos, saia grega vermelha, escudo e kopis
- **Cenários:** Atenas, Templo de Pandora, Caminho de Hades e Monte Olimpo, cada um com paisagem própria
- **Inimigos:** Legionários ágeis, minotauros de grande porte e Ares como chefe final
- **Mecânicas:** Combos, Fúria Espartana, XP e melhorias, baús de recompensa, quatro arenas e chefe em três fases
- **Gráficos:** cenários, protagonista e Ares desenhados proceduralmente via `Graphics2D`; `GAME/image.png` é apenas referência visual
- **Menu:** GIF animado de abertura, início do jogo, guia de controles e página com regras e conceitos de POO
- **Áudio:** MP3 de menu e gameplay via JLayer; efeitos sintetizados via `javax.sound.sampled`

---

## 🏛️ Os 4 Pilares da POO Implementados

| Pilar | Onde está no código |
| :--- | :--- |
| **Abstração** | Classe abstrata `Entity`, classe abstrata `Enemy`, classe abstrata `Particle`, interface `Combatant` |
| **Encapsulamento** | Atributos `private`/`protected` com getters/setters validados em `Entity`, `Player`; Value Object imutável `DamageInfo` |
| **Herança** | `Player extends Entity`, `SpartanLegionnaire/Brute/Boss extends Enemy extends Entity`, `Fire/Blood/SparkParticle extends Particle` |
| **Polimorfismo** | `List<Enemy>` com `@Override` de `updateAI()`, `render()`, `takeDamage()` — cada inimigo se comporta diferente no mesmo loop |

> 📄 Documentação completa: [`docs/OOP_CONCEPTS.md`](docs/OOP_CONCEPTS.md)

---

## 📁 Estrutura do Projeto

```
Jogo Senai/
├── src/
│   └── com/sparta/game/
│       ├── Main.java                    # Ponto de entrada
│       ├── combat/
│       │   ├── AttackType.java          # Enum de tipos de ataque
│       │   ├── ComboTracker.java        # Contador de combo + rank de estilo
│       │   ├── DamageInfo.java          # Value Object imutável de dano
│       │   └── Hitbox.java              # Caixa de colisão de ataque
│       ├── core/
│       │   ├── Camera.java              # Câmera com lerp + screen shake
│       │   ├── GameContext.java         # Context Object para subsistemas
│       │   ├── GameLoop.java            # Loop principal a 60 FPS
│       │   ├── GamePanel.java           # Painel de jogo (controlador)
│       │   ├── GameState.java           # Enum de estados do jogo
│       │   ├── InputManager.java        # Gerenciador de teclado
│       │   └── SoundManager.java        # Reprodução de música e efeitos de áudio
│       ├── effects/
│       │   ├── Particle.java            # Classe abstrata base de partículas
│       │   ├── BloodParticle.java       # Respingo de sangue
│       │   ├── FireParticle.java        # Partículas de fogo das armas
│       │   ├── FloatingText.java        # Texto flutuante de dano
│       │   └── SparkParticle.java       # Faísca de metal/bloqueio
│       ├── entities/
│       │   ├── Combatant.java           # Interface de combate
│       │   ├── Entity.java              # Superclasse abstrata
│       │   ├── Player.java              # Kratos (Fantasma de Esparta)
│       │   ├── Enemy.java               # Superclasse abstrata de inimigos
│       │   ├── SpartanLegionnaire.java  # Soldado ágil com lança
│       │   ├── SpartanBrute.java        # Guerreiro pesado com martelo
│       │   └── SpartanBoss.java         # General de Esparta (Chefe)
│       ├── oop/
│       │   └── OOPDocumentation.java    # Mapa de referência POO
│       ├── ui/
│       │   ├── HUD.java                 # Interface visual (barras de vida, combo)
│       │   └── MenuOverlay.java         # Telas de Menu, Pause, Game Over, Vitória
│       └── world/
│           ├── Level.java               # Cenário do Templo de Esparta
│           ├── Chest.java               # Baús interativos com recompensas
│           ├── Platform.java            # Plataforma de pedra
│           └── Torch.java               # Tocha/Brazeiro com luz dinâmica
├── GAME/
│   └── image.png                        # Referência visual de Ares (não carregada pelo jogo)
├── docs/
│   ├── GITFLOW.md                       # Metodologia Gitflow
│   ├── COMMIT_PATTERN.md               # Padrão Conventional Commits
│   ├── ISSUES.md                        # Catálogo de Issues
│   ├── KANBAN_CARDS.md                  # Cards ágeis (User Stories)
│   └── OOP_CONCEPTS.md                  # Defesa técnica dos 4 Pilares POO
├── compile.bat                          # Script de compilação
├── run.bat                              # Script de execução
├── lib/jlayer-1.0.1.jar                  # Decoder de áudio MP3
├── music/
│   ├── musicmenu.mp3                     # Trilha do menu
│   ├── musicagameplay.mp3                # Trilha durante o jogo
│   └── espada.mp3                        # Efeito ao acertar um inimigo
├── .gitignore                           # Ignora binários e configs de IDE
└── README.md                            # Este arquivo
```

---

## 🎮 Controles

| Tecla | Ação |
| :--- | :--- |
| `A` / `D` ou `←` / `→` | Movimentar Kratos |
| `W` / `Espaço` | Salto Atlético |
| `J` ou `Z` | Ataque Leve (Combo de 3 golpes com as kopis gêmeas) |
| `K` ou `X` | Cyclone of Chaos (Ataque pesado em área 360°) |
| `L` ou `C` | Esquiva Espartana (Invulnerabilidade temporária) |
| `U` ou `Shift` | Bloqueio com Escudo (Aspis Espartano) |
| `I` | Ativar Fúria Espartana (quando a barra estiver cheia) |
| `E` | Abrir baús próximos |
| `1` / `2` / `3` | Escolher melhoria ao subir de nível |
| `P` ou `Esc` | Pausar / Retomar o Jogo |
| `R` ou `Enter` | Reiniciar (nas telas de Game Over ou Vitória) |

---

## 🚀 Como Compilar e Executar

### Pré-requisito
- **JDK 8+** (Java Development Kit) instalado com `javac` no PATH.
- As faixas `music/musicmenu.mp3` e `music/musicagameplay.mp3` são alternadas pelo estado do jogo e ficam em loop contínuo.

### Opção 1: Scripts `.bat` (Windows)
```bash
# Compilar
compile.bat

# Executar
run.bat
```

### Opção 2: Linha de Comando Manual
```bash
# Compilar todos os arquivos Java
mkdir bin
javac -encoding UTF-8 -cp "lib\jlayer-1.0.1.jar" -d bin src\com\sparta\game\combat\*.java src\com\sparta\game\core\*.java src\com\sparta\game\effects\*.java src\com\sparta\game\entities\*.java src\com\sparta\game\oop\*.java src\com\sparta\game\ui\*.java src\com\sparta\game\world\*.java src\com\sparta\game\Main.java

# Executar o jogo
java -cp "bin;lib\jlayer-1.0.1.jar" com.sparta.game.Main
```

### Opção 3: IDE (IntelliJ / Eclipse / VS Code)
1. Importe a pasta `src` como raiz de código-fonte.
2. Defina a classe `com.sparta.game.Main` como ponto de entrada.
3. Adicione `lib/jlayer-1.0.1.jar` ao classpath e execute normalmente com Run/Debug.

---

## 📋 Documentação Complementar

| Documento | Conteúdo |
| :--- | :--- |
| [`docs/ROTEIRO_VIDEO_POO.md`](docs/ROTEIRO_VIDEO_POO.md) | Roteiro simples para explicar os quatro pilares da POO em um vídeo |
| [`docs/TECNOLOGIAS.md`](docs/TECNOLOGIAS.md) | Tecnologias, bibliotecas, arquitetura e fluxo de execucao do jogo |
| [`docs/OOP_CONCEPTS.md`](docs/OOP_CONCEPTS.md) | Diagrama UML e defesa técnica dos 4 pilares da POO |
| [`docs/GITFLOW.md`](docs/GITFLOW.md) | Fluxo de trabalho com branches e Pull Requests |
| [`docs/COMMIT_PATTERN.md`](docs/COMMIT_PATTERN.md) | Padrão Conventional Commits com exemplos reais |
| [`docs/ISSUES.md`](docs/ISSUES.md) | Catálogo de Issues e template de abertura |
| [`docs/KANBAN_CARDS.md`](docs/KANBAN_CARDS.md) | Cards ágeis com User Stories e critérios de aceite |

---

## 🛠️ Tecnologias Utilizadas

- **Linguagem:** Java 8+
- **Gráficos:** Java AWT `Graphics2D` (renderização procedural 100%)
- **Janela:** Java Swing `JFrame` + `JPanel`
- **Áudio:** JLayer para MP3 e `javax.sound.sampled` para efeitos sintetizados
- **Controle de Versão:** Git com Gitflow
- **Metodologia Ágil:** Kanban + User Stories

---

## 👥 Equipe

Projeto desenvolvido como requisito de avaliação da disciplina de **Programação Orientada a Objetos** do curso do **SENAI**.

---

*"Nenhum homem ou deus pode me dizer o que fazer!" — Kratos*

