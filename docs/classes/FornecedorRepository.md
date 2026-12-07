# FornecedorRepository

- **Pacote:** `br.com.senai.controle_bebidas.repository`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/repository/FornecedorRepository.java`
- **Tipo:** repositório (camada de acesso ao banco de dados)

## Explicação geral

O `FornecedorRepository` é a **porta de acesso à tabela `fornecedores`**. Toda vez que o sistema
precisa listar fornecedores, verificar se um CNPJ já está cadastrado ou confirmar se um fornecedor
está ativo, ele chama um método daqui.

Como é uma interface que herda de `JpaRepository`, já vem com as operações básicas prontas
(salvar, buscar por id, listar, apagar). Os métodos escritos neste arquivo são as consultas
específicas do negócio — e o Spring cria o código delas automaticamente a partir do nome.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a interface pertence ao pacote `repository`. |
| 8 | Declara a interface `FornecedorRepository` herdando de `JpaRepository<Fornecedor, Long>`: ganha as operações prontas para a classe `Fornecedor`, identificada por um `Long`. |
| 10 | `existsByCnpj`: responde se **já existe** um fornecedor com aquele CNPJ. Serve para impedir cadastros duplicados no momento de criar. |
| 12 | `existsByCnpjAndIdNot`: responde se **já existe outro** fornecedor com aquele CNPJ, ignorando o próprio registro que está sendo editado. Sem o `IdNot`, editar um fornecedor sem mudar o CNPJ acusaria erro falso. |
| 14 | `findByAtivoOrderByIdAsc`: lista fornecedores filtrando por situação (ativos ou inativos), em ordem de cadastro (menor id primeiro). |
| 16 | `findAllByOrderByIdAsc`: lista **todos** os fornecedores em ordem de cadastro. |
| 18 | `existsByIdAndAtivoTrue`: responde se o fornecedor indicado existe **e está ativo**. Usado antes de vinculá-lo a um insumo novo. |
| 19 | Fecha a interface. |

### Por que "ordenar por id"?

Ordenar pelo `id` equivale a ordenar pela **ordem em que os registros foram criados**. É uma
ordem estável e previsível, útil para listagens em que a ordem alfabética não é o mais importante
— por exemplo, manter os fornecedores mais antigos no topo da lista.
