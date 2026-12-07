# SetorService

- **Pacote:** `br.com.senai.controle_bebidas.service`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/service/SetorService.java`
- **Tipo:** serviço (concentra as regras de negócio dos setores)

## Explicação geral

O `SetorService` é o **cérebro** das operações com setores. Ele cuida de:

- validar o nome do setor;
- impedir dois setores **ativos** com o mesmo nome;
- criar o setor já ativo;
- listar com filtro de situação;
- decidir, ao "excluir", entre apagar e desativar;
- converter o objeto do banco no DTO de resposta.

A regra de "nome único" tem um detalhe importante: ela vale apenas entre os setores **ativos**.
Isso permite desativar o setor "Envase" e, tempos depois, criar um novo setor ativo com o mesmo
nome, sem conflito.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `service`. |
| 17 | `@Service` avisa ao Spring que a classe contém regras de negócio. |
| 18 | Começa a classe `SetorService`. |
| 20 | Cria o campo `final` com o repositório de setores. |
| 21 | Cria o campo `final` com o repositório de movimentações (para saber se o setor tem histórico). |
| 23–26 | **Construtor**: recebe os dois repositórios do Spring e os guarda. |
| 28 | `@Transactional`: o método abaixo roda como transação. |
| 29 | Começa o método `criar`. |
| 30 | Valida o nome (obrigatório e limpo). |
| 31 | Pergunta se **já existe um setor ativo** com esse nome (sem diferenciar maiúsculas). |
| 32 | Se existir, lança erro **409** ("Nome de setor já cadastrado"). |
| 33 | Fecha o `if`. |
| 35 | Cria um `Setor` novo em branco. |
| 36 | Define o nome validado. |
| 37 | Define a descrição (opcional). |
| 38 | Marca como ativo ao criar. |
| 39 | Salva no banco e devolve o DTO de resposta. |
| 40 | Fecha o método. |
| 42 | Começa o método `listar`. |
| 43 | Traduz o texto do filtro em `true`, `false` ou `null` (sem filtro). |
| 44–46 | Sem filtro: busca todos em ordem de cadastro. Com filtro: busca só ativos ou só inativos. |
| 47 | Converte cada item da lista para DTO e devolve a lista nova. |
| 48 | Fecha o método. |
| 50–52 | `buscarPorId`: busca o setor (404 se não existir) e converte para DTO. |
| 54 | `@Transactional` para a atualização. |
| 55 | Começa o método `atualizar`. |
| 56 | Busca o setor existente. |
| 57 | Valida o nome. |
| 58 | Garante que o campo `ativo` foi informado. |
| 60 | Verifica se **outro** setor ativo já usa esse nome **e** se este setor está sendo mantido ativo. |
| 61 | Se sim, lança erro 409. |
| 62 | Fecha o `if`. |
| 64 | Atualiza o nome. |
| 65 | Atualiza a descrição. |
| 66 | Atualiza a situação. |
| 67 | Salva e devolve o DTO. |
| 68 | Fecha o método. |
| 70 | `@Transactional` para a exclusão. |
| 71 | Começa o método `excluir`. |
| 72 | Busca o setor (404 se não existir). |
| 73 | Pergunta ao banco se o setor já apareceu em alguma movimentação. |
| 74–75 | Se **sim**, apenas desativa — apagar quebraria o histórico. |
| 76–78 | Se **não**, apaga de verdade. |
| 79 | Fecha o método. |
| 81–84 | `buscarEntidade`: busca pelo id e lança **404** se não achar. |
| 86 | Começa o método **privado** `paraResponse`, que converte `Setor` em DTO. |
| 87 | Cria o DTO vazio. |
| 88–91 | Copia id, nome, descrição e situação. |
| 92 | Devolve o DTO pronto. |
| 93 | Fecha o método. |
| 94 | Fecha a classe. |

### Por que a verificação de nome na edição tem duas condições?

Na linha 60 há `existsByNomeAndAtivoTrueAndIdNot(nome, id) && Boolean.TRUE.equals(dto.getAtivo())`.
O raciocínio é:

1. **Só faz sentido reclamar de nome repetido se o setor vai ficar ativo.** Se está sendo
   desativado, pode conviver com outro setor ativo de mesmo nome — é justamente o caso de
   "aposentar" um setor antigo.
2. **Ignora o próprio registro** (`IdNot`), para não acusar conflito consigo mesmo.

Sem essas duas condições, desativar um setor poderia dar erro sem motivo.
