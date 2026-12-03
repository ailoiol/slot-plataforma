---
name: SLOT
description: Inscrição, crachá e check-in de eventos, no mundo "Crachá de Encontro".
colors:
  evento-padrao: "#2f5fd0"
  sobre-evento: "#ffffff"
  mesa: "#e9ecef"
  mesa-funda: "#dde1e6"
  cracha: "#ffffff"
  tinta: "#1d1d1f"
  tinta-2: "#4a4b52"
  tinta-3: "#6b6d75"
  linha: "#d3d7dc"
  ok: "#0a7d5c"
  ok-fundo: "#e6f4ef"
  atencao-tinta: "#a33d00"
  atencao-fundo: "#fff1e8"
  erro: "#b42318"
  erro-fundo: "#fdecea"
typography:
  display:
    fontFamily: "Archivo, system-ui, sans-serif"
    fontSize: "clamp(2.6rem, 6vw, 4.25rem)"
    fontWeight: 800
    lineHeight: 1.02
    letterSpacing: "-0.03em"
  headline:
    fontFamily: "Archivo, system-ui, sans-serif"
    fontSize: "2rem"
    fontWeight: 800
    lineHeight: 1.25
    letterSpacing: "-0.015em"
  nome-cracha:
    fontFamily: "Archivo, system-ui, sans-serif"
    fontSize: "1.75rem"
    fontWeight: 800
    lineHeight: 1.05
    letterSpacing: "-0.02em"
  title:
    fontFamily: "Archivo, system-ui, sans-serif"
    fontSize: "1.6rem"
    fontWeight: 800
    lineHeight: 1.25
    letterSpacing: "-0.015em"
  body:
    fontFamily: "Atkinson Hyperlegible, system-ui, sans-serif"
    fontSize: "17px"
    fontWeight: 400
    lineHeight: 1.5
  body-longo:
    fontFamily: "Atkinson Hyperlegible, system-ui, sans-serif"
    fontSize: "18px"
    fontWeight: 400
    lineHeight: 1.625
  apoio:
    fontFamily: "Atkinson Hyperlegible, system-ui, sans-serif"
    fontSize: "15px"
    fontWeight: 400
    lineHeight: 1.5
  faixa:
    fontFamily: "Archivo, system-ui, sans-serif"
    fontSize: "14px"
    fontWeight: 800
    lineHeight: 1.5
    letterSpacing: "0.08em"
  rotulo-dado:
    fontFamily: "Atkinson Hyperlegible, system-ui, sans-serif"
    fontSize: "14px"
    fontWeight: 700
    lineHeight: 1.5
    letterSpacing: "0.06em"
rounded:
  controle: "10px"
  cracha: "18px"
  selo: "9999px"
spacing:
  campo: "6px"
  margem: "16px"
  cartao: "20px"
  grade: "24px"
  folha: "32px"
  secao: "48px"
components:
  button-primary:
    backgroundColor: "{colors.evento-padrao}"
    textColor: "{colors.sobre-evento}"
    rounded: "{rounded.controle}"
    padding: "0 20px"
    height: "44px"
  button-secondary:
    backgroundColor: "{colors.cracha}"
    textColor: "{colors.tinta}"
    rounded: "{rounded.controle}"
    padding: "0 20px"
    height: "44px"
  button-secondary-hover:
    backgroundColor: "{colors.mesa}"
  button-danger:
    backgroundColor: "{colors.cracha}"
    textColor: "{colors.erro}"
    rounded: "{rounded.controle}"
    padding: "0 20px"
    height: "44px"
  button-danger-hover:
    backgroundColor: "{colors.erro-fundo}"
  input:
    backgroundColor: "{colors.cracha}"
    textColor: "{colors.tinta}"
    rounded: "{rounded.controle}"
    padding: "0 14px"
    height: "48px"
  selo-ok:
    backgroundColor: "{colors.ok-fundo}"
    textColor: "{colors.ok}"
    rounded: "{rounded.selo}"
    padding: "4px 12px"
  selo-atencao:
    backgroundColor: "{colors.atencao-fundo}"
    textColor: "{colors.atencao-tinta}"
    rounded: "{rounded.selo}"
    padding: "4px 12px"
  selo-erro:
    backgroundColor: "{colors.erro-fundo}"
    textColor: "{colors.erro}"
    rounded: "{rounded.selo}"
    padding: "4px 12px"
  selo-neutro:
    backgroundColor: "{colors.mesa}"
    textColor: "{colors.tinta-2}"
    rounded: "{rounded.selo}"
    padding: "4px 12px"
  folha:
    backgroundColor: "{colors.cracha}"
    textColor: "{colors.tinta}"
    rounded: "{rounded.cracha}"
    padding: "20px"
  cracha-faixa:
    backgroundColor: "{colors.evento-padrao}"
    textColor: "{colors.sobre-evento}"
    typography: "{typography.faixa}"
    padding: "10px 20px"
  nav-item:
    textColor: "{colors.tinta-2}"
    rounded: "{rounded.controle}"
    padding: "0 12px"
    height: "44px"
  nav-item-active:
    backgroundColor: "{colors.cracha}"
    textColor: "{colors.tinta}"
---

<!-- Registrado a partir do build em frontend/app depois da revisão final. A revisão terminou com disposição "corrigir": 4 de 8 correções foram confirmadas; as outras 4 foram aplicadas e capturadas, mas não reavaliadas. Este documento descreve o que foi entregue; não é um atestado de aprovação completa. -->

# Design System: SLOT

## Overview

**Creative North Star: "Crachá de Encontro"**

Cada inscrição é um crachá de verdade, o objeto que a pessoa leva no peito: PVC branco com cantos arredondados e furo de prender, pendurado por um cordão na cor do evento, apoiado sobre o cinza-frio de uma mesa de credenciamento. A interface inteira fala esse vocabulário: superfícies brancas são crachás ou fichas sobre a mesa, a cor do evento só aparece onde num credenciamento real haveria cordão, faixa ou carimbo, e o resto é tinta quase preta.

O mundo é emprestado pelo evento, não pela plataforma. SLOT não tem cor própria; cada evento informa a sua, e o sistema calcula o texto legível sobre ela (branco ou tinta, o que der mais contraste). O azul padrão existe só como substituto enquanto o evento não define a dele; é azul de propósito, para nunca se confundir com o verde do estado "confirmado". A densidade é de balcão de atendimento: alvos de toque de 44px ou mais, texto base de 17px em uma fonte feita para legibilidade, uma ação por vez.

O mundo recusa o "ingresso" das plataformas de venda de ingressos: capa em gradiente roxo, botão em pílula, brilho de vitrine. Aqui é credencial, não bilhete.

**Key Characteristics:**
- Mesa cinza-fria, crachás e fichas em PVC branco, tinta quase preta.
- Uma cor por evento, aplicada como cordão, faixa, ação primária, foco e "hoje".
- Archivo 800 para nomes e títulos; Atkinson Hyperlegible para tudo que se lê ou preenche.
- Dois cantos: 18px para crachá, 10px para controle.
- Duas sombras suaves e frias; nenhuma outra profundidade.

## Colors

Neutros frios de credenciamento mais uma única cor emprestada do evento; as cores de estado aparecem sempre em par fundo-claro/tinta-escura.

### Primary
- **Cor do Evento** (`--evento`, padrão `evento-padrao`): o cordão, a faixa do crachá, a cabeça da página do evento, o botão primário, o anel de foco, o cursor e a seleção de texto, o dia de hoje na tira de presença e a barra de ocupação da equipe. Nunca é escrita no código como hex fixo: cada contexto de evento a define via `estiloDoEvento(cor)`, que também define `--sobre-evento`.
- **Sobre o Evento** (`--sobre-evento`): branco ou tinta, calculado por contraste para cada cor de evento. Todo texto ou ícone sobre a cor do evento usa este token.

### Neutral
- **Mesa de Credenciamento** (`mesa`): o chão de toda página, o fundo do cabeçalho (90% com desfoque), o fundo dos dias na tira do crachá, o hover dos botões secundários e o selo neutro.
- **Mesa Funda** (`mesa-funda`): estado pressionado do botão secundário e blocos de carregamento.
- **PVC do Crachá** (`cracha`): toda superfície que se levanta da mesa: crachás, fichas, cartões do mural, campos de formulário, item ativo da navegação.
- **Tinta** (`tinta`): texto principal, nomes, títulos e os módulos do QR Code.
- **Tinta Média** (`tinta-2`): descrições, metadados, navegação em repouso, cabeçalhos de tabela.
- **Tinta Clara** (`tinta-3`): rótulos de dados, "(opcional)", placeholders e ícones auxiliares, somente sobre PVC branco.
- **Linha** (`linha`): contorno de campos e botões secundários, divisórias de tabela, borda do cabeçalho, moldura do QR.

### Estados
- **Confirmado** (`ok` sobre `ok-fundo`): inscrições abertas, em andamento, inscrição confirmada.
- **Atenção** (`atencao-tinta` sobre `atencao-fundo`): esgotado e avisos que pedem cuidado.
- **Erro** (`erro` sobre `erro-fundo`): cancelado, mensagens de erro, botão de perigo, campo inválido.

### Named Rules
**The Cordão Rule.** A cor do evento só aparece onde um credenciamento real teria cor: cordão, faixa, ação primária, foco, "hoje" e indicadores de progresso. Ela nunca vira fundo de página fora da cabeça do evento e nunca é escrita como hex fixo; vem sempre de `estiloDoEvento`, que entrega o par `--evento` / `--sobre-evento`.

**The Sem Identidade Inventada Rule.** A plataforma não tem cor de marca. Fora de um contexto de evento a interface é só mesa, PVC e tinta; o azul padrão é substituto, não identidade.

**The PVC Branco Rule.** Tinta Clara só sobre PVC branco (5,2:1). Sobre a mesa ela fica abaixo de 4,5:1; ali use Tinta Média.

## Typography

**Display Font:** Archivo 600/800 (com system-ui, sans-serif)
**Body Font:** Atkinson Hyperlegible 400/700 (com system-ui, sans-serif)

**Character:** Archivo é a letra impressa no crachá: nomes, títulos e faixas, pesada e compacta. Atkinson Hyperlegible é a voz de atendimento, desenhada para quem lê com dificuldade, e cobre tudo que a pessoa lê, preenche ou toca.

### Hierarchy
- **Display** (800, 2.6rem no celular a 4.25rem a partir de 640px, 1.02, -0.03em): só o título do evento na cabeça da página do evento, até 18ch.
- **Headline** (800, 2rem no celular a 2.5rem a partir de 640px, leading-tight): título de página (`TituloPagina`, login, cadastro, inscrição). Variante compacta 1.6rem no celular.
- **Nome no Crachá** (800, 1.75rem a 2rem, 1.05, -0.02em, quebra em qualquer ponto): o nome da pessoa no crachá, a informação mais importante da tela.
- **Title** (800, 1.6rem; 1.25rem em seções de formulário e vazios): título de cartão no mural e de seções.
- **Body** (400/700, 17px, 1.5): todo o resto. Rótulos de campo e botões em 700.
- **Body Longo** (18px, 1.625, até 65ch): descrição do evento.
- **Apoio** (15px): dicas de campo, erros de campo, selos, contagens, "inscrição feita por".
- **Faixa** (Archivo 800, 14px, 0.08em, caixa alta): só dentro da faixa colorida do crachá e dos cartões do mural, carregando dado real (papel e período).
- **Rótulo de Dado** (Atkinson 700, 14px, 0.06em, caixa alta, Tinta Clara): o rótulo de cada par termo/valor ("Quando", "Onde") e cabeçalhos de tabela (0.05em, Tinta Média).

### Named Rules
**The Duas Vozes Rule.** Archivo para o que está impresso no crachá (nomes, títulos, faixa, números de dia); Atkinson para tudo que se lê em sequência ou se preenche. Nunca Atkinson em título, nunca Archivo em parágrafo.

**The Base 17 Rule.** O texto corrido começa em 17px e nenhum texto de leitura fica abaixo de 14px. A caixa alta é reservada a faixa, rótulo de dado e cabeçalho de tabela, sempre com dado real.

## Layout

Coluna única centrada sobre a mesa. Páginas largas limitam a 1152px (`max-w-6xl`), páginas de formulário a 576px (`max-w-xl`), e o crachá isolado a 384px. Margens laterais de 16px no celular e 24px a partir de 640px; topo de 24px no celular e 40px a partir de 640px.

O ritmo vertical segue a escala de espaçamento: 6px entre rótulo, campo e dica; 20px dentro de cartões; 24px entre cartões de grade e entre campos de formulário; 32px dentro de estados vazios; 48 a 56px entre grupos de eventos em "Minhas inscrições".

Mural: uma coluna no celular, duas a partir de 768px. Página do evento: a cabeça ocupa a largura toda e, a partir de 1024px, o conteúdo vira duas colunas (texto e uma ficha de 380px que sobe 64px sobre a cabeça e fica fixa ao rolar). No celular, o botão de inscrição vai para uma barra fixa no rodapé da tela, em PVC 95% com desfoque.

Os crachás de uma mesma conta formam um leque horizontal com rolagem por encaixe: cada crachá ocupa 86% da largura no celular (384px no desktop) e o próximo aparece na beirada; setas redondas e "Nome · 1 de 2" ficam abaixo.

## Elevation & Depth

Profundidade física e discreta: PVC branco apoiado sobre a mesa, com sombras frias tingidas de tinta. São só dois níveis. Superfícies coloridas não se levantam por sombra própria (exceto o botão primário, que é controle), e a mesa nunca tem sombra.

### Shadow Vocabulary
- **Crachá** (`box-shadow: 0 1px 2px rgb(29 29 31 / 0.06), 0 12px 32px -8px rgb(29 29 31 / 0.18)`): crachás, fichas (`Folha`), a ficha de inscrição da página do evento, estados vazios e o cartão do mural em hover.
- **Leve** (`box-shadow: 0 1px 2px rgb(29 29 31 / 0.06), 0 4px 12px -4px rgb(29 29 31 / 0.12)`): controles e cartões em repouso: botão primário, item ativo da navegação, cartões do mural, tabelas, setas do carrossel.
- **Furo** (`box-shadow: inset 0 1px 2px rgb(0 0 0 / 0.18)`): só o furo de prender no topo de um crachá.

### Named Rules
**The PVC sobre a Mesa Rule.** Só superfícies brancas se levantam, e só com as duas sombras do sistema. Hover levanta de Leve para Crachá; nada usa sombra dura, deslocada ou colorida.

## Shapes

Dois cantos com sentido: 18px (`cracha`) para tudo que é um crachá ou ficha que a pessoa poderia segurar, 10px (`controle`) para tudo que se opera (botões, campos, itens de navegação, avisos). A pílula completa fica restrita a selos de estado, ao furo de prender (56 × 10px) e às setas redondas de 44px. O cordão é uma tira de 56px de largura com listras verticais de 8px alternando a cor do evento e a mesma cor 18% clareada. Contornos são anéis internos de 1px em Linha, nunca bordas grossas.

**The Dois Cantos Rule.** Se dá para segurar, 18px; se dá para tocar, 10px. Botões de ação nunca são pílulas.

## Components

### Buttons
Firmes e calmos, com peso de texto em vez de enfeite.
- **Shape:** canto de controle (10px), altura mínima de 44px (52px com texto 18px no botão "Fazer inscrição"), 20px laterais, Atkinson 700, ícone de 20px opcional com 8px de espaço.
- **Primário:** cor do evento com Sobre o Evento e sombra Leve. Hover clareia 10% por brilho, pressionado escurece 5%; transição de 150ms.
- **Secundário:** PVC com anel de 1px em Linha e texto Tinta; hover em Mesa, pressionado em Mesa Funda.
- **Perigo:** PVC com texto Erro e anel Erro a 40%; hover em Erro Fundo.
- **Discreto:** texto Tinta Média sublinhado em Linha, 4px laterais; hover escurece texto e sublinhado.
- **Desativado:** 55% de opacidade, cursor bloqueado, sem sombra. **Carregando:** spinner de 20px antes do rótulo.

### Selos (chips de estado)
- **Style:** pílula, 4px × 12px, Atkinson 700 15px, ícone de 16px com traço 2.5 sempre antes do texto, nos pares ok / atenção / erro / neutro.
- **Mapeamento:** o estado do evento escolhe o tom (`TOM_STATUS`): abertas e em andamento são ok; esgotado é atenção; cancelado é erro; em breve, encerradas e encerrado são neutros.

### Avisos
Caixa com canto de controle e padding de 16px no par de cores do tom, ícone de 20px, título em 700 Tinta e corpo em Tinta Média. Erro anuncia como `alert`, os demais como `status`.

### Cards / Containers
- **Corner Style:** 18px.
- **Background:** PVC branco sobre a mesa.
- **Shadow Strategy:** Crachá para fichas e crachás; Leve para cartões de lista e tabelas.
- **Border:** nenhuma; o contraste PVC/mesa e a sombra fazem o contorno.
- **Internal Padding:** 20px (24px a partir de 640px em seções de formulário; 32px em estados vazios).
- **Cartão do mural:** faixa do evento no topo (período à esquerda, seta que desliza 4px no hover), título 1.6rem, descrição em duas linhas, local e vagas com ícones, selo de estado.

### Inputs / Fields
- **Style:** PVC, anel interno de 1px em Linha, canto de 10px, altura mínima de 48px, 14px laterais, texto de 17px.
- **Hover:** anel em Tinta Clara. **Focus:** anel de 2px na cor do evento, sem contorno extra.
- **Error:** anel de 2px em Erro e mensagem 15px 700 em Erro abaixo; **Disabled:** fundo Mesa.
- **Campo:** rótulo em 700 acima, "(opcional)" em Tinta Clara, dica 15px em Tinta Média, 6px entre as partes.

### Navigation
Cabeçalho fixo em Mesa 90% com desfoque e borda inferior em Linha. Itens com ícone de 20px e texto 700 em Tinta Média (15px no celular, 17px a partir de 640px, com rótulos encurtados no celular); hover e ativo viram uma pequena ficha de PVC com Tinta, e o ativo ganha sombra Leve. Rodapé com "feito com SLOT" em 14px, SLOT em Archivo 800.

### Crachá (assinatura)
O objeto central do sistema. De cima para baixo: o cordão listrado na cor do evento (32px por padrão, 44px no carrossel) entrando 8px atrás do crachá; o corpo em PVC com canto de 18px e sombra Crachá; o furo de prender; a faixa de largura total na cor do evento com "Participante · período" na tipografia Faixa; o nome da pessoa em Nome no Crachá; "Inscrição feita por" em Apoio; o QR Code de 196px em tinta sobre branco, numa moldura branca com canto de controle (10px), 12px de padding e anel em Linha; e, para eventos de vários dias, a tira de dias (fichas de 44px de largura em Mesa com canto de controle, dia da semana em Archivo 14px e número em 800 16px), com o dia de hoje na cor do evento e a palavra "hoje" no lugar do dia da semana, para não depender só da cor. Crachá cancelado perde a cor (vira Tinta Clara), perde o QR e diz "Inscrição cancelada" na faixa.

A mesma linguagem se repete fora do crachá: a cabeça da página do evento é a faixa em tamanho de página (cor do evento, ou capa com véu escuro de baixo para cima), a ficha de inscrição tem o furo de prender, e o formulário da equipe mostra a faixa como prévia da cor escolhida.

## Do's and Don'ts

### Do:
- **Do** envolver todo contexto de evento em `estiloDoEvento(cor)` e usar `--evento` / `--sobre-evento` em par.
- **Do** manter a cor do evento nos papéis de cordão, faixa, ação primária, foco e "hoje".
- **Do** apresentar todo estado com ícone e texto juntos, no par fundo/tinta do tom.
- **Do** usar 18px para crachás e fichas, 10px para controles, e as duas sombras do sistema.
- **Do** manter alvos de toque com 44px ou mais e texto corrido em 17px.
- **Do** usar Tinta Clara apenas sobre PVC branco.

### Don't:
- **Don't** usar capa em gradiente roxo, botão em pílula ou qualquer estética de ingresso de plataforma de tickets.
- **Don't** escrever a cor de um evento como hex fixo nem inventar uma cor de marca para a SLOT; nas páginas públicas a marca é só "feito com SLOT".
- **Don't** comunicar estado só pela cor.
- **Don't** usar sombras duras, deslocadas ou coloridas, nem bordas grossas.
- **Don't** usar Archivo em texto corrido nem caixa alta fora da faixa, do rótulo de dado e do cabeçalho de tabela.
- **Don't** pôr Tinta Clara sobre a mesa.
