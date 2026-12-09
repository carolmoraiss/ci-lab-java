ALTER TABLE tarefa
    ADD COLUMN prioridade INTEGER NOT NULL DEFAULT 3;

ALTER TABLE tarefa
    ADD CONSTRAINT ck_tarefa_prioridade CHECK (prioridade BETWEEN 1 AND 5);

COMMENT ON COLUMN tarefa.prioridade IS '1 = mais urgente, 5 = menos urgente';
