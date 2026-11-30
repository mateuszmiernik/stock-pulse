CREATE SEQUENCE stock_seq
    START WITH 1
    INCREMENT BY 1;

CREATE TABLE stocks (
    id       NUMBER(19)        NOT NULL,
    symbol   VARCHAR2(20 CHAR) NOT NULL,
    name     VARCHAR2(255 CHAR) NOT NULL,
    price    NUMBER(19, 4)     NOT NULL,
    currency VARCHAR2(3 CHAR)  NOT NULL,
    CONSTRAINT pk_stocks PRIMARY KEY (id),
    CONSTRAINT uk_stocks_symbol UNIQUE (symbol),
    CONSTRAINT ck_stocks_price CHECK (price >= 0)
);