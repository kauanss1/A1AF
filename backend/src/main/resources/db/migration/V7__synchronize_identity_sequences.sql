DO $$
DECLARE
    table_name text;
    sequence_name text;
    max_id bigint;
BEGIN
    FOREACH table_name IN ARRAY ARRAY[
        'pessoa',
        'veiculo',
        'tipo_servico',
        'agendamento',
        'pagamento',
        'operadora_cartao',
        'ordem_servico',
        'item_servico'
    ]
    LOOP
        sequence_name := pg_get_serial_sequence(table_name, 'id');
        IF sequence_name IS NOT NULL THEN
            EXECUTE format('SELECT COALESCE(MAX(id), 0) FROM %I', table_name) INTO max_id;
            IF max_id > 0 THEN
                PERFORM setval(sequence_name, max_id, true);
            ELSE
                PERFORM setval(sequence_name, 1, false);
            END IF;
        END IF;
    END LOOP;
END $$;
