# FornecedorService

- **Pacote:** `br.com.senai.controle_bebidas.service`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/service/FornecedorService.java`
- **Tipo:** serviço (concentra as regras de negócio dos fornecedores)

## Explicação geral

O `FornecedorService` é o **cérebro** das operações com fornecedores. Ele cuida de:

- validar nome e CNPJ;
- impedir CNPJ duplicado (inclusive na edição, ignorando o próprio registro);
- criar o fornecedor já ativo;
- listar com filtro de situação;
- decidir, ao "excluir", entre apagar e apenas desativar;
- converter o objeto do banco no DTO de resposta.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `service`. |
| 17 | `@Service` avisa ao Spring que a classe contém regras de negócio. |
| 18 | Começa a classe `FornecedorService`. |
| 20 | Cria o campo `final` com o repositório de fornecedores. |
| 21 | Cria o campo `final` com o repositório de insumos (para saber se o fornecedor tem produtos ligados). |
| 23–26 | **Construtor**: recebe os dois repositórios do Spring e os guarda. |
| 28 | `@Transactional`: o método abaixo roda como transação (tudo ou nada). |
| 29 | Começa o método `criar`. |
| 30 | Valida o nome (obrigatório e limpo). |
| 31 | Valida o CNPJ, que volta só com os 14 dígitos. |
| 33 | Pergunta ao banco se já existe fornecedor com esse CNPJ. |
| 34 | Se existir, lança erro **409** ("CNPJ já cadastrado"). |
| 35 | Fecha o `if`. |
| 37 | Cria um `Fornecedor` novo em branco. |
| 38 | Define o nome validado. |
| 39 | Define o CNPJ validado. |
| 40 | Define o telefone (opcional, usado como veio). |
| 41 | Marca como ativo ao criar. |
| 42 | Salva no banco e devolve o DTO de resposta. |
| 43 | Fecha o método. |
| 45 | Começa o método `listar`. |
| 46 | Traduz o texto do filtro em `true`, `false` ou `null` (sem filtro). |
| 47–49 | Sem filtro: busca todos em ordem de cadastro. Com filtro: busca só ativos ou só inativos. |
| 50 | Converte cada item da lista para DTO e devolve a lista nova. |
| 51 | Fecha o método. |
| 53–55 | `buscarPorId`: busca o fornecedor (404 se não existir) e converte para DTO. |
| 57 | `@Transactional` para a atualização. |
| 58 | Começa o método `atualizar`. |
| 59 | Busca o fornecedor existente. |
| 60 | Valida o nome. |
| 61 | Valida o CNPJ. |
| 62 | Garante que o campo `ativo` foi informado. |
| 64 | Verifica se **outro** fornecedor (que não este) já usa esse CNPJ. |
| 65 | Se sim, lança erro 409. |
| 66 | Fecha o `if`. |
| 68 | Atualiza o nome. |
| 69 | Atualiza o CNPJ. |
| 70 | Atualiza o telefone. |
| 71 | Atualiza a situação (ativo/inativo). |
| 72 | Salva e devolve o DTO. |
| 73 | Fecha o método. |
| 75 | `@Transactional` para a exclusão. |
| 76 | Começa o método `excluir`. |
| 77 | Busca o fornecedor (404 se não existir). |
| 78 | Pergunta ao banco: "existe algum insumo deste fornecedor?". |
| 79–80 | Se **sim**, apenas desativa — apagar deixaria insumos apontando para um fornecedor inexistente. |
| 81–83 | Se **não**, apaga de verdade. |
| 84 | Fecha o método. |
| 86–89 | `buscarEntidade`: busca pelo id e lança **404** se não achar. |
| 91 | Começa o método **privado** `paraResponse`, que converte `Fornecedor` em DTO. |
| 92 | Cria o DTO vazio. |
| 93–97 | Copia id, nome, CNPJ, telefone e situação. |
| 98 | Devolve o DTO pronto. |
| 99 | Fecha o método. |
| 100 | Fecha a classe. |

### Por que `existsByCnpjAndIdNot` na edição?

Se o método fosse só `existsByCnpj`, editar um fornecedor sem trocar o CNPJ acusaria "já
cadastrado" — afinal, ele encontraria o **próprio** registro. O `AndIdNot` exclui o id atual da
busca, então só há conflito se o CNPJ pertencer a **outra** empresa.

### Diferença entre 404 e 409

| Código | Significado aqui | Exemplo |
|---|---|---|
| `404 Not Found` | O registro pedido não existe. | Editar fornecedor com id 999. |
| `409 Conflict` | O pedido é válido, mas conflita com o estado atual. | CNPJ que já pertence a outro fornecedor. |

Separar os dois ajuda o cliente da API a saber se o problema é "não achei" ou "achei, mas não
posso fazer isso".
