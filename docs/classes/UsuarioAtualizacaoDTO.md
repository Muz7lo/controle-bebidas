# UsuarioAtualizacaoDTO

- **Pacote:** `br.com.senai.controle_bebidas.dtos`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/dtos/UsuarioAtualizacaoDTO.java`
- **Tipo:** DTO de entrada (dados que chegam para **editar** um usuário)

## Explicação geral

Este DTO é o **formulário de edição de usuário**. Ele permite alterar o **nome**, o **login** e a
**situação** (ativo/desativado).

Repare em duas ausências importantes:

1. **Não há campo `senha`.** Trocar a senha é uma operação à parte, com regras próprias (exigir
   a senha atual, por exemplo). Misturar isso na edição de dados cadastrais aumentaria o risco de
   erros e de uso indevido.
2. **Não há campo `id`.** O número de quem está sendo editado vem na URL do pedido.

Desativar um usuário (`ativo = false`) é a forma correta de "remover o acesso" de quem saiu da
empresa, sem apagar o histórico de movimentações que ele registrou.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado. (Este arquivo não tinha nenhuma.)

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 3 | Começa a classe `UsuarioAtualizacaoDTO`. |
| 5 | Cria o campo `nome`: o possível novo nome da pessoa. |
| 6 | Cria o campo `login`: o possível novo nome de acesso. |
| 7 | Cria o campo `ativo`: permite ativar ou bloquear a conta. |
| 9–10 | **Construtor vazio**: permite criar o objeto em branco para receber o JSON. |
| 12–14 | `getNome()`: devolve o nome informado. |
| 16–18 | `setNome(...)`: grava o nome informado. |
| 20–22 | `getLogin()`: devolve o login informado. |
| 24–26 | `setLogin(...)`: grava o login informado. |
| 28–30 | `getAtivo()`: devolve a situação informada. |
| 32–34 | `setAtivo(...)`: grava a situação informada. |
| 35 | Fecha a classe. |

### Exemplo de JSON aceito

```json
{
  "ativo": false
}
```

Aqui o usuário é bloqueado, e nome e login continuam os mesmos. É o exemplo mais comum: quando
alguém deixa a empresa, basta desativar a conta.
