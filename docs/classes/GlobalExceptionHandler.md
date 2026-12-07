# GlobalExceptionHandler

- **Pacote:** `br.com.senai.controle_bebidas.exception`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/exception/GlobalExceptionHandler.java`
- **Tipo:** tratador global de erros (centraliza as respostas de falha da API)

## Explicação geral

O `GlobalExceptionHandler` é o **setor de atendimento de reclamações** da API. Quando qualquer
parte do sistema encontra um erro, ela "lança" uma exceção. Em vez de cada controller ter que
capturar e montar a resposta de erro individualmente, este tratador **escuta todas as exceções**
da aplicação e devolve uma resposta padronizada.

Ele cobre casos como:

| Situação | Resposta devolvida |
|---|---|
| Regra de negócio violada (`ApiException`) | O código e a mensagem definidos pela própria regra. |
| Dados inválidos no corpo do pedido | `400` com a mensagem do campo com problema. |
| JSON malformado ou tipo errado | `400` "Requisição inválida". |
| Parâmetro de URL com formato errado | `400` "Parâmetro inválido". |
| Parâmetro obrigatório ausente | `400` "O campo X é obrigatório". |
| Violação de integridade no banco | `409` "Conflito de dados". |
| Qualquer erro não previsto | `500` "Erro interno do servidor". |

O último caso é especialmente importante: ele evita que o usuário veja detalhes técnicos (e
possíveis informações sensíveis) quando algo inesperado acontece.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `exception`. |
| 16 | `@RestControllerAdvice` registra esta classe como **conselheira global** dos controllers: qualquer exceção que escapar deles será tratada aqui. |
| 17 | Declara a classe `GlobalExceptionHandler`. |
| 19 | `@ExceptionHandler(ApiException.class)` diz: "quando aparecer uma `ApiException`, execute o método abaixo". |
| 20 | Método `tratarApiException`: recebe a exceção e devolve uma resposta HTTP (`ResponseEntity`) com o corpo `ErroResponse`. |
| 21 | Monta a resposta usando o código e a mensagem que a própria exceção já trazia, chamando o método auxiliar `resposta` (linha 58). |
| 22 | Fecha o método. |
| 24 | `@ExceptionHandler({...})` trata **duas** exceções ao mesmo tempo: `MethodArgumentNotValidException` (validação de campos de um objeto recebido) e `BindException` (validação em outros formatos de entrada). |
| 25 | Método `tratarValidacao`, que recebe qualquer uma dessas exceções. |
| 26 | Começa com uma mensagem padrão: "Requisição inválida". |
| 27 | Verifica se a exceção é do tipo detalhado **e** se existe um erro de campo identificado. O `instanceof ... validacao` é um recurso que já converte a variável para o tipo certo dentro do `if`. |
| 28 | Se houver um campo com problema, usa a mensagem específica daquele campo (por exemplo "O nome é obrigatório") em vez da genérica. |
| 29 | Fecha o `if`. |
| 30 | Responde com código 400 e a mensagem escolhida. |
| 31 | Fecha o método. |
| 33 | `@ExceptionHandler(HttpMessageNotReadableException.class)`: trata o caso em que o JSON enviado está quebrado ou tem um tipo errado (ex.: texto onde se esperava número). |
| 34–35 | Devolve 400 com "Requisição inválida", sem expor detalhes técnicos. |
| 36 | Fecha o método. |
| 38 | `@ExceptionHandler(MethodArgumentTypeMismatchException.class)`: trata parâmetro de URL com formato inválido (ex.: `/insumos/abc` quando se espera um número). |
| 39–40 | Devolve 400 com "Parâmetro inválido". |
| 41 | Fecha o método. |
| 43 | `@ExceptionHandler(MissingServletRequestParameterException.class)`: trata a falta de um parâmetro obrigatório na URL. |
| 44 | Método que recebe a exceção para poder descobrir **qual** parâmetro faltou. |
| 45 | Devolve 400 com a mensagem "O campo X é obrigatório", usando `getParameterName()`. |
| 46 | Fecha o método. |
| 48 | `@ExceptionHandler(DataIntegrityViolationException.class)`: trata violações das regras do banco, como tentar gravar um valor duplicado em coluna única ou apagar um registro que outros dependem. |
| 49–50 | Devolve 409 (`CONFLICT`) com "Conflito de dados". |
| 51 | Fecha o método. |
| 53 | `@ExceptionHandler(Exception.class)`: captura **qualquer outra** exceção não tratada acima. É a rede de segurança. |
| 54–55 | Devolve 500 (`INTERNAL_SERVER_ERROR`) com uma mensagem genérica, sem revelar detalhes internos. |
| 56 | Fecha o método. |
| 58 | Começa o método **privado** `resposta`, que centraliza a montagem da resposta de erro. |
| 59 | `ResponseEntity.status(status)` cria a resposta com o código HTTP informado. |
| 60 | `.body(new ErroResponse(...))` coloca no corpo o código numérico, a mensagem e a data/hora atual (`OffsetDateTime.now()`). |
| 61 | Fecha a montagem e devolve a resposta pronta. |
| 62 | Fecha o método e a classe. |

### Por que centralizar?

Sem essa classe, cada endpoint teria que repetir dezenas de linhas de tratamento de erro — e
qualquer mudança no formato teria que ser feita em todos eles. Com o tratador global, existe **um
único lugar** que define como a API se comporta quando algo dá errado. É o mesmo princípio de uma
central de atendimento: o cliente liga para um número só, e a central encaminha para quem resolve.
