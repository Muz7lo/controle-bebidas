# TipoMovimentacao

- **Pacote:** `br.com.senai.controle_bebidas.enums`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/enums/TipoMovimentacao.java`
- **Tipo:** enumeração (`enum`) — uma lista fechada de opções

## Explicação geral

Esta classe é um **enum**, ou seja, uma lista de opções permitidas. Aqui ela responde a uma única
pergunta: **a movimentação de estoque foi de entrada ou de saída?**

Só existem duas respostas possíveis: `ENTRADA` (chegou material ao estoque) ou `SAIDA`
(material saiu para a produção). Como o `enum` fecha a lista, é impossível alguém digitar
"entrada", "Entrada" ou "recebido" e gerar inconsistência — o programa só aceita exatamente uma
dessas duas palavras.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado. (Este arquivo não tinha nenhuma.)

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `enums`, onde ficam as listas de opções do sistema. |
| 3 | Começa a declaração da enumeração chamada `TipoMovimentacao`. |
| 4 | Define a opção `ENTRADA` (material que chega ao estoque). A vírgula indica que haverá outra opção depois. |
| 5 | Define a opção `SAIDA` (material que é retirado do estoque). |
| 6 | Fecha a lista de opções. |

### Onde isso é usado

Essa lista é usada no campo `tipo` da classe `Movimentacao`. Quando alguém registra uma
movimentação, o sistema consulta o valor (`ENTRADA` ou `SAIDA`) para decidir se **soma** ou
**subtrai** a quantidade do estoque.
