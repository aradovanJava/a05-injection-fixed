DROP TABLE IF EXISTS accounts;
CREATE TABLE accounts (
    id        BIGINT PRIMARY KEY,
    cust_id   VARCHAR(50)  NOT NULL,
    owner     VARCHAR(100) NOT NULL,
    balance   DECIMAL(15,2) NOT NULL
);
