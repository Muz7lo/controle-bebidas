# UsuarioController

- **Pacote:** `br.com.senai.controle_bebidas.controller`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/controller/UsuarioController.java`
- **Tipo:** controller (recebe os pedidos da internet sobre usuários)

## Explicação geral

O `UsuarioController` é a **recepção** dos pedidos de usuários. Ele expõe o cadastro, a listagem, a
consulta, a edição e a inativação.

Endereços disponíveis:

| Método | Endereço | O que faz | Precisa de login? |
|---|---|---|---|
| `POST` | `/api/usuarios` | Cadastra um usuário. | Não |
| `GET` | `/api/usuarios` | Lista usuários, com filtro de situação. | Não |
| `GET` | `/api/usuarios/{id}` | Busca um usuário pelo número. | Não |
| `PUT` | `/api/usuarios/{id}` | Edita o usuário. | Não |
| `DELETE` | `/api/usuarios/{id}` | Desativa o usuário. | Não |

> Todas as rotas são públicas: a autenticação por JWT foi removida conforme comunicado do
> professor. O antigo `GET /api/usuarios/me`, que devolvia o usuário logado, foi removido junto
> com o token.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `controller`. |
| 13 | `@RestController` marca a classe como recebedora de pedidos web, com respostas em JSON. |
| 14 | `@RequestMapping("/api/usuarios")` define o endereço base. |
| 15 | Começa a classe `UsuarioController`. |
| 17 | Cria o campo `final` com o serviço de usuários. |
| 19–21 | **Construtor**: recebe o serviço do Spring e o guarda (injeção de dependência). |
| 23 | `@PostMapping` liga o método ao **POST** (cadastrar). |
| 24 | Recebe um `UsuarioCadastroDTO` (nome, login, senha) no corpo do pedido. |
| 25 | Chama o serviço e responde com **201 CREATED**. A senha é criptografada antes de ser gravada. |
| 26 | Fecha o método. |
| 28 | `@GetMapping` liga o método ao **GET** (listar). |
| 29 | Recebe o filtro opcional `ativo`. |
| 30 | Devolve a lista com **200 OK**. |
| 31 | Fecha o método. |
| 33 | `@GetMapping("/{id}")` liga ao **GET** de um usuário específico. |
| 34 | Recebe o `id` da URL e devolve o usuário. |
| 35 | Chama o serviço e responde com **200 OK**. |
| 36 | Fecha o método. |
| 38 | `@PutMapping("/{id}")` liga ao **PUT** (atualizar). |
| 39–40 | Recebe o id da URL e os novos dados (nome, login e situação) no corpo. |
| 41 | Chama o serviço e devolve o usuário atualizado com **200 OK**. |
| 42 | Fecha o método. |
| 44 | `@DeleteMapping("/{id}")` liga ao **DELETE**. |
| 45 | Declara o método `inativar`. |
| 46 | Pede ao serviço que inative o usuário — bloqueando o acesso, sem apagar o histórico. |
| 47 | Responde **204 No Content**. |
| 48 | Fecha o método. |
| 49 | Fecha a classe. |

### Por que o `/me` foi removido?

Porque ele dependia de saber **quem está logado**. Sem autenticação não existe "usuário atual"; se
o cliente precisa dos dados de um usuário, pode consultá-los em `GET /api/usuarios/{id}`.
