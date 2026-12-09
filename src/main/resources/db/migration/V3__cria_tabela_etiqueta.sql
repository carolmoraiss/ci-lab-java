CREATE TABLE etiqueta (
    id   BIGSERIAL   PRIMARY KEY,
    nome VARCHAR(40) NOT NULL,

    CONSTRAINT uk_etiqueta_nome UNIQUE (nome)
);

CREATE TABLE tarefa_etiqueta (
    tarefa_id   BIGINT NOT NULL,
    etiqueta_id BIGINT NOT NULL,

    CONSTRAINT pk_tarefa_etiqueta PRIMARY KEY (tarefa_id, etiqueta_id),
    CONSTRAINT fk_tarefa_etiqueta_tarefa   FOREIGN KEY (tarefa_id)   REFERENCES tarefa (id)   ON DELETE CASCADE,
    CONSTRAINT fk_tarefa_etiqueta_etiqueta FOREIGN KEY (etiqueta_id) REFERENCES etiqueta (id) ON DELETE CASCADE
);

INSERT INTO etiqueta (nome) VALUES ('casa'), ('trabalho'), ('estudo');
