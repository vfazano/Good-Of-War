# Roteiro simples: os 4 pilares da POO no Good of War

Este guia traz exemplos curtos do código para explicar os pilares da Programação Orientada a Objetos em um vídeo.

## 1. Abstração

**Explique assim:** “Abstração é definir o que um objeto precisa fazer, sem misturar isso com todos os detalhes de como cada tipo faz.”

No jogo, `Combatant` define o básico que qualquer personagem de combate precisa oferecer: receber dano, dizer se ainda está vivo e informar sua área de colisão.

**Onde mostrar:** [Combatant.java](../src/com/sparta/game/entities/Combatant.java#L13)

```java
public interface Combatant {
    void takeDamage(DamageInfo info);
    boolean isAlive();
    Rectangle getHitbox();
}
```

`Entity` também é abstrata: todo personagem precisa ter métodos de atualização e desenho, mas cada classe concreta implementa esses detalhes.

**Onde mostrar:** [Entity.java](../src/com/sparta/game/entities/Entity.java#L21)

## 2. Encapsulamento

**Explique assim:** “Encapsulamento é proteger os dados da classe e permitir o acesso por meios controlados.”

Em `InputManager`, o estado de uma tecla é privado. O restante do jogo consulta esse estado pelo método `isLeft()`, em vez de alterar a variável diretamente.

**Onde mostrar:** [InputManager.java](../src/com/sparta/game/core/InputManager.java#L18)

```java
private boolean left;

public boolean isLeft() { return left; }
```

Outro exemplo: `Entity.setHealth()` limita a vida entre zero e a vida máxima e marca a entidade como morta quando chega a zero.

**Onde mostrar:** [Entity.java](../src/com/sparta/game/entities/Entity.java#L179)

```java
public void setHealth(int health) {
    this.health = Math.max(0, Math.min(health, this.maxHealth));
    if (this.health <= 0) {
        this.alive = false;
        onDeath();
    }
}
```

## 3. Herança

**Explique assim:** “Herança permite criar uma classe mais específica aproveitando características e comportamentos de uma classe mais geral.”

O jogador herda de `Entity`. Os inimigos herdam de `Enemy`, que também herda de `Entity`. Assim, eles reaproveitam coisas comuns, como posição, vida e física.

**Onde mostrar:**
- [Player.java](../src/com/sparta/game/entities/Player.java#L28): `Player extends Entity`
- [Enemy.java](../src/com/sparta/game/entities/Enemy.java#L16): `Enemy extends Entity`
- [SpartanLegionnaire.java](../src/com/sparta/game/entities/SpartanLegionnaire.java#L18): `SpartanLegionnaire extends Enemy`

```java
// Player.java
public class Player extends Entity {
    // ...
}

// SpartanLegionnaire.java
public class SpartanLegionnaire extends Enemy {
    // ...
}
```

## 4. Polimorfismo

**Explique assim:** “Polimorfismo permite usar uma chamada comum para objetos diferentes, e cada um executa seu comportamento específico.”

O `GamePanel` percorre uma lista de inimigos e chama `update()` em todos. Durante essa atualização, cada tipo de inimigo executa sua própria versão de `updateAI()`.

**Onde mostrar:** [GamePanel.java](../src/com/sparta/game/core/GamePanel.java#L195), [Enemy.java](../src/com/sparta/game/entities/Enemy.java#L43), [SpartanLegionnaire.java](../src/com/sparta/game/entities/SpartanLegionnaire.java#L37) e [SpartanBrute.java](../src/com/sparta/game/entities/SpartanBrute.java#L65)

```java
for (Enemy enemy : enemies) {
    enemy.update(context);
}
```

Um legionário e um bruto recebem a mesma chamada do jogo, mas sua IA e seus ataques são diferentes. Outro exemplo é o método `takeDamage()`: o bruto o sobrescreve para reduzir o dano recebido.

**Onde mostrar:** [SpartanBrute.java](../src/com/sparta/game/entities/SpartanBrute.java#L47)

## Sugestão de fala para encerrar

> “Resumindo: usei abstração para definir contratos comuns, encapsulamento para proteger dados, herança para reaproveitar código e polimorfismo para que personagens diferentes respondam de formas diferentes a chamadas comuns.”

## Ordem simples para gravar

1. Abra `Combatant.java` e explique abstração.
2. Mostre `InputManager.java` e `Entity.setHealth()` para encapsulamento.
3. Mostre as declarações `extends` para herança.
4. Mostre o loop de inimigos em `GamePanel.java` e o `updateAI()` do legionário e do bruto para polimorfismo.

## Prints dos trechos para o vídeo

As imagens abaixo destacam os trechos citados no roteiro, com os arquivos e números de linha para facilitar a conferência.

### Abstração

![Interface Combatant e classe abstrata Entity](poo-code-prints/01-abstracao.png)

### Encapsulamento

![Campo privado do InputManager e validação de vida em Entity](poo-code-prints/02-encapsulamento.png)

### Herança

![Relações de herança entre jogador e inimigos](poo-code-prints/03-heranca.png)

### Polimorfismo

![Loop polimórfico e IA do legionário](poo-code-prints/04-polimorfismo-atualizacao.png)

![IA específica do bruto](poo-code-prints/05-polimorfismo-bruto.png)

![Sobrescrita de takeDamage pelo bruto](poo-code-prints/06-polimorfismo-dano.png)
