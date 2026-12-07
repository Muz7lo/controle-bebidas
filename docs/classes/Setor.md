# Setor

- **Pacote:** `br.com.senai.controle_bebidas.model`
- **Arquivo:** `src/main/java/br/com/senai/controle_bebidas/model/Setor.java`
- **Tipo:** classe de modelo (representa uma tabela do banco de dados)

## Explicação geral

A classe `Setor` representa um **setor da fábrica** — por exemplo "Envase", "Rotulagem",
"Almoxarifado" ou "Controle de Qualidade".

Cada movimentação de insumo pode informar para qual setor o material foi (no caso de saída) ou
de onde veio. Assim, a empresa consegue saber **quem consumiu o quê**.

A classe guarda quatro informações: identificador, nome, descrição e se o setor está ativo.
Ela corresponde à tabela `setores` no banco de dados.

## Explicação linha por linha

> As linhas de `import` foram omitidas, conforme solicitado.

| Linha | O que essa linha faz |
|---|---|
| 1 | Declara que a classe pertence ao pacote `model`. |
| 5 | `@Entity` avisa que esta classe representa uma tabela do banco de dados. |
| 6 | `@Table(name = "setores")` define o nome da tabela: `setores`. |
| 7 | Começa a classe `Setor`. |
| 9 | `@Id` marca o campo abaixo como identificador único do setor. |
| 10 | `@GeneratedValue(...)` faz o banco gerar esse número automaticamente. |
| 11 | Cria o campo `id` (número inteiro grande) que guarda esse identificador. |
| 14 | `@Column(nullable = false, length = 100)` diz que o nome é obrigatório e aceita até 100 caracteres. |
| 15 | Cria o campo `nome` (texto) com o nome do setor. |
| 18 | `@Column(length = 200)` define o limite de 200 caracteres para a descrição. Como não diz `nullable = false`, esse campo é opcional. |
| 19 | Cria o campo `descricao` (texto) explicando o que o setor faz. |
| 22 | `@Column(nullable = false)` torna a coluna `ativo` obrigatória. |
| 23 | Cria o campo `ativo` e já inicia com `true` — ou seja, todo setor novo nasce ativo até que alguém o desative. |
| 26–27 | **Construtor vazio**: permite criar um setor em branco (usado pelo framework ao ler o banco). |
| 30–35 | **Construtor completo**: recebe id, nome, descrição e situação de uma vez e preenche todos os campos. |
| 38–40 | `getId()`: devolve o identificador do setor. |
| 43–45 | `setId(...)`: grava um novo identificador. |
| 48–50 | `getNome()`: devolve o nome do setor. |
| 53–55 | `setNome(...)`: altera o nome do setor. |
| 58–60 | `getDescricao()`: devolve a descrição do setor. |
| 63–65 | `setDescricao(...)`: altera a descrição. |
| 68–70 | `getAtivo()`: devolve se o setor está ativo. |
| 73–75 | `setAtivo(...)`: ativa ou desativa o setor. |
| 76 | Fecha a classe. |
| 77–79 | Linhas em branco no fim do arquivo — não fazem nada, apenas separam o código visualmente. |

### Detalhe importante

O valor inicial `= true` na linha 23 garante que, se ninguém disser nada sobre o campo `ativo`,
o setor será considerado ativo. É uma "convenção saudável" para evitar cadastros inativos por
esquecimento.
