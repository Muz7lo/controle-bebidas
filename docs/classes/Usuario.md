# Usuario

- **Pacote:** `br.com.senai.controle_bebidas.model`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/model/Usuario.java`
- **Tipo:** classe de modelo (representa uma tabela do banco de dados)

## Explicação geral

A classe `Usuario` representa uma **pessoa que acessa o sistema** — por exemplo um operador de
almoxarifado ou um gerente.

Ela guarda o nome da pessoa, o **login** (o nome de usuário usado para entrar), a **senha** e se
a conta está ativa. É essa classe que permite ao sistema saber *quem* registrou cada movimentação
de estoque.

Cada usuário no sistema corresponde a uma linha na tabela `usuarios`. Importante: a senha é
gravada **criptografada** (transformada em um código embaralhado), nunca em texto puro — quem faz
isso é a camada de serviço, antes de salvar.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `model`. |
| 5 | `@Entity` avisa que esta classe representa uma tabela do banco de dados. |
| 6 | `@Table(name = "usuarios")` define o nome da tabela: `usuarios`. |
| 7 | Começa a classe `Usuario`. |
| 9 | `@Id` marca o campo abaixo como identificador único do usuário. |
| 10 | `@GeneratedValue(...)` faz o banco gerar esse número automaticamente. |
| 11 | Cria o campo `id` (número inteiro grande). |
| 13 | `@Column(nullable = false)` torna o nome obrigatório. |
| 14 | Cria o campo `nome` (texto): o nome completo da pessoa. |
| 16 | `@Column(unique = true, nullable = false)` torna o login obrigatório e **único** — duas pessoas não podem ter o mesmo login. |
| 17 | Cria o campo `login` (texto): o nome usado para entrar no sistema. |
| 19 | `@Column(nullable = false)` torna a senha obrigatória. |
| 20 | Cria o campo `senha` (texto): guarda a senha já criptografada. |
| 22 | `@Column(nullable = false)` torna a coluna `ativo` obrigatória. |
| 23 | Cria o campo `ativo`: `true` = pode entrar no sistema, `false` = conta bloqueada. |
| 25–26 | **Construtor vazio**: permite criar um usuário em branco (usado pelo framework ao ler o banco). |
| 28–34 | **Construtor completo**: recebe id, nome, login, senha e situação de uma vez e preenche os campos. |
| 36–38 | `getId()`: devolve o identificador do usuário. |
| 40–42 | `setId(...)`: grava um novo identificador. |
| 44–46 | `getNome()`: devolve o nome da pessoa. |
| 48–50 | `setNome(...)`: altera o nome. |
| 52–54 | `getLogin()`: devolve o login. |
| 56–58 | `setLogin(...)`: altera o login. |
| 60–62 | `getSenha()`: devolve a senha criptografada. |
| 64–66 | `setSenha(...)`: grava a senha (já criptografada). |
| 68–70 | `getAtivo()`: devolve se a conta está ativa. |
| 72–74 | `setAtivo(...)`: ativa ou bloqueia a conta. |
| 75 | Fecha a classe. |

### Por que "desativar" em vez de "excluir"?

Se um funcionário sai da empresa, o usuário dele é desativado (`ativo = false`), mas **não é
apagado**. Assim, todas as movimentações antigas continuam mostrando corretamente quem as fez.
Apagar o usuário deixaria o histórico com "buracos".
