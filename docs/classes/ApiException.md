# ApiException

- **Pacote:** `br.com.senai.controle_bebidas.exception`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/exception/ApiException.java`
- **Tipo:** exceção personalizada (erro de negócio)

## Explicação geral

`ApiException` é o **erro oficial da API**. Sempre que uma regra de negócio é violada — "o campo
X é obrigatório", "insumo não encontrado", "quantidade não pode ser negativa" — o sistema lança
uma `ApiException` contendo **duas informações**:

1. a **mensagem** explicando o problema (ex.: "Insumo não encontrado");
2. o **código HTTP** que deve ser devolvido (ex.: `404 NOT_FOUND`).

Ela existe para que o tratamento de erros fique padronizado: em vez de cada parte do código
inventar sua própria forma de avisar sobre problemas, todas usam este mesmo "envelope", e a
classe `GlobalExceptionHandler` o transforma em uma resposta JSON bonita para quem chamou a API.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `exception`, onde ficam as classes de erro. |
| 5 | Declara a classe `ApiException` e diz que ela **herda** de `RuntimeException` — a família de erros que não precisa ser avisada antecipadamente em cada método. Isso permite lançar o erro de qualquer ponto do código. |
| 7 | Cria o campo `status` (do tipo `HttpStatus`) para guardar o código HTTP do erro. É `final`: definido uma vez no construtor e nunca mais alterado. |
| 9 | Declara o **construtor**, que recebe o código HTTP e a mensagem de erro. |
| 10 | `super(mensagem)` envia a mensagem para a classe-mãe (`RuntimeException`), que é quem sabe armazenar e devolver o texto do erro. |
| 11 | Guarda o código HTTP no campo da classe. |
| 12 | Fecha o construtor. |
| 14–16 | `getStatus()`: devolve o código HTTP guardado, para que o tratador global saiba qual resposta montar. |
| 17 | Fecha a classe. |

### Exemplos de uso

| Situação | Código HTTP | Efeito para quem chamou |
|---|---|---|
| Campo obrigatório em branco | `400 BAD_REQUEST` | Sabe que enviou dados incompletos e pode corrigir. |
| Insumo não encontrado | `404 NOT_FOUND` | Sabe que o registro não existe. |
| CNPJ já cadastrado | `409 CONFLICT` | Sabe que há duplicidade. |

O **código HTTP** é uma convenção da internet: 200 = deu certo, 400 = pedido errado, 404 = não
encontrado, 409 = conflito, 500 = erro no servidor.
