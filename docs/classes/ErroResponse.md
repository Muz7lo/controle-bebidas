# ErroResponse

- **Pacote:** `br.com.senai.controle_bebidas.exception`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/exception/ErroResponse.java`
- **Tipo:** `record` (estrutura imutável de dados)

## Explicação geral

`ErroResponse` é o **formato padrão da resposta de erro** da API. Quando algo dá errado, o
programa não devolve uma página de erro confusa: devolve um pequeno JSON assim:

```json
{
  "status": 404,
  "mensagem": "Insumo não encontrado",
  "timestamp": "2026-12-07T14:32:10.456-03:00"
}
```

Isso é muito mais fácil de entender e de tratar por quem consome a API (um site, um aplicativo
ou uma ferramenta de testes).

O arquivo usa um **`record`**, um recurso moderno do Java que cria automaticamente uma classe
imutável de dados: na mesma linha já ficam definidos os três campos, o construtor, os métodos de
leitura (`status()`, `mensagem()`, `timestamp()`) e a conversão para texto.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que o `record` pertence ao pacote `exception`. |
| 5 | Cria o `record` chamado `ErroResponse` com três informações: `status` (número do código HTTP, ex.: 400), `mensagem` (texto explicando o erro) e `timestamp` (data e hora exatas em que o erro aconteceu, com fuso horário). |
| 6 | Fecha o `record`. O `{}` vazio indica que o Java gerará toda a implementação automaticamente. |

### O que o Java gera sozinho em um `record`

| Gerado automaticamente | Para que serve |
|---|---|
| Construtor `ErroResponse(400, "texto", data)` | Permite criar o objeto com os três valores. |
| Métodos `status()`, `mensagem()`, `timestamp()` | Permitem ler cada valor. |
| `equals`, `hashCode`, `toString` | Permitem comparar e imprimir o objeto de forma legível. |

### Por que `OffsetDateTime`?

Porque só a data e a hora não bastam: é preciso saber **em qual fuso horário**. Um erro
registrado às 14h em Brasília não é o mesmo instante que 14h em Lisboa. O `OffsetDateTime`
guarda a informação completa, o que é essencial para investigar problemas em um sistema usado em
vários lugares.
