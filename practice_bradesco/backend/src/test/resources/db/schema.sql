-- Schema de apoio do Módulo 3 (D01–D04). Compatível com H2 (MODE=Oracle) e Oracle.
-- Ver docs/hackerrank-pratica.md#módulo-3--bancos-de-dados

CREATE TABLE departments (
    id   NUMBER(10)    PRIMARY KEY,
    name VARCHAR2(100) NOT NULL
);

CREATE TABLE employees (
    id            NUMBER(10)    PRIMARY KEY,
    name          VARCHAR2(100) NOT NULL,
    salary        NUMBER(10, 2) NOT NULL,
    department_id NUMBER(10)    NOT NULL REFERENCES departments (id)
);

CREATE TABLE customers (
    id   NUMBER(10)    PRIMARY KEY,
    name VARCHAR2(100) NOT NULL
);

-- DATE no Oracle guarda data E hora
CREATE TABLE orders (
    id          NUMBER(10)    PRIMARY KEY,
    customer_id NUMBER(10)    NOT NULL REFERENCES customers (id),
    order_date  DATE          NOT NULL,
    amount      NUMBER(12, 2) NOT NULL
);

CREATE TABLE students (
    id   NUMBER(10)    PRIMARY KEY,
    name VARCHAR2(100) NOT NULL
);

CREATE TABLE courses (
    id   NUMBER(10)    PRIMARY KEY,
    name VARCHAR2(100) NOT NULL
);

CREATE TABLE enrollments (
    student_id  NUMBER(10) NOT NULL REFERENCES students (id),
    course_id   NUMBER(10) NOT NULL REFERENCES courses (id),
    grade       NUMBER(4, 2),
    enrolled_at DATE       NOT NULL,
    PRIMARY KEY (student_id, course_id)
);
