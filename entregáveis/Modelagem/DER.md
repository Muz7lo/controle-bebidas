# DER — Diagrama Entidade-Relacionamento

Projeto Integrador • Indústria de Bebidas • Banco `industria_bebidas`

## Diagrama (Mermaid)

```mermaid
erDiagram
    USUARIOS ||--o{ MOVIMENTACOES : "registra"
    SETORES  ||--o{ MOVIMENTACOES : "solicita"
    FORNECEDORES ||--o{ INSUMOS : "fornece"
    INSUMOS  ||--o{ MOVIMENTACOES : "movimenta"

    USUARIOS {
        BIGINT id PK
        VARCHAR nome
        VARCHAR login UK
        VARCHAR senha
        BOOLEAN ativo
    }

    SETORES {
        BIGINT id PK
        VARCHAR nome
        VARCHAR descricao
        BOOLEAN ativo
    }

    FORNECEDORES {
        BIGINT id PK
        VARCHAR nome
        VARCHAR cnpj UK
        VARCHAR telefone
        BOOLEAN ativo
    }

    INSUMOS {
        BIGINT id PK
        VARCHAR nome
        VARCHAR unidade_medida
        DECIMAL quantidade_atual
        DECIMAL estoque_minimo
        BIGINT fornecedor_id FK
        BOOLEAN ativo
    }

    MOVIMENTACOES {
        BIGINT id PK
        BIGINT insumo_id FK
        VARCHAR tipo
        DECIMAL quantidade
        BIGINT setor_id FK
        BIGINT usuario_id FK
        DATE data_movimentacao
        TIMESTAMP data_registro
        VARCHAR lote
        DATE validade
        DECIMAL saldo_anterior
        DECIMAL saldo_atual
    }
```

## Diagrama em texto

```text
┌──────────────┐          ┌──────────────────┐          ┌──────────────┐
│  FORNECEDORES│ 1      N │      INSUMOS     │ 1      N │ MOVIMENTACOES│
│──────────────│──────────│──────────────────│──────────│──────────────│
│ id (PK)      │          │ id (PK)          │          │ id (PK)      │
│ nome         │          │ nome             │          │ insumo_id FK │
│ cnpj (UK)    │          │ unidade_medida   │          │ tipo         │
│ telefone     │          │ quantidade_atual │          │ quantidade   │
│ ativo        │          │ estoque_minimo   │          │ setor_id FK  │
└──────────────┘          │ fornecedor_id FK │          │ usuario_id FK│
                          │ ativo            │          │ data_mov...  │
                          └──────────────────┘          │ data_registro│
                                                        │ lote         │
┌──────────────┐                                        │ validade     │
│   USUARIOS   │ 1                                    N │ saldo_anterior│
│──────────────│────────────────────────────────────────│ saldo_atual  │
│ id (PK)      │                                        └──────────────┘
│ nome         │                                                │
│ login (UK)   │                                                │ N
│ senha        │                                                │
│ ativo        │                                        ┌──────────────┐
└──────────────┘                                        │   SETORES    │
                                                        │──────────────│
                                                        │ id (PK)      │
                                                        │ nome         │
                                                        │ descricao    │
                                                        │ ativo        │
                                                        └──────────────┘
```

## Cardinalidades

| Relacionamento | Cardinalidade | Regra |
| --- | --- | --- |
| Fornecedor → Insumo | 1 : N | Cada insumo possui **um único fornecedor principal**. O fornecedor pode ter vários insumos. |
| Insumo → Movimentação | 1 : N | Cada movimentação pertence a um insumo. O insumo mantém todo o histórico. |
| Usuário → Movimentação | 1 : N | Toda movimentação registra o usuário autenticado que a realizou. |
| Setor → Movimentação | 1 : N (opcional) | Saídas exigem setor ativo; entradas gravam `setor_id = NULL`. |

## Observações de modelagem

1. **Não existe tabela de lote.** Lote e validade são atributos informativos da movimentação;
   não há saldo separado por lote (Contrato, item 5).
2. **Não existe tabela de saldo separada.** O saldo atual fica em `insumos.quantidade_atual` e é
   alterado exclusivamente por movimentações, dentro de transação.
3. **Movimentações são imutáveis.** Não há `UPDATE`/`DELETE` de movimentações na API.
4. **Exclusão lógica.** Usuários sempre são inativados; setores, fornecedores e insumos são
   excluídos fisicamente apenas quando não possuem vínculos. Com vínculos, recebem `ativo = false`.
5. **Unidade de medida.** `UN` aceita apenas inteiros; `KG` e `L` aceitam até três casas decimais.
6. **Data operacional × data de registro.** `data_movimentacao` é informada pelo cliente e usada em
   filtros; `data_registro` é gerada pelo servidor no instante do lançamento e define a ordem contábil.
7. **Alertas.** Não há tabela de alertas: a situação é calculada em consulta
   (`quantidade_atual <= estoque_minimo` e `ativo = true`).

## Restrições principais

- `usuarios.login` — único.
- `fornecedores.cnpj` — único, 14 dígitos.
- `insumos.fornecedor_id` — `NOT NULL`, chave estrangeira para `fornecedores`.
- `insumos.quantidade_atual` e `insumos.estoque_minimo` — `CHECK >= 0`.
- `insumos.unidade_medida` — `CHECK IN ('UN','KG','L')`.
- `movimentacoes.quantidade` — `CHECK > 0`.
- `movimentacoes.tipo` — `CHECK IN ('ENTRADA','SAIDA')`.
- `movimentacoes.saldo_anterior` e `saldo_atual` — `CHECK >= 0`.
- `movimentacoes.insumo_id` e `usuario_id` — `NOT NULL`.

## Fontes editáveis

- `DER.mmd` — código Mermaid.
- `DER.puml` — código PlantUML.
