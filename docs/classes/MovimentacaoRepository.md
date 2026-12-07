# MovimentacaoRepository

- **Pacote:** `br.com.senai.controle_bebidas.repository`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/repository/MovimentacaoRepository.java`
- **Tipo:** repositório (camada de acesso ao banco de dados)

## Explicação geral

O `MovimentacaoRepository` é a **porta de acesso à tabela `movimentacoes`** — o histórico de
entradas e saídas de estoque.

Além das operações básicas herdadas, ele oferece:

- listar movimentações de um insumo específico;
- verificar se um insumo ou setor já foi usado em alguma movimentação (para impedir exclusões
  que quebrariam o histórico);
- listar o histórico completo, do mais recente para o mais antigo;
- uma consulta de **filtros combinados** (insumo, setor, usuário, tipo e período de datas), que é
  o coração da tela de relatórios.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a interface pertence ao pacote `repository`. |
| 13 | Declara a interface `MovimentacaoRepository` herdando de `JpaRepository<Movimentacao, Long>`: operações prontas para `Movimentacao`, identificada por `Long`. |
| 15 | `findByInsumoId`: lista todas as movimentações de um insumo específico. O `InsumoId` significa "o id do insumo relacionado". |
| 17 | `existsByInsumoId`: responde se aquele insumo já apareceu em alguma movimentação. Se sim, ele não deve ser excluído — apenas desativado — para preservar o histórico. |
| 19 | `existsBySetorId`: mesma ideia para setores. |
| 21 | `findAllByOrderByDataRegistroDescIdDesc`: lista todas as movimentações, da **mais recente para a mais antiga** (`Desc` = decrescente) pelo momento do registro; se duas tiverem a mesma data/hora, desempata pelo `id` maior primeiro. |
| 23 | `@Query(...)` começa uma consulta escrita manualmente, para um caso que o nome do método não conseguiria expressar com clareza: filtros opcionais combinados. |
| 24 | Filtro de insumo: `:insumoId IS NULL OR m.insumo.id = :insumoId` — se o filtro não foi informado (é nulo), ignora; se foi, exige que o insumo bata. |
| 25 | Mesma lógica para o **setor**. |
| 26 | Mesma lógica para o **usuário** que registrou. |
| 27 | Mesma lógica para o **tipo** (entrada ou saída). |
| 28 | Filtro de data inicial: aceita registros a partir dessa data. |
| 29 | Filtro de data final: aceita registros até essa data. |
| 30 | Ordena o resultado do mais recente para o mais antigo, com desempate pelo `id`. |
| 31–38 | Declara o método `findByFiltros` com seis parâmetros, cada um ligado a um trecho da consulta por `@Param`. Os parâmetros podem vir nulos — e é justamente isso que faz cada filtro ser opcional. |
| 39 | Fecha a interface. |
| 40 | Linha em branco final. |

### Por que os filtros usam `IS NULL OR ...`?

Porque a tela de relatórios permite escolher **qualquer combinação** de filtros: só o período, só
o setor, tudo junto ou nada. Em vez de criar uma consulta diferente para cada combinação (seriam
dezenas), usa-se uma única consulta em que cada condição "se anula" quando o parâmetro não foi
informado. É como um formulário de busca em que os campos em branco simplesmente não restringem
o resultado.
