# Movimentacao

- **Pacote:** `br.com.senai.controle_bebidas.model`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/model/Movimentacao.java`
- **Tipo:** classe de modelo (representa uma tabela do banco de dados)

## Explicação geral

A classe `Movimentacao` é o **registro de uma entrada ou saída de estoque**. É o "livro de
movimento" do almoxarifado.

Cada vez que alguém recebe uma entrega de insumo ou retira material para a produção, o sistema
cria uma `Movimentacao`. Ela guarda:

- se foi **entrada** ou **saída** (campo `tipo`);
- **quanto** foi movimentado;
- a **data** em que o fato aconteceu e a **data/hora** em que foi digitado no sistema;
- o **lote** e a **validade** do produto, quando existirem;
- o **saldo antes** e o **saldo depois** da movimentação (para auditoria);
- **qual insumo** foi movimentado, **qual usuário** fez a operação e **para qual setor** ele foi
  (o setor é opcional).

Ela corresponde à tabela `movimentacoes`, e é o que permite gerar relatórios de consumo e
reconstruir todo o histórico do estoque.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `model`. |
| 9 | `@Entity` avisa que esta classe representa uma tabela do banco de dados. |
| 10 | `@Table(name = "movimentacoes")` define o nome da tabela: `movimentacoes`. |
| 11 | Começa a classe `Movimentacao`. |
| 13 | `@Id` marca o campo abaixo como identificador único da movimentação. |
| 14 | `@GeneratedValue(...)` faz o banco gerar esse número automaticamente. |
| 15 | Cria o campo `id` (número inteiro grande). |
| 17 | `@Enumerated(EnumType.STRING)` grava o tipo como texto legível (`ENTRADA` / `SAIDA`), e não como número. |
| 18 | `@Column(nullable = false)` torna o tipo obrigatório. |
| 19 | Cria o campo `tipo`, que só aceita os valores definidos em `TipoMovimentacao`. |
| 21 | `@Column(... precision = 19, scale = 3)` configura a quantidade como decimal com 3 casas. |
| 22 | Cria o campo `quantidade`: quanto foi movimentado (sempre em valor positivo; quem diz se soma ou subtrai é o `tipo`). |
| 24 | `@Column(nullable = false)` torna a data da movimentação obrigatória. |
| 25 | Cria o campo `dataMovimentacao` (apenas data, sem hora): é a data real em que a entrada/saída ocorreu. |
| 27 | `@Column(nullable = false)` torna o registro de data/hora obrigatório. |
| 28 | Cria o campo `dataRegistro` (data **e hora**, com fuso horário): é o momento em que o operador lançou a movimentação no sistema. Pode ser diferente da data real. |
| 30 | `@Column(length = 50)` define que o lote aceita até 50 caracteres e é opcional. |
| 31 | Cria o campo `lote` (texto): o código do lote do fabricante, útil para rastrear problemas. |
| 33 | `@Column(length = 50)` — aqui há um detalhe: o campo abaixo é uma **data**, então o limite de texto não tem efeito real; o importante é que o campo é opcional. |
| 34 | Cria o campo `validade` (apenas data): até quando o insumo pode ser usado. |
| 36 | Configura o saldo anterior como decimal com 3 casas. |
| 37 | Cria o campo `saldoAnterior`: quanto havia em estoque **antes** desta movimentação. |
| 39 | Configura o saldo atual como decimal com 3 casas. |
| 40 | Cria o campo `saldoAtual`: quanto ficou em estoque **depois** desta movimentação. |
| 42 | `@ManyToOne` indica "muitas movimentações para um insumo". |
| 43 | `@JoinColumn(name = "insumo_id", nullable = false)` cria a coluna de ligação com o insumo e a torna obrigatória. |
| 44 | Cria o campo `insumo`: qual item foi movimentado. |
| 46 | `@ManyToOne` indica "muitas movimentações para um usuário". |
| 47 | `@JoinColumn(name = "usuario_id", nullable = false)` cria a coluna de ligação com o usuário e a torna obrigatória — toda movimentação tem um responsável. |
| 48 | Cria o campo `usuario`: quem registrou a operação. |
| 50 | `@ManyToOne` indica "muitas movimentações para um setor". |
| 51 | `@JoinColumn(name = "setor_id")` cria a coluna de ligação com o setor **sem** `nullable = false`, portanto é opcional. |
| 52 | Cria o campo `setor`: para onde o material foi (ou de onde veio). |
| 54–55 | **Construtor vazio**: permite criar a movimentação em branco e preencher depois. |
| 57–59 | Início do **construtor completo**, que recebe todos os dados de uma vez (a declaração continua nas linhas seguintes). |
| 60–71 | Cada linha copia um valor recebido para o campo correspondente da classe (`this.campo = campo`). |
| 72 | Fecha o construtor. |
| 74–76 | `getId()`: devolve o identificador da movimentação. |
| 78–80 | `setId(...)`: grava um novo identificador. |
| 82–84 | `getTipo()`: devolve se é entrada ou saída. |
| 86–88 | `setTipo(...)`: define entrada ou saída. |
| 90–92 | `getQuantidade()`: devolve a quantidade movimentada. |
| 94–96 | `setQuantidade(...)`: grava a quantidade. |
| 98–100 | `getDataMovimentacao()`: devolve a data real do fato. |
| 102–104 | `setDataMovimentacao(...)`: grava a data real do fato. |
| 106–108 | `getDataRegistro()`: devolve a data/hora em que foi lançado no sistema. |
| 110–112 | `setDataRegistro(...)`: grava essa data/hora. |
| 114–116 | `getLote()`: devolve o lote. |
| 118–120 | `setLote(...)`: grava o lote. |
| 122–124 | `getValidade()`: devolve a data de validade. |
| 126–128 | `setValidade(...)`: grava a validade. |
| 130–132 | `getSaldoAnterior()`: devolve o saldo de antes. |
| 134–136 | `setSaldoAnterior(...)`: grava o saldo de antes. |
| 138–140 | `getSaldoAtual()`: devolve o saldo de depois. |
| 142–144 | `setSaldoAtual(...)`: grava o saldo de depois. |
| 146–148 | `getInsumo()`: devolve o insumo movimentado. |
| 150–152 | `setInsumo(...)`: define o insumo movimentado. |
| 154–156 | `getUsuario()`: devolve o usuário responsável. |
| 158–160 | `setUsuario(...)`: define o usuário responsável. |
| 162–164 | `getSetor()`: devolve o setor da movimentação. |
| 166–168 | `setSetor(...)`: define o setor. |
| 169 | Fecha a classe. |

### Por que guardar o saldo anterior e o atual?

Se um dia alguém perguntar "por que o estoque está errado?", ter o saldo antes e depois de cada
movimentação permite refazer a conta passo a passo e descobrir exatamente onde o número mudou.
É o equivalente a um extrato bancário: cada linha mostra o saldo de entrada e o de saída.
