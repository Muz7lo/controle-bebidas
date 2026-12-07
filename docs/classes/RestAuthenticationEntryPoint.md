# RestAuthenticationEntryPoint

- **Pacote:** `br.com.senai.controle_bebidas.security`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/security/RestAuthenticationEntryPoint.java`
- **Tipo:** tratador de acesso não autenticado

## Explicação geral

O `RestAuthenticationEntryPoint` define **o que a API responde quando alguém tenta acessar um
endereço protegido sem estar autenticado** (sem token, com token vencido ou inválido).

Sem ele, o Spring devolveria uma página HTML de login — o que não faz sentido para uma API, cujos
clientes (sites, aplicativos, ferramentas) esperam JSON.

Com ele, a resposta é sempre a mesma, simples e previsível:

```json
{
  "status": 401,
  "mensagem": "Autenticação necessária",
  "timestamp": "2026-12-07T14:32:10.456-03:00"
}
```

O código **401** é o padrão da internet para "você não está autenticado" (diferente do **403**,
que significa "você está autenticado, mas não tem permissão").

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `security`. |
| 12 | `@Component` registra a classe como componente do Spring, para ela ser injetada na `SecurityConfig`. |
| 13 | Começa a classe, que **implementa** a interface `AuthenticationEntryPoint`: o "ponto de entrada" chamado quando falta autenticação. |
| 15 | `@Override` indica que o método abaixo substitui o da interface. |
| 16–17 | Declara o método `commence`, chamado pelo Spring quando um pedido não autenticado é barrado. Recebe o pedido, a resposta e o motivo da falha. |
| 18 | `response.setStatus(SC_UNAUTHORIZED)` define o código HTTP 401 na resposta. |
| 19 | `response.setContentType("application/json")` avisa que o corpo da resposta é JSON. |
| 20 | `response.setCharacterEncoding("UTF-8")` garante que acentos (como em "Autenticação") cheguem corretamente. |
| 21–22 | Escreve no corpo da resposta o JSON com status 401, a mensagem "Autenticação necessária" e a data/hora atual. O trecho é montado em texto e enviado com `getWriter().write(...)`. |
| 23 | Fecha o método. |
| 24 | Fecha a classe. |

### Por que não usar o `GlobalExceptionHandler` aqui?

Porque este caso acontece **antes** de o pedido chegar ao código da aplicação: a barreira de
segurança age primeiro. O `GlobalExceptionHandler` só é acionado depois que o pedido entra nos
controllers. Por isso a resposta precisa ser montada manualmente aqui, no mesmo formato que o
tratador global usa — para que o cliente veja um padrão único de erro, seja qual for o motivo.

### Analogia

É a **placa na porta do estacionamento privativo**: "acesso apenas para credenciados". Ela não
tenta explicar o regulamento inteiro nem abrir uma tela de cadastro — apenas informa, de forma
clara e padronizada, que é necessário estar credenciado para entrar.
