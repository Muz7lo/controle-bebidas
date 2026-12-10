# MovimentacaoRequestDTO

- **Pacote:** `br.com.senai.controle_bebidas.dtos`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/dtos/MovimentacaoRequestDTO.java`
- **Tipo:** DTO de entrada (dados que chegam para **registrar** uma movimentação)

## Explicação geral

Este é o **formulário de lançamento de uma entrada ou saída de estoque** — o momento em que o
operador informa que chegou ou saiu material.

Quem registra a movimentação fornece:

- **qual insumo** (`insumoId`);
- **se é entrada ou saída** (`tipo`);
- **a quantidade** (`quantidade`);
- **para qual setor** foi, quando aplicável (`setorId`, opcional na entrada);
- **quem registrou** (`usuarioId`, obrigatório);
- **a data real** do fato (`dataMovimentacao`);
- **o lote** (`lote`, opcional);
- **a validade** (`validade`, opcional).

> O `usuarioId` passou a ser enviado no corpo porque a autenticação por JWT foi removida. O serviço
> confere se o usuário existe e está ativo antes de gravar a movimentação.

Continuam sendo calculados pelo sistema, e **não** podem ser escolhidos por quem envia: o saldo
antes/depois e a data/hora do lançamento. Isso evita inconsistências.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 8 | Começa a classe `MovimentacaoRequestDTO`. |
| 10 | Cria o campo `insumoId`: o número do insumo que será movimentado. |
| 11 | Cria o campo `tipo`: entrada ou saída (`TipoMovimentacao`). |
| 12 | Cria o campo `quantidade`: quanto será movimentado (número decimal). |
| 13 | Cria o campo `setorId`: o número do setor envolvido (opcional na entrada). |
| 14 | Cria o campo `usuarioId`: quem está registrando a movimentação. |
| 15 | Cria o campo `dataMovimentacao`: a data em que o fato realmente aconteceu. |
| 16 | Cria o campo `lote`: o lote do produto (opcional). |
| 17 | Cria o campo `validade`: até quando o produto pode ser usado (opcional). |
| 19–20 | **Construtor vazio**: permite criar o objeto em branco para o JSON ser preenchido nele. |
| 22–24 | `getInsumoId()`: devolve o número do insumo. |
| 26–28 | `setInsumoId(...)`: grava o número do insumo. |
| 30–32 | `getTipo()`: devolve se é entrada ou saída. |
| 34–36 | `setTipo(...)`: grava o tipo. |
| 38–40 | `getQuantidade()`: devolve a quantidade. |
| 42–44 | `setQuantidade(...)`: grava a quantidade. |
| 46–48 | `getSetorId()`: devolve o número do setor. |
| 50–52 | `setSetorId(...)`: grava o número do setor. |
| 54–56 | `getUsuarioId()`: devolve o número do usuário responsável. |
| 58–60 | `setUsuarioId(...)`: grava o número do usuário responsável. |
| 62–64 | `getDataMovimentacao()`: devolve a data do fato. |
| 66–68 | `setDataMovimentacao(...)`: grava a data do fato. |
| 70–72 | `getLote()`: devolve o lote. |
| 74–76 | `setLote(...)`: grava o lote. |
| 78–80 | `getValidade()`: devolve a validade. |
| 82–84 | `setValidade(...)`: grava a validade. |
| 85 | Fecha a classe. |

### Exemplo: entrada de mercadoria

```json
{
  "insumoId": 12,
  "tipo": "ENTRADA",
  "quantidade": 500.0,
  "usuarioId": 1,
  "dataMovimentacao": "2026-12-07",
  "lote": "L2026-12",
  "validade": "2027-12-07"
}
```

### Exemplo: saída para a produção

```json
{
  "insumoId": 12,
  "tipo": "SAIDA",
  "quantidade": 80.5,
  "setorId": 5,
  "usuarioId": 2,
  "dataMovimentacao": "2026-12-07"
}
```
