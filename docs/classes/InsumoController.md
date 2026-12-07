# InsumoController

- **Pacote:** `br.com.senai.controle_bebidas.controller`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/controller/InsumoController.java`
- **Tipo:** controller (recebe os pedidos da internet sobre insumos)

## Explicação geral

O `InsumoController` é a **recepção** dos pedidos relacionados a insumos. Ele não contém regra de
negócio: apenas **recebe** o pedido, converte os dados, **entrega ao serviço** (`InsumoService`) e
devolve a resposta pronta no formato JSON.

Todos os endereços deste controller começam com `/api/insumos`:

| Método | Endereço | O que faz |
|---|---|---|
| `POST` | `/api/insumos` | Cria um insumo novo. |
| `GET` | `/api/insumos` | Lista insumos, com filtros opcionais de nome e situação. |
| `GET` | `/api/insumos/{id}` | Busca um insumo específico pelo número. |
| `PUT` | `/api/insumos/{id}` | Edita um insumo existente. |
| `DELETE` | `/api/insumos/{id}` | Inativa o insumo (não apaga do banco). |

Os "verbos" `GET`, `POST`, `PUT` e `DELETE` são a gramática da internet: **GET** = consultar,
**POST** = criar, **PUT** = atualizar, **DELETE** = remover/inativar.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `controller`. |
| 21 | `@RestController` avisa ao Spring que esta classe recebe pedidos web e que cada método devolve **dados** (convertidos automaticamente em JSON), não páginas HTML. |
| 22 | `@RequestMapping("/api/insumos")` define o endereço base de todos os métodos desta classe. |
| 23 | Começa a classe `InsumoController`. |
| 25 | Cria o campo `final` que guarda o serviço de insumos — é ele quem realmente executa as regras. |
| 27–29 | **Construtor**: recebe o serviço do Spring e o guarda. Isso se chama *injeção de dependência*: o controller não cria o serviço, apenas o recebe pronto. |
| 31 | `@PostMapping` liga o método abaixo ao verbo **POST** no endereço base (criar). |
| 32 | Declara o método `criar`, que recebe no corpo do pedido (`@RequestBody`) um `InsumoRequestDTO` e devolve um `InsumoResponseDTO`. |
| 33 | Chama `insumoService.criar(dto)` e devolve a resposta com código **201 CREATED**, que é o código correto para "criei um recurso novo". |
| 34 | Fecha o método. |
| 36 | `@GetMapping` liga o método ao verbo **GET** no endereço base (listar). |
| 37 | O método aceita o parâmetro opcional `nome` (filtro por parte do nome). `required = false` significa que ele pode não ser enviado. |
| 38 | O método aceita o parâmetro opcional `ativo` (filtro por situação: ativos, inativos ou todos). |
| 39 | Devolve a lista de insumos com código **200 OK**. |
| 40 | Fecha o método. |
| 42 | `@GetMapping("/{id}")` liga o método a **GET** com um número no final do endereço (buscar um só). As chaves `{}` indicam que aquilo é uma parte variável da URL. |
| 43 | Recebe o número da URL em `id` (`@PathVariable` = "pegue da variável do caminho") e devolve um único insumo. |
| 44 | Chama o serviço e devolve com **200 OK**. |
| 45 | Fecha o método. |
| 47 | `@PutMapping("/{id}")` liga o método ao verbo **PUT** para atualizar o insumo indicado. |
| 48–49 | Recebe o id da URL e o novo conteúdo no corpo do pedido (`InsumoAtualizacaoDTO`). |
| 50 | Chama o serviço e devolve o insumo atualizado com **200 OK**. |
| 51 | Fecha o método. |
| 53 | `@DeleteMapping("/{id}")` liga o método ao verbo **DELETE**. |
| 54 | Declara o método `inativar`. Repare no nome: ele **não apaga** de verdade, apenas desativa — o que preserva o histórico de movimentações. |
| 55 | Pede ao serviço que inative o insumo. |
| 56 | Devolve o código **204 No Content**, que significa "deu certo e não tenho conteúdo para devolver". |
| 57 | Fecha o método. |
| 58 | Fecha a classe. |

### Por que existe um controller separado do service?

Porque cada um tem uma responsabilidade clara. O controller cuida da **conversa com o mundo
externo** (endereço, formato, código de resposta). O service cuida das **regras do negócio**
(validar, calcular, salvar). Misturar os dois dificultaria testar e manter o sistema — e, se
amanhã a API ganhar uma versão 2, só o controller muda.
