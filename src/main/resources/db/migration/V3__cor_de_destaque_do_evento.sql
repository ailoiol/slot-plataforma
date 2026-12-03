-- Cor de destaque do evento (cordão e faixa do crachá, botões da página pública).
-- Nula = cor padrão da plataforma.
ALTER TABLE evento ADD COLUMN cor_destaque varchar(7);
ALTER TABLE evento ADD CONSTRAINT evento_cor_destaque_check CHECK (cor_destaque ~ '^#[0-9a-f]{6}$');
