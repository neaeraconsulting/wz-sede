-- Advance generated IDs beyond the explicit IDs in the demo fixtures.
DO $$
DECLARE
    mapping RECORD;
    sequence_name TEXT;
    maximum_id BIGINT;
    sequence_minimum BIGINT;
    sequence_maximum BIGINT;
BEGIN
    FOR mapping IN
        SELECT table_name, column_name
        FROM information_schema.columns
        WHERE table_schema = 'conadmin'
          AND (is_identity = 'YES' OR column_default LIKE 'nextval(%')
    LOOP
        sequence_name := pg_get_serial_sequence(
            format('conadmin.%I', mapping.table_name), mapping.column_name);
        IF sequence_name IS NOT NULL THEN
            SELECT seqmin, seqmax INTO sequence_minimum, sequence_maximum
            FROM pg_sequence WHERE seqrelid = sequence_name::regclass;
            EXECUTE format('SELECT max(%I) FROM conadmin.%I WHERE %I BETWEEN $1 AND $2',
                           mapping.column_name, mapping.table_name, mapping.column_name)
                INTO maximum_id USING sequence_minimum, sequence_maximum;
            IF maximum_id IS NOT NULL THEN
                PERFORM setval(sequence_name::regclass,
                               GREATEST(maximum_id, pg_sequence_last_value(sequence_name::regclass)), true);
            END IF;
        END IF;
    END LOOP;

    -- These application-managed sequences have no column ownership association.
    FOR mapping IN
        SELECT * FROM (VALUES
            ('my_sequence', 'projects_v2', 'key'),
            ('ipd_project_key_seq', 'ipd_project', 'key'),
            ('road_event_external_id_seq', 'road_events', 'external_id'),
            ('road_sub_event_external_id_seq', 'road_sub_events_v2', 'external_id')
        ) AS application_sequences(sequence_name, table_name, column_name)
    LOOP
        sequence_name := format('conadmin.%I', mapping.sequence_name);
        SELECT seqmin, seqmax INTO sequence_minimum, sequence_maximum
        FROM pg_sequence WHERE seqrelid = sequence_name::regclass;
        -- Fixture IDs outside the sequence's allocated range do not need to advance it.
        EXECUTE format('SELECT max(%I) FROM conadmin.%I WHERE %I BETWEEN $1 AND $2',
                       mapping.column_name, mapping.table_name, mapping.column_name)
            INTO maximum_id USING sequence_minimum, sequence_maximum;
        IF maximum_id IS NOT NULL THEN
            PERFORM setval(sequence_name::regclass,
                           GREATEST(maximum_id, pg_sequence_last_value(sequence_name::regclass)), true);
        END IF;
    END LOOP;
END;
$$;
