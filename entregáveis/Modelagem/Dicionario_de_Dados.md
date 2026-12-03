# Dicionário de dados — `industria_bebidas`

Tipos físicos conforme `schema.sql` (MySQL 5.7/8.x). A aplicação usa JPA/Hibernate com
`ddl-auto=none`; o schema é criado pelos scripts SQL.

## 1. `usuarios`

| Coluna | Tipo | Nulo | Chave / restrição | Descrição |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | não | PK, auto incremento | Identificador do usuário |
| `nome` | `VARCHAR(100)` | não | — | Nome completo |
| `login` | `VARCHAR(50)` | não | UNIQUE | Login de acesso; não pode repetir |
| `senha` | `VARCHAR(255)` | não | — | Hash BCrypt da senha; nunca retornado pela API |
| `ativo` | `BOOLEAN` | não | default `TRUE` | Inativação lógica; usuário inativo não autentica |

## 2. `setores`

| Coluna | Tipo | Nulo | Chave / restrição | Descrição |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | não | PK, auto incremento | Identificador do setor |
| `nome` | `VARCHAR(100)` | não | — | Nome do setor; único entre ativos (regra de serviço) |
| `descricao` | `VARCHAR(255)` | sim | — | Descrição livre |
| `ativo` | `BOOLEAN` | não | default `TRUE` | Setor inativo não pode ser usado em saída |

## 3. `fornecedores`

| Coluna | Tipo | Nulo | Chave / restrição | Descrição |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | não | PK, auto incremento | Identificador do fornecedor |
| `nome` | `VARCHAR(150)` | não | — | Razão social / nome fantasia |
| `cnpj` | `VARCHAR(14)` | não | UNIQUE | Apenas dígitos; 14 posições |
| `telefone` | `VARCHAR(20)` | sim | — | Telefone de contato |
| `ativo` | `BOOLEAN` | não | default `TRUE` | Fornecedor inativo não pode ser atribuído a novo vínculo |

## 4. `insumos`

| Coluna | Tipo | Nulo | Chave / restrição | Descrição |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | não | PK, auto incremento | Identificador do insumo |
| `nome` | `VARCHAR(150)` | não | — | Nome do insumo |
| `unidade_medida` | `VARCHAR(2)` | não | CHECK `UN`, `KG`, `L` | Unidade de medida |
| `quantidade_atual` | `DECIMAL(12,3)` | não | CHECK `>= 0`, default `0` | Saldo atual; alterado somente por movimentação |
| `estoque_minimo` | `DECIMAL(12,3)` | não | CHECK `>= 0`, default `0` | Limite para alerta de estoque crítico |
| `fornecedor_id` | `BIGINT` | não | FK → `fornecedores.id` | Fornecedor principal do insumo |
| `ativo` | `BOOLEAN` | não | default `TRUE` | Inativação lógica; insumo inativo não movimenta |

## 5. `movimentacoes`

| Coluna | Tipo | Nulo | Chave / restrição | Descrição |
| --- | --- | --- | --- | --- |
| `id` | `BIGINT` | não | PK, auto incremento | Identificador da movimentação |
| `insumo_id` | `BIGINT` | não | FK → `insumos.id` | Insumo movimentado |
| `tipo` | `VARCHAR(10)` | não | CHECK `ENTRADA`, `SAIDA` | Tipo da operação |
| `quantidade` | `DECIMAL(12,3)` | não | CHECK `> 0` | Quantidade movimentada |
| `setor_id` | `BIGINT` | sim | FK → `setores.id` | Obrigatório em `SAIDA`; nulo em `ENTRADA` |
| `usuario_id` | `BIGINT` | não | FK → `usuarios.id` | Usuário autenticado que registrou |
| `data_movimentacao` | `DATE` | não | — | Data operacional informada; não pode ser futura |
| `data_registro` | `TIMESTAMP` | não | default `CURRENT_TIMESTAMP` | Instante real do lançamento; gerado pelo servidor |
| `lote` | `VARCHAR(50)` | sim | — | Lote informativo (somente entrada) |
| `validade` | `DATE` | sim | — | Validade informativa (somente entrada) |
| `saldo_anterior` | `DECIMAL(12,3)` | não | CHECK `>= 0` | Saldo do insumo antes da operação |
| `saldo_atual` | `DECIMAL(12,3)` | não | CHECK `>= 0` | Saldo do insumo após a operação |

## 6. Enumerations da aplicação

| Enum | Valores | Uso |
| --- | --- | --- |
| `UnidadeMedida` | `UN`, `KG`, `L` | `insumos.unidade_medida` |
| `TipoMovimentacao` | `ENTRADA`, `SAIDA` | `movimentacoes.tipo` |
| `SituacaoAlerta` | `CRITICO` | Calculado em `GET /api/alertas/estoque`; não persistido |

## 7. Regras de integridade

| Regra | Implementação |
| --- | --- |
| Saldo inicial zero | `insumos.quantidade_atual DEFAULT 0`; `InsumoService.criar` grava `BigDecimal.ZERO` |
| Quantidade positiva | `CHECK (quantidade > 0)` + validação no serviço |
| Sem saldo negativo | `CHECK (saldo_atual >= 0)` + validação transacional + bloqueio pessimista |
| Unidade válida | `CHECK (unidade_medida IN ('UN','KG','L'))` |
| Tipo válido | `CHECK (tipo IN ('ENTRADA','SAIDA'))` |
| Histórico imutável | API sem endpoints de alteração/exclusão de movimentação |
| Preservação de referências | `DELETE` lógico quando há vínculos; exclusão física só sem vínculos |
| Login único | `UNIQUE (login)` |
| CNPJ único | `UNIQUE (cnpj)` |

## 8. Índices e chaves

- PKs: `usuarios.id`, `setores.id`, `fornecedores.id`, `insumos.id`, `movimentacoes.id`.
- UNIQUEs: `usuarios.login`, `fornecedores.cnpj`.
- FKs: `insumos.fornecedor_id`, `movimentacoes.insumo_id`, `movimentacoes.setor_id`,
  `movimentacoes.usuario_id`.
- Ordenações usadas pela API:
  - usuários, setores e fornecedores: `id ASC`;
  - insumos e alertas: `nome ASC`;
  - movimentações: `data_registro DESC, id DESC`.
