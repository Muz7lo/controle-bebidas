# AuthController

- **Pacote:** `br.com.senai.controle_bebidas.controller`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/controller/AuthController.java`
- **Tipo:** controller (recebe os pedidos de login)

## Explicação geral

O `AuthController` é a **porta de entrada do login**.

Ele tem um único endereço:

| Método | Endereço | O que faz |
|---|---|---|
| `POST` | `/api/auth/login` | Confere login e senha e devolve os dados do usuário. |

Não é possível "listar logins" nem "apagar login": autenticação não é um cadastro. A única operação
que faz sentido é **conferir as credenciais** apresentadas.

> Nesta versão **não há token**: a resposta é o próprio usuário (`id`, `nome`, `login`, `ativo`).
> A autenticação por JWT foi removida conforme comunicado do professor, e todas as rotas são
> públicas.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `controller`. |
| 12 | `@RestController` marca a classe como recebedora de pedidos web, com respostas em JSON. |
| 13 | `@RequestMapping("/api/auth")` define o endereço base deste controller. |
| 14 | Começa a classe `AuthController`. |
| 16 | Cria o campo `final` com o serviço de login. |
| 18–20 | **Construtor**: recebe o serviço do Spring e o guarda (injeção de dependência). |
| 22 | `@PostMapping("/login")` liga o método ao **POST** em `/api/auth/login`. Usa-se POST (e não GET) porque o pedido **envia a senha** no corpo — e dados sensíveis nunca devem ir na URL, onde ficam registrados em históricos e logs. |
| 23 | Recebe um `LoginRequestDTO` (login e senha) no corpo do pedido e devolve um `UsuarioResponseDTO`. |
| 24 | Chama o serviço e responde com **200 OK** contendo os dados do usuário. Se as credenciais estiverem erradas, o serviço lançará uma `ApiException` e o tratador global devolverá o erro adequado (401). |
| 25 | Fecha o método. |
| 26 | Fecha a classe. |

### Fluxo completo do login

```
1. Cliente envia:  POST /api/auth/login  { "login": "admin", "senha": "admin123" }
2. AuthService procura o usuário "admin" no banco.
3. Compara a senha digitada com a senha criptografada guardada.
4. Se bater, devolve: { "id": 1, "nome": "Administrador", "login": "admin", "ativo": true }
5. Se não bater, devolve 401 { "status": 401, "mensagem": "Credenciais inválidas", ... }
```

### Por que responder 401 (e não 400) quando a senha está errada?

Porque **401 Unauthorized** é o código que significa "credenciais inválidas ou ausentes". Usar 400
("pedido malformado") daria a entender que o problema era o formato do JSON, e não a senha. A
diferença ajuda quem consome a API a tratar cada caso corretamente — e ajuda o usuário a entender
o que corrigir.
