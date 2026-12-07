# InsumoRepository

- **Pacote:** `br.com.senai.controle_bebidas.repository`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/repository/InsumoRepository.java`
- **Tipo:** repositório (camada de acesso ao banco de dados)

## Explicação geral

O `InsumoRepository` é a **ponte entre o programa e a tabela `insumos` do banco**. Em vez de
escrever comandos SQL na mão, o resto do sistema pede a este repositório coisas como
"traga todos os insumos", "existe algum insumo deste fornecedor?" ou "quais insumos estão com
estoque crítico?".

Ele é uma **interface**, não uma classe comum. Isso significa que ele só **declara** o que
precisa ser feito; o Spring Data JPA gera automaticamente o código que executa cada consulta no
banco. Basta dar ao método um nome no formato certo (`findBy...`, `existsBy...`) e o framework
monta a consulta sozinho.

Além dos métodos "de graça" que todo repositório já herda (salvar, buscar por id, listar todos,
apagar), este arquivo define consultas específicas do domínio de insumos.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a interface pertence ao pacote `repository`. |
| 14 | Declara a interface `InsumoRepository` e diz que ela **herda** de `JpaRepository<Insumo, Long>`. Isso presenteia a interface com dezenas de operações prontas (`save`, `findAll`, `findById`, `delete`...) que trabalham com a classe `Insumo` e usam `Long` como tipo do identificador. |
| 16 | `findByNomeContainingIgnoreCaseOrderByNomeAsc`: o nome já é a instrução. Busca insumos cujo nome **contém** o texto informado, **ignorando maiúsculas/minúsculas** e devolvendo a lista **ordenada pelo nome de A a Z**. |
| 18 | `findByAtivoOrderByNomeAsc`: lista os insumos filtrando pelo campo `ativo` (só ativos ou só inativos) em ordem alfabética. |
| 20 | `findAllByOrderByNomeAsc`: lista **todos** os insumos em ordem alfabética. |
| 22 | `existsByFornecedorId`: responde `true`/`false` se **existe pelo menos um** insumo ligado ao fornecedor indicado. Útil para impedir a exclusão de um fornecedor que ainda tem produtos. |
| 24 | `existsByFornecedorIdAndAtivoTrue`: verifica se existe insumo **ativo** daquele fornecedor. O `And` no nome vira um "E" na consulta. |
| 26 | `@Lock(LockModeType.PESSIMISTIC_WRITE)` aplica um **bloqueio de escrita** no registro enquanto ele é usado. Isso evita que duas pessoas movimentem o mesmo insumo ao mesmo tempo e o estoque fique errado. |
| 27 | `@Query("SELECT i FROM Insumo i WHERE i.id = :id")` escreve a consulta manualmente (em JPQL, uma linguagem parecida com SQL que usa os nomes das classes). Aqui: "traga o insumo cujo id seja o valor informado". |
| 28 | Declara o método `findByIdForUpdate`, que devolve um `Optional<Insumo>` — ou seja, um "pacote" que pode conter o insumo ou estar vazio, caso o id não exista. `@Param("id")` liga o parâmetro `id` ao `:id` usado na consulta. |
| 30–33 | Consulta manual que busca insumos onde a **quantidade atual é menor ou igual ao estoque mínimo**, que estejam **ativos**, ordenados por nome. É a base dos alertas de estoque baixo. |
| 34 | Declara o método `buscarInsumosComEstoqueCritico`, que devolve essa lista. |
| 35 | Fecha a interface. |
| 36 | Linha em branco final. |

### Como o nome do método vira consulta?

O Spring Data lê o nome `findByAtivoOrderByNomeAsc` em partes:

| Trecho | Significado |
|---|---|
| `find` | "buscar" |
| `By` | "onde" |
| `Ativo` | campo `ativo` da classe `Insumo` |
| `OrderByNomeAsc` | ordenar pelo campo `nome`, em ordem crescente (`Asc`) |

É como uma frase em inglês: **"find by ativo, order by nome ascending"**. Por isso os nomes são
longos — eles são a própria consulta.
