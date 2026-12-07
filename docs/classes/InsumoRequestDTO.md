# InsumoRequestDTO

- **Pacote:** `br.com.senai.controle_bebidas.dtos`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/dtos/InsumoRequestDTO.java`
- **Tipo:** DTO de entrada (dados que chegam para **criar** um insumo)

## Explicação geral

**DTO** significa *Data Transfer Object* — "objeto de transferência de dados". É uma caixa
simples, usada apenas para carregar informações de um ponto a outro.

Este DTO específico é o **formulário de cadastro de um insumo novo**. Quando alguém envia um
pedido para criar um insumo, o corpo desse pedido é lido e guardado neste objeto. Depois, a
camada de serviço pega esses valores e monta o `Insumo` de verdade para salvar no banco.

Repare no que **não** existe aqui: `id`, `quantidadeAtual` e `ativo`. Isso é proposital — quem
cria o insumo não escolhe o número de identificação (o banco gera), não define o estoque inicial
(isso só muda por movimentação) e não decide a situação (todo insumo novo nasce ativo).

Usar um DTO em vez de receber o `Insumo` direto evita que alguém mal-intencionado envie campos
que não deveria controlar.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 7 | Começa a classe `InsumoRequestDTO`. |
| 9 | Cria o campo `nome` (texto): nome do insumo que será cadastrado. |
| 10 | Cria o campo `unidadeMedida`: a unidade do insumo (`UN`, `KG` ou `L`). |
| 11 | Cria o campo `estoqueMinimo`: o limite mínimo de estoque para gerar alertas. |
| 12 | Cria o campo `fornecedorId`: o **número** do fornecedor (e não o fornecedor inteiro), que é o que o cliente da API consegue informar. |
| 14–15 | **Construtor vazio**: permite criar o objeto em branco; a biblioteca que lê o JSON preenche os campos depois. |
| 17–19 | `getNome()`: devolve o nome recebido. |
| 21–23 | `setNome(...)`: grava o nome recebido. |
| 25–27 | `getUnidadeMedida()`: devolve a unidade recebida. |
| 29–31 | `setUnidadeMedida(...)`: grava a unidade recebida. |
| 33–35 | `getEstoqueMinimo()`: devolve o estoque mínimo recebido. |
| 37–39 | `setEstoqueMinimo(...)`: grava o estoque mínimo recebido. |
| 41–43 | `getFornecedorId()`: devolve o número do fornecedor recebido. |
| 45–47 | `setFornecedorId(...)`: grava o número do fornecedor recebido. |
| 48 | Fecha a classe. |

### Exemplo de JSON aceito por este DTO

```json
{
  "nome": "Açúcar refinado",
  "unidadeMedida": "KG",
  "estoqueMinimo": 50.0,
  "fornecedorId": 3
}
```

Se alguém tentar enviar `"id": 99` ou `"ativo": false`, esses valores simplesmente são ignorados,
porque o DTO não tem esses campos. É uma proteção natural.
