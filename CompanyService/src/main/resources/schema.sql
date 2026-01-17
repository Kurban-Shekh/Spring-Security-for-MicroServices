DROP TABLE IF EXISTS company;

CREATE TABLE company (
    id BIGINT NOT NULL AUTO_INCREMENT,
    company_name VARCHAR(255) NOT NULL,
    company_location VARCHAR(255),
    PRIMARY KEY (id)
);
