-- V07__alter_conta_pagadora_id_to_bigint.sql

ALTER TABLE lancamento_cartao
ALTER COLUMN conta_pagadora_id TYPE BIGINT;
