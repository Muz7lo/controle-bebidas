# Insumo

- **Pacote:** `br.com.senai.controle_bebidas.model`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/model/Insumo.java`
- **Tipo:** classe de modelo (representa uma tabela do banco de dados)

## Explicação geral

A classe `Insumo` representa um **item de estoque** da indústria de bebidas — por exemplo,
"açúcar", "água", "concentrado de guaraná" ou "garrafa PET".

Pense nela como uma **ficha de cadastro** desse item. Cada ficha guarda:

- um número de identificação;
- o nome do insumo;
- a unidade em que ele é medido (litro, quilo, unidade...);
- quanto existe hoje no estoque;
- qual é o mínimo aceitável em estoque (para disparar alertas);
- se o item está ativo ou foi desativado;
- de qual fornecedor ele vem.

Como ela é uma "classe de modelo", o programa a usa para **conversar com a tabela `insumos`
do banco de dados**: cada objeto `Insumo` na memória equivale a uma linha dessa tabela, e cada
atributo equivale a uma coluna.

O restante do arquivo são os **getters e setters**, que são apenas "portas de entrada e saída"
para ler e alterar cada informação com segurança.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que esta classe pertence ao pacote `model` — ou seja, é a "pasta" onde ficam as classes que representam dados do sistema. |
| 6 | `@Entity` avisa ao framework (o Spring, que conversa com o banco) que esta classe corresponde a uma tabela do banco de dados. |
| 7 | `@Table(name = "insumos")` diz o nome exato dessa tabela no banco: `insumos`. |
| 8 | Começa a declaração da classe chamada `Insumo`. Tudo entre `{` e o `}` final pertence a ela. |
| 10 | `@Id` marca o campo abaixo como a **chave primária**, isto é, o identificador único de cada insumo. |
| 11 | `@GeneratedValue(...)` diz que esse número não é digitado por ninguém: o próprio banco cria e incrementa (1, 2, 3...). |
| 12 | Cria o campo `id`, do tipo `Long` (número inteiro grande), que guardará esse identificador. `private` significa que só esta classe pode mexer nele diretamente. |
| 14 | `@Column(nullable = false)` define que a coluna `nome` é **obrigatória** — o banco recusa um insumo sem nome. |
| 15 | Cria o campo `nome`, do tipo texto (`String`), que guarda o nome do insumo. |
| 17 | `@Enumerated(EnumType.STRING)` define que a unidade de medida será gravada como **texto legível** (por exemplo `LITRO`), e não como um número interno. |
| 18 | `@Column(nullable = false, length = 20)` diz que a coluna é obrigatória e aceita no máximo 20 caracteres. |
| 19 | Cria o campo `unidadeMedida`, que só aceita os valores definidos na lista `UnidadeMedida` (litro, quilo, unidade etc.). |
| 21 | `@Column(... precision = 19, scale = 3)` configura a coluna como número decimal com até 3 casas após a vírgula (ex.: 12,500). |
| 22 | Cria o campo `quantidadeAtual`, que guarda quanto do insumo existe hoje no estoque. |
| 24 | Mesma configuração decimal da linha 21, agora para o estoque mínimo. |
| 25 | Cria o campo `estoqueMinimo`, que guarda o limite abaixo do qual o sistema deve avisar que o estoque está baixo. |
| 27 | `@Column(nullable = false)` torna a coluna `ativo` obrigatória. |
| 28 | Cria o campo `ativo`, que funciona como uma chave liga/desliga: `true` = insumo em uso, `false` = desativado. |
| 31 | `@ManyToOne` indica um relacionamento "muitos para um": **vários** insumos podem pertencer a **um** mesmo fornecedor. |
| 32 | `@JoinColumn(name = "fornecedor_id", nullable = false)` cria na tabela `insumos` a coluna que aponta para o fornecedor e a torna obrigatória (todo insumo precisa de fornecedor). |
| 33 | Cria o campo `fornecedor`, que guarda o objeto do fornecedor ligado a este insumo. |
| 35–36 | **Construtor vazio**: permite criar um insumo "em branco" e preencher os campos depois. O framework precisa dele para montar os objetos ao ler o banco. |
| 38–40 | `getId()`: método que **devolve** (lê) o identificador do insumo. |
| 42–44 | `setId(...)`: método que **grava** um novo valor no identificador. `this.id` significa "o campo desta própria classe". |
| 46–48 | `getNome()`: devolve o nome do insumo. |
| 50–52 | `setNome(...)`: altera o nome do insumo. |
| 54–56 | `getUnidadeMedida()`: devolve a unidade de medida. |
| 58–60 | `setUnidadeMedida(...)`: altera a unidade de medida. |
| 62–64 | `getQuantidadeAtual()`: devolve a quantidade em estoque. |
| 66–68 | `setQuantidadeAtual(...)`: altera a quantidade em estoque. |
| 70–72 | `getEstoqueMinimo()`: devolve o estoque mínimo configurado. |
| 74–76 | `setEstoqueMinimo(...)`: altera o estoque mínimo. |
| 78–80 | `getAtivo()`: devolve se o insumo está ativo. |
| 82–84 | `setAtivo(...)`: ativa ou desativa o insumo. |
| 86–88 | `getFornecedor()`: devolve o fornecedor ligado ao insumo. |
| 90–92 | `setFornecedor(...)`: troca o fornecedor do insumo. |
| 93 | Fecha o bloco da classe. |

### Por que existem getters e setters?

Sem eles, qualquer parte do programa poderia alterar os dados de um insumo de forma direta e
descontrolada. Com os métodos `get` (ler) e `set` (gravar), a classe mantém o controle sobre
como seus dados são acessados — é o mesmo princípio de um cadastro em que você preenche um
formulário em vez de escrever direto no banco de dados.
