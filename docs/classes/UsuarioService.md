# UsuarioService

- **Pacote:** `br.com.senai.controle_bebidas.service`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/service/UsuarioService.java`
- **Tipo:** serviço (concentra as regras de negócio dos usuários)

## Explicação geral

O `UsuarioService` é o **cérebro** das operações com usuários. Ele cuida de:

- validar nome, login e senha;
- exigir senha com pelo menos 8 caracteres;
- impedir logins duplicados;
- **criptografar a senha** antes de salvar;
- listar com filtro de situação;
- editar nome, login e situação;
- inativar contas (nunca apagar — para preservar o histórico);
- converter o objeto do banco no DTO de resposta, **sem a senha**.

A criptografia é feita pelo `PasswordEncoder` (BCrypt), configurado na `SecurityConfig`.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `service`. |
| 17 | `@Service` avisa ao Spring que a classe contém regras de negócio. |
| 18 | Começa a classe `UsuarioService`. |
| 20 | Campo `final` com o repositório de usuários. |
| 21 | Campo `final` com o codificador de senhas. |
| 23–26 | **Construtor**: recebe os dois itens do Spring e os guarda. |
| 28 | `@Transactional`: o método abaixo roda como transação. |
| 29 | Começa o método `cadastrar`. |
| 30 | Valida o nome (obrigatório e limpo). |
| 31 | Valida o login (obrigatório e limpo). |
| 32 | Valida a senha (obrigatória). |
| 34 | Verifica se a senha tem menos de 8 caracteres. |
| 35 | Se tiver, lança **400** com a regra de tamanho mínimo. |
| 36 | Fecha o `if`. |
| 37 | Pergunta ao banco se o login já existe. |
| 38 | Se existir, lança **409** ("Login já cadastrado"). |
| 39 | Fecha o `if`. |
| 41 | Cria um `Usuario` novo em branco. |
| 42 | Define o nome. |
| 43 | Define o login. |
| 44 | Define a senha **já criptografada** com `passwordEncoder.encode(senha)`. A senha digitada nunca é gravada. |
| 45 | Marca a conta como ativa. |
| 47 | Salva no banco e devolve o DTO de resposta (sem senha). |
| 48 | Fecha o método. |
| 50 | Começa o método `listar`. |
| 51 | Traduz o texto do filtro em `true`, `false` ou `null` (sem filtro). |
| 52–54 | Sem filtro: busca todos em ordem de cadastro. Com filtro: busca só ativos ou só inativos. |
| 55 | Converte cada item para DTO e devolve a lista. |
| 56 | Fecha o método. |
| 58–60 | `buscarPorId`: busca o usuário (404 se não existir) e converte para DTO. |
| 62 | `@Transactional` para a atualização. |
| 63 | Começa o método `atualizar`. |
| 64 | Busca o usuário existente. |
| 65 | Valida o nome. |
| 66 | Valida o login. |
| 67 | Garante que o campo `ativo` foi informado. |
| 69 | Verifica se o login foi **alterado** (`!login.equals(...)`) **e**, se foi, se já pertence a outra pessoa. |
| 70 | Se sim, lança **409**. Se o login continua o mesmo, não há conflito — é o próprio usuário. |
| 71 | Fecha o `if`. |
| 73 | Atualiza o nome. |
| 74 | Atualiza o login. |
| 75 | Atualiza a situação (ativo/inativo). |
| 76 | Salva e devolve o DTO. |
| 77 | Fecha o método. |
| 79 | `@Transactional` para a inativação. |
| 80 | Começa o método `inativar`. |
| 81 | Busca o usuário (404 se não existir). |
| 82 | Marca como inativo. |
| 83 | Salva a alteração. |
| 84 | Fecha o método. |
| 86–89 | `buscarEntidade`: busca pelo id e lança **404** se não achar. |
| 91 | Começa o método **privado** `paraResponse`. |
| 92 | Cria o DTO vazio. |
| 93 | Copia o id. |
| 94 | Copia o nome. |
| 95 | Copia o login. |
| 96 | Copia a situação. |
| 97 | Devolve o DTO — **sem nenhuma linha copiando a senha**, de propósito. |
| 98 | Fecha o método. |
| 99 | Fecha a classe. |

### Por que aqui não existe "apagar de verdade"?

Nos outros serviços, o "excluir" apaga o registro se ele nunca foi usado. Aqui, o método se chama
`inativar` e **sempre** apenas desativa — nunca apaga. O motivo é que toda movimentação de estoque
aponta para o usuário que a registrou. Se o usuário fosse apagado, o histórico ficaria com
"buracos" e perderia a rastreabilidade, que é justamente o objetivo do sistema.

### O que acontece com a senha no BCrypt

```
Senha digitada:  admin123
Valor gravado:   $2a$10$N9qo8uLOickgx2ZMRZoMye...
```

O BCrypt gera um código diferente a cada vez (mesmo para a mesma senha), por incluir um "sal"
aleatório. Para conferir no login, ele não "descriptografa": ele **recodifica** a senha digitada
com o mesmo sal e compara os resultados. Isso significa que nem quem tem acesso ao banco consegue
descobrir a senha original facilmente.
