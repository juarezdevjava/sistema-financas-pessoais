-- Tabela categorias
CREATE TABLE categoria (
	id BIGSERIAL NOT NULL PRIMARY KEY,  -- BIGSERIAL PRIMARY KEY,
	nome VARCHAR(255) NOT NULL,
	tipo_categoria VARCHAR(9) NOT NULL,
	descricao VARCHAR(255)
	-- CONSTRAINT categoria_pkey PRIMARY KEY (id)
);