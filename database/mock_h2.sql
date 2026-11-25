-- =============================================================
-- UbiDarpio - BANCO FALSO (mock) para testar sem MySQL/phpMyAdmin
--
-- Este script é executado sozinho pelo config/BancoMock.java quando o
-- app é aberto pelo app/UbiDarpioMock.java. O banco fica só na memória:
-- ao fechar o programa, tudo volta a ser como está aqui.
--
-- As tabelas são iguais às do banco do time (dump de 14/11/2026),
-- mais as colunas nome_cliente e observacao de atendimento_ubichef.sql.
--
-- Login de teste:  admin@ubidarpio.com  /  admin123
-- =============================================================

CREATE TABLE usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    tipo ENUM('ADMIN','ATENDENTE','COZINHEIRO') NOT NULL,
    ativo BOOLEAN DEFAULT TRUE
);

CREATE TABLE produtos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(1000),
    categoria VARCHAR(50) NOT NULL,
    preco DECIMAL(10,2) NOT NULL,
    estoque INT NOT NULL DEFAULT 0,
    ativo BOOLEAN DEFAULT TRUE,
    imagem VARCHAR(500)
);

CREATE TABLE pedidos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NOT NULL,
    data_pedido TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('PENDENTE','EM_PREPARO','PRONTO','FINALIZADO','CANCELADO') DEFAULT 'PENDENTE',
    valor_total DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    nome_cliente VARCHAR(100),
    observacao VARCHAR(255),
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE itens_pedido (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT NOT NULL,
    produto_id INT NOT NULL,
    quantidade INT NOT NULL,
    preco_unitario DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (pedido_id) REFERENCES pedidos(id),
    FOREIGN KEY (produto_id) REFERENCES produtos(id)
);

CREATE TABLE pagamentos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT NOT NULL,
    forma_pagamento VARCHAR(50) NOT NULL,
    valor DECIMAL(10,2) NOT NULL,
    status ENUM('PENDENTE','APROVADO','RECUSADO','ESTORNADO') DEFAULT 'PENDENTE',
    data_pagamento TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (pedido_id) REFERENCES pedidos(id)
);

-- ===== Usuário de teste (senha: admin123) =====
INSERT INTO usuarios (nome, email, senha, tipo, ativo) VALUES
('Admin Teste', 'admin@ubidarpio.com',
 '210000:tokUjEv9nhTMlyq9aH1O1w==:Oay6MwUdxRmInDdrEiiie/+AmxYUyQTp//8gRzEcxVA=',
 'ADMIN', TRUE);

-- ===== Produtos (os mesmos do banco do time; os ids ficam 1 a 10) =====
INSERT INTO produtos (nome, descricao, categoria, preco, estoque, ativo, imagem) VALUES
('X-Bacon', 'Hambúrguer com bacon e cheddar', 'Hambúrgueres', 18.90, 20, TRUE, NULL),
('X-Burger Especial', 'Hambúrguer artesanal com queijo cheddar, alface e tomate.', 'Hambúrgueres', 19.90, 25, TRUE, NULL),
('Ubi Burger', 'Hambúrguer artesanal com queijo, alface e tomate.', 'Hambúrgueres', 18.90, 20, TRUE, NULL),
('Batata Frita', 'Porção de batata frita tradicional', 'Acompanhamentos', 16.90, 10, TRUE, NULL),
('Coca cola', 'Coca cola gelada de 1 litro', 'Bebidas', 10.00, 1, TRUE, NULL),
('Guaraná Antarctica', 'Guaraná antarctica de 2 litros', 'Bebidas', 6.00, 20, TRUE, NULL),
('X-Bacon Especial', 'Pão, hambúrguer, queijo cheddar, bacon e alface', 'Hambúrgueres', 24.90, 20, TRUE, NULL),
('Suco de laranja', 'Suco de laranja bem gelado', 'Bebidas', 9.99, 2, TRUE, NULL),
('Chicken Burger Especial', 'Pão com gergelim, hambúrguer de frango, queijo, alface e tomate', 'Hambúrgueres', 20.90, 20, TRUE, NULL),
('Suco de uva', 'Suco de uva de 300ml', 'Bebidas', 6.99, 4, FALSE, NULL);

-- ===== Pedidos de exemplo: um em cada coluna do UbiChef =====
-- Pedido 1: PENDENTE
INSERT INTO pedidos (usuario_id, status, valor_total, nome_cliente, observacao)
VALUES (1, 'PENDENTE', 54.70, 'João', 'Sem cebola em um hambúrguer');
INSERT INTO itens_pedido (pedido_id, produto_id, quantidade, preco_unitario) VALUES
(1, 3, 2, 18.90),
(1, 4, 1, 16.90);
INSERT INTO pagamentos (pedido_id, forma_pagamento, valor, status) VALUES (1, 'PIX', 54.70, 'APROVADO');

-- Pedido 2: EM_PREPARO
INSERT INTO pedidos (usuario_id, status, valor_total, nome_cliente, observacao)
VALUES (1, 'EM_PREPARO', 28.90, 'Maria', 'Carne ao ponto');
INSERT INTO itens_pedido (pedido_id, produto_id, quantidade, preco_unitario) VALUES
(2, 1, 1, 18.90),
(2, 5, 1, 10.00);
INSERT INTO pagamentos (pedido_id, forma_pagamento, valor, status) VALUES (2, 'CARTAO', 28.90, 'APROVADO');

-- Pedido 3: PRONTO
INSERT INTO pedidos (usuario_id, status, valor_total, nome_cliente, observacao)
VALUES (1, 'PRONTO', 30.90, 'Ana', NULL);
INSERT INTO itens_pedido (pedido_id, produto_id, quantidade, preco_unitario) VALUES
(3, 7, 1, 24.90),
(3, 6, 1, 6.00);
INSERT INTO pagamentos (pedido_id, forma_pagamento, valor, status) VALUES (3, 'DINHEIRO', 30.90, 'APROVADO');
