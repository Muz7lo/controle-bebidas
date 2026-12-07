# Validacao

- **Pacote:** `br.com.senai.controle_bebidas.util`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/util/Validacao.java`
- **Tipo:** classe utilitária (reúne regras de verificação reaproveitáveis)

## Explicação geral

A classe `Validacao` é uma **caixa de ferramentas de conferência**. Ela reúne, em um só lugar,
as verificações que o sistema faz antes de aceitar dados vindos de quem usa a API.

Exemplos do que ela confere:

- o campo de texto foi preenchido?
- o objeto foi informado?
- o número é negativo?
- a quantidade tem casas decimais permitidas para a unidade escolhida?
- o CNPJ tem exatamente 14 dígitos?

Quando alguma regra é violada, a classe **lança uma exceção** (`ApiException`) com uma mensagem
clara e o código HTTP 400 (que significa "pedido inválido"). Assim, o usuário recebe uma
explicação do que corrigir, em vez de um erro genérico.

Todos os métodos são `static` e a classe não pode ser criada (`private Validacao()`), porque ela
não representa um objeto: é apenas um conjunto de funções de apoio.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `util`, onde ficam utilitários (ferramentas de apoio). |
| 9 | `public final class Validacao` cria a classe. `final` significa que ninguém pode criar uma "subclasse" a partir dela — um cuidado a mais para uma classe só de utilidades. |
| 11–12 | **Construtor privado**: impede que alguém faça `new Validacao()`. Ou seja, a classe não deve ser instanciada; seus métodos são usados diretamente pelo nome da classe. |
| 14 | Começa o método `textoObrigatorio`, que recebe um texto (`valor`) e o nome do campo (`campo`) e devolve o texto já limpo. |
| 15 | Verifica duas coisas ao mesmo tempo: se o texto é nulo (`null`) **ou** se, após remover os espaços das pontas (`trim()`), ele ficou vazio (`isEmpty()`). |
| 16 | Se a verificação anterior deu positivo, interrompe tudo e lança um erro 400 dizendo qual campo é obrigatório. |
| 17 | Fecha o bloco `if`. |
| 18 | Se o texto estava preenchido, devolve a versão sem espaços sobrando nas pontas. |
| 19 | Fecha o método. |
| 21 | Começa o método `objetoObrigatorio`, que recebe qualquer objeto e o nome do campo. |
| 22 | Verifica se o objeto é `null` (ou seja, se nada foi informado). |
| 23 | Se estiver nulo, lança o erro 400 informando o campo obrigatório. |
| 24 | Fecha o `if`. |
| 25 | Fecha o método. |
| 27 | Começa o método `filtroAtivo`, que traduz o texto recebido na URL (`ativo`) em `true`, `false` ou "sem filtro". |
| 28 | Se nada foi informado, se está em branco **ou** se foi digitado "true" (sem diferenciar maiúsculas), considera que o filtro é **somente ativos**. |
| 29 | Devolve `true` nesse caso. |
| 30 | Fecha o `if`. |
| 31 | Se foi digitado "false", o filtro é **somente inativos**. |
| 32 | Devolve `false` nesse caso. |
| 33 | Fecha o `if`. |
| 34 | Se foi digitado "todos", significa **não filtrar** por situação. |
| 35 | Devolve `null`, que aqui representa "sem filtro". |
| 36 | Fecha o `if`. |
| 37 | Se o texto não for nenhuma dessas opções, lança erro 400 dizendo que o parâmetro `ativo` é inválido. |
| 38 | Fecha o método. |
| 40 | Começa o método `naoNegativo`, que garante que um número não seja negativo. |
| 41 | Primeiro chama `objetoObrigatorio` para garantir que o número foi informado (evita erro se for `null`). |
| 42 | `compareTo(BigDecimal.ZERO) < 0` pergunta: "este número é menor que zero?". |
| 43 | Se for negativo, lança erro 400 com a mensagem de que o campo não pode ser negativo. |
| 44 | Fecha o `if`. |
| 45 | Devolve o número, já validado. |
| 46 | Fecha o método. |
| 48 | Começa o método `validarQuantidade`, que confere uma quantidade junto com a unidade de medida. |
| 49 | Verifica se a quantidade é `null` **ou** se é menor ou igual a zero. |
| 50 | Se sim, lança erro 400: "A quantidade deve ser maior que zero". |
| 51 | Fecha o `if`. |
| 52 | Chama a verificação de casas decimais (explicada na linha 60), passando a quantidade e a unidade. |
| 53 | Fecha o método. |
| 54 | (Linha em branco — apenas separa visualmente os métodos.) |
| 55 | Começa o método `validarEstoqueMinimo`, que confere o estoque mínimo. |
| 56 | Reaproveita `naoNegativo` para garantir que o valor foi informado e não é negativo. |
| 57 | Verifica as casas decimais conforme a unidade. |
| 58 | Fecha o método. |
| 60 | Começa o método **privado** `validarCasasDecimais`. Por ser `private`, só pode ser usado dentro desta própria classe — é um detalhe interno. |
| 61 | `stripTrailingZeros().scale()` descobre quantas casas decimais "reais" o número tem (assim, `2,500` conta como 0 casas). |
| 62 | Se a unidade for `UN` (unidade inteira) e houver qualquer casa decimal... |
| 63–64 | ...lança erro 400 dizendo que, para `UN`, a quantidade deve ser inteira. |
| 65 | Fecha o `if`. |
| 66 | Se a unidade **não** for `UN` e houver mais de 3 casas decimais... |
| 67–68 | ...lança erro 400 dizendo que o máximo é três casas decimais. |
| 69 | Fecha o `if`. |
| 70 | Fecha o método. |
| 72 | Começa o método `cnpj`, que valida e padroniza um CNPJ. |
| 73 | Usa `textoObrigatorio` para garantir que algo foi digitado e, em seguida, `replaceAll("\\D", "")` remove tudo que **não** for dígito (pontos, barras, traços). |
| 74 | Confere se sobraram exatamente 14 dígitos. |
| 75 | Se não, lança erro 400 avisando que o CNPJ precisa ter 14 dígitos. |
| 76 | Fecha o `if`. |
| 77 | Devolve o CNPJ só com números, pronto para ser salvo. |
| 78 | Fecha o método. |
| 79 | Fecha a classe. |

### Analogia

Pense na `Validacao` como o **portão de entrada de uma fábrica**: ninguém passa sem crachá, sem
uniforme e sem aviso de segurança. Se algo estiver errado, o portão não abre e a pessoa recebe
uma explicação do motivo — exatamente o que a API faz com os dados recebidos.
