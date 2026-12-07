# MovimentacaoResponseDTO

- **Pacote:** `br.com.senai.controle_bebidas.dtos`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/dtos/MovimentacaoResponseDTO.java`
- **Tipo:** DTO de saída (dados que o sistema **devolve** ao usuário)

## Explicação geral

Este é o **formato de resposta** do histórico de movimentações. Cada item devolvido mostra tudo o
que aconteceu naquela entrada ou saída:

- número da movimentação;
- qual insumo, qual setor e qual usuário (apenas os números);
- tipo, quantidade, lote e validade;
- a data real do fato e a data/hora em que foi lançado;
- o saldo **antes** e **depois**, para auditoria.

É a partir dessa lista que a empresa consegue responder perguntas como "quanto de açúcar saiu para
o setor Envase em novembro?" ou "quem registrou essa entrada?".

Ele é mais completo que o `MovimentacaoRequestDTO` porque inclui justamente os dados que o
sistema calcula sozinho.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 9 | Começa a classe `MovimentacaoResponseDTO`. |
| 11 | `id`: o número de identificação da movimentação. |
| 12 | `insumoId`: o número do insumo movimentado. |
| 13 | `tipo`: entrada ou saída. |
| 14 | `quantidade`: quanto foi movimentado. |
| 15 | `setorId`: o número do setor (pode vir vazio quando não se aplica). |
| 16 | `usuarioId`: o número do usuário que registrou. |
| 17 | `dataMovimentacao`: a data real em que o fato aconteceu. |
| 18 | `dataRegistro`: a data **e hora** (com fuso horário) em que foi lançado no sistema. |
| 19 | `lote`: o lote do produto, se informado. |
| 20 | `validade`: a validade do produto, se informada. |
| 21 | `saldoAnterior`: quanto havia em estoque antes desta movimentação. |
| 22 | `saldoAtual`: quanto ficou em estoque depois dela. |
| 24–25 | **Construtor vazio**: permite criar o objeto e preencher os campos aos poucos. |
| 27–29 | `getId()`: devolve o identificador. |
| 31–33 | `setId(...)`: grava o identificador. |
| 35–37 | `getInsumoId()`: devolve o número do insumo. |
| 39–41 | `setInsumoId(...)`: grava o número do insumo. |
| 43–45 | `getTipo()`: devolve o tipo da movimentação. |
| 47–49 | `setTipo(...)`: grava o tipo. |
| 51–53 | `getQuantidade()`: devolve a quantidade. |
| 55–57 | `setQuantidade(...)`: grava a quantidade. |
| 59–61 | `getSetorId()`: devolve o número do setor. |
| 63–65 | `setSetorId(...)`: grava o número do setor. |
| 67–69 | `getUsuarioId()`: devolve o número do usuário. |
| 71–73 | `setUsuarioId(...)`: grava o número do usuário. |
| 75–77 | `getDataMovimentacao()`: devolve a data real do fato. |
| 79–81 | `setDataMovimentacao(...)`: grava a data real do fato. |
| 83–85 | `getDataRegistro()`: devolve a data/hora do lançamento. |
| 87–89 | `setDataRegistro(...)`: grava a data/hora do lançamento. |
| 91–93 | `getLote()`: devolve o lote. |
| 95–97 | `setLote(...)`: grava o lote. |
| 99–101 | `getValidade()`: devolve a validade. |
| 103–105 | `setValidade(...)`: grava a validade. |
| 107–109 | `getSaldoAnterior()`: devolve o saldo de antes. |
| 111–113 | `setSaldoAnterior(...)`: grava o saldo de antes. |
| 115–117 | `getSaldoAtual()`: devolve o saldo de depois. |
| 119–121 | `setSaldoAtual(...)`: grava o saldo de depois. |
| 122 | Fecha a classe. |

### Exemplo de resposta

```json
{
  "id": 418,
  "insumoId": 12,
  "tipo": "SAIDA",
  "quantidade": 80.5,
  "setorId": 5,
  "usuarioId": 2,
  "dataMovimentacao": "2026-12-07",
  "dataRegistro": "2026-12-07T09:14:33.120-03:00",
  "lote": null,
  "validade": null,
  "saldoAnterior": 420.5,
  "saldoAtual": 340.0
}
```

Juntando duas movimentações seguidas, é possível conferir que o `saldoAtual` de uma é o
`saldoAnterior` da seguinte — como em um extrato bancário. Se isso deixar de bater, há um
problema a investigar.
