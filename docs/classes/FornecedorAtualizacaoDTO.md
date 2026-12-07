# FornecedorAtualizacaoDTO

- **Pacote:** `br.com.senai.controle_bebidas.dtos`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/dtos/FornecedorAtualizacaoDTO.java`
- **Tipo:** DTO de entrada (dados que chegam para **editar** um fornecedor)

## Explicação geral

Este DTO é o **formulário de edição de fornecedor**. Ele repete os campos do formulário de
cadastro (nome, CNPJ, telefone) e acrescenta o campo **`ativo`**.

O `ativo` existe somente na edição porque é o momento em que se decide **desativar** um fornecedor
que não é mais usado. Desativar é diferente de excluir: o fornecedor some das listas de uso, mas
continua no banco para que os insumos e o histórico antigos não fiquem "órfãos".

Campos enviados em branco são ignorados — ou seja, só se altera o que foi preenchido.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado. (Este arquivo não tinha nenhuma.)

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 3 | Começa a classe `FornecedorAtualizacaoDTO`. |
| 5 | Cria o campo `nome`: o possível novo nome do fornecedor. |
| 6 | Cria o campo `cnpj`: o possível novo CNPJ. |
| 7 | Cria o campo `telefone`: o possível novo telefone. |
| 8 | Cria o campo `ativo`: permite ativar ou desativar o fornecedor. |
| 10–11 | **Construtor vazio**: permite criar o objeto em branco para receber o JSON. |
| 13–15 | `getNome()`: devolve o nome informado. |
| 17–19 | `setNome(...)`: grava o nome informado. |
| 21–23 | `getCnpj()`: devolve o CNPJ informado. |
| 25–27 | `setCnpj(...)`: grava o CNPJ informado. |
| 29–31 | `getTelefone()`: devolve o telefone informado. |
| 33–35 | `setTelefone(...)`: grava o telefone informado. |
| 37–39 | `getAtivo()`: devolve a situação informada. |
| 41–43 | `setAtivo(...)`: grava a situação informada. |
| 44 | Fecha a classe. |

### Exemplo de JSON aceito

```json
{
  "telefone": "(11) 99999-0000",
  "ativo": false
}
```

Nesse exemplo, só o telefone muda e o fornecedor é desativado. Nome e CNPJ permanecem como
estavam, porque não foram enviados.
