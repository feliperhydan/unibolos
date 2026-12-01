ALTER TABLE historicos
    ADD COLUMN tipo_operacao VARCHAR(30);

UPDATE historicos
SET tipo_operacao = CASE
    WHEN status_novo = 'CANCELADA' THEN 'CANCELAMENTO'
    WHEN status_anterior IS NULL THEN 'CRIACAO'
    WHEN status_anterior = status_novo THEN 'EDICAO'
    ELSE 'MUDANCA_STATUS'
END;

ALTER TABLE historicos
    ALTER COLUMN tipo_operacao SET NOT NULL,
    ALTER COLUMN status_anterior DROP NOT NULL;
