INSERT INTO operadora_cartao (nome, bandeira) VALUES ('Operadora Mock', 'VISA');

INSERT INTO pessoa (id, dtype, nome, cpf, telefone, email, senha, perfil, ativo) VALUES
    (101, 'Cliente', 'Marcos Oliveira', '123.456.789-09', '34900000001', 'marcos@a1acarwash.com.br',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CLIENTE', TRUE),
    (102, 'Cliente', 'Ana Beatriz Costa', '987.654.321-00', '34900000002', 'ana@a1acarwash.com.br',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CLIENTE', TRUE),
    (103, 'Cliente', 'Rafael Mendes', '456.789.123-45', '34900000003', 'rafael@a1acarwash.com.br',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'CLIENTE', TRUE),
    (201, 'LavadorAtendente', 'Carlos Eduardo', '111.111.111-11', '34900000101', 'carlos@a1acarwash.com.br',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ATENDENTE_LAVADOR', TRUE),
    (202, 'LavadorAtendente', 'Joao Pedro', '222.222.222-22', '34900000102', 'joao@a1acarwash.com.br',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ATENDENTE_LAVADOR', TRUE),
    (203, 'LavadorAtendente', 'Mariana Lopes', '333.333.333-33', '34900000103', 'mariana@a1acarwash.com.br',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ATENDENTE_LAVADOR', TRUE);

INSERT INTO cliente (id, data_cadastro, consentimento_lgpd) VALUES
    (101, '2026-03-12', TRUE),
    (102, '2026-05-20', TRUE),
    (103, '2026-09-02', TRUE);

INSERT INTO funcionario (id, salario, data_admissao) VALUES
    (201, 2200.00, '2026-01-10'),
    (202, 2300.00, '2026-02-01'),
    (203, 2100.00, '2026-02-15');

INSERT INTO lavador_atendente (id, especialidade, status) VALUES
    (201, 'Higienizacao interna', 'OCUPADO'),
    (202, 'Polimento e cera', 'DISPONIVEL'),
    (203, 'Atendimento', 'DISPONIVEL');

INSERT INTO veiculo (id, placa, modelo, cor, cliente_id) VALUES
    (301, 'ABC-1D23', 'Onix', 'Prata', 101),
    (302, 'QWE-4R56', 'Hilux', 'Branca', 101),
    (303, 'RTY-7U89', 'HB20', 'Vermelha', 102),
    (304, 'FGH-2J34', 'Civic', 'Preta', 103);

INSERT INTO pagamento (id, valor, forma_pagamento, status, data_pagamento, operadora_cartao_id)
VALUES (1001, 130.00, 'CARTAO_CREDITO', 'APROVADO', '2026-11-06 09:10:00',
        (SELECT id FROM operadora_cartao LIMIT 1));

INSERT INTO agendamento (id, data_hora, status, lavador_atendente_id)
VALUES (5001, '2026-11-07 14:00:00', 'AGENDADO', 202);

INSERT INTO ordem_servico (id, data_hora, status, valor_total, cliente_id, veiculo_id,
                          lavador_atendente_id, pagamento_id, agendamento_id)
VALUES
    (1001, '2026-11-06 09:10:00', 'FINALIZADO', 130.00, 101, 301, 202, 1001, NULL),
    (1002, '2026-11-06 09:40:00', 'EM_LAVAGEM', 120.00, 102, 303, 201, NULL, NULL),
    (1003, '2026-11-06 10:05:00', 'AGUARDANDO', 40.00, 103, 304, 202, NULL, 5001);

INSERT INTO item_servico (quantidade, preco_unitario, ordem_servico_id, tipo_servico_id)
VALUES
    (1, 80.00, 1001, (SELECT id FROM tipo_servico WHERE descricao = 'Lavagem completa')),
    (1, 50.00, 1001, (SELECT id FROM tipo_servico WHERE descricao = 'Cera protetora')),
    (1, 120.00, 1002, (SELECT id FROM tipo_servico WHERE descricao = 'Higienizacao interna')),
    (1, 40.00, 1003, (SELECT id FROM tipo_servico WHERE descricao = 'Lavagem simples'));

SELECT setval(pg_get_serial_sequence('pessoa', 'id'), GREATEST((SELECT MAX(id) FROM pessoa), 1));
SELECT setval(pg_get_serial_sequence('veiculo', 'id'), GREATEST((SELECT MAX(id) FROM veiculo), 1));
SELECT setval(pg_get_serial_sequence('pagamento', 'id'), GREATEST((SELECT MAX(id) FROM pagamento), 1));
SELECT setval(pg_get_serial_sequence('agendamento', 'id'), GREATEST((SELECT MAX(id) FROM agendamento), 1));
SELECT setval(pg_get_serial_sequence('ordem_servico', 'id'), GREATEST((SELECT MAX(id) FROM ordem_servico), 1));
