# LoginRequestDTO

- **Pacote:** `br.com.senai.controle_bebidas.dtos`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/dtos/LoginRequestDTO.java`
- **Tipo:** DTO de entrada (dados que chegam para **fazer login**)

## Explicação geral

Este DTO é o **formulário de login**. Ele carrega apenas o que o usuário digita na tela de
acesso: o **login** e a **senha**.

Depois que esses dados chegam, o sistema procura o usuário pelo login, compara a senha digitada
com a senha criptografada do banco e, se estiver tudo certo, devolve os **dados do usuário**
(sem senha e sem token — a autenticação por JWT foi removida).

É proposital que o formulário seja pequeno: quanto menos dados trafegam, menor o risco. E nenhum
dado extra (como `id` ou `ativo`) é aceito, porque o login serve apenas para conferir as
credenciais.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado. (Este arquivo não tinha nenhuma.)

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 3 | Começa a classe `LoginRequestDTO`. |
| 5 | Cria o campo `login` (texto): o nome de acesso informado. |
| 6 | Cria o campo `senha` (texto): a senha informada. |
| 8–9 | **Construtor vazio**: permite criar o objeto em branco para o JSON ser preenchido nele. |
| 11–13 | `getLogin()`: devolve o login informado. |
| 15–17 | `setLogin(...)`: grava o login informado. |
| 19–21 | `getSenha()`: devolve a senha informada. |
| 23–25 | `setSenha(...)`: grava a senha informada. |
| 26 | Fecha a classe. |

### Exemplo de JSON aceito

```json
{
  "login": "admin",
  "senha": "admin123"
}
```

### Atenção à segurança

Este é o único formulário que recebe a senha **em texto puro** — afinal, é o que a pessoa digitou.
Por isso o login deve sempre acontecer por **HTTPS** (conexão criptografada); caso contrário,
alguém que estivesse "escutando" a rede poderia ler a senha no caminho.
