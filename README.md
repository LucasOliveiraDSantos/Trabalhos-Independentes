# Onyx Universe

Minecraft **1.21.1** · NeoForge **21.1.269** · Java **21**

Um universo de poderes vivos e classes em evolução. O Coração Transmutável é
apenas o primeiro deles: uma membrana que se molda em armas, ferramentas e
armaduras.

> **Nota de reconstrução (0.3.23):** o projeto-fonte original foi perdido e
> esta versão foi reconstruída a partir do `.jar` 0.3.23 (código descompilado,
> sem ofuscação) combinado com a estrutura do repositório antigo (0.2.80).
> O comportamento é o da 0.3.23; comentários e nomes de variáveis locais do
> código original não puderam ser recuperados. Uma classe morta do .jar
> (`JadeArmorVisuals$3`, resíduo do hoverboard removido, que referenciava uma
> classe inexistente) foi descartada de propósito.

## Compilar e testar

```bash
./gradlew build        # gera build/libs/OnyxUniverse-<versão>.jar
./gradlew runClient    # abre o Minecraft com o mod para testar
./gradlew runServer    # servidor dedicado de teste
```

A versão do mod fica em **um lugar só**: `mod_version` no `gradle.properties`.

As dependências (GeckoLib, TerraBlender e PlayerAnimator) vão **embutidas no
.jar final** (JarJar) — quem baixa o mod só precisa do NeoForge.

## Onde fica cada coisa

| Quero mexer em... | Pasta |
|---|---|
| Código Java | `src/main/java/br/lucas/jadetransmutavel/` |
| Registro de itens/blocos/entidades | `JadeTransmutavel.java` (classe principal) |
| Texturas | `src/main/resources/assets/jadetransmutavel/textures/` |
| Modelos 3D (JSON) | `src/main/resources/assets/jadetransmutavel/models/` |
| Nomes/traduções | `src/main/resources/assets/jadetransmutavel/lang/` (`pt_br.json`, `en_us.json`) |
| Sons | `.../assets/jadetransmutavel/sounds/` + `sounds.json` |
| Receitas (craft) | `src/main/resources/data/jadetransmutavel/recipe/` |
| Loot tables | `src/main/resources/data/jadetransmutavel/loot_table/` |
| Worldgen/bioma | `src/main/resources/data/jadetransmutavel/worldgen/` |
| Metadados do mod | `src/main/templates/META-INF/neoforge.mods.toml` |

Guia passo a passo de alterações (item novo, textura, modelo, craft, som,
entidade): **[docs/GUIA-DE-ALTERACOES.md](docs/GUIA-DE-ALTERACOES.md)**

## Pacotes do código

- `item/` — Coração Transmutável e suas formas
- `block/` — blocos lunares (flor, folhas, muda)
- `entity/` — mobs elementais, Guardião de Jade, projéteis
- `client/` — telas, HUDs, renderers, modelos de armadura, menu principal
- `client/anim/` — animações e efeitos de combate/movimento/cinemáticas
- `client/transmutation/` — HUD da transmutação
- `combat/` — cooldown de combo
- `event/` — eventos de gameplay
- `network/` — pacotes cliente ↔ servidor
- `sound/` — registro de sons
- `worldgen/` — região/bioma lunar e regra das vilas
- `mixin/` — mixins de cliente (modelo do jogador, item, câmera)

## Controles

- **R** abre a roda de formas.
- **Shift + clique direito** alterna o modo de armadura.
- **'** alterna o Vein Miner.

## Ferramentas antigas

`tools/texture-generators-legacy/` guarda os scripts Python que geravam as
texturas na época da 0.2.x. Eles **não** rodam no build atual (as texturas da
0.3.23 já estão versionadas como PNG) e rodá-los sobrescreveria texturas
atuais — use só como referência.
