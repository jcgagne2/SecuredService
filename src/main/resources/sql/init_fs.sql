
DROP TABLE IF EXISTS directory;
DROP TABLE IF EXISTS file;
DROP SEQUENCE IF EXISTS directory_seq;
DROP SEQUENCE IF EXISTS file_seq;

CREATE TABLE DIRECTORY
(
    ID        BIGSERIAL PRIMARY KEY,
    NAME      VARCHAR(50) NOT NULL,
    PARENT_ID BIGINT
);

CREATE TABLE FILE
(
    ID        BIGSERIAL PRIMARY KEY,
    NAME      VARCHAR(50) NOT NULL,
    CONTENT   VARCHAR(1024),
    PARENT_ID BIGINT
);

create sequence directory_seq start with 1 increment by 50;
create sequence file_seq start with 100 increment by 50;


