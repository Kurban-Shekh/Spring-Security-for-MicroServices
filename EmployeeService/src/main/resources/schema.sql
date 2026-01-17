DROP TABLE IF EXISTS employee;

CREATE TABLE employee (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    title VARCHAR(100),
    salary DECIMAL(15,2),
    company_id BIGINT NOT NULL
);
