# InsumoAtualizacaoDTO

- **Pacote:** `br.com.senai.controle_bebidas.dtos`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/dtos/InsumoAtualizacaoDTO.java`
- **Tipo:** DTO de entrada (dados que chegam para **editar** um insumo)

## Explicação geral

Este DTO é o **formulário de edição de um insumo**. Ele é quase idêntico ao `InsumoRequestDTO`,
com uma diferença importante: tem o campo **`ativo`**.

Por que a diferença?

- **Ao criar** um insumo, faz sentido que ele já nasça ativo — não há motivo para cadastrar algo
  desativado. Por isso o campo não existe no DTO de criação.
- **Ao editar**, a empresa pode querer **desativar** um insumo que saiu de linha, sem apagá-lo
  (para não quebrar o histórico). Por isso o campo `ativo` aparece aqui.

Continuam fora deste formulário o `id` (vem na URL) e o `quantidadeAtual` (só muda por
movimentação de estoque, nunca por edição de cadastro).

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `dtos`. |
| 7 | Começa a classe `InsumoAtualizacaoDTO`. |
| 9 | Cria o campo `nome`: o novo nome do insumo (se for informado). |
| 10 | Cria o campo `unidadeMedida`: a nova unidade do insumo. |
| 11 | Cria o campo `estoqueMinimo`: o novo limite mínimo de estoque. |
| 12 | Cria o campo `fornecedorId`: o número do novo fornecedor. |
| 13 | Cria o campo `ativo`: permite ativar ou desativar o insumo na edição — campo exclusivo desta versão. |
| 15–16 | **Construtor vazio**: permite criar o objeto em branco para o JSON ser preenchido nele. |
| 18–20 | `getNome()`: devolve o nome informado. |
| 22–24 | `setNome(...)`: grava o nome informado. |
| 26–28 | `getUnidadeMedida()`: devolve a unidade informada. |
| 30–32 | `setUnidadeMedida(...)`: grava a unidade informada. |
| 34–36 | `getEstoqueMinimo()`: devolve o estoque mínimo informado. |
| 38–40 | `setEstoqueMinimo(...)`: grava o estoque mínimo informado. |
| 42–44 | `getFornecedorId()`: devolve o número do fornecedor informado. |
| 46–48 | `setFornecedorId(...)`: grava o número do fornecedor informado. |
| 50–52 | `getAtivo()`: devolve a situação informada. |
| 54–56 | `setAtivo(...)`: grava a situação informada. |
| 57 | Fecha a classe. |

### Campo em branco = "não alterar"

Nesta API, quando um campo do formulário de edição não é enviado (fica `null`), o sistema entende
que aquele dado **não deve mudar**. Só os campos efetivamente enviados são atualizados. É como
entregar uma ficha de atualização com apenas as linhas preenchidas.
