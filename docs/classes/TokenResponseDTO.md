# TokenResponseDTO

- **Pacote:** `br.com.senai.controle_bebidas.dtos`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/dtos/TokenResponseDTO.java`
- **Tipo:** DTO de saída (dados que o sistema **devolve** após o login)

## Explicação geral

Este é o **formato da resposta de um login bem-sucedido**. Ele entrega três informações:

- **token** — a "chave de acesso" que o usuário vai usar nas próximas chamadas;
- **tipo** — sempre `Bearer`, que é a forma padrão de enviar essa chave;
- **expiraEm** — quanto tempo (em segundos) a chave continua válida (aqui, 3600 segundos = 1 hora).

Funciona como a **pulseira de um evento**: você mostra o documento uma vez (login + senha) e
recebe a pulseira. Depois, para circular pelo evento, basta mostrar a pulseira — não precisa
apresentar o documento de novo. Quando a pulseira vence, é preciso ir ao balcão outra vez.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado. (Este arquivo não tinha nenhuma.)

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 3 | Começa a classe `TokenResponseDTO`. |
| 5 | Cria o campo `token` (texto): o código que identifica a sessão autenticada. |
| 6 | Cria o campo `tipo` (texto): o esquema de autenticação. Aqui será sempre `Bearer`. |
| 7 | Cria o campo `expiraEm` (número inteiro): por quantos segundos o token continua válido. |
| 9–10 | **Construtor vazio**: permite criar o objeto e preencher os campos aos poucos. |
| 12–14 | `getToken()`: devolve o token gerado. |
| 16–18 | `setToken(...)`: grava o token. |
| 20–22 | `getTipo()`: devolve o tipo de autenticação. |
| 24–26 | `setTipo(...)`: grava o tipo. |
| 28–30 | `getExpiraEm()`: devolve o tempo de validade. |
| 32–34 | `setExpiraEm(...)`: grava o tempo de validade. |
| 35 | Fecha a classe. |

### Exemplo de resposta

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIs...",
  "tipo": "Bearer",
  "expiraEm": 3600
}
```

### Como o token é usado depois

Em todo pedido seguinte, o cliente envia um cabeçalho assim:

```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIs...
```

O servidor confere se o token é válido e se ainda não venceu. Se estiver tudo certo, atende o
pedido sem exigir a senha novamente.
