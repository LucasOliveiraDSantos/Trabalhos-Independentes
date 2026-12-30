# Estudo de animação de personagem — Soul Heart (NeoForge 1.21.1)

Notas práticas de pesquisa (2026-12-30), baseadas só em documentação pública.
Nenhum código proprietário copiado; Epic Fight / Weapons of Miracles entram
só como conceito de design (moveset/combo), Actions & Stuff só como referência
visual (Bedrock, pago e fechado).

## 1. Player Animator (KosmX, MIT) + bendy-lib

- Biblioteca de keyframes para o modelo do jogador: 6 partes (cabeça, tronco,
  braço E/D, perna E/D) + osso "body" (corpo inteiro).
- Transformações suportadas: posição (offset), rotação, escala e **bend**
  (dobrar o membro no meio, cotovelo/joelho) — bend só aparece com bendy-lib.
- Animações em JSON formato GeckoLib ou Emotecraft, em
  `assets/<modid>/player_animations/`, carregadas via
  `PlayerAnimationRegistry.getAnimation(...)` e tocadas com
  `KeyframeAnimationPlayer` numa camada do `AnimationStack`
  (`PlayerAnimationAccess.getPlayerAnimLayer(player).addAnimLayer(...)`).
- Camadas (layers) com prioridade e modifiers: dá para empilhar movimento
  (base) + combate (por cima) + ajuste (ex.: segurar item), cada camada
  controlando só as partes que declara. É o jeito certo de não brigar com
  o vanilla nem com outros mods.
- Easings de easings.net por keyframe: usar easeOutCubic na entrada do golpe,
  easeInOut em loop de natação/corrida.
- Não fazer shadow da lib (não carrega duas vezes); jar-in-jar (JarJar) é o
  caminho no NeoForge — já embutimos a 2.0.4 assim na 0.2.44.
- Autor parou o desenvolvimento ativo e indica PAL (Player Animation Library)
  para projetos novos; para 1.21.1 a 2.0.4 está estável e serve.

Fontes: README público do projeto KosmX/minecraftPlayerAnimator (GitHub) e
páginas públicas da lib.

## 2. Membros conectados (o problema nº 1 do nosso mod)

- No `PlayerModel` vanilla, cabeça/tronco/braços/pernas são `ModelPart`
  **separadas, sem hierarquia**: girar o tronco NÃO move braços, cabeça nem
  pernas. Foi a causa de "tronco girando 360° e o corpo parado" e das pernas
  desconectadas no voo/slide.
- Regra prática ("teia de articulação" que o Luc pediu):
  1. Toda rotação de tronco (xRot/yRot/zRot) é aplicada **igual** em cabeça,
     braços e (proporcional) pernas, no mesmo frame.
  2. Overlay copia a base: `jacket.copyFrom(body)`, `hat.copyFrom(head)`,
     sleeves/pants idem — senão a camada externa fica para trás.
  3. Para deitar o corpo inteiro (voo/slide), preferir o osso "body" do
     Player Animator (gira tudo junto em volta de um pivô) em vez de somar
     xRot peça por peça. Se for no mixin, somar o mesmo ângulo em todas as
     peças e compensar o `y` de cada uma para não afundar no chão.
  4. Pose absoluta (`=`) sobrescreve o vanilla; pose aditiva (`+=`) soma e
     costuma ficar sutil demais ou dobrada. Voo/slide/combate = absoluta;
     corrida/idle = aditiva leve sobre o vanilla.
  5. Aplicar pose no **TAIL** de `PlayerModel.setupAnim` (mixin); evento de
     render é sobrescrito pelo setupAnim vanilla depois.
- Bend (bendy-lib) resolve cotovelo/joelho sem peça nova: slide com perna
  dobrada, natação com braço dobrado na recuperação, escalada com joelho.

## 3. Nadar — crawl olímpico

- Ciclo alternado: um braço entra na água esticado à frente (xRot ≈ -3.0),
  puxa para baixo/trás (xRot → 0.6) com bend leve; o outro recupera **por
  cima** da cabeça dobrado (bend alto) e estica na entrada. Nunca braço
  abrindo para a lateral (foi o erro da 0.2.39).
- Tronco rola levemente no eixo z (±0.15 rad) acompanhando o braço que puxa;
  cabeça estável, olhando para frente/baixo.
- Pernas: batida alternada curta e rápida (flutter kick, ±0.45 rad), joelho
  quase reto (bend pequeno), frequência ~2× a dos braços.
- Frequência do ciclo escala com a velocidade na água; parado na água =
  flutuar suave (braços remando devagar), não crawl.

## 4. Escalar escada de mão (ladder) e escada normal (stairs)

- Ladder: corpo colado na parede, tronco levemente inclinado para frente;
  braços alternam alcançando acima da cabeça (xRot -2.6 → -1.2) e pernas
  alternam no ritmo oposto (braço D + perna E juntos, como escalada real).
  Subir vs descer inverte a fase; parado na escada = segurar (pose estática
  com micro-balanço), não continuar o ciclo.
- Detectar: `player.onClimbable()` / bloco em `BlockTags.CLIMBABLE`;
  direção pela velocidade vertical (`deltaMovement.y`).
- Stairs (escada de blocos): é corrida/andada normal com leve inclinação do
  tronco e joelho mais alto (bend na perna que sobe); descer = tronco um
  pouco para trás, passos mais curtos. Não precisa de pose própria completa,
  só ajuste sobre a corrida.

## 5. Voo criativo — parado vs rápido

- Parado (hover): corpo em pé, braços para baixo levemente abertos com
  batida suave, pernas juntas e relaxadas, micro-flutuação vertical.
  (Aprovado pelo Luc na 0.2.40 — não mexer.)
- Rápido: transição por velocidade horizontal; corpo deita progressivo até
  horizontal (Superman): braço direito esticado à frente, esquerdo junto ao
  corpo, pernas juntas atrás, cabeça olhando para frente (compensar o xRot
  do tronco na cabeça para não olhar para o chão).
- Inclinar nas curvas (roll zRot proporcional à mudança de direção) e
  pitch acompanhando subir/descer. Transição suave (blend ~0.3–0.45/frame),
  nunca corte seco entre parado e deitado.

## 6. Ataque com as duas mãos / combos manuais

- Conceito Epic Fight/WoM (só design): cada arma tem moveset = cadeia de
  golpes (ex.: foice Antitheus = 4 giros amplos), dash attack, ataque aéreo,
  skill. Golpe é compromisso: animação inteira toca, clique durante a janela
  final enfileira o próximo golpe da cadeia (input buffer), fora da janela
  ignora. Isso é **manual**: o jogador comanda cada golpe; nada de auto-combo
  nem troca automática de ferramenta (decisão do Luc, já removida).
- Nossa implementação: contador de combo por forma da ferramenta, janela de
  buffer ~40% finais da animação, reset se passar ~0.8s sem clicar.
  Cada golpe = keyframes próprios (windup curto → arco amplo → recovery),
  corpo inteiro girando junto (regra da seção 2), trilha de partículas no arco.
- Soco mão vazia: alterna direita/esquerda a cada clique, giro de tronco
  acompanhando o braço que soca, outro braço guarda junto ao peito.
- Espada: cortes alternando lado (direita→esquerda→vertical), foice: giros
  amplos de 360° com o corpo, dash = avanço com giro, aéreo = guillotine
  (descida girando) — replicar o *ritmo*, animações desenhadas por nós.

## 7. Quebrar bloco vs atacar

- Distinguir pelo alvo no clique/segurar: `Minecraft.getInstance().hitResult`
  — `HitResult.Type.BLOCK` = minerando (animação de picareta/pá, golpes
  curtos e repetidos mirando o bloco); `Type.ENTITY` ou `MISS` = ataque
  (combo da seção 6). Também `player.swinging` + `getAttackAnim(partial)`
  dá o progresso do swing vanilla para sincronizar.
- Minerando: não avançar combo, não girar o corpo inteiro; braço bate no
  ritmo do vanilla, tronco inclina leve para o bloco.
- Atacando no ar (MISS): combo avança igual (whiff), como nos jogos de ação.

## 8. Slide (resumo do que já aprendemos)

- Keyframes entrada → deslize → saída interpolados (24 quadros), sem truque
  de Pose.SWIMMING (causava bug de trapdoor/afundar).
- Pose final: ombro para trás, mão direita no chão de suporte, esquerda
  para cima equilibrando, perna direita esticada à frente, esquerda dobrada
  (bend) de equilíbrio; corpo baixo sem afundar as pernas no chão.
- Câmera em 1ª pessoa abaixa junto (altura do olho ~1 bloco) para imersão.

## 9. Checklist ao criar qualquer animação nova

1. Corpo inteiro conectado? (tronco+ cabeça+braços+pernas+overlays juntos)
2. Pose absoluta ou aditiva — escolhida de propósito?
3. Entrada, meio e saída com easing, sem corte seco?
4. Funciona parado, andando e rápido (transições por velocidade)?
5. 1ª pessoa: câmera/braço acompanham sem quebrar?
6. Não briga com armadura de rosas/dracônica nem com o HUD (congelados)?
7. Testar em jogo é do Luc; entregar jar a cada item, um de cada vez.
