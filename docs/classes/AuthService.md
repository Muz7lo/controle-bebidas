# AuthService

- **Pacote:** `br.com.senai.controle_bebidas.service`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/service/AuthService.java`
- **Tipo:** serviço (regra de autenticação/login)

## Explicação geral

O `AuthService` é o **responsável por conferir as credenciais** no login. Ele executa uma sequência
simples, mas cheia de cuidados de segurança:

1. limpa o login recebido (remove espaços das pontas);
2. procura o usuário pelo login no banco;
3. verifica, numa única condição, três coisas:
   - o usuário **existe**?
   - a conta está **ativa**?
   - a senha digitada **confere** com a senha criptografada do banco?
4. se qualquer uma falhar, devolve **401 "Credenciais inválidas"**;
5. se tudo estiver certo, gera um **token JWT** e devolve junto com o tipo (`Bearer`) e o tempo de
   validade.

Detalhe importante: a mensagem de erro é **a mesma** para usuário inexistente, conta inativa e
senha errada. Isso é proposital — se o sistema dissesse "este login não existe", um atacante
poderia descobrir quais logins são válidos e concentrar os ataques neles.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `service`. |
| 13 | `@Service` avisa ao Spring que a classe contém regras de negócio. |
| 14 | Começa a classe `AuthService`. |
| 16 | Campo `final` com o repositório de usuários. |
| 17 | Campo `final` com o codificador de senhas (para comparar a senha digitada com a criptografada). |
| 18 | Campo `final` com o serviço que gera e lê tokens JWT. |
| 20–24 | **Construtor**: recebe os três itens do Spring e os guarda. |
| 26 | Começa o método `login`, que recebe login e senha e devolve o token. |
| 27 | Prepara o login: se vier `null`, usa texto vazio; senão, remove espaços das pontas. Evita erro de "campo nulo". |
| 28 | Faz o mesmo com a senha (sem remover espaços, pois espaços podem fazer parte da senha). |
| 30 | Procura o usuário pelo login. `.orElse(null)` devolve `null` se não encontrar, em vez de gerar erro. |
| 31 | Primeira parte da condição: o usuário **não existe** (`== null`)? |
| 32 | Segunda parte: a conta está **inativa**? Ou a senha **não confere**? O método `matches` compara a senha digitada com o código criptografado. `Boolean.TRUE.equals(...)` evita erro se o campo estiver nulo. |
| 33 | Se **qualquer** uma das condições for verdadeira, lança **401** com a mensagem genérica "Credenciais inválidas". |
| 34 | Fecha o `if`. |
| 36 | Cria o objeto de resposta vazio. |
| 37 | Gera o token JWT para o usuário autenticado. |
| 38 | Define o tipo como `"Bearer"` (o padrão para tokens no cabeçalho `Authorization`). |
| 39 | Informa o tempo de validade em segundos (ex.: 3600). |
| 40 | Devolve a resposta pronta. |
| 41 | Fecha o método. |
| 42 | Fecha a classe. |

### Por que `matches` e não comparar os textos diretamente?

Porque a senha no banco está **criptografada**. Comparar `"admin123".equals("$2a$10$N9qo...")`
sempre daria falso. O `matches` pega a senha digitada, aplica o mesmo processo de criptografia com
o mesmo "sal" e verifica se o resultado bate com o que está guardado. É a forma correta e segura de
conferir.

### O cuidado com a mensagem de erro

| Situação real | Mensagem devolvida |
|---|---|
| Login não existe | "Credenciais inválidas" |
| Senha errada | "Credenciais inválidas" |
| Conta desativada | "Credenciais inválidas" |

Um atacante não consegue distinguir os três casos e, portanto, não descobre se um login existe.
Essa técnica é chamada de "resposta uniforme" e é uma boa prática de segurança.
