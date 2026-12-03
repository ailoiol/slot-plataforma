-- Fase 0 da plataforma do evento real.
-- 1. Papel global do usuário substitui o "tipo" fixo.
-- 2. Papéis por evento (evento_membro) isolam a administração de cada evento.
-- 3. Evento ganha vários dias, slug, local, capa e janela de inscrições;
--    o status passa a ser calculado, e só o cancelamento é guardado.
-- 4. Inscrição ganha um código único (base do QR Code) e o CPF só é único
--    entre inscrições ativas, permitindo nova inscrição após cancelar.

-- 1. Papel global -----------------------------------------------------------
ALTER TABLE usuario ADD COLUMN papel varchar(20) NOT NULL DEFAULT 'PARTICIPANTE';
UPDATE usuario SET papel = 'ORGANIZADOR' WHERE tipo = 'organizador';
ALTER TABLE usuario ADD CONSTRAINT usuario_papel_check
    CHECK (papel IN ('ADMIN', 'ORGANIZADOR', 'PARTICIPANTE'));
ALTER TABLE usuario DROP CONSTRAINT usuario_tipo_check;
ALTER TABLE usuario DROP COLUMN tipo;
-- Login é por email: contas antigas sem email recebem um placeholder inválido
UPDATE usuario SET email = 'sem-email-' || id || '@invalido.local' WHERE email IS NULL;
ALTER TABLE usuario ALTER COLUMN email SET NOT NULL;

-- 2. Membros do evento ------------------------------------------------------
CREATE TABLE evento_membro (
    id serial PRIMARY KEY,
    evento_id integer NOT NULL REFERENCES evento(id) ON DELETE CASCADE,
    usuario_id integer NOT NULL REFERENCES usuario(id),
    papel varchar(20) NOT NULL,
    criado_em timestamp NOT NULL DEFAULT now(),
    CONSTRAINT evento_membro_papel_check CHECK (papel IN ('ADMIN', 'EQUIPE')),
    CONSTRAINT uk_evento_membro UNIQUE (evento_id, usuario_id)
);
CREATE INDEX idx_evento_membro_usuario ON evento_membro(usuario_id);

INSERT INTO evento_membro (evento_id, usuario_id, papel)
SELECT id, organizador_id, 'ADMIN' FROM evento;

-- 3. Evento ampliado --------------------------------------------------------
ALTER TABLE evento RENAME COLUMN data_evento TO data_inicio;
ALTER TABLE evento ADD COLUMN data_fim timestamp;
UPDATE evento SET data_fim = data_inicio;
ALTER TABLE evento ALTER COLUMN data_fim SET NOT NULL;
ALTER TABLE evento ADD CONSTRAINT evento_periodo_check CHECK (data_fim >= data_inicio);

ALTER TABLE evento ADD COLUMN slug varchar(160);
UPDATE evento SET slug = trim(both '-' from regexp_replace(lower(titulo), '[^a-z0-9]+', '-', 'g')) || '-' || id;
ALTER TABLE evento ALTER COLUMN slug SET NOT NULL;
ALTER TABLE evento ADD CONSTRAINT uk_evento_slug UNIQUE (slug);
ALTER TABLE evento ADD CONSTRAINT evento_slug_check CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$');

ALTER TABLE evento ADD COLUMN local_nome varchar(150);
ALTER TABLE evento ADD COLUMN local_endereco varchar(255);
ALTER TABLE evento ADD COLUMN capa_url varchar(500);
ALTER TABLE evento ADD COLUMN inscricoes_inicio timestamp;
ALTER TABLE evento ADD COLUMN inscricoes_fim timestamp;

ALTER TABLE evento ADD COLUMN cancelado_em timestamp;
UPDATE evento SET cancelado_em = atualizado_em WHERE status = 'cancelado';
ALTER TABLE evento DROP CONSTRAINT evento_status_check;
ALTER TABLE evento DROP COLUMN status;

-- vagas_ocupadas passa a refletir só inscrições ativas (corrige dados antigos)
UPDATE evento e SET vagas_ocupadas = (
    SELECT count(*) FROM inscricao i WHERE i.evento_id = e.id AND i.status = 'ativa'
);

-- 4. Inscrição --------------------------------------------------------------
ALTER TABLE inscricao ADD COLUMN codigo uuid NOT NULL DEFAULT gen_random_uuid();
ALTER TABLE inscricao ADD CONSTRAINT uk_inscricao_codigo UNIQUE (codigo);

ALTER TABLE inscricao DROP CONSTRAINT uk_inscricao_cpf_evento;
CREATE UNIQUE INDEX uk_inscricao_cpf_evento_ativa
    ON inscricao (cpf_participante, evento_id) WHERE status = 'ativa';
CREATE INDEX idx_inscricao_evento ON inscricao(evento_id);
CREATE INDEX idx_inscricao_usuario ON inscricao(usuario_id);

-- Critérios e respostas somem junto com o evento/inscrição
ALTER TABLE resposta_criterio DROP CONSTRAINT IF EXISTS resposta_criterio_inscricao_id_fkey;
ALTER TABLE resposta_criterio ADD CONSTRAINT resposta_criterio_inscricao_id_fkey
    FOREIGN KEY (inscricao_id) REFERENCES inscricao(id) ON DELETE CASCADE;
ALTER TABLE resposta_criterio ADD CONSTRAINT uk_resposta_inscricao_criterio
    UNIQUE (inscricao_id, criterio_personalizado_id);
