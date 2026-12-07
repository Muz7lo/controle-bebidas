# JwtAuthenticationFilter

- **Pacote:** `br.com.senai.controle_bebidas.security`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/security/JwtAuthenticationFilter.java`
- **Tipo:** filtro de segurança (verifica o token em cada pedido)

## Explicação geral

O `JwtAuthenticationFilter` é o **segurança na porta** que confere o crachá de cada pedido.

Ele roda em **todas** as requisições, antes de elas chegarem aos controllers, e faz o seguinte:

1. procura o cabeçalho `Authorization`;
2. se ele começa com `Bearer `, separa o token;
3. pede ao `JwtService` para extrair o id do usuário do token;
4. busca esse usuário no banco;
5. se o usuário existe **e está ativo**, registra no contexto de segurança que o pedido está
   autenticado;
6. se qualquer etapa falhar, simplesmente limpa o contexto e segue em frente (o pedido será
   barrado depois, se a rota exigir login);
7. por fim, deixa o pedido continuar seu caminho.

Ponto importante: o filtro **não bloqueia** nada sozinho. Ele apenas "avisa" ao sistema quem é o
usuário, se conseguir. Quem decide bloquear é a `SecurityConfig`.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `security`. |
| 18 | `@Component` registra a classe como componente do Spring, para que ela seja criada e injetada automaticamente. |
| 19 | Começa a classe `JwtAuthenticationFilter`, que **herda** de `OncePerRequestFilter` — uma classe-base que garante execução **uma única vez por pedido**. |
| 21 | Cria o campo `final` com o serviço de tokens. |
| 22 | Cria o campo `final` com o repositório de usuários. |
| 24–27 | **Construtor**: recebe os dois itens e os guarda. O Spring entrega automaticamente (injeção de dependência). |
| 29 | `@Override` indica que o método abaixo substitui o comportamento padrão da classe-mãe. |
| 30–31 | Declara o método `doFilterInternal`, que recebe o pedido, a resposta e o elo seguinte da corrente de filtros. É o coração do filtro. |
| 32 | Lê o cabeçalho `Authorization` do pedido (onde o token deve vir). |
| 33 | Verifica se o cabeçalho existe **e** começa com `"Bearer "` (com espaço no final). Se não, o pedido segue sem autenticação. |
| 34 | Abre um bloco `try` para capturar erros de token inválido sem derrubar a aplicação. |
| 35 | `header.substring(7)` remove o prefixo `"Bearer "` (7 caracteres) e passa o token puro ao `JwtService`, que devolve o id do usuário. |
| 36 | Busca o usuário no banco por esse id. `.orElse(null)` significa: se não achar, devolve `null` em vez de erro. |
| 37 | Confere duas condições: o usuário existe **e** está ativo (`Boolean.TRUE.equals(...)` evita erro caso o campo esteja nulo). |
| 38–39 | Cria o objeto de autenticação com o usuário, sem senha (`null`, pois já foi validada) e com a permissão genérica `ROLE_USER`. |
| 40 | Registra essa autenticação no `SecurityContextHolder` — o "contexto" onde o Spring consulta quem é o usuário do pedido atual. |
| 41 | Fecha o `if`. |
| 42 | `catch (Exception ignored)` captura qualquer erro do bloco (token expirado, assinatura inválida, formato quebrado). O `ignored` deixa claro que o erro é proposital e não precisa de tratamento. |
| 43 | Limpa o contexto de segurança, garantindo que nenhum resto de autenticação anterior fique "colado". |
| 44 | Fecha o `catch`. |
| 45 | Fecha o `if` do cabeçalho. |
| 46 | `filterChain.doFilter(...)` passa o pedido adiante, para o próximo filtro ou para o controller. Sem esta linha, o pedido **pararia aqui** e nunca chegaria ao destino. |
| 47 | Fecha o método. |
| 48 | Fecha a classe. |

### Por que verificar se o usuário está ativo?

Porque o token pode ter sido emitido antes de a conta ser desativada. Se alguém sair da empresa e
for bloqueado, o token antigo continuaria funcionando até vencer — a não ser que o filtro consulte
o banco, como faz aqui. É uma camada extra de segurança.

### Por que não devolver erro quando o token é inválido?

Porque o filtro não sabe se aquela rota exige login. Se ele devolvesse erro em toda requisição com
token ruim, o login e o cadastro (que são públicos) poderiam falhar por causa de um token velho
guardado no navegador. Deixando o pedido seguir sem autenticação, a `SecurityConfig` decide com
precisão: rotas públicas passam, rotas protegidas recebem 401.
