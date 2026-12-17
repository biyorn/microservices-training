CREATE SEQUENCE resource_id_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE resources (
    id INTEGER PRIMARY KEY DEFAULT nextval('resource_id_seq'),
    audio BYTEA NOT NULL
);

ALTER SEQUENCE resource_id_seq OWNED BY resources.id;
