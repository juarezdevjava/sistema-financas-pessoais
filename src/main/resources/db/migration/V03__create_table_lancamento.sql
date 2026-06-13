-- v3__create_lancamento_tables.sql

-- Tabela pai: Lancamento
CREATE TABLE lancamento (
    id BIGSERIAL NOT NULL PRIMARY KEY,
    descricao VARCHAR(255) NOT NULL,
    valor NUMERIC(15,2) NOT NULL CHECK (valor >= 0),
    data_lancamento DATE NOT NULL,
    observacao VARCHAR(500),
    tipo_lancamento VARCHAR(50) NOT NULL,
    categoria_id INT NOT NULL,
    conta_id INT NOT NULL,
    CONSTRAINT fk_lancamento_categoria FOREIGN KEY (categoria_id) REFERENCES categoria(id),
    CONSTRAINT fk_lancamento_conta FOREIGN KEY (conta_id) REFERENCES conta(id)
);

-- Tabela filha: LancamentoCartao
CREATE TABLE lancamento_cartao (
    lancamento_id INT PRIMARY KEY,
    quantidade_parcela INT,
    parcela_atual INT,
    pago BOOLEAN,
    CONSTRAINT fk_cartao_lancamento FOREIGN KEY (lancamento_id) REFERENCES lancamento(id)
);

-- Tabela filha: LancamentoContaCorrente
CREATE TABLE lancamento_conta_corrente (
    lancamento_id INT PRIMARY KEY,
    -- data_vencimento DATE NOT NULL,
    pago BOOLEAN,
    CONSTRAINT fk_conta_corrente_lancamento FOREIGN KEY (lancamento_id) REFERENCES lancamento(id)
);

-- Tabela filha: LancamentoInvestimento
CREATE TABLE lancamento_investimento (
    lancamento_id INT PRIMARY KEY,
    tipo_investimento VARCHAR(50),
    CONSTRAINT fk_investimento_lancamento FOREIGN KEY (lancamento_id) REFERENCES lancamento(id)
);
