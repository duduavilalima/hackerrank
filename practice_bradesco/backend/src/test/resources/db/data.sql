-- Seeds do Módulo 3. Cada bloco indica o caso de borda que exercita.

-- ---------------------------------------------------------------- D01
INSERT INTO departments (id, name) VALUES (1, 'Engineering');
INSERT INTO departments (id, name) VALUES (2, 'Sales');
INSERT INTO departments (id, name) VALUES (3, 'HR');      -- um único salário distinto (dois funcionários)
INSERT INTO departments (id, name) VALUES (4, 'Empty');   -- sem funcionários
INSERT INTO departments (id, name) VALUES (5, 'Ops');     -- um único funcionário
INSERT INTO departments (id, name) VALUES (6, 'Legal');   -- empate no 1º e no 2º lugar

-- Engineering: o maior (9000) está empatado; o 2º distinto (7000) também → Bob e Carol
INSERT INTO employees (id, name, salary, department_id) VALUES (1, 'Alice', 9000, 1);
INSERT INTO employees (id, name, salary, department_id) VALUES (2, 'Eve',   9000, 1);
INSERT INTO employees (id, name, salary, department_id) VALUES (3, 'Carol', 7000, 1);
INSERT INTO employees (id, name, salary, department_id) VALUES (4, 'Bob',   7000, 1);
INSERT INTO employees (id, name, salary, department_id) VALUES (5, 'Dan',   5000, 1);
-- Sales: caso simples → Grace
INSERT INTO employees (id, name, salary, department_id) VALUES (6, 'Frank', 6000, 2);
INSERT INTO employees (id, name, salary, department_id) VALUES (7, 'Grace', 4000, 2);
INSERT INTO employees (id, name, salary, department_id) VALUES (8, 'Heidi', 3000, 2);
-- HR: dois funcionários com o mesmo salário → não aparece
INSERT INTO employees (id, name, salary, department_id) VALUES (9,  'Ivan', 5000, 3);
INSERT INTO employees (id, name, salary, department_id) VALUES (10, 'Judy', 5000, 3);
-- Ops: um só funcionário → não aparece
INSERT INTO employees (id, name, salary, department_id) VALUES (11, 'Mallory', 8000, 5);
-- Legal: ROW_NUMBER daria Olivia; o certo (2º distinto) é Peggy e Trent
INSERT INTO employees (id, name, salary, department_id) VALUES (12, 'Olivia', 4500, 6);
INSERT INTO employees (id, name, salary, department_id) VALUES (13, 'Niaj',   4500, 6);
INSERT INTO employees (id, name, salary, department_id) VALUES (14, 'Trent',  3500, 6);
INSERT INTO employees (id, name, salary, department_id) VALUES (15, 'Peggy',  3500, 6);
INSERT INTO employees (id, name, salary, department_id) VALUES (16, 'Zed',    2000, 6);

-- ---------------------------------------------------------------- D02 / D03 / D04
INSERT INTO customers (id, name) VALUES (1, 'Ana');
INSERT INTO customers (id, name) VALUES (2, 'Bruno');  -- 3 pedidos em 2025 + 2024-12-31 23:59:59 + 2026-01-01 → fora
INSERT INTO customers (id, name) VALUES (3, 'Carla');  -- 5 pedidos (inclui 01/01 00:00 e 31/12 23:30); total empata com Ana
INSERT INTO customers (id, name) VALUES (4, 'Diego');  -- 4 pedidos, maior total
INSERT INTO customers (id, name) VALUES (5, 'Elisa');  -- sem pedidos
INSERT INTO customers (id, name) VALUES (6, 'Fabio');  -- sem pedidos
INSERT INTO customers (id, name) VALUES (7, 'Gabi');   -- 1 pedido
INSERT INTO customers (id, name) VALUES (8, 'Abel');   -- sem pedidos (id alto, nome primeiro na ordem)

-- Ana: 4 pedidos em 2025, total 1000.00
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (1, 1, TIMESTAMP '2025-01-15 10:00:00', 100.00);
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (2, 1, TIMESTAMP '2025-03-10 10:00:00', 200.00);
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (3, 1, TIMESTAMP '2025-06-20 10:00:00', 300.00);
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (4, 1, TIMESTAMP '2025-09-05 10:00:00', 400.00);
-- Bruno: só 3 em 2025; os de fora ficam colados nas fronteiras do ano
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (5, 2, TIMESTAMP '2025-02-01 10:00:00', 50.00);
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (6, 2, TIMESTAMP '2025-04-01 10:00:00', 75.50);
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (7, 2, TIMESTAMP '2025-05-01 10:00:00', 99.99);
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (8, 2, TIMESTAMP '2024-12-31 23:59:59', 1000.00);
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (9, 2, TIMESTAMP '2026-01-01 00:00:00', 1500.00);
-- Carla: 5 em 2025, total 1000.00 (empata com Ana → desempate por id)
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (10, 3, TIMESTAMP '2025-01-01 00:00:00', 200.00);
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (11, 3, TIMESTAMP '2025-02-02 10:00:00', 200.00);
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (12, 3, TIMESTAMP '2025-03-03 10:00:00', 200.00);
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (13, 3, TIMESTAMP '2025-04-04 10:00:00', 200.00);
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (14, 3, TIMESTAMP '2025-12-31 23:30:00', 200.00);
-- Diego: 4 em 2025, total 5000.00; valores nas fronteiras do D04
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (15, 4, TIMESTAMP '2025-07-01 10:00:00', 999.99);
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (16, 4, TIMESTAMP '2025-07-02 10:00:00', 1000.00);
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (17, 4, TIMESTAMP '2025-07-03 10:00:00', 1000.01);
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (18, 4, TIMESTAMP '2025-07-04 10:00:00', 2000.00);
-- Gabi: 1 pedido
INSERT INTO orders (id, customer_id, order_date, amount) VALUES (19, 7, TIMESTAMP '2025-08-08 10:00:00', 10.00);
-- Fronteiras D04: 99.99 (LOW), 100.00 (MEDIUM), 999.99 (MEDIUM), 1000.00 (HIGH)

-- ---------------------------------------------------------------- apoio (students/courses/enrollments)
INSERT INTO students (id, name) VALUES (1, 'Lia');
INSERT INTO students (id, name) VALUES (2, 'Rui');
INSERT INTO courses (id, name) VALUES (1, 'SQL');
INSERT INTO courses (id, name) VALUES (2, 'Java');
INSERT INTO enrollments (student_id, course_id, grade, enrolled_at) VALUES (1, 1, 9.5, DATE '2025-02-01');
INSERT INTO enrollments (student_id, course_id, grade, enrolled_at) VALUES (2, 1, NULL, DATE '2025-03-01');
