# SetorController

- **Pacote:** `br.com.senai.controle_bebidas.controller`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/controller/SetorController.java`
- **Tipo:** controller (recebe os pedidos da internet sobre setores)

## Explicação geral

O `SetorController` é a **recepção** dos pedidos de setores da fábrica. Ele encaminha tudo ao
`SetorService` e devolve as respostas em JSON.

Endereços disponíveis:

| Método | Endereço | O que faz |
|---|---|---|
| `POST` | `/api/setores` | Cadastra um setor. |
| `GET` | `/api/setores` | Lista setores, com filtro opcional de situação. |
| `GET` | `/api/setores/{id}` | Busca um setor pelo número. |
| `PUT` | `/api/setores/{id}` | Edita o setor. |
| `DELETE` | `/api/setores/{id}` | Inativa o setor. |

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `controller`. |
| 13 | `@RestController` marca a classe como recebedora de pedidos web, com respostas em JSON. |
| 14 | `@RequestMapping("/api/setores")` define o endereço base. |
| 15 | Começa a classe `SetorController`. |
| 17 | Cria o campo `final` com o serviço de setores. |
| 19–21 | **Construtor**: recebe o serviço do Spring e o guarda (injeção de dependência). |
| 23 | `@PostMapping` liga o método ao **POST** (criar). |
| 24 | Recebe um `SetorRequestDTO` no corpo do pedido e devolve um `SetorResponseDTO`. |
| 25 | Chama o serviço e responde com **201 CREATED**. |
| 26 | Fecha o método. |
| 28 | `@GetMapping` liga o método ao **GET** (listar). |
| 29 | Recebe o filtro opcional `ativo` na URL. |
| 30 | Devolve a lista com **200 OK**. |
| 31 | Fecha o método. |
| 33 | `@GetMapping("/{id}")` liga ao **GET** de um setor específico. |
| 34 | Recebe o `id` da URL e devolve o setor. |
| 35 | Chama o serviço e responde com **200 OK**. |
| 36 | Fecha o método. |
| 38 | `@PutMapping("/{id}")` liga ao **PUT** (atualizar). |
| 39–40 | Recebe o id da URL e os novos dados no corpo do pedido. |
| 41 | Chama o serviço e devolve o setor atualizado com **200 OK**. |
| 42 | Fecha o método. |
| 44 | `@DeleteMapping("/{id}")` liga ao **DELETE**. |
| 45 | Declara o método `inativar` — desativa em vez de apagar. |
| 46 | Pede ao serviço que inative. |
| 47 | Responde **204 No Content**. |
| 48 | Fecha o método. |
| 49 | Fecha a classe. |

### Padrão repetido em todo o projeto

Os controllers de insumo, fornecedor, setor e usuário seguem **exatamente o mesmo desenho**:
cinco operações básicas (criar, listar, buscar por id, atualizar, inativar). Essa repetição
proposital é boa: qualquer pessoa que entenda um controller entende todos os outros, porque o
"mapa" é sempre o mesmo.
