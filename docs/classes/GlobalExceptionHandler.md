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
| Método HTTP não suportado no recurso | `405` "Método não suportado". |
| Rota inexistente | `404` "Recurso não encontrado". |
| `Content-Type` não suportado | `415` "Tipo de conteúdo não suportado". |
| `Accept` não suportado | `406` sem corpo. |
| Qualquer erro não previsto | `500` "Erro interno do servidor". |

O último caso é especialmente importante: ele evita que o usuário veja detalhes técnicos (e
possíveis informações sensíveis) quando algo inesperado acontece.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `exception`. |
| 20 | `@RestControllerAdvice` registra esta classe como **conselheira global** dos controllers: qualquer exceção que escapar deles será tratada aqui. |
| 21 | Declara a classe `GlobalExceptionHandler`. |
| 23 | `@ExceptionHandler(ApiException.class)` diz: "quando aparecer uma `ApiException`, execute o método abaixo". |
| 24 | Método `tratarApiException`: recebe a exceção e devolve uma resposta HTTP (`ResponseEntity`) com o corpo `ErroResponse`. |
| 25 | Monta a resposta usando o código e a mensagem que a própria exceção já trazia, chamando o método auxiliar `resposta` (linha 82). |
| 26 | Fecha o método. |
| 28 | `@ExceptionHandler({...})` trata **duas** exceções ao mesmo tempo: `MethodArgumentNotValidException` (validação de campos de um objeto recebido) e `BindException` (validação em outros formatos de entrada). |
| 29 | Método `tratarValidacao`, que recebe qualquer uma dessas exceções. |
| 30 | Começa com uma mensagem padrão: "Requisição inválida". |
| 31 | Verifica se a exceção é do tipo detalhado **e** se existe um erro de campo identificado. O `instanceof ... validacao` é um recurso que já converte a variável para o tipo certo dentro do `if`. |
| 32 | Se houver um campo com problema, usa a mensagem específica daquele campo (por exemplo "O nome é obrigatório") em vez da genérica. |
| 33 | Fecha o `if`. |
| 34 | Responde com código 400 e a mensagem escolhida. |
| 35 | Fecha o método. |
| 37 | `@ExceptionHandler(HttpMessageNotReadableException.class)`: trata o caso em que o JSON enviado está quebrado ou tem um tipo errado (ex.: texto onde se esperava número). |
| 38–39 | Devolve 400 com "Requisição inválida", sem expor detalhes técnicos. |
| 40 | Fecha o método. |
| 42 | `@ExceptionHandler(MethodArgumentTypeMismatchException.class)`: trata parâmetro de URL com formato inválido (ex.: `/insumos/abc` quando se espera um número). |
| 43–44 | Devolve 400 com "Parâmetro inválido". |
| 45 | Fecha o método. |
| 47 | `@ExceptionHandler(MissingServletRequestParameterException.class)`: trata a falta de um parâmetro obrigatório na URL. |
| 48 | Método que recebe a exceção para poder descobrir **qual** parâmetro faltou. |
| 49 | Devolve 400 com a mensagem "O campo X é obrigatório", usando `getParameterName()`. |
| 50 | Fecha o método. |
| 52 | `@ExceptionHandler(DataIntegrityViolationException.class)`: trata violações das regras do banco, como tentar gravar um valor duplicado em coluna única ou apagar um registro que outros dependem. |
| 53–54 | Devolve 409 (`CONFLICT`) com "Conflito de dados". |
| 55 | Fecha o método. |
| 57 | `@ExceptionHandler(HttpRequestMethodNotSupportedException.class)`: trata um método HTTP que o recurso não oferece (ex.: `PUT` em `/movimentacoes`). |
| 58–59 | Devolve 405 (`METHOD_NOT_ALLOWED`) com "Método não suportado". |
| 60 | Fecha o método. |
| 62 | `@ExceptionHandler(NoResourceFoundException.class)`: trata uma rota que não existe, em vez de deixar cair no 500. |
| 63–64 | Devolve 404 (`NOT_FOUND`) com "Recurso não encontrado". |
| 65 | Fecha o método. |
| 67 | `@ExceptionHandler(HttpMediaTypeNotSupportedException.class)`: trata um `Content-Type` que a API não aceita. |
| 68–69 | Devolve 415 (`UNSUPPORTED_MEDIA_TYPE`) com "Tipo de conteúdo não suportado". |
| 70 | Fecha o método. |
| 72 | `@ExceptionHandler(HttpMediaTypeNotAcceptableException.class)`: trata um `Accept` que a API não consegue atender. |
| 73–74 | Devolve 406 (`NOT_ACCEPTABLE`) sem corpo, pois o cliente declarou não aceitar o formato JSON do erro. |
| 75 | Fecha o método. |
| 77 | `@ExceptionHandler(Exception.class)`: captura **qualquer outra** exceção não tratada acima. É a rede de segurança. |
| 78–79 | Devolve 500 (`INTERNAL_SERVER_ERROR`) com uma mensagem genérica, sem revelar detalhes internos. |
| 80 | Fecha o método. |
| 82 | Começa o método **privado** `resposta`, que centraliza a montagem da resposta de erro. |
| 83 | `ResponseEntity.status(status)` cria a resposta com o código HTTP informado. |
| 84 | `.body(new ErroResponse(...))` coloca no corpo o código numérico, a mensagem e a data/hora atual (`OffsetDateTime.now()`). |
| 85 | Fecha a montagem e devolve a resposta pronta. |
| 86 | Fecha o método e a classe. |

### Por que centralizar?

Sem essa classe, cada endpoint teria que repetir dezenas de linhas de tratamento de erro — e
qualquer mudança no formato teria que ser feita em todos eles. Com o tratador global, existe **um
único lugar** que define como a API se comporta quando algo dá errado. É o mesmo princípio de uma
central de atendimento: o cliente liga para um número só, e a central encaminha para quem resolve.
