-- Check-in: uma presença por inscrição por dia do evento.
-- A UNIQUE é o que impede check-in duplo quando dois atendentes leem o mesmo QR ao mesmo tempo.
CREATE TABLE presenca (
    id serial PRIMARY KEY,
    inscricao_id integer NOT NULL REFERENCES inscricao(id) ON DELETE CASCADE,
    dia date NOT NULL,
    registrado_em timestamp NOT NULL DEFAULT now(),
    registrado_por integer REFERENCES usuario(id) ON DELETE SET NULL,
    CONSTRAINT presenca_inscricao_dia_unica UNIQUE (inscricao_id, dia)
);
