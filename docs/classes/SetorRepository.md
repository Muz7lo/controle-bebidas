# SetorRepository

- **Pacote:** `br.com.senai.controle_bebidas.repository`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/repository/SetorRepository.java`
- **Tipo:** repositório (camada de acesso ao banco de dados)

## Explicação geral

O `SetorRepository` é a **porta de acesso à tabela `setores`**. O sistema usa esta interface para
listar os setores da fábrica, verificar se um nome de setor já está em uso e confirmar se um
setor está ativo antes de vinculá-lo a uma movimentação.

Como herda de `JpaRepository`, já possui as operações básicas de banco prontas. Os métodos
declarados aqui são consultas específicas, criadas automaticamente pelo Spring a partir do nome.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a interface pertence ao pacote `repository`. |
| 8 | Declara a interface `SetorRepository` herdando de `JpaRepository<Setor, Long>`: operações prontas para `Setor`, identificado por `Long`. |
| 10 | `existsByNomeAndAtivoTrue`: verifica se **já existe um setor ativo** com aquele nome. Impede criar dois setores ativos chamados "Envase", por exemplo. |
| 12 | `existsByNomeAndAtivoTrueAndIdNot`: mesma verificação, mas **ignorando o próprio setor** que está sendo editado. Evita o erro falso de "nome duplicado" ao salvar sem alterar o nome. |
| 14 | `findByAtivoOrderByIdAsc`: lista setores filtrando por situação (ativos ou inativos), em ordem de cadastro. |
| 16 | `findAllByOrderByIdAsc`: lista **todos** os setores em ordem de cadastro. |
| 18 | `existsByIdAndAtivoTrue`: responde se o setor indicado existe **e está ativo**. Usado para não aceitar movimentações em setores desativados. |
| 19 | Fecha a interface. |

### Detalhe sobre "AndAtivoTrue"

O trecho `AndAtivoTrue` economiza um parâmetro: em vez de receber o valor de `ativo`, o método
já considera `true` (ativo) como fixo. É a forma de dizer "apenas registros ativos", sem precisar
passar `true` na chamada.
