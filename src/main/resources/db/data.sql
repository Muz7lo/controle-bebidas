-- Seed: dados iniciais do banco industria_bebidas
-- IDEMPOTENTE: o schema.sql recria as tabelas do zero a cada inicializacao
-- (DROP TABLE IF EXISTS + CREATE TABLE), portanto os inserts aqui sao diretos.
-- - usuarios, setores, fornecedores e insumos usam INSERT direto.
-- - movimentacoes usam INSERT ... WHERE NOT EXISTS para nao reinserir
--   registros ja existentes a cada reinicializacao da aplicacao.

-- 1. USUARIOS
-- Senha de todos os usuarios de demonstracao: Senha123
INSERT INTO usuarios (nome, login, senha, ativo) VALUES
('Joao Silva', 'joao.silva', '$2a$10$Qj2EmGCSDPUMRT3O/RpgguMkr9mDCoHj/ynfKk8VLZ1U1ZOQdWp.i', TRUE),
('Maria Santos', 'maria.santos', '$2a$10$dEZIDNDRwSSWBiga4F3ieuo4rCFqQY0BREpu3CcR3PDuW4V3xNXbe', TRUE),
('Pedro Oliveira', 'pedro.oliveira', '$2a$10$rucR7OHB6gRgYtg8EvmHyeEwYtRFF828MWSGDh/Eur6c6mpiCyNFu', TRUE),
('Ricardo Santos', 'ricardo.santos', '$2a$10$ZuMGfUKreBNEFkV8WQRMvu/vbwKqYp3JqPtPZHsJ26kQCqJocHR6a', TRUE),
('Matheus Murilo', 'matheus.murilo', '$2a$10$98noWvRDMjU48/2vwE7fGumEfY7QFMVttDtawsBtdGOkjRn2w72PS', TRUE);

-- 2. SETORES
INSERT INTO setores (nome, descricao, ativo) VALUES
('Producao', 'Fabricacao de bebidas', TRUE),
('Envase', 'Envase e acondicionamento de bebidas', TRUE),
('Expedicao', 'Separacao e distribuicao de produtos', TRUE),
('Almoxarifado', 'Controle e armazenamento de insumos', TRUE);

-- 3. FORNECEDORES
INSERT INTO fornecedores (nome, cnpj, telefone, ativo) VALUES
('Embalagens Brasil Ltda', '12345678000190', '71999999999', TRUE),
('Acucareira Nacional Ltda', '23456789000101', '71988888888', TRUE),
('Concentrados Tropicais Ltda', '34567890000112', '71977777777', TRUE),
('Latas e Tampas Brasil Ltda', '45678901000123', '71966666666', TRUE);

-- 4. INSUMOS
INSERT INTO insumos (nome, unidade_medida, quantidade_atual, estoque_minimo, fornecedor_id, ativo) VALUES
('Garrafa PET 2L', 'UN', 0, 500, 1, TRUE),
('Acucar refinado', 'KG', 0, 200, 2, TRUE),
('Concentrado de laranja', 'L', 0, 100, 3, TRUE),
('Lata de aluminio 350ml', 'UN', 0, 1000, 4, TRUE),
('Tampa plastica', 'UN', 0, 500, 1, TRUE),
('Concentrado de uva', 'L', 0, 80, 3, TRUE);

-- 5. MOVIMENTACOES (idempotente: so insere se ainda nao existir)
-- Entrada Garrafa PET
INSERT INTO movimentacoes (insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, lote, validade, saldo_anterior, saldo_atual)
SELECT 1, 'ENTRADA', 10000, NULL, 1, '2026-11-20', 'PET-001', '2027-11-20', 0, 10000
FROM dual
WHERE NOT EXISTS (
    SELECT 1 FROM movimentacoes m
    WHERE m.insumo_id = 1 AND m.tipo = 'ENTRADA' AND m.data_movimentacao = '2026-11-20' AND m.lote = 'PET-001'
);
UPDATE insumos SET quantidade_atual = 10000 WHERE id = 1;

-- Saida Garrafa PET
INSERT INTO movimentacoes (insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, saldo_anterior, saldo_atual)
SELECT 1, 'SAIDA', 2500, 2, 1, '2026-11-21', 10000, 7500
FROM dual
WHERE NOT EXISTS (
    SELECT 1 FROM movimentacoes m
    WHERE m.insumo_id = 1 AND m.tipo = 'SAIDA' AND m.data_movimentacao = '2026-11-21'
);
UPDATE insumos SET quantidade_atual = 7500 WHERE id = 1;

-- Entrada Acucar
INSERT INTO movimentacoes (insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, lote, validade, saldo_anterior, saldo_atual)
SELECT 2, 'ENTRADA', 1000, NULL, 1, '2026-11-20', 'ACU-001', '2027-11-20', 0, 1000
FROM dual
WHERE NOT EXISTS (
    SELECT 1 FROM movimentacoes m
    WHERE m.insumo_id = 2 AND m.tipo = 'ENTRADA' AND m.data_movimentacao = '2026-11-20' AND m.lote = 'ACU-001'
);
UPDATE insumos SET quantidade_atual = 1000 WHERE id = 2;

-- Saida Acucar
INSERT INTO movimentacoes (insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, saldo_anterior, saldo_atual)
SELECT 2, 'SAIDA', 200, 1, 2, '2026-11-22', 1000, 800
FROM dual
WHERE NOT EXISTS (
    SELECT 1 FROM movimentacoes m
    WHERE m.insumo_id = 2 AND m.tipo = 'SAIDA' AND m.data_movimentacao = '2026-11-22'
);
UPDATE insumos SET quantidade_atual = 800 WHERE id = 2;

-- Entrada Concentrado de laranja
INSERT INTO movimentacoes (insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, lote, validade, saldo_anterior, saldo_atual)
SELECT 3, 'ENTRADA', 500, NULL, 2, '2026-11-20', 'LAR-001', '2027-05-20', 0, 500
FROM dual
WHERE NOT EXISTS (
    SELECT 1 FROM movimentacoes m
    WHERE m.insumo_id = 3 AND m.tipo = 'ENTRADA' AND m.data_movimentacao = '2026-11-20' AND m.lote = 'LAR-001'
);
UPDATE insumos SET quantidade_atual = 500 WHERE id = 3;

-- Saida Concentrado de laranja
INSERT INTO movimentacoes (insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, saldo_anterior, saldo_atual)
SELECT 3, 'SAIDA', 100, 1, 2, '2026-11-22', 500, 400
FROM dual
WHERE NOT EXISTS (
    SELECT 1 FROM movimentacoes m
    WHERE m.insumo_id = 3 AND m.tipo = 'SAIDA' AND m.data_movimentacao = '2026-11-22'
);
UPDATE insumos SET quantidade_atual = 400 WHERE id = 3;

-- Entrada Latas
INSERT INTO movimentacoes (insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, lote, validade, saldo_anterior, saldo_atual)
SELECT 4, 'ENTRADA', 8000, NULL, 1, '2026-11-21', 'LAT-001', '2028-11-21', 0, 8000
FROM dual
WHERE NOT EXISTS (
    SELECT 1 FROM movimentacoes m
    WHERE m.insumo_id = 4 AND m.tipo = 'ENTRADA' AND m.data_movimentacao = '2026-11-21' AND m.lote = 'LAT-001'
);
UPDATE insumos SET quantidade_atual = 8000 WHERE id = 4;

-- Saida Latas
INSERT INTO movimentacoes (insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, saldo_anterior, saldo_atual)
SELECT 4, 'SAIDA', 1000, 2, 1, '2026-11-22', 8000, 7000
FROM dual
WHERE NOT EXISTS (
    SELECT 1 FROM movimentacoes m
    WHERE m.insumo_id = 4 AND m.tipo = 'SAIDA' AND m.data_movimentacao = '2026-11-22'
);
UPDATE insumos SET quantidade_atual = 7000 WHERE id = 4;
