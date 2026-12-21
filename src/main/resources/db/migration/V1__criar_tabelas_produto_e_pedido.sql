CREATE TABLE produto (
    id        BIGSERIAL      PRIMARY KEY,
    nome      VARCHAR(120)   NOT NULL,
    preco     NUMERIC(12, 2) NOT NULL,
    estoque   INTEGER        NOT NULL,
    criado_em TIMESTAMPTZ    NOT NULL DEFAULT now(),

    CONSTRAINT ck_produto_preco_positivo CHECK (preco > 0),
    -- Última linha de defesa contra overselling: mesmo que a aplicação erre,
    -- o banco recusa qualquer operação que deixe o estoque negativo.
    CONSTRAINT ck_produto_estoque_nao_negativo CHECK (estoque >= 0)
);

CREATE TABLE pedido (
    id          BIGSERIAL      PRIMARY KEY,
    produto_id  BIGINT         NOT NULL,
    quantidade  INTEGER        NOT NULL,
    valor_total NUMERIC(12, 2) NOT NULL,
    criado_em   TIMESTAMPTZ    NOT NULL DEFAULT now(),

    CONSTRAINT fk_pedido_produto FOREIGN KEY (produto_id) REFERENCES produto (id),
    CONSTRAINT ck_pedido_quantidade_positiva CHECK (quantidade > 0),
    CONSTRAINT ck_pedido_valor_total_positivo CHECK (valor_total > 0)
);

CREATE INDEX idx_pedido_produto_id ON pedido (produto_id);
