DROP TABLE IF EXISTS product;
-- DROP SEQUENCE IF EXISTS product_id_seq;
DROP SEQUENCE IF EXISTS product_seq;

CREATE TABLE product
(
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(255),
    price       DOUBLE PRECISION,
    description TEXT,
    category    VARCHAR(255)
);

create sequence product_seq start with 1 increment by 50;