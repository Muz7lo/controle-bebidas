# UsuarioCadastroDTO

- **Pacote:** `br.com.senai.controle_bebidas.dtos`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/dtos/UsuarioCadastroDTO.java`
- **Tipo:** DTO de entrada (dados que chegam para **cadastrar** um usuário)

## Explicação geral

Este DTO é o **formulário de cadastro de um novo usuário** do sistema. Ele pede apenas três
informações:

- **nome** da pessoa;
- **login** (o nome de acesso, que precisa ser único);
- **senha** inicial.

Não há campo `ativo`: todo usuário novo já nasce ativo. E não há `id`: o banco gera.

Um detalhe importante: a senha chega aqui em texto puro (é o que a pessoa digitou), mas ela
**nunca é salva assim**. A camada de serviço a criptografa antes de gravar no banco.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado. (Este arquivo não tinha nenhuma.)

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 3 | Começa a classe `UsuarioCadastroDTO`. |
| 5 | Cria o campo `nome` (texto): o nome completo da pessoa. |
| 6 | Cria o campo `login` (texto): o nome de acesso ao sistema. |
| 7 | Cria o campo `senha` (texto): a senha digitada, ainda sem criptografia. |
| 9–10 | **Construtor vazio**: permite criar o objeto em branco para o JSON ser preenchido nele. |
| 12–14 | `getNome()`: devolve o nome informado. |
| 16–18 | `setNome(...)`: grava o nome informado. |
| 20–22 | `getLogin()`: devolve o login informado. |
| 24–26 | `setLogin(...)`: grava o login informado. |
| 28–30 | `getSenha()`: devolve a senha informada. |
| 32–34 | `setSenha(...)`: grava a senha informada. |
| 35 | Fecha a classe. |

### Exemplo de JSON aceito

```json
{
  "nome": "Maria Santos",
  "login": "maria.santos",
  "senha": "senhaSegura123"
}
```

Depois de salva, a senha no banco não será "senhaSegura123", e sim um código criptografado — que
não pode ser revertido. Se a pessoa esquecer a senha, ela precisará ser redefinida, e não
"recuperada".
