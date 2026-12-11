UPDATE agendamento ag
SET status = 'CONFIRMADO'
WHERE ag.status = 'AGENDADO'
  AND EXISTS (
      SELECT 1
      FROM ordem_servico os
      WHERE os.agendamento_id = ag.id
  );
