# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

- **Participantes e responsáveis.** Público amplo de um encontro comunitário/religioso: famílias, todas as
  idades, níveis variados de familiaridade com tecnologia. Uma conta frequentemente inscreve outras pessoas
  (pai ou mãe inscrevendo filhos, alguém inscrevendo um familiar idoso). Usam principalmente o celular: para se
  inscrever, e durante o evento para ver a programação e mostrar o QR Code na entrada.
- **Equipe organizadora.** Administradores e equipe de cada evento. Usam o computador para configurar o evento,
  acompanhar inscritos e exportar dados; usam celular ou tablet na recepção para o check-in, com fila e pressa.
- **Administrador da plataforma.** Gerencia contas e quem pode criar eventos.

## Product Purpose

Plataforma para planejar, divulgar, administrar e executar eventos reais: página pública por evento,
inscrição com vagas limitadas e perguntas próprias, área do participante, programação, check-in diário e
gestão da equipe. Sucesso: um evento real de 5 dias (5 a 9/02/2027, mais de 500 participantes) acontecer
com inscrições abertas em 5/01/2027 e recepção sem fila travada.

## Positioning

Uma conta inscreve várias pessoas (o responsável e quem ele cuida), cada uma com seus próprios dados,
respostas e QR Code, e a equipe opera o evento todo no mesmo lugar onde as inscrições aconteceram.

## Operating Context

- Inscrição pelo celular, muitas vezes por pessoas pouco acostumadas a formulários longos.
- Recepção do evento: vários atendentes ao mesmo tempo, celular/tablet, conexão possivelmente instável.
- Evento de vários dias: presença registrada por dia.
- Dados pessoais reais (CPF, telefone) de mais de 500 pessoas: privacidade e LGPD importam.

## Capabilities and Constraints

- Stack: Java 21 + Spring Boot 4 (API REST, JWT, Flyway, PostgreSQL) e Next.js 16 + React 19 + Tailwind 4.
- Papéis: conta ADMIN / ORGANIZADOR / PARTICIPANTE; por evento, ADMIN ou EQUIPE.
- Eventos gratuitos, vagas limitadas, sem lista de espera, sem pagamento.
- Cada inscrição tem um código único que será o QR Code do check-in.
- Indefinido: nome do evento, hospedagem, domínio.

## Brand Commitments

- O evento é o protagonista para o participante. A marca SLOT fica discreta ("feito com SLOT") nas páginas
  públicas e aparece no painel da equipe.
- O evento ainda não tem nome definitivo, logo nem cores. A plataforma não deve inventar uma identidade para
  ele; cada evento informa capa e cor de destaque.
- Interface em português do Brasil.

## Evidence on Hand

Nenhum conteúdo real do evento ainda (nome, programação, palestrantes, fotos). Não fabricar depoimentos,
números de público ou parceiros.

## Product Principles

1. Quem se inscreve não pode errar sem perceber: confirmação clara, estado real vindo do servidor.
2. Funciona no celular de qualquer pessoa, com letra legível e alvos grandes.
3. A recepção é velocidade: menos toques, resposta imediata, sem ambiguidade.
4. Cada evento é isolado e tem a cara dele; a plataforma não compete com o evento.
5. Dados pessoais só aparecem para quem precisa deles.

## Accessibility & Inclusion

Público de todas as idades: WCAG 2.1 AA, texto base de pelo menos 16px, alvos de toque de 44px, contraste
alto também em ambiente externo com sol, não depender só de cor para status.
