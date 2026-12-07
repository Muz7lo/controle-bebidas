# Alerta

- **Pacote:** `br.com.senai.controle_bebidas.model`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/model/Alerta.java`
- **Tipo:** classe simples de transporte de dados (não é gravada no banco)

## Explicação geral

A classe `Alerta` representa um **aviso de estoque baixo** que o sistema mostra ao usuário.

Diferente de `Insumo` ou `Fornecedor`, ela **não vira uma tabela no banco de dados** — não tem
`@Entity`. Ela existe apenas na memória, como um "recado" montado na hora:

> "O insumo *Açúcar* está com 3,5 kg, abaixo do mínimo de 10 kg → situação CRÍTICO."

Ela reúne só o necessário para o usuário entender o problema: qual insumo, quanto tem, quanto
deveria ter no mínimo e qual a gravidade da situação.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `model`. |
| 7 | Começa a classe `Alerta`. Repare que **não** existe `@Entity` aqui: ela não é uma tabela do banco, é só um objeto temporário usado para montar a resposta da API. |
| 9 | Cria o campo `insumoId` (número inteiro): o identificador do insumo que gerou o alerta. |
| 11 | Cria o campo `nome` (texto): o nome do insumo, para o alerta ser legível. |
| 13 | Cria o campo `quantidadeAtual` (número decimal): quanto existe hoje no estoque. |
| 15 | Cria o campo `estoqueMinimo` (número decimal): o mínimo que deveria existir. |
| 17 | Cria o campo `situacao`, que só aceita os valores da lista `SituacaoAlerta` (por exemplo `CRITICO`, `ATENCAO`), indicando a gravidade. |
| 19–20 | **Construtor vazio**: permite criar um alerta em branco e preencher depois. É o formato que bibliotecas de conversão para JSON costumam usar. |
| 22–24 | `getInsumoId()`: devolve o identificador do insumo. |
| 26–28 | `setInsumoId(...)`: grava o identificador do insumo. |
| 30–32 | `getNome()`: devolve o nome do insumo. |
| 34–36 | `setNome(...)`: grava o nome do insumo. |
| 38–40 | `getQuantidadeAtual()`: devolve a quantidade atual em estoque. |
| 42–44 | `setQuantidadeAtual(...)`: grava a quantidade atual. |
| 46–48 | `getEstoqueMinimo()`: devolve o estoque mínimo. |
| 50–52 | `setEstoqueMinimo(...)`: grava o estoque mínimo. |
| 54–56 | `getSituacao()`: devolve a gravidade do alerta. |
| 58–60 | `setSituacao(...)`: define a gravidade do alerta. |
| 61 | Fecha a classe. |

### Analogia

Pense no `Insumo` como a **ficha completa** de um produto no almoxarifado e no `Alerta` como um
**bilhete amarelo** colado na porta dizendo: "este produto está acabando". O bilhete não é
guardado no arquivo; ele é criado quando necessário e descartado depois.
