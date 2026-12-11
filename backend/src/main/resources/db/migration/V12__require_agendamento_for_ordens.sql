CREATE TEMP TABLE os_agendamento_backfill (
    os_id BIGINT PRIMARY KEY,
    agendamento_id BIGINT NOT NULL
) ON COMMIT DROP;

INSERT INTO os_agendamento_backfill (os_id, agendamento_id)
SELECT id, nextval(pg_get_serial_sequence('agendamento', 'id'))
FROM ordem_servico
WHERE agendamento_id IS NULL;

INSERT INTO agendamento (id, data_hora, status, cliente_id, veiculo_id, lavador_atendente_id)
SELECT backfill.agendamento_id,
       os.data_hora,
       CASE os.status
           WHEN 'FINALIZADO' THEN 'FINALIZADO'
           WHEN 'CANCELADO' THEN 'CANCELADO'
           ELSE 'CONFIRMADO'
       END,
       os.cliente_id,
       os.veiculo_id,
       os.lavador_atendente_id
FROM os_agendamento_backfill backfill
JOIN ordem_servico os ON os.id = backfill.os_id;

UPDATE ordem_servico os
SET agendamento_id = backfill.agendamento_id
FROM os_agendamento_backfill backfill
WHERE os.id = backfill.os_id;

INSERT INTO agendamento_item_servico (agendamento_id, tipo_servico_id, quantidade, preco_unitario)
SELECT backfill.agendamento_id, item.tipo_servico_id, item.quantidade, item.preco_unitario
FROM os_agendamento_backfill backfill
JOIN item_servico item ON item.ordem_servico_id = backfill.os_id;

ALTER TABLE ordem_servico ALTER COLUMN agendamento_id SET NOT NULL;
