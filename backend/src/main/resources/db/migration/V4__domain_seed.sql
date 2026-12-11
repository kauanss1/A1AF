ALTER TABLE tipo_servico
    ADD COLUMN categoria VARCHAR(32);

UPDATE tipo_servico SET categoria = 'LAVAGEM_SIMPLES' WHERE categoria IS NULL;
ALTER TABLE tipo_servico ALTER COLUMN categoria SET NOT NULL;

ALTER TABLE pagamento ADD COLUMN operadora_cartao_id BIGINT;
ALTER TABLE pagamento
    ADD CONSTRAINT fk_pagamento_operadora FOREIGN KEY (operadora_cartao_id) REFERENCES operadora_cartao(id);

ALTER TABLE agendamento
    ADD COLUMN lavador_atendente_id BIGINT REFERENCES lavador_atendente(id);

INSERT INTO tipo_servico (descricao, preco_base, duracao_min, categoria) VALUES
    ('Lavagem simples', 40.00, 30, 'LAVAGEM_SIMPLES'),
    ('Lavagem completa', 80.00, 60, 'LAVAGEM_COMPLETA'),
    ('Cera protetora', 50.00, 40, 'CERA'),
    ('Higienizacao interna', 120.00, 90, 'HIGIENIZACAO')
ON CONFLICT DO NOTHING;
