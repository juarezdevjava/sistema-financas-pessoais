
-- Tabela pai Conta
CREATE TABLE conta (
    id BIGSERIAL NOT NULL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL UNIQUE,
    saldo NUMERIC(15,2) NOT NULL,
    tipo_conta VARCHAR(20) NOT NULL
    -- CONSTRAINT conta_pkey PRIMARY KEY (id)
);

-- Tabela filha Cartao
CREATE TABLE cartao (
    conta_id BIGINT NOT NULL,
    dia_fechamento INT NOT NULL,
    dia_vencimento INT NOT NULL,
    CONSTRAINT cartao_pkey PRIMARY KEY (conta_id),
    CONSTRAINT fk_cartao_conta FOREIGN KEY (conta_id) REFERENCES conta(id)
);

-- Tabela filha Conta Corrente
CREATE TABLE conta_corrente (
    conta_id BIGINT NOT NULL,
    CONSTRAINT conta_corrente_pkey PRIMARY KEY (conta_id),
    CONSTRAINT fk_corrente_conta FOREIGN KEY (conta_id) REFERENCES conta(id)
);

-- Tabela filha Investimento
CREATE TABLE investimento (
    conta_id BIGINT NOT NULL,
    tipo_investimento VARCHAR(255),
    rendimento_mensal NUMERIC(10,2),
    CONSTRAINT investimento_pkey PRIMARY KEY (conta_id),
    CONSTRAINT fk_investimento_conta FOREIGN KEY (conta_id) REFERENCES conta(id)
);
