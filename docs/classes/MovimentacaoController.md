# MovimentacaoController

- **Pacote:** `br.com.senai.controle_bebidas.controller`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/controller/MovimentacaoController.java`
- **Tipo:** controller (recebe os pedidos da internet sobre movimentações de estoque)

## Explicação geral

O `MovimentacaoController` é a **recepção** dos pedidos de entrada e saída de estoque. Ele tem
uma particularidade importante: **não permite editar nem apagar** movimentações.

Isso é intencional. Uma movimentação de estoque é um **fato histórico** — ocorreu e pronto.
Permitir alterar um lançamento antigo abriria espaço para erros e fraudes. Se algo foi lançado
errado, o caminho correto é registrar uma nova movimentação que corrija o saldo (uma entrada
para compensar uma saída indevida, por exemplo), mantendo rastro de tudo.

Endereços disponíveis:

| Método | Endereço | O que faz |
|---|---|---|
| `POST` | `/api/movimentacoes` | Registra uma entrada ou saída. |
| `GET` | `/api/movimentacoes` | Lista o histórico, com filtros opcionais. |
| `GET` | `/api/movimentacoes/{id}` | Busca uma movimentação pelo número. |

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `controller`. |
| 15 | `@RestController` marca a classe como recebedora de pedidos web, com respostas em JSON. |
| 16 | `@RequestMapping("/api/movimentacoes")` define o endereço base. |
| 17 | Começa a classe `MovimentacaoController`. |
| 19 | Cria o campo `final` com o serviço de movimentações. |
| 21–23 | **Construtor**: recebe o serviço do Spring e o guarda (injeção de dependência). |
| 25 | `@PostMapping` liga o método ao **POST** (registrar uma nova movimentação). |
| 26 | Recebe no corpo do pedido o `MovimentacaoRequestDTO` com os dados do lançamento. |
| 27 | `@AuthenticationPrincipal Usuario usuario` entrega o **usuário autenticado** do pedido — aquele identificado pelo token JWT. É assim que o sistema sabe quem registrou a movimentação, sem que o cliente possa mentir sobre isso. |
| 28 | Chama o serviço passando os dados e o usuário, e responde com **201 CREATED**. |
| 29 | Fecha o método. |
| 31 | `@GetMapping` liga o método ao **GET** (listar). |
| 32 | `@ModelAttribute MovimentacaoFiltroDTO filtro` preenche o objeto de filtros automaticamente a partir dos parâmetros da URL (insumoId, setorId, usuarioId, tipo, dataInicio, dataFim). |
| 33 | Devolve o resultado da consulta com **200 OK**. |
| 34 | Fecha o método. |
| 36 | `@GetMapping("/{id}")` liga ao **GET** de uma movimentação específica. |
| 37 | Recebe o `id` da URL e devolve a movimentação. |
| 38 | Chama o serviço e responde com **200 OK**. |
| 39 | Fecha o método. |
| 40 | Fecha a classe. |

### Por que o usuário vem do token, e não do formulário?

Porque o cliente **não deve poder escolher** quem foi o responsável. Se o `usuarioId` viesse no
corpo do pedido, alguém poderia registrar uma saída em nome de outra pessoa. Vindo do token, o
dado é confiável: o servidor já verificou a identidade na hora do login.

### Exemplo de registro

```json
POST /api/movimentacoes
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...

{
  "insumoId": 12,
  "tipo": "SAIDA",
  "quantidade": 80.5,
  "setorId": 5,
  "dataMovimentacao": "2026-12-07"
}
```

O serviço vai recalcular o saldo, validar a quantidade, gravar o saldo anterior e o atual, e
devolver a movimentação completa.
