CREATE TABLE transferencia (
    id BIGSERIAL NOT NULL PRIMARY KEY,
    data_transferencia DATE NOT NULL,
    valor DECIMAL(15,2) NOT NULL,
    conta_origem_id INT NOT NULL,
    conta_destino_id INT NOT NULL,
    observacao TEXT,
    CONSTRAINT fk_transferencia_origem FOREIGN KEY (conta_origem_id) REFERENCES conta(id),
    CONSTRAINT fk_transferencia_destino FOREIGN KEY (conta_destino_id) REFERENCES conta(id)
);
