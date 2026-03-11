-- Пароль 'admin' и 'user'
INSERT INTO users (username, password, email, role) VALUES
('admin', '$2a$10$5S/GtxR6HmxNXobKUKGX9OSw.g7AHMjrpOmHHg7cCKO0If9EdkGBG', 'admin@bank.com', 'ADMIN'),
('user', '$2a$10$ceb1/lzTYIzwdt55jm1Pg.U/VNH76.wPyiECAD/jmex4uiLmyY7DS', 'user@bank.com', 'USER');
INSERT INTO cards (card_number, owner_name, expiry_date, status, balance, user_id) VALUES
('SmTToXyYSb6GgLilLKNikJl5N1K2PT2jLhZn3ufTGebHe3n304C2MlwzLW0=', 'John Doe', '12/25', 'ACTIVE', 1000.00, 2),
('I580q+L/KtskFmW43HZMN5DIGEXxtwnOmaEDGlppNn4HHm2l3sImuwITdxc=', 'John Doe', '01/26', 'ACTIVE', 500.00, 2);
