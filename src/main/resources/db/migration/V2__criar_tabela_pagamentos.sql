CREATE TABLE pagamentos (
    id                 UUID PRIMARY KEY,
    celular_id         UUID           NOT NULL REFERENCES celulares (id),
    quantidade         INTEGER        NOT NULL,
    valor              NUMERIC(10, 2) NOT NULL,
    metodo             VARCHAR(20)    NOT NULL,
    status             VARCHAR(20)    NOT NULL,
    nome_cliente       VARCHAR(120)   NOT NULL,
    email_cliente      VARCHAR(120)   NOT NULL,
    documento_cliente  VARCHAR(14)    NOT NULL,
    id_externo         VARCHAR(100),
    codigo_pix         TEXT,
    motivo_falha       VARCHAR(255),
    criado_em          TIMESTAMP      NOT NULL,
    atualizado_em      TIMESTAMP      NOT NULL
);
