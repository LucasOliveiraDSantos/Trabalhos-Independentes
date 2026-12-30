# Jade Transmutável — NeoForge 1.21.1
Minecraft Java 1.21.1 · NeoForge 21.1.269 · Java 21.

## Base jogável
- Coração Transmutável craftado com Jade Verde no centro, Seiva Lunar em cruz e Tronco Lunar nos quatro cantos.
- Sete níveis: Madeira Lunar, Pedra, Cobre, Ferro, Ouro, Diamante e Netherite.
- Receitas de evolução preservam nível, forma e contagem de abates do Coração central por evento de crafting.
- Formas: espada, foice, picareta, machado, pá, arco, tridente, lança, asas de dragão, hoverboard e escudo.
- Shift + botão direito alterna manualmente as formas.
- Ao iniciar mineração, a ferramenta reconhece automaticamente pedra/minérios, madeira ou terra.
- Arco dispara flechas; tridente e lança lançam projéteis; escudo bloqueia enquanto o botão direito é mantido.
- Asas: dois toques rápidos em Espaço enquanto cai iniciam planagem. Mantenha o Coração na mão principal.
- Hoverboard: botão direito dá impulso; correr no ar mantém velocidade.
- Netherite recupera vida a cada golpe bem-sucedido e acumula velocidade de ataque por abate.
- Árvores lunares, cogumelos luminosos e minério de jade são gerados em cavernas subterrâneas do Overworld entre Y -56 e -8.
- Troncos lunares têm 22% de chance de fornecer Seiva Lunar.

## Receitas
Coração inicial ou evolução (M = Madeira Lunar/material seguinte, S = Seiva Lunar, J = Jade Verde/Coração):
```
M S M
S J S
M S M
```
Ordem de evolução: Pedra, Lingote de Cobre, Lingote de Ferro, Lingote de Ouro, Diamante e Lingote de Netherite.

## Build
O GitHub Actions compila o projeto com JDK 21 e publica o JAR como artefato em cada push. Localmente, execute `gradle build` com Gradle 9.2.1.
