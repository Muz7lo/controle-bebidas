# SituacaoAlerta

- **Pacote:** `br.com.senai.controle_bebidas.enums`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/enums/SituacaoAlerta.java`
- **Tipo:** enumeração (`enum`) — uma lista fechada de opções

## Explicação geral

Esta classe é um **enum** que indica a **gravidade de um alerta de estoque**.

Hoje existe apenas uma opção: `CRITICO`. Ou seja, todo alerta gerado pelo sistema é tratado
como crítico — o que faz sentido no estado atual do projeto, em que só há um nível de aviso
(estoque abaixo do mínimo).

A vantagem de usar um `enum` é que, no futuro, novos níveis podem ser acrescentados (por exemplo
`ATENCAO`) em um único lugar, sem espalhar textos soltos pelo código. Trechos que comparam a
situação continuam funcionando com segurança.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado. (Este arquivo não tinha nenhuma.)

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `enums`, onde ficam as listas de opções do sistema. |
| 3 | Começa a declaração da enumeração chamada `SituacaoAlerta`. |
| 4 | Define a única opção existente hoje: `CRITICO`, usada para alertas de estoque abaixo do mínimo. |
| 5 | Fecha a lista de opções. |

### Observação

O nome "situação" foi escolhido em vez de "tipo" porque a ideia é representar **o quão grave**
está o problema, e não a categoria do alerta. Quando existir mais de um nível, a estrutura já
estará pronta para recebê-los.
