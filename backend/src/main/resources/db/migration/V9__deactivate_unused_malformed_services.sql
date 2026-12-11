UPDATE tipo_servico servico
SET ativo = FALSE
WHERE UPPER(BTRIM(servico.descricao)) = 'LAVAGEM_COMPLETA'
  AND servico.descricao <> 'Lavagem completa'
  AND NOT EXISTS (
      SELECT 1
      FROM item_servico item
      WHERE item.tipo_servico_id = servico.id
  )
  AND NOT EXISTS (
      SELECT 1
      FROM agendamento_item_servico item
      WHERE item.tipo_servico_id = servico.id
  );
