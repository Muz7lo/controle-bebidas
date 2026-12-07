-- Schema do banco de dados industria_bebidas
-- Alinhado com as entidades JPA do projeto (nomes de tabela no plural)

-- Cria o banco (compatível com XAMPP: root sem senha)
CREATE DATABASE IF NOT EXISTS industria_bebidas;
USE industria_bebidas;

DROP TABLE IF EXISTS movimentacoes;
DROP TABLE IF EXISTS insumos;
DROP TABLE IF EXISTS fornecedores;
DROP TABLE IF EXISTS setores;
DROP TABLE IF EXISTS usuarios;

CREATE TABLE usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    login VARCHAR(50) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE setores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    descricao VARCHAR(255),
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE fornecedores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    cnpj VARCHAR(14) NOT NULL UNIQUE,
    telefone VARCHAR(20),
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE insumos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    unidade_medida VARCHAR(2) NOT NULL,
    quantidade_atual DECIMAL(12,3) NOT NULL DEFAULT 0,
    estoque_minimo DECIMAL(12,3) NOT NULL DEFAULT 0,
    fornecedor_id BIGINT NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_insumo_fornecedor
    FOREIGN KEY (fornecedor_id)
    REFERENCES fornecedores(id),

    CONSTRAINT chk_insumo_quantidade
    CHECK (quantidade_atual >= 0),

    CONSTRAINT chk_insumo_minimo
    CHECK (estoque_minimo >= 0),

    CONSTRAINT chk_insumo_unidade
    CHECK (unidade_medida IN ('UN', 'KG', 'L'))
);

CREATE TABLE movimentacoes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    insumo_id BIGINT NOT NULL,
    tipo VARCHAR(10) NOT NULL,
    quantidade DECIMAL(12,3) NOT NULL,
    setor_id BIGINT,
    usuario_id BIGINT NOT NULL,
    data_movimentacao DATE NOT NULL,
    data_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    lote VARCHAR(50),
    validade DATE,
    saldo_anterior DECIMAL(12,3) NOT NULL,
    saldo_atual DECIMAL(12,3) NOT NULL,

    CONSTRAINT fk_mov_insumo
    FOREIGN KEY (insumo_id)
    REFERENCES insumos(id),

    CONSTRAINT fk_mov_setor
    FOREIGN KEY (setor_id)
    REFERENCES setores(id),

    CONSTRAINT fk_mov_usuario
    FOREIGN KEY (usuario_id)
    REFERENCES usuarios(id),

    CONSTRAINT chk_mov_tipo
    CHECK (tipo IN ('ENTRADA', 'SAIDA')),

    CONSTRAINT chk_mov_quantidade
    CHECK (quantidade > 0),

    CONSTRAINT chk_mov_saldos
    CHECK (saldo_anterior >= 0 AND saldo_atual >= 0)
);
