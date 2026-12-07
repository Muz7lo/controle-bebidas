# SetorAtualizacaoDTO

- **Pacote:** `br.com.senai.controle_bebidas.dtos`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/dtos/SetorAtualizacaoDTO.java`
- **Tipo:** DTO de entrada (dados que chegam para **editar** um setor)

## Explicação geral

Este DTO é o **formulário de edição de setor**. Ele tem os mesmos campos do cadastro (nome e
descrição) mais o campo **`ativo`**, que permite desativar o setor.

Desativar é útil quando um setor deixa de existir na prática: ele para de aparecer como opção em
novas movimentações, mas o histórico antigo continua mostrando corretamente onde o material foi
usado.

Campos não enviados permanecem como estavam.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado. (Este arquivo não tinha nenhuma.)

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 3 | Começa a classe `SetorAtualizacaoDTO`. |
| 5 | Cria o campo `nome`: o possível novo nome do setor. |
| 6 | Cria o campo `descricao`: a possível nova descrição. |
| 7 | Cria o campo `ativo`: permite ativar ou desativar o setor. |
| 9–10 | **Construtor vazio**: permite criar o objeto em branco para receber o JSON. |
| 12–14 | `getNome()`: devolve o nome informado. |
| 16–18 | `setNome(...)`: grava o nome informado. |
| 20–22 | `getDescricao()`: devolve a descrição informada. |
| 24–26 | `setDescricao(...)`: grava a descrição informada. |
| 28–30 | `getAtivo()`: devolve a situação informada. |
| 32–34 | `setAtivo(...)`: grava a situação informada. |
| 35 | Fecha a classe. |

### Exemplo de JSON aceito

```json
{
  "descricao": "Setor desativado após a reforma da linha 2",
  "ativo": false
}
```

Aqui só a descrição muda e o setor é desativado; o nome permanece o mesmo.
