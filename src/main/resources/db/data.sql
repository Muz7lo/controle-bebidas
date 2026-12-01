-- Seed: dados iniciais do banco industria_bebidas
--
-- IMPORTANTE: este script e IDEMPOTENTE. Ele roda a cada inicializacao da aplicacao
-- (spring.sql.init.mode=always), entao executar varias vezes nao pode duplicar dados
-- nem quebrar a inicializacao.
--
-- Regras usadas aqui:
--   * Nenhum ID fixo. As chaves estrangeiras sao resolvidas pelas chaves naturais
--     (login, cnpj, nome), que continuam corretas mesmo que o AUTO_INCREMENT mude.
--   * Tabelas com chave natural unica (usuarios.login, fornecedores.cnpj) usam
--     "ON DUPLICATE KEY UPDATE id = id", que nao faz nada quando a linha ja existe.
--   * Tabelas sem chave natural unica (setores, insumos, movimentacoes) usam
--     "INSERT ... SELECT ... WHERE NOT EXISTS (...)".
--   * Os saldos so sao recalculados a partir das movimentacoes ja gravadas,
--     nunca sobrescritos com valores fixos.

-- 1. USUARIOS (chave natural: login)
INSERT INTO usuarios (nome, login, senha, ativo) VALUES
('Joao Silva', 'joao.silva', 'HASH_BCRYPT_PENDENTE_1', TRUE),
('Maria Santos', 'maria.santos', 'HASH_BCRYPT_PENDENTE_2', TRUE),
('Pedro Oliveira', 'pedro.oliveira', 'HASH_BCRYPT_PENDENTE_3', TRUE),
('Ricardo Santos', 'ricardo.santos', 'HASH_BCRYPT_PENDENTE_4', TRUE),
('Matheu Murilo', 'matcheus.murilo', 'HASH_BCRYPT_PENDENTE_6', TRUE)
ON DUPLICATE KEY UPDATE id = id;

-- 2. SETORES (chave natural: nome)
INSERT INTO setores (nome, descricao, ativo)
SELECT 'Producao', 'Fabricacao de bebidas', TRUE FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM setores WHERE nome = 'Producao');

INSERT INTO setores (nome, descricao, ativo)
SELECT 'Envase', 'Envase e acondicionamento de bebidas', TRUE FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM setores WHERE nome = 'Envase');

INSERT INTO setores (nome, descricao, ativo)
SELECT 'Expedicao', 'Separacao e distribuicao de produtos', TRUE FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM setores WHERE nome = 'Expedicao');

INSERT INTO setores (nome, descricao, ativo)
SELECT 'Almoxarifado', 'Controle e armazenamento de insumos', TRUE FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM setores WHERE nome = 'Almoxarifado');

-- 3. FORNECEDORES (chave natural: cnpj)
INSERT INTO fornecedores (nome, cnpj, telefone, ativo) VALUES
('Embalagens Brasil Ltda', '12345678000190', '71999999999', TRUE),
('Acucareira Nacional Ltda', '23456789000101', '71988888888', TRUE),
('Concentrados Tropicais Ltda', '34567890000112', '71977777777', TRUE),
('Latas e Tampas Brasil Ltda', '45678901000123', '71966666666', TRUE)
ON DUPLICATE KEY UPDATE id = id;

-- 4. INSUMOS (chave natural: nome)
INSERT INTO insumos (nome, unidade_medida, quantidade_atual, estoque_minimo, fornecedor_id, ativo)
SELECT 'Garrafa PET 2L', 'UN', 0, 500,
       (SELECT id FROM fornecedores WHERE cnpj = '12345678000190' LIMIT 1), TRUE
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM insumos WHERE nome = 'Garrafa PET 2L');

INSERT INTO insumos (nome, unidade_medida, quantidade_atual, estoque_minimo, fornecedor_id, ativo)
SELECT 'Acucar refinado', 'KG', 0, 200,
       (SELECT id FROM fornecedores WHERE cnpj = '23456789000101' LIMIT 1), TRUE
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM insumos WHERE nome = 'Acucar refinado');

INSERT INTO insumos (nome, unidade_medida, quantidade_atual, estoque_minimo, fornecedor_id, ativo)
SELECT 'Concentrado de laranja', 'L', 0, 100,
       (SELECT id FROM fornecedores WHERE cnpj = '34567890000112' LIMIT 1), TRUE
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM insumos WHERE nome = 'Concentrado de laranja');

INSERT INTO insumos (nome, unidade_medida, quantidade_atual, estoque_minimo, fornecedor_id, ativo)
SELECT 'Lata de aluminio 350ml', 'UN', 0, 1000,
       (SELECT id FROM fornecedores WHERE cnpj = '45678901000123' LIMIT 1), TRUE
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM insumos WHERE nome = 'Lata de aluminio 350ml');

INSERT INTO insumos (nome, unidade_medida, quantidade_atual, estoque_minimo, fornecedor_id, ativo)
SELECT 'Tampa plastica', 'UN', 0, 500,
       (SELECT id FROM fornecedores WHERE cnpj = '12345678000190' LIMIT 1), TRUE
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM insumos WHERE nome = 'Tampa plastica');

INSERT INTO insumos (nome, unidade_medida, quantidade_atual, estoque_minimo, fornecedor_id, ativo)
SELECT 'Concentrado de uva', 'L', 0, 80,
       (SELECT id FROM fornecedores WHERE cnpj = '34567890000112' LIMIT 1), TRUE
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM insumos WHERE nome = 'Concentrado de uva');

-- 5. MOVIMENTACOES
-- Chave natural: insumo + tipo + data + lote (lote nulo nas saidas).

-- Entrada Garrafa PET
INSERT INTO movimentacoes (insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, lote, validade, saldo_anterior, saldo_atual)
SELECT (SELECT id FROM insumos WHERE nome = 'Garrafa PET 2L' LIMIT 1),
       'ENTRADA', 10000, NULL,
       (SELECT id FROM usuarios WHERE login = 'joao.silva' LIMIT 1),
       '2026-11-20', 'PET-001', '2027-11-20', 0, 10000
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM movimentacoes
    WHERE insumo_id = (SELECT id FROM insumos WHERE nome = 'Garrafa PET 2L' LIMIT 1)
      AND tipo = 'ENTRADA'
      AND data_movimentacao = '2026-11-20'
      AND lote = 'PET-001'
);

-- Saida Garrafa PET
INSERT INTO movimentacoes (insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, saldo_anterior, saldo_atual)
SELECT (SELECT id FROM insumos WHERE nome = 'Garrafa PET 2L' LIMIT 1),
       'SAIDA', 2500,
       (SELECT id FROM setores WHERE nome = 'Envase' LIMIT 1),
       (SELECT id FROM usuarios WHERE login = 'joao.silva' LIMIT 1),
       '2026-11-21', 10000, 7500
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM movimentacoes
    WHERE insumo_id = (SELECT id FROM insumos WHERE nome = 'Garrafa PET 2L' LIMIT 1)
      AND tipo = 'SAIDA'
      AND data_movimentacao = '2026-11-21'
      AND lote IS NULL
);

-- Entrada Acucar
INSERT INTO movimentacoes (insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, lote, validade, saldo_anterior, saldo_atual)
SELECT (SELECT id FROM insumos WHERE nome = 'Acucar refinado' LIMIT 1),
       'ENTRADA', 1000, NULL,
       (SELECT id FROM usuarios WHERE login = 'joao.silva' LIMIT 1),
       '2026-11-20', 'ACU-001', '2027-11-20', 0, 1000
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM movimentacoes
    WHERE insumo_id = (SELECT id FROM insumos WHERE nome = 'Acucar refinado' LIMIT 1)
      AND tipo = 'ENTRADA'
      AND data_movimentacao = '2026-11-20'
      AND lote = 'ACU-001'
);

-- Saida Acucar
INSERT INTO movimentacoes (insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, saldo_anterior, saldo_atual)
SELECT (SELECT id FROM insumos WHERE nome = 'Acucar refinado' LIMIT 1),
       'SAIDA', 200,
       (SELECT id FROM setores WHERE nome = 'Producao' LIMIT 1),
       (SELECT id FROM usuarios WHERE login = 'maria.santos' LIMIT 1),
       '2026-11-22', 1000, 800
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM movimentacoes
    WHERE insumo_id = (SELECT id FROM insumos WHERE nome = 'Acucar refinado' LIMIT 1)
      AND tipo = 'SAIDA'
      AND data_movimentacao = '2026-11-22'
      AND lote IS NULL
);

-- Entrada Concentrado de laranja
INSERT INTO movimentacoes (insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, lote, validade, saldo_anterior, saldo_atual)
SELECT (SELECT id FROM insumos WHERE nome = 'Concentrado de laranja' LIMIT 1),
       'ENTRADA', 500, NULL,
       (SELECT id FROM usuarios WHERE login = 'maria.santos' LIMIT 1),
       '2026-11-20', 'LAR-001', '2027-05-20', 0, 500
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM movimentacoes
    WHERE insumo_id = (SELECT id FROM insumos WHERE nome = 'Concentrado de laranja' LIMIT 1)
      AND tipo = 'ENTRADA'
      AND data_movimentacao = '2026-11-20'
      AND lote = 'LAR-001'
);

-- Saida Concentrado de laranja
INSERT INTO movimentacoes (insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, saldo_anterior, saldo_atual)
SELECT (SELECT id FROM insumos WHERE nome = 'Concentrado de laranja' LIMIT 1),
       'SAIDA', 100,
       (SELECT id FROM setores WHERE nome = 'Producao' LIMIT 1),
       (SELECT id FROM usuarios WHERE login = 'maria.santos' LIMIT 1),
       '2026-11-22', 500, 400
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM movimentacoes
    WHERE insumo_id = (SELECT id FROM insumos WHERE nome = 'Concentrado de laranja' LIMIT 1)
      AND tipo = 'SAIDA'
      AND data_movimentacao = '2026-11-22'
      AND lote IS NULL
);

-- Entrada Latas
INSERT INTO movimentacoes (insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, lote, validade, saldo_anterior, saldo_atual)
SELECT (SELECT id FROM insumos WHERE nome = 'Lata de aluminio 350ml' LIMIT 1),
       'ENTRADA', 8000, NULL,
       (SELECT id FROM usuarios WHERE login = 'joao.silva' LIMIT 1),
       '2026-11-21', 'LAT-001', '2028-11-21', 0, 8000
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM movimentacoes
    WHERE insumo_id = (SELECT id FROM insumos WHERE nome = 'Lata de aluminio 350ml' LIMIT 1)
      AND tipo = 'ENTRADA'
      AND data_movimentacao = '2026-11-21'
      AND lote = 'LAT-001'
);

-- Saida Latas
INSERT INTO movimentacoes (insumo_id, tipo, quantidade, setor_id, usuario_id, data_movimentacao, saldo_anterior, saldo_atual)
SELECT (SELECT id FROM insumos WHERE nome = 'Lata de aluminio 350ml' LIMIT 1),
       'SAIDA', 1000,
       (SELECT id FROM setores WHERE nome = 'Envase' LIMIT 1),
       (SELECT id FROM usuarios WHERE login = 'joao.silva' LIMIT 1),
       '2026-11-22', 8000, 7000
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM movimentacoes
    WHERE insumo_id = (SELECT id FROM insumos WHERE nome = 'Lata de aluminio 350ml' LIMIT 1)
      AND tipo = 'SAIDA'
      AND data_movimentacao = '2026-11-22'
      AND lote IS NULL
);

-- 6. SALDOS
-- Recalcula o estoque a partir da ultima movimentacao de cada insumo.
-- Se nada mudou, o valor gravado e o mesmo (operacao idempotente); se o usuario
-- ja registrou movimentacoes novas, o saldo real e preservado.
UPDATE insumos i
SET quantidade_atual = (
    SELECT m.saldo_atual
    FROM movimentacoes m
    WHERE m.insumo_id = i.id
    ORDER BY m.data_movimentacao DESC, m.id DESC
    LIMIT 1
)
WHERE i.nome IN (
        'Garrafa PET 2L',
        'Acucar refinado',
        'Concentrado de laranja',
        'Lata de aluminio 350ml'
    )
  AND EXISTS (SELECT 1 FROM movimentacoes m WHERE m.insumo_id = i.id);
