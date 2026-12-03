---
version: 1
slug: "frontend-app"
primary_target: "frontend/app"
related_targets: []
---

# Surface brief: SLOT (participante e equipe)

Escopo: telas do participante (mural, página do evento, inscrição, minhas inscrições/crachá) e telas da equipe. Modo: Operate (a página pública do evento usa o mesmo mundo, com a capa e a cor do evento).
Público e tarefa: famílias no celular se inscrevem e mostram o QR na entrada; equipe opera no computador e na recepção.
Restrições: evento sem identidade própria ainda; cada evento informa capa e cor de destaque. SLOT discreta.

## Direction contract

THESIS: Cada inscrição é um crachá de encontro, o objeto que a pessoa leva no peito; recusa o "ingresso" de plataforma de tickets com capa em gradiente roxo e botão pílula.

OWN-WORLD: Chão cinza-frio de mesa de credenciamento (#e9ecef), crachás em PVC branco com cantos de 18px e furo de prender no topo, tinta quase preta (#1d1d1f). A cor do evento é o cordão e a faixa do crachá (padrão verde #0a7d5c); laranja #ff6a13 só para atenção. Archivo 800 para nomes e títulos, Atkinson Hyperlegible para todo o resto, base 17px.

STORY: O responsável entende que cada pessoa da família tem o próprio crachá, confirmado pelo servidor; na entrada, abre o crachá e mostra o QR. A equipe lê listas limpas no mesmo vocabulário de faixas e selos.

FIRST VIEWPORT: Celular, minhas inscrições: barra com o nome do evento; cordão na cor do evento descendo até o crachá centralizado, que ocupa a tela: furo, faixa "Participante · 5 a 9 fev", nome em Archivo 32px, "Inscrito por", QR de ~190px, tira dos dias do evento; abaixo, a troca entre as pessoas da conta (deslizar ou setas).

FORM: Escolha do usuário, minha 1ª opção da lista (Crachá de Encontro); seed:f667013aaaf97aed. Movimento-assinatura: o crachá com cordão e faixa na cor do evento, que troca de pessoa com rolagem por encaixe.

FINISH: unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance
