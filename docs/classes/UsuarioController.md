# UsuarioController

- **Pacote:** `br.com.senai.controle_bebidas.controller`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/controller/UsuarioController.java`
- **Tipo:** controller (recebe os pedidos da internet sobre usuários)

## Explicação geral

O `UsuarioController` é a **recepção** dos pedidos de usuários. Ele tem uma diferença em relação
aos outros controllers: um endereço especial, `/api/usuarios/me`, que devolve **os dados do
próprio usuário logado**.

Endereços disponíveis:

| Método | Endereço | O que faz | Precisa de login? |
|---|---|---|---|
| `POST` | `/api/usuarios` | Cadastra um usuário. | **Não** (é o único público) |
| `GET` | `/api/usuarios/me` | Devolve os dados de quem está logado. | Sim |
| `GET` | `/api/usuarios` | Lista usuários, com filtro de situação. | Sim |
| `GET` | `/api/usuarios/{id}` | Busca um usuário pelo número. | Sim |
| `PUT` | `/api/usuarios/{id}` | Edita o usuário. | Sim |
| `DELETE` | `/api/usuarios/{id}` | Desativa o usuário. | Sim |

O cadastro é público porque é impossível exigir login de alguém que ainda não tem conta. Já o
resto exige autenticação — não faria sentido qualquer pessoa poder listar usuários do sistema.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `controller`. |
| 15 | `@RestController` marca a classe como recebedora de pedidos web, com respostas em JSON. |
| 16 | `@RequestMapping("/api/usuarios")` define o endereço base. |
| 17 | Começa a classe `UsuarioController`. |
| 19 | Cria o campo `final` com o serviço de usuários. |
| 21–23 | **Construtor**: recebe o serviço do Spring e o guarda (injeção de dependência). |
| 25 | `@PostMapping` liga o método ao **POST** (cadastrar). |
| 26 | Recebe um `UsuarioCadastroDTO` (nome, login, senha) no corpo do pedido. |
| 27 | Chama o serviço e responde com **201 CREATED**. A senha é criptografada antes de ser gravada. |
| 28 | Fecha o método. |
| 30 | `@GetMapping("/me")` cria o endereço `/api/usuarios/me`, que devolve o usuário logado. |
| 31 | `@AuthenticationPrincipal Usuario usuario` entrega o usuário identificado pelo token. |
| 32 | Usa o id desse usuário para buscar e devolver seus dados. |
| 33 | Fecha o método. |
| 35 | `@GetMapping` liga o método ao **GET** (listar). |
| 36 | Recebe o filtro opcional `ativo`. |
| 37 | Devolve a lista com **200 OK**. |
| 38 | Fecha o método. |
| 40 | `@GetMapping("/{id}")` liga ao **GET** de um usuário específico. |
| 41 | Recebe o `id` da URL e devolve o usuário. |
| 42 | Chama o serviço e responde com **200 OK**. |
| 43 | Fecha o método. |
| 45 | `@PutMapping("/{id}")` liga ao **PUT** (atualizar). |
| 46–47 | Recebe o id da URL e os novos dados (nome, login e situação) no corpo. |
| 48 | Chama o serviço e devolve o usuário atualizado com **200 OK**. |
| 49 | Fecha o método. |
| 51 | `@DeleteMapping("/{id}")` liga ao **DELETE**. |
| 52 | Declara o método `inativar`. |
| 53 | Pede ao serviço que inative o usuário — bloqueando o acesso, sem apagar o histórico. |
| 54 | Responde **204 No Content**. |
| 55 | Fecha o método. |
| 56 | Fecha a classe. |

### Por que existe o `/me`?

Porque o cliente muitas vezes precisa saber **quem está logado** para montar a tela — mostrar o
nome no canto, decidir quais menus exibir etc. Em vez de guardar o id do usuário no navegador (o
que poderia ser adulterado), o cliente pergunta ao servidor: "quem sou eu?". A resposta vem
direto do token, e portanto é confiável.
