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

> Nesta versão **não há usuário autenticado**: o responsável é informado no corpo da requisição,
> no campo obrigatório `usuarioId`, e o serviço confere se ele existe e está ativo.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `controller`. |
| 13 | `@RestController` marca a classe como recebedora de pedidos web, com respostas em JSON. |
| 14 | `@RequestMapping("/api/movimentacoes")` define o endereço base. |
| 15 | Começa a classe `MovimentacaoController`. |
| 17 | Cria o campo `final` com o serviço de movimentações. |
| 19–21 | **Construtor**: recebe o serviço do Spring e o guarda (injeção de dependência). |
| 23 | `@PostMapping` liga o método ao **POST** (registrar uma nova movimentação). |
| 24 | Recebe no corpo do pedido o `MovimentacaoRequestDTO`, que inclui `usuarioId`. |
| 25 | Chama o serviço e responde com **201 CREATED**. |
| 26 | Fecha o método. |
| 28 | `@GetMapping` liga o método ao **GET** (listar). |
| 29 | `@ModelAttribute MovimentacaoFiltroDTO filtro` preenche o objeto de filtros automaticamente a partir dos parâmetros da URL (insumoId, setorId, usuarioId, tipo, dataInicio, dataFim). |
| 30 | Devolve o resultado da consulta com **200 OK**. |
| 31 | Fecha o método. |
| 33 | `@GetMapping("/{id}")` liga ao **GET** de uma movimentação específica. |
| 34 | Recebe o `id` da URL e devolve a movimentação. |
| 35 | Chama o serviço e responde com **200 OK**. |
| 36 | Fecha o método. |
| 37 | Fecha a classe. |

### Por que o `usuarioId` vem do corpo?

Porque, sem autenticação, não existe um "usuário do token" para identificar quem registrou. O
cliente informa o `usuarioId`, e o serviço valida se o usuário existe e está ativo antes de gravar.
É uma decisão de projeto alinhada à remoção do JWT; em um sistema com autenticação real, esse dado
voltaria a ser obtido do usuário autenticado.

### Exemplo de registro

```json
POST /api/movimentacoes

{
  "insumoId": 12,
  "tipo": "SAIDA",
  "quantidade": 80.5,
  "setorId": 5,
  "usuarioId": 1,
  "dataMovimentacao": "2026-12-07"
}
```

O serviço vai recalcular o saldo, validar a quantidade, gravar o saldo anterior e o atual, e
devolver a movimentação completa.
