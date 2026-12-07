# InsumoService

- **Pacote:** `br.com.senai.controle_bebidas.service`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/service/InsumoService.java`
- **Tipo:** serviço (concentra as regras de negócio dos insumos)

## Explicação geral

O `InsumoService` é o **cérebro** das operações com insumos. O controller apenas repassa os
pedidos; é aqui que as **decisões** são tomadas:

- conferir se os dados estão completos e válidos;
- verificar se o fornecedor existe e está ativo;
- criar o insumo já com estoque zero e ativo;
- filtrar e ordenar as listagens;
- impedir que a unidade de medida seja trocada depois que já houve movimentações;
- decidir, ao "excluir", se o insumo pode ser apagado ou apenas desativado;
- converter o objeto do banco (`Insumo`) no formato de resposta (`InsumoResponseDTO`).

Quando alguma regra é violada, ele lança uma `ApiException` com o código HTTP adequado.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `service`. |
| 20 | `@Service` avisa ao Spring que esta classe contém regras de negócio e deve ser gerenciada por ele. |
| 21 | Começa a classe `InsumoService`. |
| 23 | Cria o campo `final` para o repositório de insumos (acesso à tabela `insumos`). |
| 24 | Cria o campo `final` para o repositório de fornecedores (para conferir o fornecedor). |
| 25 | Cria o campo `final` para o repositório de movimentações (para saber se o insumo tem histórico). |
| 27–33 | **Construtor**: recebe os três repositórios do Spring e os guarda (injeção de dependência). |
| 35 | `@Transactional` diz que o método abaixo deve rodar como uma **transação**: ou tudo dá certo, ou nada é gravado. Se um erro acontecer no meio, o banco volta ao estado anterior. |
| 36 | Começa o método `criar`, que recebe o formulário e devolve o insumo criado. |
| 37 | Valida o nome (obrigatório, sem espaços sobrando) e guarda a versão limpa em `nome`. |
| 38 | Garante que a unidade de medida foi informada. |
| 39 | Valida o estoque mínimo (obrigatório e não negativo). |
| 40 | Valida as casas decimais do estoque mínimo conforme a unidade (`UN` = inteiro; `KG`/`L` = até 3 casas). |
| 41 | Garante que o número do fornecedor foi informado. |
| 43–44 | Busca o fornecedor no banco; se não existir, lança erro **404** ("Fornecedor não encontrado"). |
| 45 | Verifica se o fornecedor está **inativo**. |
| 46 | Se estiver inativo, lança erro **409** ("Fornecedor inativo") — não faz sentido vincular um insumo a quem não fornece mais. |
| 47 | Fecha o `if`. |
| 49 | Cria um `Insumo` novo, em branco. |
| 50 | Define o nome validado. |
| 51 | Define a unidade de medida. |
| 52 | Define a **quantidade atual como zero** — o estoque só cresce por meio de movimentações de entrada, nunca por cadastro. |
| 53 | Define o estoque mínimo validado. |
| 54 | Vincula o fornecedor encontrado. |
| 55 | Marca o insumo como ativo ao criar. |
| 56 | Salva no banco e converte o resultado para o DTO de resposta. |
| 57 | Fecha o método. |
| 59 | Começa o método `listar`, que recebe os filtros de nome e situação. |
| 60 | Traduz o texto `ativo` recebido (`"true"`, `"false"`, `"todos"` ou vazio) em `true`, `false` ou `null` (sem filtro). |
| 61–63 | Se o filtro for `null`, busca **todos** ordenados por nome; caso contrário, busca só os ativos ou só os inativos, também em ordem alfabética. |
| 65 | Normaliza a busca de nome: se não foi informado, usa texto vazio; se foi, remove espaços das pontas. |
| 66–69 | Percorre a lista: **filtra** pelo trecho de nome (ignorando maiúsculas/minúsculas), **converte** cada item para DTO e **coleta** tudo em uma lista nova. |
| 70 | Fecha o método. |
| 72–74 | `buscarPorId`: localiza o insumo (lançando 404 se não existir) e o converte para DTO. |
| 76 | `@Transactional` para a atualização (também tudo ou nada). |
| 77 | Começa o método `atualizar`, que recebe o id e os novos dados. |
| 78 | Busca o insumo existente — se não achar, o método `buscarEntidade` já lança 404. |
| 79–84 | Valida todos os campos obrigatórios do formulário de edição (nome, unidade, estoque mínimo, fornecedor e situação). |
| 86 | Verifica uma regra importante: o insumo **já tem movimentações** e a unidade de medida está sendo **alterada**? |
| 87 | Se sim, lança erro **409** — trocar de quilo para litro depois de já existirem movimentações tornaria o histórico sem sentido. |
| 88 | Fecha o `if`. |
| 90–91 | Busca o novo fornecedor; se não existir, lança 404. |
| 92 | Verifica se o fornecedor **mudou** em relação ao atual. |
| 93 | Se mudou **e** o novo fornecedor está inativo, lança erro 409. (Se o fornecedor continua o mesmo, não há problema em ele estar inativo — o insumo já estava ligado a ele.) |
| 94 | Fecha o `if`. |
| 95 | (Linha em branco — separa validações da gravação.) |
| 97 | Atualiza o nome. |
| 98 | Atualiza a unidade de medida. |
| 99 | Atualiza o estoque mínimo. |
| 100 | Atualiza o fornecedor. |
| 101 | Atualiza a situação (ativo/inativo). |
| 102 | Salva e devolve o DTO de resposta. |
| 103 | Fecha o método. |
| 105 | `@Transactional` para a exclusão. |
| 106 | Começa o método `excluir`, que recebe o id. |
| 107 | Busca o insumo (404 se não existir). |
| 108 | Pergunta ao banco: "este insumo já apareceu em alguma movimentação?". |
| 109–110 | Se **sim**, apenas marca como inativo e salva — apagar quebraria o histórico. |
| 111–113 | Se **não**, pode apagar de verdade do banco, pois não há registro dependendo dele. |
| 114 | Fecha o método. |
| 116–119 | `buscarEntidade`: método auxiliar que busca o insumo pelo id e lança **404** se não encontrar. Devolve o objeto do banco (não o DTO). |
| 121 | Começa o método **privado** `paraResponse`, que converte `Insumo` em `InsumoResponseDTO`. |
| 122 | Cria o DTO vazio. |
| 123–129 | Copia campo por campo. Note que, no fornecedor, ele copia só o `id` (`insumo.getFornecedor().getId()`), e não o fornecedor inteiro. |
| 130 | Devolve o DTO pronto. |
| 131 | Fecha o método. |
| 132 | Fecha a classe. |

### Por que "tudo ou nada" (`@Transactional`)?

Imagine uma operação que grava o insumo e depois grava um alerta. Se a segunda gravação falhar, o
insumo ficaria salvo pela metade. A transação garante que, se qualquer passo falhar, **todos** os
passos são desfeitos. É como uma transferência bancária: o dinheiro não pode sair de uma conta sem
entrar na outra.

### A regra mais interessante: excluir x inativar

| Situação | O que o sistema faz | Por quê |
|---|---|---|
| Insumo **nunca** foi movimentado | Apaga do banco | Não há histórico para preservar. |
| Insumo **já** foi movimentado | Apenas desativa | Apagar deixaria movimentações apontando para algo inexistente. |

O cliente da API nem precisa saber dessa diferença: ele sempre chama `DELETE`, e o serviço decide
a melhor forma.
