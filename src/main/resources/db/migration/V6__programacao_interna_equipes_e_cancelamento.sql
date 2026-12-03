-- Programação interna (montagem, ensaios, reuniões): lista à parte, só a equipe vê.
ALTER TABLE sessao ADD COLUMN interna boolean NOT NULL DEFAULT false;

-- Cancelamento feito pela administração do evento: o motivo aparece para o participante.
ALTER TABLE inscricao ADD COLUMN motivo_cancelamento text;

-- Equipes de trabalho dentro de um evento (Recepção, Mídia...). Membros vêm de evento_membro.
CREATE TABLE equipe (
    id serial PRIMARY KEY,
    evento_id integer NOT NULL REFERENCES evento(id) ON DELETE CASCADE,
    nome varchar(80) NOT NULL,
    descricao text,
    criado_em timestamp NOT NULL DEFAULT now(),
    CONSTRAINT equipe_nome_unico UNIQUE (evento_id, nome)
);

CREATE TABLE equipe_membro (
    equipe_id integer NOT NULL REFERENCES equipe(id) ON DELETE CASCADE,
    usuario_id integer NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    PRIMARY KEY (equipe_id, usuario_id)
);

-- Quadro interno de cada equipe: o que fazer (TAREFA) e ideias de conteúdo (IDEIA).
CREATE TABLE equipe_nota (
    id serial PRIMARY KEY,
    equipe_id integer NOT NULL REFERENCES equipe(id) ON DELETE CASCADE,
    tipo varchar(10) NOT NULL CHECK (tipo IN ('TAREFA', 'IDEIA')),
    texto text NOT NULL,
    concluida boolean NOT NULL DEFAULT false,
    autor_id integer REFERENCES usuario(id) ON DELETE SET NULL,
    criado_em timestamp NOT NULL DEFAULT now(),
    atualizado_em timestamp NOT NULL DEFAULT now()
);
CREATE INDEX idx_equipe_nota_equipe ON equipe_nota(equipe_id, criado_em);
