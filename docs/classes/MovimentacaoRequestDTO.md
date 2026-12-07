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
- **para qual setor** foi, quando aplicável (`setorId`, opcional);
- **a data real** do fato (`dataMovimentacao`);
- **o lote** (`lote`, opcional);
- **a validade** (`validade`, opcional).

Repare no que **não** aparece: quem registrou (`usuarioId`), o saldo antes/depois e a data/hora do
lançamento. Esses dados **não podem ser escolhidos por quem envia** — o sistema os determina
sozinho, a partir do usuário logado e do estoque atual. Isso evita fraudes e inconsistências.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 8 | Começa a classe `MovimentacaoRequestDTO`. |
| 10 | Cria o campo `insumoId`: o número do insumo que será movimentado. |
| 11 | Cria o campo `tipo`: entrada ou saída (`TipoMovimentacao`). |
| 12 | Cria o campo `quantidade`: quanto será movimentado (número decimal). |
| 13 | Cria o campo `setorId`: o número do setor envolvido (opcional, pois nem toda movimentação tem setor). |
| 14 | Cria o campo `dataMovimentacao`: a data em que o fato realmente aconteceu. |
| 15 | Cria o campo `lote`: o lote do produto (opcional). |
| 16 | Cria o campo `validade`: até quando o produto pode ser usado (opcional). |
| 18–19 | **Construtor vazio**: permite criar o objeto em branco para o JSON ser preenchido nele. |
| 21–23 | `getInsumoId()`: devolve o número do insumo. |
| 25–27 | `setInsumoId(...)`: grava o número do insumo. |
| 29–31 | `getTipo()`: devolve se é entrada ou saída. |
| 33–35 | `setTipo(...)`: grava o tipo. |
| 37–39 | `getQuantidade()`: devolve a quantidade. |
| 41–43 | `setQuantidade(...)`: grava a quantidade. |
| 45–47 | `getSetorId()`: devolve o número do setor. |
| 49–51 | `setSetorId(...)`: grava o número do setor. |
| 53–55 | `getDataMovimentacao()`: devolve a data do fato. |
| 57–59 | `setDataMovimentacao(...)`: grava a data do fato. |
| 61–63 | `getLote()`: devolve o lote. |
| 65–67 | `setLote(...)`: grava o lote. |
| 69–71 | `getValidade()`: devolve a validade. |
| 73–75 | `setValidade(...)`: grava a validade. |
| 76 | Fecha a classe. |

### Exemplo: entrada de mercadoria

```json
{
  "insumoId": 12,
  "tipo": "ENTRADA",
  "quantidade": 500.0,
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
  "dataMovimentacao": "2026-12-07"
}
```
