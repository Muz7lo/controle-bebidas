# FornecedorController

- **Pacote:** `br.com.senai.controle_bebidas.controller`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/controller/FornecedorController.java`
- **Tipo:** controller (recebe os pedidos da internet sobre fornecedores)

## Explicação geral

O `FornecedorController` é a **recepção** dos pedidos de fornecedores. Ele apenas encaminha cada
pedido ao `FornecedorService` e devolve a resposta em JSON — as regras ficam no serviço.

Endereços disponíveis:

| Método | Endereço | O que faz |
|---|---|---|
| `POST` | `/api/fornecedores` | Cadastra um fornecedor. |
| `GET` | `/api/fornecedores` | Lista fornecedores, com filtro opcional de situação. |
| `GET` | `/api/fornecedores/{id}` | Busca um fornecedor pelo número. |
| `PUT` | `/api/fornecedores/{id}` | Edita o fornecedor. |
| `DELETE` | `/api/fornecedores/{id}` | Inativa o fornecedor. |

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `controller`. |
| 13 | `@RestController` marca a classe como recebedora de pedidos web, com respostas em JSON. |
| 14 | `@RequestMapping("/api/fornecedores")` define o endereço base. |
| 15 | Começa a classe `FornecedorController`. |
| 17 | Cria o campo `final` com o serviço de fornecedores. |
| 19–21 | **Construtor**: recebe o serviço do Spring e o guarda (injeção de dependência). |
| 23 | `@PostMapping` liga o método ao verbo **POST** (criar) no endereço base. |
| 24 | Recebe no corpo do pedido um `FornecedorRequestDTO` e devolve um `FornecedorResponseDTO`. |
| 25 | Chama o serviço para criar e responde com **201 CREATED**. |
| 26 | Fecha o método. |
| 28 | `@GetMapping` liga o método ao **GET** (listar). |
| 29 | Recebe o filtro opcional `ativo` na URL. |
| 30 | Devolve a lista com **200 OK**. |
| 31 | Fecha o método. |
| 33 | `@GetMapping("/{id}")` liga ao **GET** de um fornecedor específico. |
| 34 | Recebe o `id` da URL (`@PathVariable`) e devolve o fornecedor. |
| 35 | Chama o serviço e responde com **200 OK**. |
| 36 | Fecha o método. |
| 38 | `@PutMapping("/{id}")` liga ao **PUT** (atualizar). |
| 39–40 | Recebe o id da URL e os novos dados no corpo do pedido. |
| 41 | Chama o serviço e devolve o fornecedor atualizado com **200 OK**. |
| 42 | Fecha o método. |
| 44 | `@DeleteMapping("/{id}")` liga ao **DELETE**. |
| 45 | Declara o método `inativar` — desativa, em vez de apagar. |
| 46 | Pede ao serviço que inative. |
| 47 | Responde **204 No Content** (sucesso sem conteúdo). |
| 48 | Fecha o método. |
| 49 | Fecha a classe. |

### O `import` com asterisco

A linha 9 (`import org.springframework.web.bind.annotation.*;`) importa **todas** as anotações do
pacote de uma vez. É por isso que esta classe usa `@RestController`, `@GetMapping`,
`@PathVariable` etc. sem precisar de uma linha de import para cada uma. Funciona, mas muitos
projetos preferem listar cada import separadamente — como faz o `InsumoController` — para deixar
explícito de onde vem cada coisa.
