# Guia de alterações — Onyx Universe

Receitas rápidas para as alterações mais comuns. O `mod_id` é
`jadetransmutavel` em todos os caminhos abaixo.

## Trocar uma textura

1. Ache o PNG em `src/main/resources/assets/jadetransmutavel/textures/`
   (`item/`, `item/variants/`, `block/`, `entity/`, `gui/`, `models/armor/`).
2. Substitua o arquivo mantendo **nome e dimensões**. Texturas animadas têm um
   `.png.mcmeta` do lado (frames/tempo) — mantenha ou ajuste junto.
3. `./gradlew runClient` e confira no jogo. Não precisa mexer em código.

## Alterar um modelo 3D

- Modelos são JSON em `assets/jadetransmutavel/models/item/` e `models/block/`.
- Dá para editar na mão ou abrir/exportar no **Blockbench** (formato
  "Java Block/Item") e salvar por cima do JSON. Arquivos `.bbmodel` de fonte
  podem ficar na pasta: o build os exclui do .jar automaticamente.
- O campo `textures` do JSON aponta para a textura, ex.:
  `"atlas": "jadetransmutavel:item/green_jade_atlas"` =
  `textures/item/green_jade_atlas.png`.
- As formas do Coração (espada, picareta etc. por material) ficam em
  `models/item/variants/<material>_<forma>_<idle|active>.json`.

## Criar um item novo (checklist completo)

1. **Registrar** em `JadeTransmutavel.java`, junto dos outros itens:
   ```java
   public static final DeferredItem<Item> MEU_ITEM =
       ITEMS.registerSimpleItem("meu_item");
   ```
   (para comportamento próprio, crie uma classe em `item/` e use
   `ITEMS.register("meu_item", () -> new MinhaClasse(...))`.)
2. **Textura**: `textures/item/meu_item.png`
3. **Modelo**: `models/item/meu_item.json`
   ```json
   { "parent": "minecraft:item/generated",
     "textures": { "layer0": "jadetransmutavel:item/meu_item" } }
   ```
4. **Nome**: adicione `"item.jadetransmutavel.meu_item": "Meu Item"` em
   `lang/pt_br.json` **e** `lang/en_us.json`.
5. **Aba criativa**: adicione o item na lista da aba em `JadeTransmutavel.java`
   (procure por `accept(`).
6. Opcional: receita (abaixo) e loot.

## Alterar / criar um craft

Receitas são JSON em `data/jadetransmutavel/recipe/`, um arquivo por receita,
sem código. Exemplo real (`transmutable_heart.json`):

```json
{
  "type": "minecraft:crafting_shaped",
  "pattern": ["MSM", "SJS", "MSM"],
  "key": {
    "M": { "item": "jadetransmutavel:moon_log" },
    "S": { "item": "jadetransmutavel:moon_sap" },
    "J": { "item": "jadetransmutavel:green_jade" }
  },
  "result": { "id": "jadetransmutavel:transmutable_heart", "count": 1 }
}
```

Para mudar um craft existente, edite `pattern`/`key`/`result` do arquivo.
Para um novo, copie um arquivo, renomeie e ajuste. (Na 1.21.1 o resultado usa
`"id"`, não `"item"`.)

## Alterar um bloco

- Registro e propriedades: `JadeTransmutavel.java` (`BLOCKS.register(...)`) e
  classes em `block/`.
- Aparência: `blockstates/<bloco>.json` → `models/block/<bloco>.json` →
  `textures/block/<bloco>.png`.
- Drops: `data/jadetransmutavel/loot_table/blocks/<bloco>.json`.
- Ferramenta certa para minerar: tags em `data/minecraft/tags/block/`.

## Sons

1. Coloque o `.ogg` em `assets/jadetransmutavel/sounds/<categoria>/`.
2. Registre em `assets/jadetransmutavel/sounds.json` e em `sound/JadeSounds.java`
   (siga o padrão dos sons existentes).

## Entidades / mobs

- Lógica: `entity/` (`ElementalMob`, `StoneJadeGuardian`, projéteis).
- Aparência: `client/*Renderer.java` + `textures/entity/<mob>.png`.
- Registro + spawn egg + atributos: `JadeTransmutavel.java`
  (procure por `ENTITIES.register` e `EntityAttributeCreationEvent`).
- Nome: `entity.jadetransmutavel.<mob>` nos arquivos de lang.

## Balanceamento rápido

- Dano/velocidade das formas e tiers: `item/TransmutableItem.java`.
- Cooldown de combo: `combat/ComboCooldown.java`.
- Vida/dano dos mobs: método `createAttributes()` de cada entidade.
- Teclas: `client/JadeKeyMappings.java`.
- Qualidade dos efeitos: `client/JadeQuality.java`.

## Lançar uma versão

1. Mude `mod_version` no `gradle.properties`.
2. `./gradlew build` → `build/libs/OnyxUniverse-<versão>.jar`.
3. No GitHub, uma tag `v<versão>` dispara o workflow que compila e publica
   uma prerelease com o .jar.
