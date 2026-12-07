# Fornecedor

- **Pacote:** `br.com.senai.controle_bebidas.model`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/model/Fornecedor.java`
- **Tipo:** classe de modelo (representa uma tabela do banco de dados)

## Explicação geral

A classe `Fornecedor` representa uma **empresa que vende insumos** para a indústria de bebidas.

Funciona como uma **ficha cadastral de empresa**: nome, CNPJ, telefone e uma marcação dizendo
se o fornecedor continua ativo ou foi desativado.

Ela é usada pelo sistema para que cada insumo saiba de quem foi comprado. No banco de dados,
cada objeto `Fornecedor` equivale a uma linha da tabela `fornecedores`.

O arquivo contém os campos (dados), dois construtores (formas de criar o objeto) e os
getters/setters (métodos para ler e alterar os dados).

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `model`, onde ficam as classes que representam dados do sistema. |
| 5 | `@Entity` avisa que esta classe representa uma tabela do banco de dados. |
| 6 | `@Table(name = "fornecedores")` define o nome da tabela no banco: `fornecedores`. |
| 7 | Começa a classe `Fornecedor`. |
| 9 | `@Id` marca o campo seguinte como identificador único do fornecedor. |
| 10 | `@GeneratedValue(...)` faz o banco gerar esse número sozinho, em sequência. |
| 11 | Cria o campo `id` (número inteiro grande) que guarda esse identificador. |
| 13 | `@Column(nullable = false)` torna a coluna do nome obrigatória. |
| 14 | Cria o campo `nome` (texto) com o nome da empresa. |
| 16 | `@Column(unique = true, nullable = false)` torna o CNPJ obrigatório e **único** — não pode haver dois fornecedores com o mesmo CNPJ. |
| 17 | Cria o campo `cnpj` (texto). |
| 20 | Cria o campo `telefone` (texto) **sem** a anotação `@Column`, então ele é opcional por padrão. |
| 22 | `@Column(nullable = false)` torna a coluna `ativo` obrigatória. |
| 23 | Cria o campo `ativo`: `true` = fornecedor em uso, `false` = desativado. |
| 25–26 | **Construtor vazio**: permite criar um fornecedor em branco; o framework usa isso ao ler o banco. |
| 28–34 | **Construtor completo**: recebe todos os valores de uma vez e os guarda nos campos usando `this.` (que indica "o campo da própria classe"). Serve para criar um fornecedor já preenchido. |
| 36–38 | `getId()`: devolve o identificador do fornecedor. |
| 40–42 | `setId(...)`: grava um novo identificador. |
| 44–46 | `getNome()`: devolve o nome da empresa. |
| 48–50 | `setNome(...)`: altera o nome da empresa. |
| 52–54 | `getCnpj()`: devolve o CNPJ. |
| 56–58 | `setCnpj(...)`: altera o CNPJ. |
| 60–62 | `getTelefone()`: devolve o telefone. |
| 64–66 | `setTelefone(...)`: altera o telefone. |
| 68–70 | `getAtivo()`: devolve se o fornecedor está ativo. |
| 72–74 | `setAtivo(...)`: ativa ou desativa o fornecedor. |
| 75 | Fecha a classe. |

### Observação

Desativar um fornecedor (`ativo = false`) **não apaga** o registro do banco. Isso é proposital:
os insumos e movimentações antigas continuam ligados a ele, preservando o histórico.
