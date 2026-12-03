-- Schema herdado do projeto de estágio (tag v0.3-estagio), extraído com pg_dump.
-- Não alterar: mudanças entram em novas migrations.

CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE usuario (
    id serial PRIMARY KEY,
    nome varchar(150) NOT NULL,
    cpf varchar(14) NOT NULL UNIQUE,
    telefone varchar(15) NOT NULL,
    email varchar(150) UNIQUE,
    senha_hash varchar(255) NOT NULL,
    tipo varchar(20) NOT NULL,
    perfil_completo boolean NOT NULL DEFAULT false,
    criado_em timestamp NOT NULL DEFAULT now(),
    atualizado_em timestamp NOT NULL DEFAULT now(),
    CONSTRAINT usuario_cpf_check CHECK (cpf ~ '^\d{3}\.\d{3}\.\d{3}-\d{2}$'),
    CONSTRAINT usuario_nome_check CHECK (nome ~ '^[A-Za-zÀ-ÿ]+ [A-Za-zÀ-ÿ]+.*$'),
    CONSTRAINT usuario_telefone_check CHECK (telefone ~ '^\(\d{2}\) \d{5}-\d{4}$'),
    CONSTRAINT usuario_tipo_check CHECK (tipo IN ('participante', 'organizador'))
);

CREATE TABLE evento (
    id serial PRIMARY KEY,
    organizador_id integer NOT NULL REFERENCES usuario(id),
    titulo varchar(150) NOT NULL,
    descricao text,
    data_evento timestamp NOT NULL,
    vagas_totais integer NOT NULL,
    vagas_ocupadas integer NOT NULL DEFAULT 0,
    status varchar(20) NOT NULL DEFAULT 'aberto',
    criado_em timestamp NOT NULL DEFAULT now(),
    atualizado_em timestamp NOT NULL DEFAULT now(),
    CONSTRAINT evento_status_check CHECK (status IN ('aberto', 'fechado', 'cancelado')),
    CONSTRAINT evento_vagas_totais_check CHECK (vagas_totais > 0)
);

CREATE TABLE criterio_personalizado (
    id serial PRIMARY KEY,
    evento_id integer NOT NULL REFERENCES evento(id),
    campo varchar(100) NOT NULL,
    obrigatorio boolean NOT NULL DEFAULT true
);

CREATE TABLE inscricao (
    id serial PRIMARY KEY,
    usuario_id integer NOT NULL REFERENCES usuario(id),
    evento_id integer NOT NULL REFERENCES evento(id),
    status varchar(20) NOT NULL DEFAULT 'ativa',
    criado_em timestamp NOT NULL DEFAULT now(),
    atualizado_em timestamp NOT NULL DEFAULT now(),
    nome_participante varchar(150) NOT NULL DEFAULT '',
    cpf_participante varchar(14) NOT NULL DEFAULT '',
    telefone_participante varchar(15),
    CONSTRAINT inscricao_status_check CHECK (status IN ('ativa', 'cancelada')),
    CONSTRAINT uk_inscricao_cpf_evento UNIQUE (cpf_participante, evento_id)
);

CREATE TABLE resposta_criterio (
    id serial PRIMARY KEY,
    inscricao_id integer NOT NULL REFERENCES inscricao(id),
    criterio_personalizado_id integer NOT NULL REFERENCES criterio_personalizado(id),
    valor varchar(255) NOT NULL
);
