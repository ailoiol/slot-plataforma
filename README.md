# SLOT · Plataforma de eventos

Inscrições, programação e check-in para eventos reais. Evoluída a partir do projeto de estágio
(tag `v0.3-estagio` no repositório original).

- **API:** Java 21 · Spring Boot 4 · Spring Security (JWT) · Flyway · PostgreSQL
- **Web:** Next.js 16 · React 19 · TypeScript · Tailwind 4

## Rodar localmente

Pré-requisitos: Java 21, Node 20+, PostgreSQL na porta 15432 (Postgres.app).

```bash
createdb -h localhost -p 15432 -U postgres slot_plataforma
createdb -h localhost -p 15432 -U postgres slot_plataforma_test
./mvnw spring-boot:run -Dspring-boot.run.profiles=local   # API em :8080, aplica as migrations
cd frontend && npm ci && npm run dev                       # web em :3000
./scripts/seed-dev.sh                                      # contas e evento de teste
```

Testes da API (usam o banco `slot_plataforma_test`, limpo a cada teste):

```bash
./mvnw test
```

## Configuração (variáveis de ambiente)

| Variável | Padrão (dev) | Produção |
|---|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Postgres local | obrigatórias |
| `JWT_SECRET` | segredo de desenvolvimento | **obrigatória**, 32+ caracteres aleatórios |
| `JWT_EXPIRACAO_HORAS` | 12 | — |
| `ADMIN_EMAIL` | vazio | email da conta que vira admin da plataforma ao subir |
| `CORS_ORIGENS` | `http://localhost:3000` | domínio do frontend |
| `NEXT_PUBLIC_API_URL` (frontend) | `http://localhost:8080` | URL pública da API |

## Permissões

| Papel | Onde vale | Pode |
|---|---|---|
| `ADMIN` (usuário) | plataforma | tudo, em todos os eventos; listar usuários e mudar papéis |
| `ORGANIZADOR` (usuário) | plataforma | criar eventos (vira `ADMIN` do evento criado) |
| `PARTICIPANTE` (usuário) | plataforma | se inscrever e inscrever outras pessoas; ver as próprias inscrições |
| `ADMIN` (membro) | um evento | editar e cancelar o evento, perguntas, equipe; ver inscritos |
| `EQUIPE` (membro) | um evento | ver inscritos (e, nas próximas fases, fazer check-in) |

Toda conta nova nasce `PARTICIPANTE`. A tela `/admin` (só para `ADMIN`) mostra os números da plataforma,
os próximos eventos e as contas, e é onde se promove alguém a organizador. Ninguém altera o próprio papel,
e uma mudança de papel vale na hora (os papéis são lidos do banco, não só do token). O backend identifica o usuário só pelo token: ids enviados
no corpo da requisição são ignorados. As checagens por evento ficam em `AutorizacaoService`.

## API

Público: `GET /eventos`, `GET /eventos/{id}`, `GET /eventos/slug/{slug}`, `GET /eventos/{id}/criterios`,
`GET /eventos/{id}/sessoes` (programação, sem observações internas),
`POST /usuarios` (cadastro), `POST /auth/login`.

Autenticado:

| Rota | Quem |
|---|---|
| `GET /auth/eu`, `PUT /usuarios/eu` | a própria conta |
| `POST /eventos/{id}/inscricoes` | qualquer conta |
| `GET /inscricoes/minhas`, `POST /inscricoes/{id}/cancelar` | responsável pela inscrição |
| `GET /inscricoes/{id}`, `GET /inscricoes/{id}/respostas` | responsável ou equipe do evento |
| `GET /eventos/meus` | membros (lista os eventos de que a pessoa faz parte) |
| `GET /eventos/{id}/inscricoes?busca=&status=&ordenar=&direcao=&pagina=&tamanho=` (paginado) | equipe do evento |
| `GET /eventos/{id}/inscricoes/exportar?formato=csv\|xlsx` (mesmos filtros) | equipe do evento |
| `GET /eventos/{id}/sessoes/equipe` (com observações internas e conflitos de sala), `GET /eventos/{id}/membros` | equipe do evento |
| `PUT /eventos/{id}/inscricoes/{inscricaoId}` (corrigir dados do inscrito), `POST/PUT/DELETE /eventos/{id}/sessoes…` | admin do evento |
| `POST /eventos` | `ORGANIZADOR` ou `ADMIN` |
| `PUT /eventos/{id}`, `POST /eventos/{id}/cancelar`, `POST/PUT/DELETE /eventos/{id}/criterios…`, `POST/DELETE /eventos/{id}/membros…` | admin do evento |
| `GET /usuarios?busca=&papel=&pagina=&tamanho=` (paginado), `PUT /usuarios/{id}/papel`, `GET /admin/resumo` | admin da plataforma |

Erros sempre no formato `{"erro": "mensagem"}` (validação inclui `"campos"`): 400 dado inválido,
401 sem login, 403 sem permissão, 404 não encontrado, 409 regra de negócio.

## Regras de negócio

- **Status do evento é calculado**, não guardado: em breve → aberto → esgotado / inscrições
  encerradas → em andamento → encerrado; ou cancelado.
- **Vagas:** a inscrição trava a linha do evento (`SELECT … FOR UPDATE`), então inscrições
  simultâneas nunca passam do limite (há teste com 8 pessoas disputando 3 vagas).
- **CPF** validado pelos dígitos verificadores; um CPF só pode ter uma inscrição **ativa** por evento
  (pode voltar a se inscrever depois de cancelar).
- **Cancelamento** pelo responsável até 2h antes do início; libera a vaga.
- **Cancelar o evento** cancela todas as inscrições na mesma transação.
- Perguntas obrigatórias precisam de resposta; respostas a perguntas de outro evento são recusadas;
  pergunta com respostas não pode ser apagada.
- Cada inscrição tem um `codigo` (UUID) único: será o conteúdo do QR Code do check-in.
- Datas no fuso `America/Sao_Paulo` (configurável em `app.fuso-horario`).

- **Programação:** atividades precisam cair dentro dos dias do evento. Mesma sala com horários
  sobrepostos é sinalizada como conflito (aviso para a equipe, não bloqueio).
- **Planilha:** busca sem acento por nome do participante, nome/email do responsável ou trecho do CPF;
  a exportação (CSV com `;` e BOM para o Excel brasileiro, ou XLSX) respeita os filtros e neutraliza
  valores que começam com `= + - @` para não virarem fórmula.

## Migrations

`src/main/resources/db/migration`. `V1` é o schema herdado; `V3` adiciona a cor do evento; `V4`, a programação (`sessao`); `V2` introduz papéis, equipe por evento,
evento de vários dias com slug/local/capa/janela de inscrição e o código da inscrição. Um banco que
já tinha o schema antigo é reconhecido como V1 (`baseline-on-migrate`) e só recebe a V2.
