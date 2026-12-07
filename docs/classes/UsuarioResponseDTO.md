# UsuarioResponseDTO

- **Pacote:** `br.com.senai.controle_bebidas.dtos`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/dtos/UsuarioResponseDTO.java`
- **Tipo:** DTO de saída (dados que o sistema **devolve** ao usuário)

## Explicação geral

Este é o **formato de resposta** para consultas de usuários. Ele devolve o identificador, o nome,
o login e a situação da conta.

Note o que **não** aparece: a **senha**. Mesmo estando criptografada, ela jamais deve sair do
banco de dados. Este DTO é a garantia disso — não existe nem o campo para ela ser colocada.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado. (Este arquivo não tinha nenhuma.)

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 2 | Começa a classe `UsuarioResponseDTO` (logo abaixo do `package`, sem linha em branco). |
| 4 | `id`: o número de identificação do usuário. |
| 5 | `nome`: o nome da pessoa. |
| 6 | `login`: o nome de acesso ao sistema. |
| 7 | `ativo`: se a conta está ativa ou bloqueada. |
| 9–10 | **Construtor vazio**: permite criar o objeto e preencher os campos aos poucos. |
| 12–14 | `getId()`: devolve o identificador. |
| 16–18 | `setId(...)`: grava o identificador. |
| 20–22 | `getNome()`: devolve o nome. |
| 24–26 | `setNome(...)`: grava o nome. |
| 28–30 | `getLogin()`: devolve o login. |
| 32–34 | `setLogin(...)`: grava o login. |
| 36–38 | `getAtivo()`: devolve a situação. |
| 40–42 | `setAtivo(...)`: grava a situação. |
| 43 | Fecha a classe. |

### Exemplo de resposta

```json
{
  "id": 2,
  "nome": "Maria Santos",
  "login": "maria.santos",
  "ativo": true
}
```

### Por que nunca devolver a senha?

Mesmo criptografada, a senha é uma informação sensível: se ela vazar, alguém pode tentar
descobri-la com ataques de força bruta. Além disso, um sistema bem feito **não precisa** mostrar
a senha — quando o usuário esquece, redefine-se uma nova. É uma regra simples de segurança que
este DTO segue automaticamente, por não ter o campo.
