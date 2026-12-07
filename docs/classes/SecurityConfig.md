# SecurityConfig

- **Pacote:** `br.com.senai.controle_bebidas.security`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/security/SecurityConfig.java`
- **Tipo:** classe de configuração de segurança

## Explicação geral

A `SecurityConfig` é o **manual de regras de acesso** da API. Ela decide:

1. **Como as senhas são criptografadas** — usando o algoritmo BCrypt;
2. **Quais endereços são públicos** — apenas `POST /api/usuarios` (cadastro) e
   `POST /api/auth/login` (login);
3. **Quais exigem identificação** — todos os demais;
4. **Como o sistema reconhece o usuário** — por meio do token JWT (não por sessão guardada no
   servidor);
5. **O que responder quando falta autenticação** — um JSON de erro 401, em vez da página de login
   padrão do Spring (que não faz sentido em uma API).

Pense nela como a portaria de um prédio: define as portas que são livres (cadastro e login), as
que exigem crachá (todo o resto) e como o crachá é conferido.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `security`. |
| 14 | `@Configuration` avisa ao Spring que esta classe contém configurações do sistema. |
| 15 | `@EnableWebSecurity` ativa o sistema de segurança web do Spring. |
| 16 | Começa a classe `SecurityConfig`. |
| 18 | `@Bean` registra o método abaixo como um **componente gerenciado** pelo Spring: quem precisar dele recebe a mesma instância. |
| 19 | Declara o método `passwordEncoder()`, que devolve um `PasswordEncoder`. |
| 20 | Cria e devolve um `BCryptPasswordEncoder` — o algoritmo que transforma senhas em códigos criptografados. O BCrypt é lento de propósito, o que dificulta ataques de tentativa e erro. |
| 21 | Fecha o método. |
| 23 | `@Bean` registra também a configuração da corrente de filtros de segurança. |
| 24–26 | Declara o método `securityFilterChain`, que recebe três peças: o configurador HTTP do Spring, o filtro que lê o token JWT e o tratador de "não autenticado". |
| 27 | `csrf(csrf -> csrf.disable())` desliga a proteção CSRF. Ela é necessária para sites que usam cookies de sessão; como esta API usa token no cabeçalho, não se aplica. |
| 28 | `sessionCreationPolicy(STATELESS)` diz que o servidor **não guarda sessão** entre um pedido e outro. Cada pedido precisa trazer o token. É o que permite escalar a API em vários servidores. |
| 29 | Começa a definição das regras de autorização. |
| 30 | `requestMatchers(HttpMethod.POST, "/api/usuarios", "/api/auth/login").permitAll()` libera **sem login** o cadastro de usuário e o login — afinal, ninguém pode se identificar antes de ter uma conta ou de fazer login. |
| 31 | `.anyRequest().authenticated()` exige autenticação em **todos os outros** endereços. |
| 32 | `exceptionHandling(...)` define o tratador que responde quando alguém tenta acessar sem estar autenticado — no caso, o `RestAuthenticationEntryPoint`. |
| 33 | `addFilterBefore(jwtAuthenticationFilter, ...)` coloca o filtro do JWT **antes** do filtro padrão de usuário/senha. Assim, se o token for válido, o usuário já chega autenticado. |
| 34 | (Linha em branco — separa a configuração do retorno.) |
| 35 | `http.build()` monta e devolve a configuração pronta. |
| 36 | Fecha o método. |
| 37 | Fecha a classe. |

### Por que a ordem dos filtros importa?

Os filtros de segurança funcionam como uma **esteira de inspeção**: cada pedido passa por eles em
ordem. Ao colocar o filtro do JWT antes do filtro padrão, o sistema verifica o token primeiro e,
se ele for válido, o pedido já segue autenticado. Se o filtro do JWT rodasse depois, a decisão de
liberar ou bloquear já teria sido tomada sem conhecer o token.
