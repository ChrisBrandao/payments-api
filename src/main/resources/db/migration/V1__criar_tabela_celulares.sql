CREATE TABLE celulares (
    id                UUID PRIMARY KEY,
    marca             VARCHAR(50)    NOT NULL,
    modelo            VARCHAR(100)   NOT NULL,
    armazenamento_gb  INTEGER        NOT NULL,
    preco             NUMERIC(10, 2) NOT NULL,
    estoque           INTEGER        NOT NULL
);
