#!/usr/bin/env bash
# Cria contas e um evento de teste no banco de DESENVOLVIMENTO (slot_plataforma).
# Uso: ./scripts/seed-dev.sh   (com a API rodando em localhost:8080)
# Contas criadas (senha de todas: senha-dev-123):
#   admin@slot.dev         -> ADMIN da plataforma (vê e administra todos os eventos e usuários)
#   organizadora@slot.dev  -> ORGANIZADOR; administra o evento de teste que cria
#   participante@slot.dev  -> PARTICIPANTE
set -euo pipefail
API=${API:-http://localhost:8080}
PSQL=${PSQL:-/Applications/Postgres.app/Contents/Versions/latest/bin/psql}
SENHA="senha-dev-123"

cadastrar() { # nome cpf telefone email
  curl -s -o /dev/null -w "%{http_code} cadastro $4\n" -H 'Content-Type: application/json' \
    -d "{\"nome\":\"$1\",\"cpf\":\"$2\",\"telefone\":\"$3\",\"email\":\"$4\",\"senha\":\"$SENHA\"}" "$API/usuarios"
}
cadastrar "Olivia Organizadora" "714.602.380-01" "61991110000" "organizadora@slot.dev"
cadastrar "Paulo Participante" "248.438.034-80" "61992220000" "participante@slot.dev"
cadastrar "Ada Administradora" "111.444.777-35" "61993330000" "admin@slot.dev"

"$PSQL" -h localhost -p 15432 -U postgres -d slot_plataforma -qc \
  "UPDATE usuario SET papel = 'ORGANIZADOR' WHERE email = 'organizadora@slot.dev';
   UPDATE usuario SET papel = 'ADMIN' WHERE email = 'admin@slot.dev'"

TOKEN=$(curl -s -H 'Content-Type: application/json' \
  -d "{\"email\":\"organizadora@slot.dev\",\"senha\":\"$SENHA\"}" "$API/auth/login" \
  | python3 -c "import json,sys; print(json.load(sys.stdin)['token'])")

EVENTO=$(curl -s -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' -d '{
  "titulo":"Encontro de Tecnologia 2027",
  "descricao":"Cinco dias de palestras, oficinas e networking.",
  "dataInicio":"2027-02-05T08:00:00","dataFim":"2027-02-09T18:00:00",
  "localNome":"Centro de Convenções Ulysses Guimarães","localEndereco":"Eixo Monumental, Brasília - DF",
  "vagasTotais":600}' "$API/eventos" | python3 -c "import json,sys; print(json.load(sys.stdin)['id'])")
curl -s -o /dev/null -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"campo":"Tamanho da camiseta","obrigatorio":true}' "$API/eventos/$EVENTO/criterios"
echo "Evento de teste criado: id $EVENTO"
