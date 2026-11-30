ALTER TABLE encomendas
    ALTER COLUMN data_entrega TYPE DATE USING data_entrega::DATE,
    ALTER COLUMN observacoes TYPE TEXT;
