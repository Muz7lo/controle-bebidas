# UnidadeMedida

- **Pacote:** `br.com.senai.controle_bebidas.enums`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/enums/UnidadeMedida.java`
- **Tipo:** enumeração (`enum`) — uma lista fechada de opções

## Explicação geral

Esta classe é um **enum** que define **em que unidade um insumo é medido**.

Existem três opções:

- `UN` — unidade (peças, garrafas, caixas);
- `KG` — quilograma (peso);
- `L` — litro (volume).

Ela evita erros comuns, como cadastrar "litros", "Lt" ou "litro" em lugares diferentes. Com o
`enum`, todo o sistema fala a mesma língua. Além disso, a regra de validação usa essa informação:
para `UN` a quantidade precisa ser inteira; para `KG` e `L` são permitidas até três casas
decimais.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado. (Este arquivo não tinha nenhuma.)

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `enums`, onde ficam as listas de opções do sistema. |
| 3 | Começa a declaração da enumeração chamada `UnidadeMedida`. |
| 4 | Define a opção `UN` (unidade/peça). A vírgula indica que há mais opções. |
| 5 | Define a opção `KG` (quilograma). |
| 6 | Define a opção `L` (litro). |
| 7 | Fecha a lista de opções. |

### Onde isso é usado

O campo `unidadeMedida` da classe `Insumo` só aceita um desses três valores. A classe
`Validacao` consulta esse valor para decidir se a quantidade pode ter casas decimais.
