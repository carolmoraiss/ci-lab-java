CREATE TABLE tarefa (
    id           BIGSERIAL    PRIMARY KEY,
    titulo       VARCHAR(120) NOT NULL,
    descricao    VARCHAR(500),
    status       VARCHAR(20)  NOT NULL,
    criada_em    TIMESTAMP(6) WITH TIME ZONE NOT NULL,
    concluida_em TIMESTAMP(6) WITH TIME ZONE,

    CONSTRAINT ck_tarefa_status CHECK (status IN ('PENDENTE', 'EM_ANDAMENTO', 'CONCLUIDA'))
);

CREATE INDEX ix_tarefa_status ON tarefa (status);
