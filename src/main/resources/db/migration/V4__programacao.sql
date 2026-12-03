-- Programação do evento: sessões com horário, sala, responsável e palestrantes.
-- observacoes_internas nunca aparece para participantes.
CREATE TABLE sessao (
    id serial PRIMARY KEY,
    evento_id integer NOT NULL REFERENCES evento(id) ON DELETE CASCADE,
    titulo varchar(150) NOT NULL,
    descricao text,
    inicio timestamp NOT NULL,
    fim timestamp NOT NULL,
    local varchar(120),
    categoria varchar(60),
    responsavel varchar(150),
    palestrantes varchar(500),
    observacoes_internas text,
    criado_em timestamp NOT NULL DEFAULT now(),
    atualizado_em timestamp NOT NULL DEFAULT now(),
    CONSTRAINT sessao_horario_check CHECK (fim > inicio)
);
CREATE INDEX idx_sessao_evento_inicio ON sessao(evento_id, inicio);
