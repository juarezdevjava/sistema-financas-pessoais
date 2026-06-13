-- V07__add_conta_pagadora_id_to_lancamento_cartao.sql

ALTER TABLE lancamento_cartao
ADD COLUMN conta_pagadora_id INT;
